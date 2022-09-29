package com.inttra.mercury.selfservicereportsengine.reports.detentionanddemurrage;

import com.google.inject.Inject;
import com.google.inject.name.Named;
import com.inttra.mercury.email.constants.EmailContants;
import com.inttra.mercury.email.model.EmailParams;
import com.inttra.mercury.email.service.EmailSender;
import com.inttra.mercury.networkservices.blacklistemail.BlacklistEmailService;
import com.inttra.mercury.selfservicereportsengine.engine.common.Parameter;
import com.inttra.mercury.selfservicereportsengine.engine.enums.EmailType;
import com.inttra.mercury.selfservicereportsengine.engine.model.LocationCode;
import com.inttra.mercury.selfservicereportsengine.engine.model.ReportFile;
import com.inttra.mercury.selfservicereportsengine.engine.model.RequestParameter;
import com.inttra.mercury.selfservicereportsengine.engine.output.excel.ExcelWriter;
import com.inttra.mercury.selfservicereportsengine.engine.output.excel.ResultSheet;
import com.inttra.mercury.selfservicereportsengine.engine.services.Report;
import com.inttra.mercury.selfservicereportsengine.engine.services.ReportRequestService;
import com.inttra.mercury.selfservicereportsengine.reports.detentionanddemurrage.model.DetentionDemurrage;
import com.inttra.mercury.selfservicereportsengine.reports.detentionanddemurrage.persistance.DetentionAndDemurrageDao;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import static com.inttra.mercury.selfservicereportsengine.engine.common.Constants.EXT_XLSX;
import static com.inttra.mercury.selfservicereportsengine.engine.common.Constants.REVISION_BATCH_SIZE;

/**
 * Class created to process Detention and Demurrage (DnD) reports.
 *
 */
@Slf4j
public class DetentionAndDemurrageReport extends Report {

    List<DetentionDemurrage> detentionList = new ArrayList<>();

    List<DetentionDemurrage> demurrageList = new ArrayList<>();

    private List<LocationCode> locationCodes;

    DetentionAndDemurrageDao detentionAndDemurrageDao;

    private ExcelWriter excelWriter;

    InputStream outputTemplate;
    /**
     * @param reportRequestService
     * @param detentionAndDemurrageDao
     * @param revisionBatchSize
     * @param excelWriter
     */
    @Inject
    public DetentionAndDemurrageReport(ReportRequestService reportRequestService,
                                       DetentionAndDemurrageDao detentionAndDemurrageDao,
                                       @Named(REVISION_BATCH_SIZE) Integer revisionBatchSize,
                                       ExcelWriter excelWriter,
                                       EmailSender emailSender, BlacklistEmailService blacklistEmailService) {
        super(reportRequestService, revisionBatchSize,emailSender,blacklistEmailService);
        this.detentionAndDemurrageDao = detentionAndDemurrageDao;
        this.excelWriter = excelWriter;
    }

    @Override
    protected Report getNewInstance() {
        return new DetentionAndDemurrageReport(this.reportRequestService,
                this.detentionAndDemurrageDao, this.revisionBatchSize,
                this.excelWriter,this.emailSender,this.blacklistEmailService);

    }

    @Override
    protected void validateReportDependencies() {
        if (this.detentionAndDemurrageDao == null) {
            throw new IllegalStateException(DetentionAndDemurrageDao.class.getName() + " Object is not loaded. ");
        }
    }


    /**
     *  //preloading required country codes
     */
    @Override
    protected void preExecute() {
       loadLocationCodes();
    }

    /**
     * get the data from db to create the report
     */
    @Override
    protected void execute() {
        loadDnDetails();
    }

    private void loadDnDetails() {

        RequestParameter category = findParam(Parameter.P_CATEGORY);

        //fetch either detention or demurrage details or both depending on category parameter
        if(category!=null && category.getValue()!=null ){
            if(StringUtils.equalsAnyIgnoreCase(category.getValue(), Parameter.PARAM_VALUE_ANY, Parameter.PARAM_VALUE_STR_ONE)) {
                detentionList = detentionAndDemurrageDao.getDetentionDetails(requestParameters, locationCodes, getRequestId());
            }
            if(StringUtils.equalsAnyIgnoreCase(category.getValue(),Parameter.PARAM_VALUE_ANY, Parameter.PARAM_VALUE_STR_TWO)) {
                demurrageList = detentionAndDemurrageDao.getDemurrageDetails(requestParameters, locationCodes, getRequestId());
            }
        }
    }

        /**
         * create the excel work book with the data fetched in execute
         * parameter sheet has input params and details sheets have the actual report data
         */
        @Override
        protected void postExecute() {
            try {
                log.info(String.format("RequestId: %s - Detention count - %s; Demurrage count - %s", this.getRequestId(), detentionList.size(), demurrageList.size()));
                byte[] reportData = excelWriter.write(Arrays.asList(getParameterSheet(), getDetentionSheet(), getDemurrageSheet()));
                ReportFile reportFile = ReportFile.builder()
                        .data(reportData)
                        .name("DETENTION_DEMURRAGE_DETAILS")
                        .fileExtension(EXT_XLSX)
                        .build();
                this.getReportOutput().addReportFile(reportFile);
            }
            catch (Exception ex) {
                throw new RuntimeException(ex);
            }

        }

        /**
         * Create the map to be sent to the email sender module
         * for each email type. (vars)
         * HAS_ATTACHMENT,ATTACHMENT_TYPE,ATTACHMENT_STREAM,FILENAME are required if an
         * attchment is to be sent
         * @param emailParams
         * @return
         */
        @Override
        public Map<String, Object> buildEmailVariables(EmailParams emailParams) {
            Map<String, Object> emailVariables = new HashMap<>();
            emailVariables.put(EmailContants.HAS_ATTACHMENT,true);
            emailVariables.put(EmailContants.ATTACHMENT_TYPE,emailParams.getAttachmentType());
            emailVariables.put(EmailContants.ATTACHMENT_STREAM,emailParams.getAttachmentContent());
            String fileName = "INTTRA_"
                    +getRequestId()
                    +"_DnD_Report_"
                    + requestParameters.getString(Parameter.START_DATE)
                    +"-"
                    +requestParameters.getString(Parameter.END_DATE)
                    +"."
                    + EmailContants.XLSX;
            emailVariables.put(EmailContants.FILE_NAME, fileName);
            emailVariables.put(EmailContants.PREFERRED_LANGUAGE, emailParams.getPreferredLanguage());
            return emailVariables;
        }

        @Override
        public void close() throws Exception {
            this.locationCodes = null;
            this.detentionList = null;
            this.demurrageList = null;
            if (this.getReportOutput() != null) {
                this.getReportOutput().close();
            }
        }


        /**
         * build the detail sheet with the data fetched.
         * name is the sheet name
         * rows offset indicates where the values must start from after the header
         * results are the details from db
         * header class DetentionDemurrage has the mapping between the
         * excel columns and column names.
         */
        private ResultSheet getDetentionSheet() {
            return ResultSheet.builder()
                    .name("DETENTION DETAILS")
                    .rowsOffSet(1)
                    .results(Arrays.asList(detentionList.toArray()))
                    .headerClass(DetentionDemurrage.class)
                    .build();
        }

        private ResultSheet getDemurrageSheet() {
            return ResultSheet.builder()
                    .name("DEMURRAGE DETAILS")
                    .rowsOffSet(1)
                    .results(Arrays.asList(demurrageList.toArray()))
                    .headerClass(DetentionDemurrage.class)
                    .build();
        }

        @Override
        public EmailType getEmailType() {
            return EmailType.DnD;
        }

        private void loadLocationCodes() {
            locationCodes = new ArrayList<>();
            List<String> geographyIdList = new ArrayList<>();
            geographyIdList.addAll(this.requestParameters.getStringCollection(Parameter.PORT_OF_LOAD_ID));
            geographyIdList.addAll(this.requestParameters.getStringCollection(Parameter.PLACE_OF_DELIVERY_ID));
            geographyIdList = geographyIdList.stream().filter(Objects::nonNull).distinct().collect(Collectors.toList());
            if (!geographyIdList.isEmpty()) {
                this.locationCodes = detentionAndDemurrageDao.getLocationCode(geographyIdList.stream().distinct().collect(Collectors.toList()));
            }
        }
    }

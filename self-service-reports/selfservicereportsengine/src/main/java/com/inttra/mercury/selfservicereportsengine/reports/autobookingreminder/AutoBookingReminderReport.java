package com.inttra.mercury.selfservicereportsengine.reports.autobookingreminder;

import com.google.inject.Inject;
import com.google.inject.name.Named;
import com.inttra.mercury.email.constants.EmailContants;
import com.inttra.mercury.email.model.EmailParams;
import com.inttra.mercury.email.service.EmailSender;
import com.inttra.mercury.networkservices.blacklistemail.BlacklistEmailService;
import com.inttra.mercury.selfservicereportsengine.engine.common.Constants;
import com.inttra.mercury.selfservicereportsengine.engine.common.Parameter;
import com.inttra.mercury.selfservicereportsengine.engine.enums.EmailType;
import com.inttra.mercury.selfservicereportsengine.engine.model.LocationCode;
import com.inttra.mercury.selfservicereportsengine.engine.model.ReportFile;
import com.inttra.mercury.selfservicereportsengine.engine.model.RequestParameter;
import com.inttra.mercury.selfservicereportsengine.engine.output.excel.ExcelWriter;
import com.inttra.mercury.selfservicereportsengine.engine.output.excel.ResultSheet;
import com.inttra.mercury.selfservicereportsengine.engine.services.Report;
import com.inttra.mercury.selfservicereportsengine.engine.services.ReportRequestService;
import com.inttra.mercury.selfservicereportsengine.reports.autobookingreminder.model.AutoBookingReminderDetail;
import com.inttra.mercury.selfservicereportsengine.reports.autobookingreminder.persistance.AutoBookingReminderDao;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.inttra.mercury.selfservicereportsengine.engine.common.Constants.ABR_REPORT_FILE_NAME;
import static com.inttra.mercury.selfservicereportsengine.engine.common.Constants.EXT_XLSX;
import static com.inttra.mercury.selfservicereportsengine.engine.common.Constants.REVISION_BATCH_SIZE;

/**
 * Class created to process Auto BK reminder reports.
 *
 */
@Slf4j
public class AutoBookingReminderReport extends Report {
    List<AutoBookingReminderDetail> detailList = new ArrayList<>();
    AutoBookingReminderDao autoBookingReminderDao;

    private ExcelWriter excelWriter;

    final String TEMPLATE_PATH = "templates/excel/auto_booking_reminder/autobookingreminderreport.xlsx";
    private static final String BK_DETAILS = "BK Details";

    InputStream outputTemplate;
    private List<LocationCode> locationCodes;

    /**
     * @param reportRequestService
     * @param autoBookingReminderDao
     * @param revisionBatchSize
     * @param excelWriter
     */
    @Inject
    public AutoBookingReminderReport(ReportRequestService reportRequestService,
                                     AutoBookingReminderDao autoBookingReminderDao,
                                     @Named(REVISION_BATCH_SIZE) Integer revisionBatchSize,
                                     ExcelWriter excelWriter, EmailSender emailSender, BlacklistEmailService blacklistEmailService) {
        super(reportRequestService, revisionBatchSize,emailSender,blacklistEmailService);
        this.autoBookingReminderDao = autoBookingReminderDao;
        this.excelWriter = excelWriter;
    }

    @Override
    protected Report getNewInstance() {
        return new AutoBookingReminderReport(this.reportRequestService,
                this.autoBookingReminderDao, this.revisionBatchSize, this.excelWriter,this.emailSender,this.blacklistEmailService);

    }

    @Override
    protected void validateReportDependencies() {
        if (this.autoBookingReminderDao == null) {
            throw new IllegalStateException(AutoBookingReminderDao.class.getName() + " Object is not loaded. ");
        }
    }


    /**
     *  //preloading all countries that exist in the region provided in input
     */
    @Override
    protected void preExecute() {
        loadRegionCountries();
    }

    /**
     * get the data from db to create the report
     */
    @Override
    protected void execute() {
        loadABRDetails();
    }

    /**
     * create the excel work book with the data fetched in execute
     * parameter sheet has input params and details sheet has the actual report data
     */
    @Override
    protected void postExecute() {
        try {
            log.info(String.format("RequestId: %s - Auto BK Details Count - %s", this.getRequestId(), detailList.size()));
            byte[] reportData = excelWriter.write(Arrays.asList(getParameterSheet(), getDetailSheet()));
            log.info("---Creating report file---");
            ReportFile reportFile = ReportFile.builder()
                    .data(reportData)
                    .name(ABR_REPORT_FILE_NAME)
                    .fileExtension(EXT_XLSX)
                    .build();
            //to be saved to db
            log.info("---Saving report file---");
            this.getReportOutput().addReportFile(reportFile);
            log.info("---Exiting postExecute---");
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        }

    }

    @Override
    public void close() throws Exception {
        this.locationCodes = null;
        this.detailList = null;
        if (this.getReportOutput() != null) {
            this.getReportOutput().close();
        }
    }

    @Override
    public EmailType getEmailType() {
        return EmailType.ABR;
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
        emailVariables.put(EmailContants.USER_FULL_NAME,emailParams.getCreatorName());
        emailVariables.put(EmailContants.HAS_ATTACHMENT,true);
        emailVariables.put(EmailContants.ATTACHMENT_TYPE,emailParams.getAttachmentType());
        emailVariables.put(EmailContants.ATTACHMENT_STREAM,emailParams.getAttachmentContent());
        RequestParameter carrierParam = findParam(Parameter.CARRIER_ID);
        String carrierName = carrierParam.getDisplayValue();
        RequestParameter regionParam = findParam(Parameter.P_REGION);
        String regionId = regionParam.getValue();
        String region = getRegionAbbr(regionId);
        String fileName = "INTTRA_"
                +getRequestId()
                +"_"
                +carrierName
                +"_ABR_Report_"
                + region
                +"."
                +EmailContants.XLSX;
        emailVariables.put(EmailContants.FILE_NAME, fileName);
        emailVariables.put(Constants.CARRIER_NAME,carrierName);
        emailVariables.put(Constants.REGION_NAME,region);
        emailVariables.put(Constants.RUN_DATE,new SimpleDateFormat("MM/dd/yyyy").format(getStartDateTime()).toString());
        emailVariables.put(EmailContants.PREFERRED_LANGUAGE, emailParams.getPreferredLanguage());
        return emailVariables;
    }

    private void loadRegionCountries() {
        locationCodes = new ArrayList<>();
        //input param - region
        String regionId = this.requestParameters.getString(Parameter.P_REGION);
        if (StringUtils.isNotBlank(regionId)) {
            //un loc codes belonging to the input region
            this.locationCodes = this.autoBookingReminderDao.getLocationCodesForRegion(regionId);
        }
    }


    private void loadABRDetails() {
        // load details from db
        this.detailList.addAll(autoBookingReminderDao.getAutoBookingReminderDetail(requestParameters, locationCodes, this.revisionBatchSize));
    }

    /**
     * build the detail sheet with the data fetched.
     * name is the sheet name
     * rows offset indicates where the values must start from after the header
     * results are the details from db
     * header class AutoBookingReminderDetail has the mapping between the
     * excel columns and column names.
     */
    private ResultSheet getDetailSheet() {
        return ResultSheet.builder()
                .name(BK_DETAILS)
                .rowsOffSet(1)
                .results(Arrays.asList(detailList.toArray()))
                .headerClass(AutoBookingReminderDetail.class)
                .build();
    }

    public String getRegionAbbr(String regionId){
        String region ;
        switch (regionId) {
            case "7":
                region = "APAC";
                break;
            case "8":
                region = "EMEA";
                break;
            case "9":
                region = "NAM";
                break;
            case "10":
                region = "LAM";
                break;
            default:
                region = "";
                break;
        }
        return region;
    }
}




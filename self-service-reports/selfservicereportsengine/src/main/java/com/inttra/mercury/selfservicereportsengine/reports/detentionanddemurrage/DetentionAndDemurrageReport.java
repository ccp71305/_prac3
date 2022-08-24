package com.inttra.mercury.selfservicereportsengine.reports.detentionanddemurrage;

import com.google.inject.Inject;
import com.google.inject.name.Named;
import com.inttra.mercury.networkservices.blacklistemail.BlacklistEmailService;
import com.inttra.mercury.selfservicereportsengine.email.enums.EmailType;
import com.inttra.mercury.selfservicereportsengine.email.model.EmailParams;
import com.inttra.mercury.selfservicereportsengine.email.service.EmailSender;
import com.inttra.mercury.selfservicereportsengine.engine.model.LocationCode;
import com.inttra.mercury.selfservicereportsengine.engine.model.ReportFile;
import com.inttra.mercury.selfservicereportsengine.engine.output.excel.ExcelWriter;
import com.inttra.mercury.selfservicereportsengine.engine.output.excel.ResultSheet;
import com.inttra.mercury.selfservicereportsengine.engine.services.Report;
import com.inttra.mercury.selfservicereportsengine.engine.services.ReportRequestService;
import com.inttra.mercury.selfservicereportsengine.reports.detentionanddemurrage.model.DetentionDemurrage;
import com.inttra.mercury.selfservicereportsengine.reports.detentionanddemurrage.persistance.DetentionAndDemurrageDao;
import lombok.extern.slf4j.Slf4j;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static com.inttra.mercury.selfservicereportsengine.engine.common.Constants.ABR_REPORT_FILE_NAME;
import static com.inttra.mercury.selfservicereportsengine.engine.common.Constants.EXT_XLSX;
import static com.inttra.mercury.selfservicereportsengine.engine.common.Constants.REVISION_BATCH_SIZE;

/**
 * Class created to process Auto BK reminder reports.
 *
 */
@Slf4j
public class DetentionAndDemurrageReport extends Report {
    List<DetentionDemurrage> detailList = new ArrayList<>();
    DetentionAndDemurrageDao detentionAndDemurrageDao;

    private ExcelWriter excelWriter;
    private static final String EQUIP_STATUS = "Equipment Status";

    InputStream outputTemplate;
    private List<LocationCode> locationCodes;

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
     *  //preloading all countries that exist in the region provided in input
     */
    @Override
    protected void preExecute() {
    }

    /**
     * get the data from db to create the report
     */
    @Override
    protected void execute() {
        loadDnDetails();
    }

    private void loadDnDetails() {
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
                .name(EQUIP_STATUS)
                .rowsOffSet(1)
                .results(Arrays.asList(detailList.toArray()))
                .headerClass(DetentionDemurrage.class)
                .build();
    }

    @Override
    public EmailType getEmailType(EmailParams emailParams) {
        emailParams.setEmailType(EmailType.DnD);
        return EmailType.DnD;
    }
}

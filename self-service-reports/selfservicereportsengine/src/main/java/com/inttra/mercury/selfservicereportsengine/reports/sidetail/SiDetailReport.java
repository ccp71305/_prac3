package com.inttra.mercury.selfservicereportsengine.reports.sidetail;

import com.google.common.collect.Lists;
import com.google.inject.Inject;
import com.google.inject.name.Named;
import com.inttra.mercury.email.constants.EmailContants;
import com.inttra.mercury.email.model.EmailParams;
import com.inttra.mercury.email.service.EmailSender;
import com.inttra.mercury.networkservices.blacklistemail.BlacklistEmailService;
import com.inttra.mercury.selfservicereportsengine.engine.common.Constants;
import com.inttra.mercury.selfservicereportsengine.engine.enums.EmailType;
import com.inttra.mercury.selfservicereportsengine.engine.model.ReportFile;
import com.inttra.mercury.selfservicereportsengine.engine.output.excel.ExcelWriter;
import com.inttra.mercury.selfservicereportsengine.engine.output.excel.ResultSheet;
import com.inttra.mercury.selfservicereportsengine.engine.services.Report;
import com.inttra.mercury.selfservicereportsengine.engine.services.ReportRequestService;
import com.inttra.mercury.selfservicereportsengine.reports.sidetail.model.SIDashBoard;
import com.inttra.mercury.selfservicereportsengine.reports.sidetail.model.SIDetail;
import com.inttra.mercury.selfservicereportsengine.reports.sidetail.model.SISummary;
import com.inttra.mercury.selfservicereportsengine.reports.sidetail.persistance.SiDetailReportDao;
import lombok.extern.slf4j.Slf4j;


import java.text.SimpleDateFormat;
import java.util.*;

import static com.inttra.mercury.selfservicereportsengine.engine.common.Constants.EXT_XLSX;
import static com.inttra.mercury.selfservicereportsengine.engine.common.Constants.REVISION_BATCH_SIZE;

@Slf4j
public class SiDetailReport extends Report {
//    private final SiDetailDao siDetailDao;
    private final SiDetailReportDao siDetailReportDao;
    private final ExcelWriter excelWriter;
    private List<SIDetail> siDetailList = new ArrayList<>();
    private List<SISummary> siSummaryList = new ArrayList<>();
    private List<SIDashBoard> siDashboardList = new ArrayList<>();
    private static final int DETAIL_SHEET_INITIAL_OFFSET = 1;
    private static final int SUMMARY_SHEET_INITIAL_OFFSET = 1;
    private static final int DASHBOARD_SHEET_INITIAL_OFFSET = 2;
    private static final String SHEET_NAME_SUMMARY = "Summary";
    private static final String  SHEET_NAME_DETAIL = "Details";
    private static final String  SHEET_NAME_DASHBOARD = "Si DashBoard";
    private static final String REPORT_FILE_NAME = "SIDetailsReport";
    private List<String> emailTypeFromParametesList= new ArrayList<>();
    private static final String EMAIL_TYPE_CUSTOMER = "SID_CUS";
    private static final String EMAIL_TYPE_CARRIERS = "SID_CAR";

    @Inject
    public SiDetailReport(ReportRequestService reportRequestService,
                          SiDetailReportDao siDetailReportDao,
                          @Named(REVISION_BATCH_SIZE) Integer revisionBatchSize,
                          ExcelWriter excelWriter,
                          EmailSender emailSender,
                          BlacklistEmailService blacklistEmailService) {
        super(reportRequestService,revisionBatchSize,emailSender,blacklistEmailService);
//        this.siDetailDao = siDetailDao;
        this.siDetailReportDao = siDetailReportDao;
        this.excelWriter = excelWriter;
    }

    @Override
    protected Report getNewInstance() {
        return new SiDetailReport(this.reportRequestService,
                this.siDetailReportDao,this.revisionBatchSize,
                this.excelWriter,this.emailSender,this.blacklistEmailService);
    }

    @Override
    protected void validateReportDependencies() {
        if(this.siDetailReportDao == null){
//            throw new IllegalArgumentException(SiDetailDao.class.getName() +"Object is not loaded");
            throw new IllegalArgumentException(SiDetailReportDao.class.getName() +"Object is not loaded");
        }
    }
    @Override
    protected void preExecute() {
    }

    @Override
    protected void execute() {
        try{
            List<String> filteredSiIdList = siDetailReportDao.getSiFilteredIdList(requestParameters);
            for(List<String> batchedFilterIdList : Lists.partition(filteredSiIdList, revisionBatchSize )){
                siDetailList.addAll(siDetailReportDao.getSiDetails(batchedFilterIdList));
                siSummaryList.addAll(siDetailReportDao.getSiSummary(batchedFilterIdList));
                siDashboardList.addAll(siDetailReportDao.getSIDashBoard(batchedFilterIdList));
            }

            if(requestParameters.getReportShortName().equals("SI_MGMT_WITH_CONTAINER")){
                log.info(String.format("requestParameters.getReportShortName() = %s ", requestParameters.getReportShortName()));
                emailTypeFromParametesList.add(EMAIL_TYPE_CUSTOMER);
            } else if (requestParameters.getReportShortName().equals("CAR_SI_MGMT_WITH_CONTAINER")) {
                emailTypeFromParametesList.add(EMAIL_TYPE_CARRIERS);
            }
            log.info("email type is = " + emailTypeFromParametesList.get(0));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    protected void postExecute() {
        try {
            log.info(String.format("RequestId: %s ", this.getRequestId()));
            byte[] resultData = excelWriter.write(Arrays.asList(getParameterSheet(), getSummarySheet(), getDetailedSheet(), getDashboardSheet()));
            ReportFile reportFile = ReportFile.builder()
                    .data(resultData)
                    .name(REPORT_FILE_NAME)
                    .fileExtension(EXT_XLSX)
                    .build();
            this.getReportOutput().addReportFile(reportFile);
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        }
    }

    private ResultSheet getSummarySheet(){
        return ResultSheet.builder()
                .name(SHEET_NAME_SUMMARY)
                .rowsOffSet(SUMMARY_SHEET_INITIAL_OFFSET)
                .results(Arrays.asList(siSummaryList.toArray()))
                .headerClass(SISummary.class)
                .build();
    }
    private ResultSheet getDetailedSheet(){
        return ResultSheet.builder()
                .name(SHEET_NAME_DETAIL)
                .rowsOffSet(DETAIL_SHEET_INITIAL_OFFSET)
                .results(Arrays.asList(siDetailList.toArray()))
                .headerClass(SIDetail.class)
                .build();
    }
    private ResultSheet getDashboardSheet(){
        return ResultSheet.builder()
                .name(SHEET_NAME_DASHBOARD)
                .rowsOffSet(DASHBOARD_SHEET_INITIAL_OFFSET)
                .results(Arrays.asList(siDashboardList.toArray()))
                .headerClass(SIDashBoard.class)
                .build();
    }
    @Override
    public void close() throws Exception {
        this.siDetailList = null;
        this.siSummaryList = null;
        this.siDashboardList = null;
        if (this.getReportOutput() != null) {
            this.getReportOutput().close();
        }
    }



    @Override
    public EmailType getEmailType() {
        if (emailTypeFromParametesList.get(0).equals("SID_CUS"))
            return EmailType.SID_CUS;
        else
            return EmailType.SID_CAR;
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
        emailVariables.put(Constants.REPORT_ID,this.getRequestId());
        emailVariables.put(Constants.REPORT_NAME,this.getReportRequest().getReportName());
        emailVariables.put(Constants.RUN_DATE,new SimpleDateFormat("dd-MMM-yyyy HH:mm:ss").format(getStartDateTime()).toString());
        emailVariables.put(EmailContants.PREFERRED_LANGUAGE, emailParams.getPreferredLanguage());
        return emailVariables;
    }
}

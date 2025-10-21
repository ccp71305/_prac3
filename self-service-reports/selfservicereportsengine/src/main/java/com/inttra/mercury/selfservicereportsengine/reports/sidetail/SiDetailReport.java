package com.inttra.mercury.selfservicereportsengine.reports.sidetail;

import com.google.common.collect.Lists;
import com.google.inject.Inject;
import com.google.inject.name.Named;
import com.inttra.mercury.email.constants.EmailContants;
import com.inttra.mercury.email.model.EmailParams;
import com.inttra.mercury.email.service.EmailSender;
import com.inttra.mercury.networkservices.blacklistemail.BlacklistEmailService;
import com.inttra.mercury.selfservicereportsengine.engine.common.Constants;
import com.inttra.mercury.selfservicereportsengine.engine.common.Parameter;
import com.inttra.mercury.selfservicereportsengine.engine.enums.EmailType;
import com.inttra.mercury.selfservicereportsengine.engine.model.*;
import com.inttra.mercury.selfservicereportsengine.engine.output.excel.ExcelWriter;
import com.inttra.mercury.selfservicereportsengine.engine.output.excel.ResultSheet;
import com.inttra.mercury.selfservicereportsengine.engine.services.Report;
import com.inttra.mercury.selfservicereportsengine.engine.services.ReportRequestService;
import com.inttra.mercury.selfservicereportsengine.engine.utils.OracleSqlUtils;
import com.inttra.mercury.selfservicereportsengine.engine.utils.SqlUtils;
import com.inttra.mercury.selfservicereportsengine.reports.sidetail.model.CarrierSIDashBoard;
import com.inttra.mercury.selfservicereportsengine.reports.sidetail.model.SIDashBoard;
import com.inttra.mercury.selfservicereportsengine.reports.sidetail.model.SIDetail;
import com.inttra.mercury.selfservicereportsengine.reports.sidetail.model.SISummary;
import com.inttra.mercury.selfservicereportsengine.reports.sidetail.persistance.SiDetailReportDao;
import lombok.extern.slf4j.Slf4j;


import java.text.SimpleDateFormat;
import java.time.Duration;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

import static com.inttra.mercury.selfservicereportsengine.engine.common.Constants.EXT_XLSX;
import static com.inttra.mercury.selfservicereportsengine.engine.common.Constants.REQUEST_LOG_FORMAT_WITH_TIME;
import static com.inttra.mercury.selfservicereportsengine.engine.common.Constants.REVISION_BATCH_SIZE;

@Slf4j
public class SiDetailReport extends Report {
    private final SiDetailReportDao siDetailReportDao;
    private final ExcelWriter excelWriter;
    private List<SIDetail> siDetailList = new ArrayList<>();
    private List<SISummary> siSummaryList = new ArrayList<>();
    private List<SIDashBoard> siDashboardList = new ArrayList<>();
    private List<CarrierSIDashBoard> siDashboardCarrierList = new ArrayList<>();
    private static final int DETAIL_SHEET_INITIAL_OFFSET = 1;
    private static final int SUMMARY_SHEET_INITIAL_OFFSET = 1;
    private static final int DASHBOARD_SHEET_INITIAL_OFFSET = 2;
    private static final String SHEET_NAME_SUMMARY = "Summary";
    private static final String  SHEET_NAME_DETAIL = "Details";
    private static final String  SHEET_NAME_DASHBOARD = "SI DashBoard";
    private static final String REPORT_FILE_NAME = "SIDetailsReport";
    private List<String> emailTypeFromParametesList= new ArrayList<>();
    private static final String EMAIL_TYPE_CUSTOMER = "SID_CUS";
    private static final String EMAIL_TYPE_CARRIERS = "SID_CAR";
    private static final String REQUESTOR_FILTER_CLAUSE = " exists (select 1 from IWH.si_company sco where sco.REVISION_ID = si.REVISION_ID and sco.ES_COMPANY_ID in (%s))";
    private boolean SI_CARRIER_DASHBOARD_TYPE = false;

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
        Instant tempInstance = null;
        try{
            tempInstance = Instant.now();
            List<String> filteredSiIdList = siDetailReportDao.getSiFilteredIdList(requestParameters);
            String whereClause = buildFiltredSqlQuery(requestParameters);
            log.info(String.format(REQUEST_LOG_FORMAT_WITH_TIME, this.getRequestId(), "'Filtered List' generation completed", Duration.between(tempInstance, Instant.now()).toMillis()));

            boolean isCustomerReport = "SI_MGMT_WITH_CONTAINER".equals(requestParameters.getReportShortName());
            for(List<String> batchedFilterIdList : Lists.partition(filteredSiIdList, revisionBatchSize )) {

                tempInstance = Instant.now();
                siDetailList.addAll(siDetailReportDao.getSiDetails(batchedFilterIdList));
                log.info(String.format(REQUEST_LOG_FORMAT_WITH_TIME, this.getRequestId(), String.format("Fetched SIDetail With batch size %s",  String.valueOf(batchedFilterIdList.size())), Duration.between(tempInstance, Instant.now()).toMillis()));

                tempInstance = Instant.now();
                siSummaryList.addAll(siDetailReportDao.getSiSummary(batchedFilterIdList));
                log.info(String.format(REQUEST_LOG_FORMAT_WITH_TIME, this.getRequestId(), String.format("Fetched SI Summary With batch size %s",  String.valueOf(batchedFilterIdList.size())), Duration.between(tempInstance, Instant.now()).toMillis()));
            }

            tempInstance = Instant.now();
            if(isCustomerReport){
                siDashboardList.addAll(siDetailReportDao.getSIDashBoard(whereClause));
            }else {
                SI_CARRIER_DASHBOARD_TYPE = true;
                siDashboardCarrierList.addAll(siDetailReportDao.getSIDashBoardCarrier(whereClause));
            }
            log.info(String.format(REQUEST_LOG_FORMAT_WITH_TIME, this.getRequestId(), "Fetched SI Dashboard completed", Duration.between(tempInstance, Instant.now()).toMillis()));

            //Adding All part to the report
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
            if (!SI_CARRIER_DASHBOARD_TYPE) {
                addAllPartAndUcaLabelToSIDashBoard(siDashboardList);
            }else {
                addAllPartToSIDashBoardCarrier(siDashboardCarrierList);
            }
            log.info(String.format("RequestId: %s ", this.getRequestId()));
            byte[] resultData = excelWriter.write(Arrays.asList(getParameterSheet(), getSummarySheet(), getDetailedSheet(), getDashboardSheet(SI_CARRIER_DASHBOARD_TYPE)));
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
    private ResultSheet getDashboardSheet(boolean SI_CARRIER_DASHBOARD_TYPE){
        if(SI_CARRIER_DASHBOARD_TYPE){
            return ResultSheet.builder()
                    .name(SHEET_NAME_DASHBOARD)
                    .rowsOffSet(DASHBOARD_SHEET_INITIAL_OFFSET)
                    .results(Arrays.asList(siDashboardCarrierList.toArray()))
                    .headerClass(CarrierSIDashBoard.class)
                    .build();
        }else{
            return ResultSheet.builder()
                    .name(SHEET_NAME_DASHBOARD)
                    .rowsOffSet(DASHBOARD_SHEET_INITIAL_OFFSET)
                    .results(Arrays.asList(siDashboardList.toArray()))
                    .headerClass(SIDashBoard.class)
                    .build();
        }
    }
    @Override
    public void close() throws Exception {
        this.siDetailList = null;
        this.siSummaryList = null;
        this.siDashboardList = null;
        this.siDashboardCarrierList = null;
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

    private void  addAllPartToSIDashBoardCarrier(List<CarrierSIDashBoard> carrierSiDashBoardList) {

        // Stream once to calculate all required values
        int totalReceivedByInttra = 0;
        int totalSentByInttraToCarrier = 0;
        int acceptedByCarrier = 0;
        int notAckByCarrier = 0;
        int rejectedByCarrier = 0;
        long filteredSize = 0;
        double inttraToCarrierInMin = 0.0;
        double carrierToAccepted = 0.0;
        double inttraToAckAccepted = 0.0;
        int totalNumberOfCarriers = carrierSiDashBoardList.size();
        // Calculate all required values in a single stream operation
        for (CarrierSIDashBoard entry : carrierSiDashBoardList) {
            if (entry.getOriginalSiId() != null) {
                totalReceivedByInttra += Integer.parseInt(entry.getOriginalSiId());
            }
            if (entry.getSentByInttraToCarrierCount() != null) {
                totalSentByInttraToCarrier += Integer.parseInt(entry.getSentByInttraToCarrierCount());
            }
            if (entry.getAcceptedAskStatus() != null) {
                acceptedByCarrier += Integer.parseInt(entry.getAcceptedAskStatus());
            }
            if (entry.getPendingAckStatus() != null) {
                notAckByCarrier += Integer.parseInt(entry.getPendingAckStatus());
            }
            if (entry.getRejectedAckStatus() != null) {
                rejectedByCarrier += Integer.parseInt(entry.getRejectedAckStatus());
            }
            if (entry.getInttraToCarrier() != null) {
                filteredSize++;
                inttraToCarrierInMin += Float.parseFloat(entry.getInttraToCarrier());
            }
            if (entry.getCarrierToAccepted() != null) {
                carrierToAccepted += Float.parseFloat(entry.getCarrierToAccepted());
            }
            if (entry.getInttraToAccepted() != null) {
                inttraToAckAccepted += Float.parseFloat(entry.getInttraToAccepted());
            }
        }

        // Calculate averages
        double averageInttraToCarrierInMin = calAvg(totalNumberOfCarriers, inttraToCarrierInMin);
        double averageCarrierToAckAccepeted = calAvg(totalNumberOfCarriers, carrierToAccepted);
        double averageInttraToAckAccepted = calAvg(totalNumberOfCarriers, inttraToAckAccepted);

        // Calculate total completed cycle
        double totalCompletedCycle = (totalSentByInttraToCarrier > 0) ?
                ((double) acceptedByCarrier / totalReceivedByInttra) * 100 : 0.0;
        String roundedCycle = String.format("%.2f", totalCompletedCycle);

        // Create and add summary object
        CarrierSIDashBoard allObject = new CarrierSIDashBoard(
                "All",
                String.valueOf(totalReceivedByInttra),
                String.valueOf(totalSentByInttraToCarrier),
                String.valueOf(acceptedByCarrier),
                String.valueOf(notAckByCarrier),
                String.valueOf(rejectedByCarrier),
                roundedCycle+"%",
                String.valueOf(averageInttraToCarrierInMin),
                String.valueOf(averageCarrierToAckAccepeted),
                String.valueOf(averageInttraToAckAccepted)
        );

        carrierSiDashBoardList.add(allObject);
    }


    public String buildFiltredSqlQuery(RequestParameters requestParameters) {
        // Check if requestParameters is valid
        if (requestParameters == null || requestParameters.getRequestParameterList() == null || requestParameters.getRequestParameterList().isEmpty()) {
            throw new IllegalArgumentException("Request Parameters cannot be empty.");
        }

        StringBuilder sqlBuilder = new StringBuilder();


        // Getting the start and end date with the date format
        String siDateTypeParam = requestParameters.getString(Parameter.SI_DATE_TYPE);

        DateRange startToEndRange = requestParameters.getDateRange(DateRangeName.SiCreation);
        if (startToEndRange == null || !startToEndRange.hasBoth()) {
            throw new IllegalArgumentException("Missing start - to end date values");
        }

        // Start the WHERE clause
        sqlBuilder.append(" (");

        if (siDateTypeParam.equals("REQUESTED_DATE")) {
            sqlBuilder.append(OracleSqlUtils.buildDateClause("si.REVISION_DATE", startToEndRange));
        } else if (siDateTypeParam.equals("ACK_DATE")) {
            sqlBuilder.append(OracleSqlUtils.buildDateClause("si.ACKNOWLEDGEMENT_DATE", startToEndRange));
        } else {
            throw new IllegalArgumentException(String.format("%s datetype is not supported", siDateTypeParam));
        }

        // Handle carrier IDs and requestor IDs
        if (requestParameters.getReportShortName().equals("SI_MGMT_WITH_CONTAINER")) {
            // Carrier IDs
            List<Long> carrierIdList = requestParameters.getLongCollection(Parameter.CARRIER_ID);
            if (carrierIdList != null && !carrierIdList.isEmpty()) {
                sqlBuilder.append(" AND ").append(SqlUtils.buildClause("si.CARRIER_COMPANY_ID", carrierIdList));
            }

            // Requestor IDs
            List<Long> requestorIdList = requestParameters.getLongCollection(Parameter.REQUESTOR_ID);
            if (requestorIdList != null && !requestorIdList.isEmpty()) {
                sqlBuilder.append(" AND ").append(SqlUtils.buildClause("REQUESTOR_COMPANY_ID", requestorIdList));
                // Append EXISTS clause if requestorIdList is not empty
                sqlBuilder.append("");
            }
        } else {
            // Determine if report is requested by carrier
            boolean isReportRequestedByCarrier = requestParameters.getRequestParameterList().stream()
                    .anyMatch(requestParameter -> "P_REQUESTOR_ACTIVITIES".equals(requestParameter.getName()) && "CARRIER".equals(requestParameter.getValue()));

            // Handle carrier and requester IDs
            List<Long> carrierIdList = requestParameters.getLongCollection(Parameter.REQUESTOR_ID);
            if (isReportRequestedByCarrier) {
                if (carrierIdList != null && !carrierIdList.isEmpty()) {
                    sqlBuilder.append(" AND ").append(SqlUtils.buildClause("si.CARRIER_COMPANY_ID", carrierIdList));
                }
            } else {
                if (carrierIdList != null && !carrierIdList.isEmpty()) {
                    sqlBuilder.append(" AND ").append(SqlUtils.buildClause("si.REQUESTOR_COMPANY_ID", carrierIdList));
                }
            }
        }

        // Handle Vessel and Voyage
        boolean isVesselNameNotEmpty = requestParameters.getRequestParameterList().stream()
                .anyMatch(param -> "P_VESSEL".equals(param.getName()) && !"<ANY>".equals(param.getValue()));
        boolean isVoyageNameNotEmpty = requestParameters.getRequestParameterList().stream()
                .anyMatch(param -> "P_VOYAGE".equals(param.getName()) && !"<ANY>".equals(param.getValue()));

        if (isVesselNameNotEmpty) {
            List<String> vessel = new ArrayList<>();
            vessel.add(requestParameters.getRequestParameterList().stream()
                    .filter(parameter -> "P_VESSEL".equals(parameter.getName()) && !"<ANY>".equals(parameter.getValue()))
                    .map(RequestParameter::getValue)
                    .findFirst().orElse(""));
            sqlBuilder.append(" AND ").append(SqlUtils.buildClause("si.MAIN_TRANSPORT_NAME", vessel));
        }

        if (isVoyageNameNotEmpty) {
            List<String> voyage = new ArrayList<>();
            voyage.add(requestParameters.getRequestParameterList().stream()
                    .filter(parameter -> "P_VOYAGE".equals(parameter.getName()) && !"<ANY>".equals(parameter.getValue()))
                    .map(RequestParameter::getValue)
                    .findFirst().orElse(""));
            sqlBuilder.append(" AND ").append(SqlUtils.buildClause("si.MAIN_CONVEYANCE_NUMBER", voyage));
        }

        // Close the WHERE clause with a closing parenthesis
        sqlBuilder.append(")");

        // Log the generated SQL
        log.info(String.format("sql dashboard query = %s", sqlBuilder.toString()));

        // Return the final SQL query string
        return sqlBuilder.toString();
    }


    private void addAllPartAndUcaLabelToSIDashBoard(List<SIDashBoard> siDashboardList) {
        // Stream once to calculate all required values
        int totalReceivedByInttra = 0;
        int totalSentByInttraToCarrier = 0;
        int acceptedByCarrier = 0;
        int notAckByCarrier = 0;
        int rejectedByCarrier = 0;
        long filteredSize = 0;
        double inttraToCarrierInMin = 0.0;
        double carrierToAccepted = 0.0;
        double inttraToAckAccepted = 0.0;
        int totalNumberOfCarriers = siDashboardList.size();

        // Calculate all required values in a single stream operation
        for (SIDashBoard entry : siDashboardList) {
            if (entry.getOriginalSiId() != null) {
                totalReceivedByInttra += Integer.parseInt(entry.getOriginalSiId());
            }
            if (entry.getSentByInttraToCarrierCount() != null) {
                totalSentByInttraToCarrier += Integer.parseInt(entry.getSentByInttraToCarrierCount());
            }
            if (entry.getAcceptedAskStatus() != null) {
                acceptedByCarrier += Integer.parseInt(entry.getAcceptedAskStatus());
            }
            if (entry.getPendingAckStatus() != null) {
                notAckByCarrier += Integer.parseInt(entry.getPendingAckStatus());
            }
            if (entry.getRejectedAckStatus() != null) {
                rejectedByCarrier += Integer.parseInt(entry.getRejectedAckStatus());
            }
            if (entry.getInttraToCarrier() != null) {
                filteredSize++;
                inttraToCarrierInMin += Float.parseFloat(entry.getInttraToCarrier());
            }
            if (entry.getCarrierToAccepted() != null) {
                carrierToAccepted += Float.parseFloat(entry.getCarrierToAccepted());
            }
            if (entry.getInttraToAccepted() != null) {
                inttraToAckAccepted += Float.parseFloat(entry.getInttraToAccepted());
            }
        }

        // Calculate averages
        double averageInttraToCarrierInMin = calAvg(totalNumberOfCarriers, inttraToCarrierInMin);
        double averageCarrierToAckAccepeted = calAvg(totalNumberOfCarriers, carrierToAccepted);
        double averageInttraToAckAccepted = calAvg(totalNumberOfCarriers, inttraToAckAccepted);

        // Calculate total completed cycle
        double totalCompletedCycle = (totalSentByInttraToCarrier > 0) ?
                ((double) acceptedByCarrier / totalReceivedByInttra) * 100 : 0.0;
        String roundedCycle = String.format("%.2f", totalCompletedCycle);

        // Create and add summary object
        SIDashBoard allObject = new SIDashBoard(
                "All",
                String.valueOf(totalReceivedByInttra),
                String.valueOf(totalSentByInttraToCarrier),
                String.valueOf(acceptedByCarrier),
                String.valueOf(notAckByCarrier),
                String.valueOf(rejectedByCarrier),
                roundedCycle+"%",
                String.valueOf(averageInttraToCarrierInMin),
                String.valueOf(averageCarrierToAckAccepeted),
                String.valueOf(averageInttraToAckAccepted)
        );
        siDashboardList.add(allObject);
        SIDashBoard obj1 = new SIDashBoard("","","","","","","","","","");
        SIDashBoard obj2 = new SIDashBoard("","","","","","","","","","");
        SIDashBoard labelForUcaCarrier = new SIDashBoard("*Does not include UCA carrier transactions","","","","","","","","","");
        siDashboardList.add(obj1);
        siDashboardList.add(obj2);
        siDashboardList.add(labelForUcaCarrier);
    }

    public double calAvg(long filteredSize, double avragecal) {
        return (filteredSize > 0) ? Double.parseDouble(String.format("%.2f", avragecal / filteredSize)) : 0.0;
    }
    }


package com.inttra.mercury.selfservicereportsengine.reports.bookingcontainerstatus;

import com.google.inject.Inject;
import com.google.inject.name.Named;
import com.inttra.mercury.email.constants.EmailContants;
import com.inttra.mercury.email.model.EmailParams;
import com.inttra.mercury.email.service.EmailSender;
import com.inttra.mercury.networkservices.blacklistemail.BlacklistEmailService;
import com.inttra.mercury.selfservicereportsengine.engine.common.Constants;
import com.inttra.mercury.selfservicereportsengine.engine.common.Parameter;
import com.inttra.mercury.selfservicereportsengine.engine.enums.EmailType;
import com.inttra.mercury.selfservicereportsengine.engine.model.AdditionalParameters;
import com.inttra.mercury.selfservicereportsengine.engine.model.LocationCode;
import com.inttra.mercury.selfservicereportsengine.engine.model.ReportFile;
import com.inttra.mercury.selfservicereportsengine.engine.output.excel.ExcelWriter;
import com.inttra.mercury.selfservicereportsengine.engine.output.excel.ResultSheet;
import com.inttra.mercury.selfservicereportsengine.engine.services.Report;
import com.inttra.mercury.selfservicereportsengine.engine.services.ReportRequestService;
import com.inttra.mercury.selfservicereportsengine.reports.bookingcontainerstatus.model.BookingContainerStatusDetail;
import com.inttra.mercury.selfservicereportsengine.reports.bookingcontainerstatus.model.BookingContainerStatusSummary;
import com.inttra.mercury.selfservicereportsengine.reports.bookingcontainerstatus.persistance.BookingContainerStatusDao;
import lombok.extern.slf4j.Slf4j;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import static com.inttra.mercury.selfservicereportsengine.engine.common.Constants.EXT_XLSX;
import static com.inttra.mercury.selfservicereportsengine.engine.common.Constants.REVISION_BATCH_SIZE;

@Slf4j
public class BookingContainerStatusReport extends Report {

    private AdditionalParameters additionalParameters;
    private List<BookingContainerStatusSummary> summaryList = new ArrayList<>();
    private List<BookingContainerStatusDetail> detailList = new ArrayList<>();
    private BookingContainerStatusDao bookingContainerStatusDao;
    private ExcelWriter excelWriter;

    private static final String SHEET_NAME_BOOKING_CONT_SUMMARY = "Container Events - Summary";
    private static final String SHEET_NAME_BOOKING_CONT_DETAIL = "Container Events - Detail";
    private static final String REPORT_FILE_NAME = "BookingContainerStatusReport";



    @Inject
    public BookingContainerStatusReport(ReportRequestService reportRequestService,
                                        BookingContainerStatusDao bookingContainerStatusDao,
                                        @Named(REVISION_BATCH_SIZE) Integer revisionBatchSize,
                                        ExcelWriter excelWriter,
                                        EmailSender emailSender, BlacklistEmailService blacklistEmailService) {
        super(reportRequestService, revisionBatchSize,emailSender,blacklistEmailService);
        this.bookingContainerStatusDao = bookingContainerStatusDao;
        this.excelWriter = excelWriter;
    }

    @Override
    protected Report getNewInstance() {
        return new BookingContainerStatusReport(this.reportRequestService,
                this.bookingContainerStatusDao, this.revisionBatchSize,
                this.excelWriter,this.emailSender,this.blacklistEmailService);
    }

    @Override
    protected void preExecute() {
        additionalParameters = AdditionalParameters.builder().locationCodeList(getLocationCodes()).build();
    }

    @Override
    protected void execute() {
        List<String> filteredIdList = bookingContainerStatusDao.getFilteredIdList(requestParameters, additionalParameters, getRequestId());
        log.info(String.format("RequestId: %s - FilteredId count", this.getRequestId(), filteredIdList.size()));
        summaryList = bookingContainerStatusDao.getBookingContainerStatusSummaries(filteredIdList, this.revisionBatchSize, getRequestId());
        detailList = bookingContainerStatusDao.getBookingContainerStatusDetails(filteredIdList, this.revisionBatchSize, getRequestId());
    }

    @Override
    protected void postExecute() {
        try {
            log.info(String.format("RequestId: %s - Booking Container Summary count - %s; Booking Container Details count - %s", this.getRequestId(), summaryList.size(), detailList.size()));
            byte[] reportData = excelWriter.write(Arrays.asList(getParameterSheet(), getSummarySheet(), getDetailSheet()));
            ReportFile reportFile = ReportFile.builder()
                    .data(reportData)
                    .name(REPORT_FILE_NAME)
                    .fileExtension(EXT_XLSX)
                    .build();
            this.getReportOutput().addReportFile(reportFile);
        }
        catch (Exception ex) {
            throw new RuntimeException(ex);
        }
    }

    @Override
    public void close() throws Exception {
        log.debug("Invoking close to release all the used resources");
        this.additionalParameters = null;
        this.detailList = null;
        this.summaryList = null;
        if(this.getReportOutput() != null) {
            this.getReportOutput().close();
        }
    }

    @Override
    public EmailType getEmailType() {
        return EmailType.GEN;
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

    private List<LocationCode> getLocationCodes() {
        List<String> geographyIdList = new ArrayList<>();
        geographyIdList.addAll(this.requestParameters.getStringCollection(Parameter.PORT_OF_LOAD_ID));
        geographyIdList.addAll(this.requestParameters.getStringCollection(Parameter.PORT_OF_DISCHARGE_ID));
        geographyIdList = geographyIdList.stream().filter(Objects::nonNull).distinct().collect(Collectors.toList());
        if(!geographyIdList.isEmpty()) {
            return this.reportRequestService.getLocationCodes(geographyIdList);
        }
        return Collections.emptyList();
    }

    private ResultSheet getSummarySheet() {
        return ResultSheet.builder()
                .name(SHEET_NAME_BOOKING_CONT_SUMMARY)
                .rowsOffSet(1)
                .results(Arrays.asList(summaryList.toArray()))
                .headerClass(BookingContainerStatusSummary.class)
                .build();
    }

    private ResultSheet getDetailSheet() {
        return ResultSheet.builder()
                .name(SHEET_NAME_BOOKING_CONT_DETAIL)
                .rowsOffSet(1)
                .results(Arrays.asList(detailList.toArray()))
                .headerClass(BookingContainerStatusDetail.class)
                .build();
    }

    @Override
    protected void validateReportDependencies() {
        if(this.bookingContainerStatusDao == null) {
            throw new IllegalStateException(BookingContainerStatusDao.class.getName() + " Object is not loaded. ");
        }
    }

}

package com.inttra.mercury.selfservicereportsengine.reports.bookingdetail;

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
import com.inttra.mercury.selfservicereportsengine.engine.model.LocationCode;
import com.inttra.mercury.selfservicereportsengine.engine.model.ReportFile;
import com.inttra.mercury.selfservicereportsengine.engine.output.excel.ExcelWriter;
import com.inttra.mercury.selfservicereportsengine.engine.output.excel.ResultSheet;
import com.inttra.mercury.selfservicereportsengine.engine.services.Report;
import com.inttra.mercury.selfservicereportsengine.engine.services.ReportRequestService;
import com.inttra.mercury.selfservicereportsengine.reports.bookingdetail.model.BookingDetail;
import com.inttra.mercury.selfservicereportsengine.reports.bookingdetail.model.BookingSummary;
import com.inttra.mercury.selfservicereportsengine.reports.bookingdetail.persistance.BookingDetailDao;
import com.inttra.mercury.selfservicereportsengine.reports.bookingdetail.persistance.BookingDetailRSDao;
import lombok.extern.slf4j.Slf4j;

import java.text.SimpleDateFormat;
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
 * Report Generator for Booking Detail
 */
@Slf4j
public class BookingDetailReport extends Report {

    private BookingDetailDao bookingDetailDao;
    private ExcelWriter excelWriter;
    private List<LocationCode> locationCodes;
    private List<BookingDetail> bookingDetailList = new ArrayList<>();
    private List<BookingSummary> bookingSummaryList = new ArrayList<>();

    private static final int DETAIL_SHEET_INITIAL_OFFSET = 2;
    private static final int SUMMARY_SHEET_INITIAL_OFFSET = 2;
    private static final String SHEET_NAME_SUMMARY = "Summary";
    private static final String SHEET_NAME_DETAIL = "Details";
    private static final String REPORT_FILE_NAME = "BookingDetailsReport";

    @Inject
    public BookingDetailReport(ReportRequestService reportRequestService,
                               BookingDetailDao bookingDetailDao,
                               @Named(REVISION_BATCH_SIZE) Integer revisionBatchSize,
                               ExcelWriter excelWriter,
                               EmailSender emailSender, BlacklistEmailService blacklistEmailService) {
        super(reportRequestService, revisionBatchSize,emailSender,blacklistEmailService);
        this.bookingDetailDao = bookingDetailDao;
        this.excelWriter = excelWriter;
    }

    @Override
    protected Report getNewInstance() {
        return new BookingDetailReport(this.reportRequestService,
                this.bookingDetailDao, this.revisionBatchSize,
                this.excelWriter,this.emailSender,this.blacklistEmailService);
    }

    @Override
    protected void validateReportDependencies() {
        if (this.bookingDetailDao == null) {
            throw new IllegalStateException(BookingDetailRSDao.class.getName() + " Object is not loaded. ");
        }
    }

    /**
     *  Generate pre-requisites data for Booking Detail
     *  Location codes. (UNLOC & Country Codes
     */
    @Override
    protected void preExecute() {
        loadLocationCodes();
    }

    @Override
    protected void execute() {
        try {
            List<String> filteredBookingIdList = bookingDetailDao.getBookingFilteredIdList(requestParameters, locationCodes);
            for (List<String> batchedFilterIdList : Lists.partition(filteredBookingIdList, revisionBatchSize)) {
                bookingDetailList.addAll(bookingDetailDao.getBookingDetails(batchedFilterIdList));
            }
            bookingSummaryList = bookingDetailList.stream().map(this::mapDetailToSummary).collect(Collectors.toList());
            log.info(String.format("Total bookingDetail %s, booking summary :%s ", (bookingDetailList.size()), bookingSummaryList.size()));
        }
        catch (Exception ex) {
            throw new RuntimeException(ex);
        }
    }


    @Override
    protected void postExecute() {
        // Write to Detailed & Summary Sheets
        byte[] resultDataArr = excelWriter.write(Arrays.asList(getParameterSheet(), getSummarySheet(), getDetailedSheet()));
        ReportFile reportFile = ReportFile.builder()
                .data(resultDataArr)
                .name(REPORT_FILE_NAME)
                .fileExtension(EXT_XLSX)
                .build();
        this.getReportOutput().addReportFile(reportFile);
    }

    private ResultSheet getSummarySheet() {
        return ResultSheet.builder()
                .name(SHEET_NAME_SUMMARY)
                .rowsOffSet(SUMMARY_SHEET_INITIAL_OFFSET)
                .results(Arrays.asList(bookingSummaryList.toArray()))
                .headerClass(BookingSummary.class)
                .build();
    }

    private ResultSheet getDetailedSheet() {
        return ResultSheet.builder()
                .name(SHEET_NAME_DETAIL)
                .rowsOffSet(DETAIL_SHEET_INITIAL_OFFSET)
                .results(Arrays.asList(bookingDetailList.toArray()))
                .headerClass(BookingDetail.class)
                .build();
    }

    @Override
    public void close() throws Exception {
        this.locationCodes = null;
        this.bookingDetailList = null;
        this.bookingSummaryList = null;
        if (this.getReportOutput() != null) {
            this.getReportOutput().close();
        }
    }

    private BookingSummary mapDetailToSummary(BookingDetail bookingDetail) {
        return BookingSummary.builder()
                .status(bookingDetail.getStatus())
                .carrierName(bookingDetail.getCarrierName())
                .carrierBookingNumber(bookingDetail.getCarrierReferences())
                .plorLocation(bookingDetail.getPlorLocation())
                .plorETD(bookingDetail.getPlorETD())
                .polLocation(bookingDetail.getPolLocation())
                .polETD(bookingDetail.getPolETD())
                .podLocation(bookingDetail.getPodLocation())
                .podETA(bookingDetail.getPodETA())
                .plodLocation(bookingDetail.getPlodLocation())
                .plodETA(bookingDetail.getPlodETA())
                .totalContainerCount(bookingDetail.getTotalContainerCount())
                .cargoDescription(bookingDetail.getCargoDescription())
                .reeferShipment(bookingDetail.getReeferShipment())
                .hazmatShipment(bookingDetail.getHazmatShipment())
                .containersLoaded(bookingDetail.getContainersLoaded())
                .totalTEULoaded(bookingDetail.getTotalTEULoaded())
                .shipperReferenceNumbers(bookingDetail.getShipperReferenceNumbers())
                .customerShipmentId(bookingDetail.getCustomerShipmentId())
                .forwarderReferenceNumbers(bookingDetail.getForwarderReferences())
                .contractNumbers(bookingDetail.getContractNumbers())
                .inttraReferenceNumbers(bookingDetail.getInttraReferenceNumber())
                .childBookingNumbers(bookingDetail.getChildBookingNumbers())
                .bookingType(bookingDetail.getBookingType())
                .lastUpdatedDate(bookingDetail.getRevisionDate())
                .build();
    }

    private void loadLocationCodes() {
        locationCodes = new ArrayList<>();
        List<String> geographyIdList = new ArrayList<>();
        geographyIdList.addAll(this.requestParameters.getStringCollection(Parameter.PORT_OF_LOAD_ID));
        geographyIdList.addAll(this.requestParameters.getStringCollection(Parameter.PLACE_OF_RECEIPT_ID));
        geographyIdList.addAll(this.requestParameters.getStringCollection(Parameter.PORT_OF_DISCHARGE_ID));
        geographyIdList.addAll(this.requestParameters.getStringCollection(Parameter.PLACE_OF_DELIVERY_ID));
        geographyIdList = geographyIdList.stream().filter(Objects::nonNull).distinct().collect(Collectors.toList());
        if (!geographyIdList.isEmpty()) {
            this.locationCodes = this.bookingDetailDao.getLocationCode(geographyIdList.stream().distinct().collect(Collectors.toList()));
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
}

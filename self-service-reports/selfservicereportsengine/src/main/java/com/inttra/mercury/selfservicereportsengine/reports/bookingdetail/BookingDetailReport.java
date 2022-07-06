package com.inttra.mercury.selfservicereportsengine.reports.bookingdetail;

import com.google.inject.Inject;
import com.google.inject.name.Named;
import com.inttra.mercury.selfservicereportsengine.engine.common.Parameter;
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
import com.inttra.mercury.util.ResourceHelper;
import lombok.extern.slf4j.Slf4j;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import static com.inttra.mercury.selfservicereportsengine.engine.common.Constants.REVISION_BATCH_SIZE;

@Slf4j
public class BookingDetailReport extends Report {

    private BookingDetailDao bookingDetailDao;
    private List<LocationCode> locationCodes;
    List<BookingDetail> bookingDetails = new ArrayList<>();
    List<BookingSummary> bookingSummaries = new ArrayList<>();

    private final String TEMPLATE_LOCATION = "templates/excel/bk_detail/bookingdetailreport.xlsx";

    @Inject
    public BookingDetailReport(ReportRequestService reportRequestService,
                               BookingDetailDao bookingDetailDao,
                               @Named(REVISION_BATCH_SIZE) Integer revisionBatchSize) {
        super(reportRequestService, revisionBatchSize);
        this.bookingDetailDao = bookingDetailDao;

    }

    @Override
    protected Report getNewInstance() {
        return new BookingDetailReport(this.reportRequestService, this.bookingDetailDao, this.revisionBatchSize);
    }

    @Override
    protected void preExecute() {
        loadLocationCodes();
    }

    @Override
    protected void execute() {
        loadBookingDetails();
    }


    @Override
    protected void postExecute() {
        try {
            log.info(String.format("Booking Summary count - %s; Booking Details count - %s", bookingSummaries.size(), bookingDetails.size()));
            InputStream bookingTemplateFileStream = ResourceHelper.getResource(TEMPLATE_LOCATION);
            ByteArrayInputStream inputStream = ExcelWriter.write(Arrays.asList(getParameterSheet(), getSummarySheet(), getDetailedSheet()), bookingTemplateFileStream);
            ReportFile reportFile = ReportFile.builder()
                    .dataStream(inputStream)
                    .name("BookingDetailsReport")
                    .fileExtension("xlsx")
                    .build();
            this.getReportOutput().addReportFile(reportFile);
        }
        catch (Exception ex) {
            throw new RuntimeException(ex);
        }

    }

    private void loadBookingDetails() {
        // load details
        this.bookingDetails.addAll(bookingDetailDao.getBookingDetails(requestParameters, locationCodes, this.revisionBatchSize));

        // load summaries
        this.bookingDetails.stream().forEach(bkDetail -> {
            bookingSummaries.add(mapDetailToSummary(bkDetail));
        });
    }

    private ResultSheet getSummarySheet() {
        return ResultSheet.builder()
                .name("Summary")
                .rowsOffSet(2)
                .results(Arrays.asList(bookingSummaries.toArray()))
                .build();
    }

    public ResultSheet getParameterSheet() {
        return ResultSheet.builder()
                .name("Parameters")
                .rowsOffSet(1)
                .results(Arrays.asList(this.getDisplayParameterList().toArray()))
                .build();
    }

    @Override
    public void close() throws Exception {
        log.debug("Invoking close to release all the used resources");
        this.locationCodes = null;
        this.bookingDetails = null;
        this.bookingSummaries = null;
        if(this.getReportOutput() != null) {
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

    private ResultSheet getDetailedSheet() {
        return ResultSheet.builder()
                .name("Details")
                .rowsOffSet(2)
                .results(Arrays.asList(this.bookingDetails.toArray()))
                .build();
    }

    private void loadLocationCodes() {
        validateServices();
        List<String> geographyIdList = new ArrayList<>();
        locationCodes = new ArrayList<>();
        geographyIdList.addAll(this.requestParameters.getStringCollection(Parameter.PORT_OF_LOAD_ID));
        geographyIdList.addAll(this.requestParameters.getStringCollection(Parameter.PLACE_OF_RECEIPT_ID));
        geographyIdList.addAll(this.requestParameters.getStringCollection(Parameter.PORT_OF_DISCHARGE_ID));
        geographyIdList.addAll(this.requestParameters.getStringCollection(Parameter.PLACE_OF_DELIVERY_ID));
        geographyIdList = geographyIdList.stream().filter(Objects::nonNull).distinct().collect(Collectors.toList());
        if(!geographyIdList.isEmpty()) {
            this.locationCodes = this.bookingDetailDao.getLocationCode(geographyIdList.stream().distinct().collect(Collectors.toList()));
        }
    }

    private void validateServices() {
        if(this.bookingDetailDao == null) {
            throw new IllegalStateException(BookingDetailRSDao.class.getName() + " Object is not loaded. ");
        }
    }
}

package com.inttra.mercury.selfservicereportsengine.engine.reports.bookingdetail;

import com.google.common.collect.Lists;
import com.google.inject.Inject;
import com.google.inject.name.Named;
import com.inttra.mercury.selfservicereportsengine.engine.common.Parameter;
import com.inttra.mercury.selfservicereportsengine.engine.model.LocationCode;
import com.inttra.mercury.selfservicereportsengine.engine.model.ReportFile;
import com.inttra.mercury.selfservicereportsengine.engine.output.excel.ExcelWriter;
import com.inttra.mercury.selfservicereportsengine.engine.output.excel.ResultSheet;
import com.inttra.mercury.selfservicereportsengine.engine.reports.bookingdetail.model.BookingDetail;
import com.inttra.mercury.selfservicereportsengine.engine.reports.bookingdetail.model.BookingSummary;
import com.inttra.mercury.selfservicereportsengine.engine.reports.bookingdetail.persistance.BookingDetailDao;
import com.inttra.mercury.selfservicereportsengine.engine.services.Report;
import com.inttra.mercury.selfservicereportsengine.engine.services.ReportRequestService;
import com.inttra.mercury.selfservicereportsengine.engine.utils.S3Service;
import lombok.extern.slf4j.Slf4j;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.*;
import java.util.stream.Collectors;

import static com.inttra.mercury.selfservicereportsengine.engine.common.Constants.TEMPLATE_S3_BUCKET;

@Slf4j
public class BookingDetailReport extends Report {

    private BookingDetailDao bookingDetailDao;
    private List<LocationCode> locationCodes;
    List<BookingDetail> bookingDetails = new ArrayList<>();
    List<BookingSummary> bookingSummaries = new ArrayList<>();

    private final String TEMPLATE_LOCATION = "templates/BK_DETAIL/";
    private final String TEMPLATE_FILE_NAME = "Booking_Detail_Report.xlsx";
    private InputStream bookingTemplateFileStream;
    private String templateBucket;

    @Inject
    public BookingDetailReport(ReportRequestService reportRequestService,
                               BookingDetailDao bookingDetailDao,
                               @Named(TEMPLATE_S3_BUCKET) String templatesBucket,
                               S3Service s3Service) {
        super(reportRequestService, s3Service);
        this.bookingDetailDao = bookingDetailDao;
        this.templateBucket = templatesBucket;
    }

    @Override
    protected void preExecute() {
        loadLocationCodes();
        bookingTemplateFileStream = getTemplate(templateBucket, TEMPLATE_LOCATION + TEMPLATE_FILE_NAME);
    }

    @Override
    protected void execute() {

        try {
            loadBK2Details();
            loadBK3Details();

            // load summaries
            this.bookingDetails.stream().forEach(bkDetail -> {
                bookingSummaries.add(mapDetailToSummary(bkDetail));
            });
        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    @Override
    protected void postExecute() {

        try {
            log.info(String.format("Booking Summary count - %s; Booking Details count - %s", bookingSummaries.size(), bookingDetails.size()));
            ByteArrayInputStream inputStream = ExcelWriter.write(Arrays.asList(getSummarySheet(), getDetailedSheet()), bookingTemplateFileStream);
 /*
            ReportFile reportFile = ReportFile.builder()
                    .dataStream(inputStream)
                    .name("Booking_Detail_Report")
                    .build();

             */

            File file = new File("sample.xlsx");
            Files.copy(inputStream, file.toPath(), StandardCopyOption.REPLACE_EXISTING);
        }
        catch (Exception ex) {
            log.error("Exception while generating output", ex);
        }

    }

    private ResultSheet getSummarySheet() {
        return ResultSheet.builder()
                .name("Summary")
                .rowsOffSet(2)
                .results(Arrays.asList(bookingSummaries.toArray()))
                .build();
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

    private void loadBK2Details(){
        if(bookingDetails == null) {
            this.bookingDetails = new ArrayList<>();
        }
        List<Long> filterBookingVersionList = bookingDetailDao.getBK2LastRevisionIdList(this.requestParameters);
        for (List<Long> versionList : Lists.partition(filterBookingVersionList.stream().distinct().collect(Collectors.toList()), 100)) {
            if(versionList != null && !versionList.isEmpty()) {
                bookingDetails.addAll(bookingDetailDao.getBK2BookingDetails(versionList));
            }
        }
    }

    private void loadBK3Details() {
        if(bookingDetails == null) {
            this.bookingDetails = new ArrayList<>();
        }
        List<Long> filterBookingVersionList = bookingDetailDao.getBK3LastRevisionIdList_INTTRA(this.requestParameters, this.locationCodes);
        for (List<Long> versionList : Lists.partition(filterBookingVersionList.stream().distinct().collect(Collectors.toList()), 100)) {
            if(versionList != null && !versionList.isEmpty()) {
                List<BookingDetail> tempBookingDetailList = bookingDetailDao.getBk3BookingDetails_INTTRA(versionList);
                prepBK3BookingDetails(tempBookingDetailList);
                bookingDetails.addAll(tempBookingDetailList);
            }
        }
    }

    private void prepBK3BookingDetails(List<BookingDetail> tempBookingDetailList) {
        tempBookingDetailList.forEach(bookingDetail -> {
            System.out.println(bookingDetail);
        });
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
            throw new IllegalStateException(BookingDetailDao.class.getName() + " Object is not loaded. ");
        }
    }
}

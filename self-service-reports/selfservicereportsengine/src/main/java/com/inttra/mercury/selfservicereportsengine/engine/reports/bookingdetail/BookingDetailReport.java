package com.inttra.mercury.selfservicereportsengine.engine.reports.bookingdetail;

import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import com.google.inject.Inject;
import com.google.inject.name.Named;
import com.inttra.mercury.selfservicereportsengine.engine.common.Parameter;
import com.inttra.mercury.selfservicereportsengine.engine.model.LocationCode;
import com.inttra.mercury.selfservicereportsengine.engine.model.ReportFile;
import com.inttra.mercury.selfservicereportsengine.engine.output.excel.ExcelWriter;
import com.inttra.mercury.selfservicereportsengine.engine.output.excel.ResultSheet;
import com.inttra.mercury.selfservicereportsengine.engine.reports.bookingdetail.model.BookingConstants;
import com.inttra.mercury.selfservicereportsengine.engine.reports.bookingdetail.model.BookingDetail;
import com.inttra.mercury.selfservicereportsengine.engine.reports.common.model.TransactionParty;
import com.inttra.mercury.selfservicereportsengine.engine.reports.bookingdetail.model.BookingSummary;
import com.inttra.mercury.selfservicereportsengine.engine.reports.bookingdetail.persistance.BookingDetailDao;
import com.inttra.mercury.selfservicereportsengine.engine.reports.common.model.TransactionReference;
import com.inttra.mercury.selfservicereportsengine.engine.services.Report;
import com.inttra.mercury.selfservicereportsengine.engine.services.ReportRequestService;
import com.inttra.mercury.selfservicereportsengine.engine.utils.S3Service;
import lombok.extern.slf4j.Slf4j;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.InputStream;
import java.math.BigInteger;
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
    private ReportRequestService reportRequestService;
    private S3Service s3Service;

    @Inject
    public BookingDetailReport(ReportRequestService reportRequestService,
                               BookingDetailDao bookingDetailDao,
                               @Named(TEMPLATE_S3_BUCKET) String templatesBucket,
                               S3Service s3Service) {
        super(reportRequestService, s3Service);
        this.reportRequestService = reportRequestService;
        this.bookingDetailDao = bookingDetailDao;
        this.templateBucket = templatesBucket;
        this.s3Service = s3Service;
    }

    @Override
    protected Report getNewInstance() {
        return new BookingDetailReport(reportRequestService, bookingDetailDao, templateBucket, s3Service);
    }

    @Override
    protected void preExecute() {
        loadLocationCodes();
        bookingTemplateFileStream = getTemplate(templateBucket, TEMPLATE_LOCATION + TEMPLATE_FILE_NAME);
    }

    @Override
    protected void execute() {
        loadBookingDetails();
    }


    @Override
    protected void postExecute() {
        try {
            log.info(String.format("Booking Summary count - %s; Booking Details count - %s", bookingSummaries.size(), bookingDetails.size()));
            ByteArrayInputStream inputStream = ExcelWriter.write(Arrays.asList(getParameterSheet(), getSummarySheet(), getDetailedSheet()), bookingTemplateFileStream);
            ReportFile reportFile = ReportFile.builder()
                    .dataStream(inputStream)
                    .name("Booking_Detail_Report.xlsx")
                    .build();
            this.getReportOutput().addReportFile(reportFile);

            /*
            File file = new File("sample.xlsx");
            Files.copy(inputStream, file.toPath(), StandardCopyOption.REPLACE_EXISTING);
             */
        }
        catch (Exception ex) {
            throw new RuntimeException(ex);
        }

    }

    private void loadBookingDetails() {
        List<BigInteger> filteredRevisionList = bookingDetailDao.getFilteredBookingRevisionList(requestParameters, locationCodes);
        filteredRevisionList = filteredRevisionList.stream().distinct().collect(Collectors.toList());

        for (List<BigInteger> batchedFilterRevisionList : Lists.partition(filteredRevisionList, 50)) {
            List<BookingDetail> tempBookingDetailList = bookingDetailDao.getBookingDetails(batchedFilterRevisionList);
            prepBookingDetails(tempBookingDetailList);
            this.bookingDetails.addAll(tempBookingDetailList);
        }

        // load summaries
        this.bookingDetails.stream().forEach(bkDetail -> {
            bookingSummaries.add(mapDetailToSummary(bkDetail));
        });
    }

    private void prepBookingDetails(List<BookingDetail> bookingDetailList) {
        for (BookingDetail bookingDetail : bookingDetailList) {

            // prep Booking Parties
            if(!Strings.isNullOrEmpty(bookingDetail.getBk_parties())) {
                String[] parties = bookingDetail.getBk_parties().split("\\|");
                if(parties != null && parties.length > 0) {
                    List<TransactionParty> partyList = Arrays.stream(parties)
                            .filter(partyStr -> !Strings.isNullOrEmpty(partyStr))
                            .map(partyStr -> TransactionParty.builder(partyStr).build())
                            .collect(Collectors.toList());
                    setPartyFields(bookingDetail, partyList);
                }
            }


            // prep Booking references
            if(!Strings.isNullOrEmpty(bookingDetail.getBk_references())) {
                String[] references = bookingDetail.getBk_references().split("\\|");
                if(references != null && references.length > 0) {
                    List<TransactionReference> transactionReferenceList = Arrays.stream(references)
                            .filter(reference -> !Strings.isNullOrEmpty(reference))
                            .map(reference -> TransactionReference.builder(reference).build())
                            .collect(Collectors.toList());
                    setReferenceFields(bookingDetail, transactionReferenceList);
                }
            }
        }
    }

    private void setPartyFields(BookingDetail bookingDetail, List<TransactionParty> transactionPartyList) {
        if(transactionPartyList != null && !transactionPartyList.isEmpty() && bookingDetail != null) {
            TransactionParty party;

            // Set Booker
            party = getPartyByType(BookingConstants.BK_PARTY_BOOKER, transactionPartyList);
            bookingDetail.setBookerName(party.getName());
            bookingDetail.setBookerCompanyId(party.getCompanyId());

            // Set Shipper
            party = getPartyByType(BookingConstants.BK_PARTY_SHIPPER, transactionPartyList);
            bookingDetail.setShipperName(party.getName());
            bookingDetail.setShipperCompanyId(party.getCompanyId());

            //Set Consignee
            party = getPartyByType(BookingConstants.BK_PARTY_CONSIGNEE, transactionPartyList);
            bookingDetail.setConsigneeName(party.getName());
            bookingDetail.setConsigneeCompanyId(party.getCompanyId());

            //Set Contract Party
            party = getPartyByType(BookingConstants.BK_PARTY_CONTRACT_PARTY, transactionPartyList);
            bookingDetail.setContractPartyName(party.getName());
            bookingDetail.setContractPartyCompanyId(party.getCompanyId());

            //Set Consignee
            party = getPartyByType(BookingConstants.BK_PARTY_CONSIGNEE, transactionPartyList);
            bookingDetail.setConsigneeName(party.getName());
            bookingDetail.setConsigneeCompanyId(party.getCompanyId());

            //Set Main Notify Party
            party = getPartyByType(BookingConstants.BK_PARTY_NOTIFY_PARTY, transactionPartyList);
            bookingDetail.setMainNotifyPartyName(party.getName());
            bookingDetail.setMainNotifyPartyCompanyId(party.getCompanyId());

            //Set Notify Party 2
            party = getPartyByType(BookingConstants.BK_PARTY_NOTIFY_PARTY_2, transactionPartyList);
            bookingDetail.setAdditionalNotifyParty1Name(party.getName());
            bookingDetail.setAdditionalNotifyParty1CompanyId(party.getCompanyId());

            //Set Notify Party 3
            party = getPartyByType(BookingConstants.BK_PARTY_NOTIFY_PARTY_3, transactionPartyList);
            bookingDetail.setAdditionalNotifyParty2Name(party.getName());
            bookingDetail.setAdditionalNotifyParty2CompanyId(party.getCompanyId());

            //Set Forwarder
            party = getPartyByType(BookingConstants.BK_PARTY_FORWARDER, transactionPartyList);
            bookingDetail.setForwarderName(party.getName());
            bookingDetail.setForwarderCompanyId(party.getCompanyId());
        }
    }

    private void setReferenceFields(BookingDetail bookingDetail, List<TransactionReference> transactionReferenceList) {
        if(transactionReferenceList != null && !transactionReferenceList.isEmpty() && bookingDetail != null) {

            // Bill of Lading
            bookingDetail.setBlReferences(formattedReferencesByType(BookingConstants.BK_REFERENCES_BL_REFERENCE, transactionReferenceList));

            // Forwarders Reference
            bookingDetail.setForwarderReferences(formattedReferencesByType(BookingConstants.BK_REFERENCES_FORWARDERS_REFERENCE, transactionReferenceList));

            // Purchase Order Reference
            bookingDetail.setPurchaseOrderReferences(formattedReferencesByType(BookingConstants.BK_REFERENCES_PURCHASE_ORDER_REFERENCE, transactionReferenceList));

            // Contract Number
            bookingDetail.setContractNumbers(formattedReferencesByType(BookingConstants.BK_REFERENCES_CONTRACT_NUMBER, transactionReferenceList));

            // Tariff Number
            bookingDetail.setTariffNumbers(formattedReferencesByType(BookingConstants.BK_REFERENCES_TARIFF_NUMBER, transactionReferenceList));

            // Contract Party Reference
            bookingDetail.setContractPartyReferences(formattedReferencesByType(BookingConstants.BK_REFERENCES_CONTRACT_PARTY_REFERENCE, transactionReferenceList));

            // Consignee References
            bookingDetail.setConsigneeReferences(formattedReferencesByType(BookingConstants.BK_REFERENCES_CONSIGNEE_REFERENCE, transactionReferenceList));
        }
    }

    private TransactionParty getPartyByType(String partyType, List<TransactionParty> transactionPartyList) {
        if(transactionPartyList != null && !transactionPartyList.isEmpty() && !Strings.isNullOrEmpty(partyType)) {
            return transactionPartyList.stream().filter(party -> partyType.equalsIgnoreCase(party.getType()))
                    .findFirst().orElse(TransactionParty.builder().build());
        }
         return TransactionParty.builder().build(); // Empty Party. Do not return NULL (Avoid null pointer exception)
    }

    private String formattedReferencesByType(String referenceType, List<TransactionReference> transactionReferenceList) {
        List<TransactionReference> references = getReferencesByType(referenceType, transactionReferenceList);
        return String.join(", ",references.stream().filter(Objects::nonNull).map(TransactionReference::getValue).collect(Collectors.toList()));
    }

    private List<TransactionReference> getReferencesByType(String referenceType, List<TransactionReference> transactionReferenceList) {
        if(transactionReferenceList != null && !transactionReferenceList.isEmpty() && !Strings.isNullOrEmpty(referenceType)) {
            return transactionReferenceList.stream().filter(reference -> referenceType.equalsIgnoreCase(reference.getType()))
                    .collect(Collectors.toList());
        }
        return Collections.emptyList(); // Empty Reference.
    }

    private ResultSheet getSummarySheet() {
        return ResultSheet.builder()
                .name("Summary")
                .rowsOffSet(2)
                .results(Arrays.asList(bookingSummaries.toArray()))
                .build();
    }

    private ResultSheet getParameterSheet() {
        return ResultSheet.builder()
                .name("Parameters")
                .rowsOffSet(1)
                .results(Arrays.asList(this.getDisplayParameterList().toArray()))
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

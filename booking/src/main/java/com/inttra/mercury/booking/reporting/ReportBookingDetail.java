package com.inttra.mercury.booking.reporting;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.inttra.mercury.booking.dynamodb.Audit;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Common.Artifacts.Date;
import com.inttra.mercury.booking.model.Common.Artifacts.Equipment;
import com.inttra.mercury.booking.model.Common.Artifacts.TransportLeg;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.model.INTTRACommon.Types.ServiceType;
import com.inttra.mercury.booking.networkservices.referencedata.model.ContainerType;
import com.inttra.mercury.booking.networkservices.referencedata.model.PackageType;
import com.inttra.mercury.util.CollectionSupport;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Data
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ReportBookingDetail {

    private String bookingId;

    private String sequenceNumber;

    private Set<String> companyIds;

    private OffsetDateTime createdDateUtc;

    private OffsetDateTime lastModifiedDateUtc;

    private BookingState state;

    private String inttraReferenceNumber;

    private String carrierReferenceNumber;

    private String contractNumber;

    private String tariffNumber;

    private String shipmentId;

    private String parentInttraReferenceNumber;

    private List<String> childInttraReferenceNumbers;

    private Set<String> shipperReferenceNumbers;

    private Set<String> forwarderReferenceNumbers;

    private Set<String> purchaseOrderNumbers;

    private Set<String> billOfLadingNumbers;

    private Set<String> contractPartyReferenceNumbers;

    private Set<String> consigneeReferenceNumbers;

    private String mainCarriageVesselName;

    private String mainCarriageConveyanceNumber;

    private String firstLegVesselName;

    private String firstLegConveyanceNumber;

    private ReportLocation placeOfLoad;

    private ReportLocation placeOfDischarge;

    private ReportLocation placeOfReceipt;

    private ReportLocation placeOfDelivery;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSZ", timezone = "UTC")
    private LocalDateTime vgmCutoffDate;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSZ", timezone = "UTC")
    private LocalDateTime documentationCutoffDate;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSZ", timezone = "UTC")
    private LocalDateTime fullContainerDropoffLocationCutoffDate;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSZ", timezone = "UTC")
    private LocalDateTime firstLegCutoffDate;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSZ", timezone = "UTC")
    private LocalDateTime mainCarriageCutoffDate;

    private String channel;

    private String createdBy;

    private String createdByAndFullName;

    private boolean nonInttraBooking;

    private boolean coreBooking;

    private ReportParty booker;

    private ReportParty carrier;

    private ReportParty shipper;

    private ReportParty forwarder;

    private ReportParty consignee;

    private ReportParty contractParty;

    private ReportParty notifyParty1;

    private ReportParty notifyParty2;

    private Set<ReportParty> enrichedParties;

    private Set<ReportLocation> enrichedLocations;

    private boolean hasDangerousGoods;

    private boolean isSplit;

    private Integer totalEquipmentCount;

    private Integer totalPackageCount;

    private List<TransportLeg> transportLegs;

    private List<Equipment> equipments;

    private ServiceType serviceType;

    private List<ReportReference> references;

    private List<PackageDetails> packageDetails;

    private List<PackageType> packageTypes;

    private List<ContainerType> containerTypes;

    private Audit audit;

    public ReportBookingDetail(Booking booking, String sequenceNumberVal) {

        BookingDetail bookingDetail = booking.getDetails().stream().filter(Objects::nonNull)
                .filter(bkDetail ->  sequenceNumberVal.equalsIgnoreCase(bkDetail.getSequenceNumber()))
                .findFirst().orElse(null);

        if(bookingDetail == null) {
            throw new RuntimeException(String.format("Booking detail not found for bookingId : %s & sequenceNumber %s", booking.getBookingId(), sequenceNumberVal));
        }

        this.bookingId = booking.getBookingId();
        this.sequenceNumber = sequenceNumberVal;

        this.companyIds = booking.calcAllCompanyIdsWithAccess();

        if (bookingDetail.getAudit() != null) {
           this.createdDateUtc = bookingDetail.getAudit().getCreatedDateUtc();
           this.lastModifiedDateUtc = bookingDetail.getAudit().getLastModifiedDateUtc();
        }

        this.state = bookingDetail.getState();
        this.inttraReferenceNumber = booking.getInttraReferenceNumber();
        this.carrierReferenceNumber = booking.calcCarrierReferenceNumber();
        this.contractNumber = booking.calcContractNumber();
        this.tariffNumber = booking.calcTariffNumber();
        this.shipmentId = booking.getShipmentId();
        this.parentInttraReferenceNumber = booking.calcParentInttraReferenceNumber();
        this.childInttraReferenceNumbers = booking.calcChildInttraReferenceNumbers();
        this.shipperReferenceNumbers = toSet(booking.calcShipperReferenceNumbers());
        this.forwarderReferenceNumbers = toSet(booking.calcForwarderReferenceNumbers());
        this.purchaseOrderNumbers = toSet(booking.calcPurchaseOrderNumbers());
        this.billOfLadingNumbers = toSet(booking.calcBillOfLadingNumbers());
        this.contractPartyReferenceNumbers = toSet(booking.calcContractPartyReferenceNumbers());
        this.consigneeReferenceNumbers = toSet(booking.calcConsigneeReferenceNumbers());

        this.mainCarriageVesselName = booking.calcMainCarriageVesselName();
        this.mainCarriageConveyanceNumber = booking.calcMainCarriageConveyanceNumber();
        this.firstLegVesselName = booking.calcFirstLegVesselName();
        this.firstLegConveyanceNumber = booking.calcFirstLegConveyanceNumber();

        this.placeOfLoad = getReportLocation(booking.calcPortOfLoad(), booking);
        this.placeOfDischarge = getReportLocation(booking.calcPortOfDischarge(), booking) ;
        this.placeOfReceipt = getReportLocation(booking.calcPlaceOfReceipt(), booking);
        this.placeOfDelivery = getReportLocation(booking.calcPlaceOfDelivery(), booking);

        this.vgmCutoffDate = Optional.ofNullable(booking.calcVgmCutoffDate()).map(Date::getLocalDateTime).orElse(null);
        this.documentationCutoffDate = Optional.ofNullable(booking.calcDocumentationCutoffDate()).map(Date::getLocalDateTime).orElse(null);
        this.fullContainerDropoffLocationCutoffDate = Optional.ofNullable(booking.calcFullContainerDropoffLocationCutoffDate())
                .map(Date::getLocalDateTime).orElse(null);
        this.firstLegCutoffDate = Optional.ofNullable(booking.calcFirstLegCutoffDate()).map(Date::getLocalDateTime).orElse(null);
        this.mainCarriageCutoffDate = Optional.ofNullable(booking.calcMainCarriageCutoffDate()).map(Date::getLocalDateTime).orElse(null);

        this.channel = booking.getChannel().toString();
        this.createdBy = booking.calcCreatedBy();
        this.createdByAndFullName = booking.calcCreatedByFullName();
        this.nonInttraBooking = booking.isNonInttraBooking();
        this.coreBooking = booking.isCoreBooking();
        this.booker = new ReportParty(booking.calcBooker());
        this.carrier = new ReportParty(booking.calcCarrier());
        this.shipper = new ReportParty(booking.calcEnrichedParty(PartyRole.Shipper));
        this.forwarder = new ReportParty(booking.calcEnrichedParty(PartyRole.Forwarder));
        this.consignee = new ReportParty(booking.calcEnrichedParty(PartyRole.Consignee));
        this.contractParty = new ReportParty(booking.calcEnrichedParty(PartyRole.ContractParty));
        this.notifyParty1 = new ReportParty(booking.calcEnrichedParty(PartyRole.FirstAdditionalNotifyParty));
        this.notifyParty2 = new ReportParty(booking.calcEnrichedParty(PartyRole.SecondAdditionalNotifyParty));

        this.enrichedParties = booking.calcEnrichedParties().stream().map(party -> new ReportParty(party)).collect(Collectors.toSet());
        this.enrichedLocations = booking.calcEnrichedLocations().stream().map(eLocation -> new ReportLocation(null, eLocation)).collect(Collectors.toSet());
        this.hasDangerousGoods = booking.hasDangerousGoods();
        this.isSplit = bookingDetail.getPayload().isSplit();

        this.totalEquipmentCount = booking.calcNumContainers();
        this.totalPackageCount = Optional.ofNullable(booking.getLatestCustomerContract())
                .map(Contract::calcPackageDetails).orElse(Collections.emptyList()).size();
        this.transportLegs = booking.calcTransportLegs();
        this.equipments = booking.calcEquipment();
        this.serviceType = calcServiceType(booking);
        this.references = bookingDetail.getPayload().calcTransactionReferences().stream()
                .filter(Objects::nonNull)
                .map(transactionReference -> new ReportReference(transactionReference))
                .collect(Collectors.toList());

        this.packageDetails = bookingDetail.getPayload().calcPackageDetails();
        this.containerTypes = bookingDetail.getEnrichedAttributes().getContainerTypeList();
        this.audit = bookingDetail.getAudit();
    }

    private <T> Set<T> toSet(Collection<T> collection) {
        return collection.stream().collect(Collectors.toSet());
    }

    private ReportLocation getReportLocation(Location location, Booking booking) {
        return new ReportLocation(location, booking.calcEnrichedLocation(location));
    }

    public ServiceType calcServiceType(Booking booking) {
        Contract contract = booking.calcState().isCarrierStatus() ? booking.getLatestCarrierContract() : booking.getLatestCustomerContract();
        return CollectionSupport.lastOrNull(Optional.ofNullable(contract.calcEquipment()).orElse(Collections.emptyList()), Equipment::calcServiceType);
    }
}

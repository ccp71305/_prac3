package com.inttra.mercury.booking.reporting;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.google.common.collect.Iterables;
import com.inttra.mercury.booking.dynamodb.Audit;
import com.inttra.mercury.booking.inbound.confirmation.types.BCHaulageDateType;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Common.Artifacts.Date;
import com.inttra.mercury.booking.model.Common.Artifacts.Equipment;
import com.inttra.mercury.booking.model.Common.Artifacts.EquipmentHaulage;
import com.inttra.mercury.booking.model.Common.Artifacts.HaulagePoint;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionReference;
import com.inttra.mercury.booking.model.Common.Artifacts.TransportLeg;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.LocationDate;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationDateType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.model.INTTRACommon.Types.ServiceType;
import com.inttra.mercury.booking.networkservices.referencedata.model.ContainerType;
import com.inttra.mercury.booking.networkservices.referencedata.model.PackageType;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Collectors;

@Data
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ReportBookingDetail {

    private String bookingId;

    private String sequenceNumber;

    private Long versionId;

    private OffsetDateTime createdDateUtc;

    private OffsetDateTime lastModifiedDateUtc;

    private BookingState state;

    private String inttraReferenceNumber;

    private String carrierReferenceNumber;

    private String contractNumber;

    private String tariffNumber;

    private String shipmentId;

    private List<String> shipperReferenceNumbers;

    private List<String> forwarderReferenceNumbers;

    private List<String> purchaseOrderNumbers;

    private List<String> billOfLadingNumbers;

    private List<String> contractPartyReferenceNumbers;

    private List<String> consigneeReferenceNumbers;

    private String mainCarriageVesselName;

    private String mainCarriageConveyanceNumber;

    private String firstLegVesselName;

    private String firstLegConveyanceNumber;

    private ReportLocation portOfLoad;

    private ReportLocation portOfDischarge;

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

    @JsonIgnore
    private BookingDetail bookingDetail;

    public ReportBookingDetail(BookingDetail bookingDetail) {
        this.bookingDetail = bookingDetail;
        if (bookingDetail == null) {
            throw new RuntimeException("Booking detail cannot be null");
        }
        populateField();
    }

    private void populateField(){
        this.bookingId = bookingDetail.getBookingId();
        this.sequenceNumber = bookingDetail.getSequenceNumber();
        this.versionId = bookingDetail.getUniqueVersionId();

        if (bookingDetail.getAudit() != null) {
            this.createdDateUtc = bookingDetail.getAudit().getCreatedDateUtc();
            this.lastModifiedDateUtc = bookingDetail.getAudit().getLastModifiedDateUtc();
            this.createdBy = bookingDetail.getAudit().getCreatedBy();
            this.createdByAndFullName = bookingDetail.getAudit().getCreatedByFullName();
        }

        this.state = bookingDetail.getState();
        this.inttraReferenceNumber = bookingDetail.getInttraReferenceNumber();
        this.carrierReferenceNumber = bookingDetail.getCarrierReferenceNumber();
        this.contractNumber = getSingleReferenceValue(ReportPredicates.CONTRACT_NUMBER);
        this.tariffNumber = getSingleReferenceValue(ReportPredicates.TARIFF_NUMBER);
        this.shipmentId = bookingDetail.getShipmentId();
        this.shipperReferenceNumbers = getReferenceValues(ReportPredicates.SHIPPER_REF_NUMBER);
        this.forwarderReferenceNumbers = getReferenceValues(ReportPredicates.FORWARDER_REF_NUMBER);
        this.purchaseOrderNumbers = getReferenceValues(ReportPredicates.PURCHASE_ORDER_NUMBER);
        this.billOfLadingNumbers = getReferenceValues(ReportPredicates.BILL_OF_LADING_NUMBER);
        this.contractPartyReferenceNumbers = getReferenceValues(ReportPredicates.CONTRACT_PARTY_REF_NUMBER);
        this.consigneeReferenceNumbers = getReferenceValues(ReportPredicates.CONSIGNEE_REF_NUMBER);

        getMainCarriage().ifPresent(mCarriageLeg -> {
            this.mainCarriageVesselName = mCarriageLeg.getVesselName();
            this.mainCarriageConveyanceNumber = mCarriageLeg.getConveyanceNumber();
            this.portOfLoad = getReportLocation(mCarriageLeg.getStartLocation());
            this.portOfDischarge = getReportLocation(mCarriageLeg.getEndLocation());
            this.mainCarriageCutoffDate = getLocationDate(mCarriageLeg.getStartLocation(), LocationDateType.EarliestDepartureDate);
        });

        getFirstLeg().ifPresent(firstLeg -> {
            this.firstLegVesselName = firstLeg.getVesselName();
            this.firstLegConveyanceNumber = firstLeg.getConveyanceNumber();

            if (firstLeg.getStartLocation() != null && firstLeg.getStartLocation().getLocationDates() != null) {
                this.firstLegCutoffDate = getLocationDate(firstLeg.getStartLocation(), LocationDateType.EarliestDepartureDate);
            }
        });


        getPlaceOfReceipt().ifPresent(plor -> {
            this.placeOfReceipt = getReportLocation(plor);
        });

        getPlaceOfDelivery().ifPresent(plod -> {
            this.placeOfDelivery = getReportLocation(plod);
        });

        this.vgmCutoffDate = getLocalDateTime(bookingDetail.getPayload().calcVgmDueDate());
        this.documentationCutoffDate = getLocalDateTime(bookingDetail.getPayload().calcSiDueDate());
        this.fullContainerDropoffLocationCutoffDate = calcFullContainerDropoffLocationCutoffDate();

        this.channel = bookingDetail.getChannel().toString();


        this.nonInttraBooking = bookingDetail.isNonInttraBooking();
        this.coreBooking = bookingDetail.isCoreBooking();
        this.booker = getReportParty(PartyRole.Booker);
        this.carrier = getReportParty(PartyRole.Carrier);
        this.shipper = getReportParty(PartyRole.Shipper);
        this.forwarder = getReportParty(PartyRole.Forwarder);
        this.consignee = getReportParty(PartyRole.Consignee);
        this.contractParty = getReportParty(PartyRole.ContractParty);
        this.notifyParty1 = getReportParty(PartyRole.MainNotifyParty);
        this.notifyParty2 = getReportParty(PartyRole.FirstAdditionalNotifyParty);

        if (bookingDetail.getEnrichedAttributes() != null) {
            if (bookingDetail.getEnrichedAttributes().getTransactionPartyList() != null) {
                this.enrichedParties = bookingDetail.getEnrichedAttributes().getTransactionPartyList()
                        .stream().map(party -> new ReportParty(party)).collect(Collectors.toSet());
            }
        }

        if (bookingDetail.getEnrichedAttributes() != null) {
            if (bookingDetail.getEnrichedAttributes().getTransactionLocationInfoList() != null) {
                this.enrichedLocations = bookingDetail.getEnrichedAttributes().getTransactionLocationInfoList()
                        .stream().map(eLocation -> new ReportLocation(null, eLocation)).collect(Collectors.toSet());
            }
        }

        this.isSplit = bookingDetail.getPayload().isSplit();

        this.totalEquipmentCount = bookingDetail.getPayload().calcEquipment().size();
        this.totalPackageCount = bookingDetail.getPayload().calcPackageDetails().size();


        this.transportLegs = bookingDetail.getPayload().calcTrasnportLegs();
        this.equipments =  bookingDetail.getPayload().calcEquipment();
        this.serviceType = bookingDetail.getPayload().calcEquipment().stream()
                                .filter(Objects::nonNull)
                                .map(Equipment::calcServiceType)
                                .findFirst().orElse(null);
        this.references = bookingDetail.getPayload().calcTransactionReferences().stream()
                .filter(Objects::nonNull)
                .map(transactionReference -> new ReportReference(transactionReference))
                .collect(Collectors.toList());

        this.packageDetails = bookingDetail.getPayload().calcPackageDetails();
        this.containerTypes = bookingDetail.getEnrichedAttributes().getContainerTypeList();
        this.audit = bookingDetail.getAudit();
        this.hasDangerousGoods = bookingDetail.getPayload().calcPackageDetails().stream().anyMatch(PackageDetails::hasDangerousGoods);
    }

    private ReportLocation getReportLocation(Location location) {
        return new ReportLocation(location, bookingDetail.getEnrichedAttributes().getLocationAdditionalInfoForLocation(location).orElse(null));
    }

    private List<String> getReferenceValues(Predicate<TransactionReference> referenceFilter) {
        return bookingDetail.getPayload()
                .calcTransactionReferences()
                .stream()
                .filter(Objects::nonNull)
                .filter(referenceFilter)
                .map(TransactionReference::getReferenceValue)
                .collect(Collectors.toList());
    }

    private String getSingleReferenceValue(Predicate<TransactionReference> referenceFilter) {
        List<String> referenceValues = getReferenceValues(referenceFilter);
        return (referenceValues != null && !referenceValues.isEmpty()) ? referenceValues.get(0) : null;
    }

    private Optional<TransportLeg> getMainCarriage() {
        return bookingDetail.getPayload().calcTrasnportLegs()
                .stream()
                .filter(ReportPredicates.MAIN_CARRIAGE)
                .findFirst();
    }

    private Optional<TransportLeg> getFirstLeg() {
        return bookingDetail.getPayload().calcTrasnportLegs()
                .stream()
                .findFirst();
    }

    private Optional<TransportLeg> getLastLeg() {
        return Optional.ofNullable(Iterables.getLast(bookingDetail.getPayload().calcTrasnportLegs(), null));

    }

    private Optional<Location> getPlaceOfReceipt() {
        switch(bookingDetail.getState()) {
            case REQUEST:
            case AMEND:
                return getHeaderLocation(ReportPredicates.PLACE_OF_RECEIPT);

            case PENDING:
            case CONFIRM:
                return getFirstLeg().isPresent() ? getFirstLeg().map(TransportLeg::getStartLocation) : Optional.empty();

             default:
                return Optional.empty();
        }
    }

    private Optional<Location> getPlaceOfDelivery() {
        switch(bookingDetail.getState()) {
            case REQUEST:
            case AMEND:
                return getHeaderLocation(ReportPredicates.PLACE_OF_DELIVERY);

            case PENDING:
            case CONFIRM:
                return getLastLeg().isPresent() ? getLastLeg().map(TransportLeg::getEndLocation) : Optional.empty();

            default:
                return Optional.empty();
        }
    }

    private Optional<Location> getHeaderLocation(Predicate<Location> locationPredicate) {
        List<Location> headerLocations = bookingDetail.getPayload().getTransactionLocations();
        if (headerLocations != null && !headerLocations.isEmpty()) {
            return headerLocations.stream()
                    .filter(locationPredicate)
                    .findFirst();
        }
        return Optional.empty();
    }

    private LocalDateTime getLocalDateTime(Date date) {
        return Optional.ofNullable(date).map(Date::getLocalDateTime).orElse(null);
    }

    private LocalDateTime calcFullContainerDropoffLocationCutoffDate() {
        if (bookingDetail.getState().isActive() && bookingDetail.getState().isCarrierStatus()) { // PENDING & CONFIRM
            List<Equipment> equipments = bookingDetail.getPayload().calcEquipment();
            if (equipments != null && !equipments.isEmpty()) {
                return equipments.stream().filter(Objects::nonNull)
                        .map(Equipment::getHaulage)
                        .filter(Objects::nonNull)
                        .map(EquipmentHaulage::getPoints)
                        .filter(Objects::nonNull)
                        .flatMap(List::stream)
                        .filter(Objects::nonNull)
                        .filter(haulagePoint -> haulagePoint.getHaulageParty() != null && PartyRole.FullDropOFF.equals(haulagePoint.getHaulageParty().calcPartyRole()))
                        .map(HaulagePoint::getDates)
                        .filter(Objects::nonNull)
                        .flatMap(List::stream)
                        .filter(Objects::nonNull)
                        .filter(haulageDate -> BCHaulageDateType.ClosingDate.toString().equals(haulageDate.getHaulageDateType()))
                        .map(this::getLocalDateTime)
                        .findFirst().orElse(null);

            }
        }
        return null;
    }

    private ReportParty getReportParty(PartyRole partyRole) {
        if (bookingDetail.getEnrichedAttributes() != null && bookingDetail.getEnrichedAttributes().getTransactionPartyList() != null) {
             Optional<TransactionParty> transactionParty = bookingDetail.getEnrichedAttributes().getTransactionPartyList().stream()
                                                .filter(tParty -> partyRole.equals(tParty.calcPartyRole()))
                                                .findFirst();
            return transactionParty.isPresent() ? new ReportParty(transactionParty.get()) : null;
        }
        return null;
    }

    private LocalDateTime getLocationDate(Location location, LocationDateType locationDateType) {
        if (location != null && location.getLocationDates() != null) {
            return location.getLocationDates().stream()
                    .filter(Objects::nonNull)
                    .filter(locationDate -> locationDateType.equals(locationDate.getType()))
                    .map(LocationDate::getLocalDateTime)
                    .findFirst().orElse(null);
        }
        return null;
    }

}

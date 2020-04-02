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
import com.inttra.mercury.util.CollectionSupport;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

@Data
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class BookingDetailReport {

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

    private LocationReport portOfLoad;

    private LocationReport portOfDischarge;

    private LocationReport placeOfReceipt;

    private LocationReport placeOfDelivery;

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

    private PartyReport booker;

    private PartyReport carrier;

    private PartyReport shipper;

    private PartyReport forwarder;

    private PartyReport consignee;

    private PartyReport contractParty;

    private PartyReport notifyParty1;

    private PartyReport notifyParty2;

    private Set<PartyReport> enrichedParties;

    private Set<LocationReport> enrichedLocations;

    private boolean hasDangerousGoods;

    private boolean isSplit;

    private Integer totalEquipmentCount;

    private Integer totalPackageCount;

    private List<TransportLeg> transportLegs;

    private List<Equipment> equipments;

    private ServiceType serviceType;

    private List<ReferenceReport> references;

    private List<PackageDetails> packageDetails;

    private List<PackageType> packageTypes;

    private List<ContainerType> containerTypes;

    private Audit audit;

    @JsonIgnore
    private BookingDetail bookingDetail;

    public BookingDetailReport(BookingDetail bookingDetail) {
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

        TransportLeg firstMainCarriageLeg = CollectionSupport.firstOrNull(fetchMainCarriages(), Function.identity());
        TransportLeg lastMainCarriageLeg = CollectionSupport.lastOrNull(fetchMainCarriages(), Function.identity());

        if (firstMainCarriageLeg != null) {
            this.mainCarriageVesselName = firstMainCarriageLeg.getVesselName();
            this.mainCarriageConveyanceNumber = firstMainCarriageLeg.getConveyanceNumber();
            this.portOfLoad = getReportLocation(firstMainCarriageLeg.getStartLocation());
            this.mainCarriageCutoffDate = getLocationDate(firstMainCarriageLeg.getStartLocation(), LocationDateType.EarliestDepartureDate);
        }

        if (lastMainCarriageLeg != null) {
            this.portOfDischarge = getReportLocation(lastMainCarriageLeg.getEndLocation());
        }

        fetchFirstLeg().ifPresent(firstLeg -> {
            this.firstLegVesselName = firstLeg.getVesselName();
            this.firstLegConveyanceNumber = firstLeg.getConveyanceNumber();

            if (firstLeg.getStartLocation() != null && firstLeg.getStartLocation().getLocationDates() != null) {
                this.firstLegCutoffDate = getLocationDate(firstLeg.getStartLocation(), LocationDateType.EarliestDepartureDate);
            }
        });


        fetchPlaceOfReceipt().ifPresent(plor -> {
            this.placeOfReceipt = getReportLocation(plor);
        });

        fetchPlaceOfDelivery().ifPresent(plod -> {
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
                        .stream().map(party -> new PartyReport(party)).collect(Collectors.toSet());
            }

            if (bookingDetail.getEnrichedAttributes().getTransactionLocationInfoList() != null) {
                this.enrichedLocations = bookingDetail.getEnrichedAttributes().getTransactionLocationInfoList()
                        .stream().map(eLocation -> new LocationReport(null, eLocation)).collect(Collectors.toSet());
            }

            this.containerTypes = bookingDetail.getEnrichedAttributes().getContainerTypeList();
        }

        this.isSplit = bookingDetail.getPayload().isSplit();

        this.totalEquipmentCount = bookingDetail.getPayload().calcEquipment().size();
        this.totalPackageCount = bookingDetail.getPayload().calcPackageDetails().size();


        this.transportLegs = bookingDetail.getPayload().calcTrasnportLegs();
        this.equipments =  bookingDetail.getPayload().calcEquipment();
        this.serviceType = bookingDetail.getPayload().calcEquipment().stream()
                                .filter(Objects::nonNull)
                                .map(Equipment::calcServiceType)
                                .filter(Objects::nonNull)
                                .findFirst().orElse(null);
        this.references = bookingDetail.getPayload().calcTransactionReferences().stream()
                .filter(Objects::nonNull)
                .map(transactionReference -> new ReferenceReport(transactionReference))
                .collect(Collectors.toList());

        this.packageDetails = bookingDetail.getPayload().calcPackageDetails();
        this.audit = bookingDetail.getAudit();
        this.hasDangerousGoods = bookingDetail.getPayload().calcPackageDetails().stream().anyMatch(PackageDetails::hasDangerousGoods);
    }

    private LocationReport getReportLocation(Location location) {
        return new LocationReport(location, bookingDetail.getEnrichedAttributes().getLocationAdditionalInfoForLocation(location).orElse(null));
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

    private List<TransportLeg> fetchMainCarriages() {
        return bookingDetail.getPayload().calcTrasnportLegs()
                .stream()
                .filter(ReportPredicates.MAIN_CARRIAGE)
                .collect(Collectors.toList());
    }

    private Optional<TransportLeg> fetchFirstLeg() {
        return bookingDetail.getPayload().calcTrasnportLegs()
                .stream()
                .findFirst();
    }

    private Optional<TransportLeg> fetchLastLeg() {
        return Optional.ofNullable(Iterables.getLast(bookingDetail.getPayload().calcTrasnportLegs(), null));

    }

    private Optional<Location> fetchPlaceOfReceipt() {
        switch(bookingDetail.getState()) {
            case REQUEST:
            case AMEND:
                return getHeaderLocation(ReportPredicates.PLACE_OF_RECEIPT);

            case PENDING:
            case CONFIRM:
                return fetchFirstLeg().isPresent() ? fetchFirstLeg().map(TransportLeg::getStartLocation) : Optional.empty();

             default:
                return Optional.empty();
        }
    }

    private Optional<Location> fetchPlaceOfDelivery() {
        switch(bookingDetail.getState()) {
            case REQUEST:
            case AMEND:
                return getHeaderLocation(ReportPredicates.PLACE_OF_DELIVERY);

            case PENDING:
            case CONFIRM:
                return fetchLastLeg().isPresent() ? fetchLastLeg().map(TransportLeg::getEndLocation) : Optional.empty();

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

    private PartyReport getReportParty(PartyRole partyRole) {
        if (bookingDetail.getEnrichedAttributes() != null && bookingDetail.getEnrichedAttributes().getTransactionPartyList() != null) {
             Optional<TransactionParty> transactionParty = bookingDetail.getEnrichedAttributes().getTransactionPartyList().stream()
                                                .filter(tParty -> partyRole.equals(tParty.calcPartyRole()))
                                                .findFirst();
            return transactionParty.isPresent() ? new PartyReport(transactionParty.get()) : null;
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

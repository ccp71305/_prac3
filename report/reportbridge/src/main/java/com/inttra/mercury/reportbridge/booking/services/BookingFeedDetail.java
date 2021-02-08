package com.inttra.mercury.reportbridge.booking.services;

import com.google.common.base.Strings;
import com.google.common.collect.Iterables;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.inbound.decline.DeclineReplaceMessage;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.CancelMessage;
import com.inttra.mercury.booking.model.Common.Artifacts.Address;
import com.inttra.mercury.booking.model.Common.Artifacts.Country;
import com.inttra.mercury.booking.model.Common.Artifacts.Equipment;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Common.Artifacts.TransportLeg;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails;
import com.inttra.mercury.booking.model.INTTRACommon.Types.MoveType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.model.INTTRACommon.Types.ServiceType;
import com.inttra.mercury.booking.model.Party;
import com.inttra.mercury.reportbridge.booking.persistence.model.BookingAdditionalDetails;
import com.inttra.mercury.reportbridge.booking.persistence.model.BookingLocation;
import com.inttra.mercury.reportbridge.booking.persistence.model.BookingParty;
import com.inttra.mercury.reportbridge.booking.persistence.model.BookingReference;
import com.inttra.mercury.reportbridge.booking.persistence.model.BookingVersion;
import com.inttra.mercury.util.CollectionSupport;
import com.inttra.mercury.util.JsonSupport;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

@Data
@Slf4j
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BookingFeedDetail {

    private BookingDetail bookingDetail;
    private long versionId;
    private BookingVersion bookingVersion;
    private List<BookingLocation> bookingLocationList;
    private List<BookingParty> bookingPartyList;
    private BookingAdditionalDetails bookingAdditionalDetails;
    private Date partitionDateTime;
    private boolean nonInttra;


    public BookingFeedDetail(BookingDetail bookingDetail, Date partitionDateFromDB) {
        this.bookingDetail = bookingDetail;
        this.versionId = bookingDetail.getUniqueVersionId();
        this.nonInttra = bookingDetail.isNonInttraBooking();

        if (partitionDateFromDB != null) {
            this.partitionDateTime = partitionDateFromDB;
        } else {
            if(bookingDetail.getAudit() != null && bookingDetail.getAudit().getCreatedDateUtc() != null) {
                long epochMillSec =  bookingDetail.getAudit().getCreatedDateUtc().toInstant().toEpochMilli();
                partitionDateTime = new Date(epochMillSec);
            }
        }

        populateInfo();
    }

    private void populateInfo() {
        populateBookingVersion();
        populateBookingParties();
        populateBookingLocations();
        populateBookingAdditionalDetails();
    }

    private void populateBookingVersion() {
        TransportLeg firstMainCarriageLeg = CollectionSupport.firstOrNull(fetchMainCarriages(), Function.identity());
        TransportLeg lastMainCarriageLeg = CollectionSupport.lastOrNull(fetchMainCarriages(), Function.identity());

        Date portOfLoadETD = null;
        Date portOfDischargeETA = null;
        if (firstMainCarriageLeg != null && firstMainCarriageLeg.getStartLocation() != null) {
            BookingLocation portOfLoad = getBookingLocation(firstMainCarriageLeg.getStartLocation());
            if (portOfLoad.isValid()) {
                portOfLoadETD = portOfLoad.getEstimatedDepartureDate();
            }

        }

        if (lastMainCarriageLeg != null && lastMainCarriageLeg.getEndLocation() != null) {
            BookingLocation portOfDischarge = getBookingLocation(lastMainCarriageLeg.getEndLocation());
            if (portOfDischarge.isValid()) {
                portOfDischargeETA = portOfDischarge.getEstimatedArrivalDate();
            }
        }


        this.bookingVersion = BookingVersion.builder()
                .versionId(bookingDetail.getUniqueVersionId())
                .partitionDate(partitionDateTime)
                .versionDate(partitionDateTime)
                .createdDateTime(partitionDateTime)
                .bookingId(bookingDetail.getBookingId())
                .sequenceNumber(bookingDetail.getSequenceNumber())
                .status(bookingDetail.getState().getDisplayCode())
                .channel(bookingDetail.getChannel() != null ? bookingDetail.getChannel().name() : null)
                .bookerId(getPartyId(PartyRole.Booker))
                .bookerCountryName(getPartyCountryName(PartyRole.Booker))
                .carrierId(getPartyId(PartyRole.Carrier))
                .carrierCountryName(getPartyCountryName(PartyRole.Carrier))
                .inttraReferenceNumber(bookingDetail.getInttraReferenceNumber())
                .carrierReferenceNumber(bookingDetail.getCarrierReferenceNumber())
                .shipmentId(bookingDetail.getShipmentId())
                .serviceType(getServiceType())
                .moveType(getMoveType())
                .mainTransportName(firstMainCarriageLeg != null ? firstMainCarriageLeg.getVesselName() : null)
                .mainConveyanceNumber(firstMainCarriageLeg != null ? firstMainCarriageLeg.getConveyanceNumber() : null)
                .totalContainerCount(getTotalContainerCount())
                .hazmatFlag(bookingDetail.getPayload().calcPackageDetails().stream().anyMatch(PackageDetails::hasDangerousGoods))
                .reeferFlag(bookingDetail.getPayload().calcEquipment().stream().anyMatch(equipment -> equipment.getReeferHandling() != null))
                .nonInttraBooking(bookingDetail.isNonInttraBooking())
                .bookerName(getPartyName(PartyRole.Booker))
                .carrierName(getPartyName(PartyRole.Carrier))
                .portOfLoadETD(portOfLoadETD)
                .portOfDischargeETA(portOfDischargeETA)
                .first_ConfirmedDate(BookingState.CONFIRM.equals(bookingDetail.getState()) ? partitionDateTime : null)
                .build();
        log.debug(String.format("BookingVersion populated for versionId: %s", versionId));
    }

    private void populateBookingParties() {
        List<TransactionParty> transactionPartyList = new ArrayList<>();

        // Add resolved parties.
        if (this.bookingDetail.getEnrichedAttributes() != null && this.bookingDetail.getEnrichedAttributes().getTransactionPartyList() != null) {
            transactionPartyList.addAll(this.bookingDetail.getEnrichedAttributes().getTransactionPartyList());
        }

        for (Party party : this.bookingDetail.getPayload().getParties()) {
            if (!transactionPartyList.stream().anyMatch(p ->
                    (p.calcPartyRole().equals(party.calcPartyRole()) && p.getPartyINTTRACompanyId().equalsIgnoreCase(party.getPartyId())))) {
                transactionPartyList.add((TransactionParty) party);
            }
        }

        this.bookingPartyList = transactionPartyList.stream()
                .filter(Objects::nonNull)
                .map(this::getBookingFeedParty)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
        this.bookingPartyList.forEach(party -> party.setBookingId(this.bookingDetail.getBookingId()));

        log.debug(String.format("Booking Parties populated for versionId: %s", versionId));
    }

    private void populateBookingLocations() {
        TransportLeg firstMainCarriageLeg = CollectionSupport.firstOrNull(fetchMainCarriages(), Function.identity());
        TransportLeg lastMainCarriageLeg = CollectionSupport.lastOrNull(fetchMainCarriages(), Function.identity());
        this.bookingLocationList = new ArrayList<>();

        if (firstMainCarriageLeg != null && firstMainCarriageLeg.getStartLocation() != null) {
            BookingLocation portOfLoad = getBookingLocation(firstMainCarriageLeg.getStartLocation());
            if (portOfLoad.isValid()) {
                this.bookingLocationList.add(portOfLoad);
            }

        }

        if (lastMainCarriageLeg != null && lastMainCarriageLeg.getEndLocation() != null) {
            BookingLocation portOfDischarge = getBookingLocation(lastMainCarriageLeg.getEndLocation());
            if (portOfDischarge.isValid()) {
                this.bookingLocationList.add(portOfDischarge);
            }
        }

        fetchPlaceOfReceipt().ifPresent(plor -> {
            BookingLocation placeOfReceipt = getBookingLocation(plor);
            if (placeOfReceipt.isValid()) {
                this.bookingLocationList.add(placeOfReceipt);
            }
        });

        fetchPlaceOfDelivery().ifPresent(plod -> {
            BookingLocation placeOfDelivery = getBookingLocation(plod);
            if (placeOfDelivery.isValid()) {
                this.bookingLocationList.add(placeOfDelivery);
            }
        });

        log.debug(String.format("Booking Locations populated for versionId: %s", versionId));

    }

    private void populateBookingAdditionalDetails() {
        this.bookingAdditionalDetails = BookingAdditionalDetails.builder()
                .versionId(versionId)
                .partitionDate(partitionDateTime)
                .comments(JsonSupport.toJson(getGeneralComments()))
                .references(JsonSupport.toJson(getBookingReferences()))
                .equipments(JsonSupport.toJson(bookingDetail.getPayload().calcEquipment()))
                .packages(JsonSupport.toJson(bookingDetail.getPayload().calcPackageDetails()))
                .packageTypes(JsonSupport.toJson(bookingDetail.getEnrichedAttributes() != null ? bookingDetail.getEnrichedAttributes().getPackageTypeList() : null))
                .containerTypes(JsonSupport.toJson(bookingDetail.getEnrichedAttributes() != null ? bookingDetail.getEnrichedAttributes().getContainerTypeList() : null))
                .transportLegs(JsonSupport.toJson(bookingDetail.getPayload().calcTrasnportLegs()))
                .enrichedLocations(JsonSupport.toJson(bookingDetail.getEnrichedAttributes() != null ? bookingDetail.getEnrichedAttributes().getTransactionLocationInfoList() : null))
                .build();

        log.debug(String.format("Booking additional details populated for versionId: %s", versionId));
    }

    private List<BookingReference> getBookingReferences() {
        return bookingDetail.getPayload().calcTransactionReferences().stream()
                .filter(Objects::nonNull)
                .map(transactionReference -> new BookingReference(transactionReference))
                .collect(Collectors.toList());
    }

    private List<String> getGeneralComments() {
        if (bookingDetail.getPayload() instanceof  BookingRequestContract) {
            return ((BookingRequestContract) bookingDetail.getPayload()).getGeneralComments();
        } else if (bookingDetail.getPayload() instanceof  ConfirmPendingMessage) {
            return ((ConfirmPendingMessage) bookingDetail.getPayload()).getGeneralComments();
        } else if (bookingDetail.getPayload() instanceof DeclineReplaceMessage) {
            return ((DeclineReplaceMessage) bookingDetail.getPayload()).getGeneralComments();
        } else if (bookingDetail.getPayload() instanceof CancelMessage) {
            return ((CancelMessage) bookingDetail.getPayload()).getGeneralComments();
        } else {
            throw new IllegalArgumentException("Invalid message type.");
        }
    }

    private BookingParty getBookingFeedParty(TransactionParty transactionParty) {
        Country country = transactionParty.getAddress() != null ? transactionParty.getAddress().getCountry() : null;
        return BookingParty.builder()
                .versionId(versionId)
                .partitionDate(partitionDateTime)
                .partyType(transactionParty.getPartyRole())
                .inttraCompanyId(transactionParty.getPartyINTTRACompanyId() != null ? transactionParty.getPartyINTTRACompanyId() : "0")
                .name(transactionParty.getPartyName())
                .scac(transactionParty.getPartyScac())
                .cityName(transactionParty.getAddress() != null ? transactionParty.getAddress().getCity() : null)
                .subDivision(transactionParty.getAddress() != null ? transactionParty.getAddress().getState() : null)
                .countryName(country != null ? country.getCountryName() : null)
                .countryCode(country != null ? country.getCountryCodeValue() : null)
                .build();
    }

    /**
     * Get PartyInttraCompanyId
     * @param partyRole
     * @return
     */
    private String getPartyId(PartyRole partyRole) {
        return getNamedParty(partyRole).map(TransactionParty::getPartyINTTRACompanyId).orElse(null);
    }

    /**
     * Get PartyCountryName
     * @param partyRole
     * @return
     */
    private String getPartyCountryName(PartyRole partyRole) {
        return getNamedParty(partyRole).map(TransactionParty::getAddress).map(Address::getCountry).map(Country::getCountryName).orElse(null);
    }

    /**
     * Get partyname
     * @param partyRole
     * @return
     */
    private String getPartyName(PartyRole partyRole) {
        return getNamedParty(partyRole).map(TransactionParty::getPartyName).orElse(null);
    }

    /**
     * Fetch Party from Enriched Attributes TransactionPartyList.
     * @param partyRole
     * @return
     */
    private Optional<TransactionParty> getNamedParty(PartyRole partyRole) {
        if(this.bookingDetail.getEnrichedAttributes() != null && this.bookingDetail.getEnrichedAttributes().getTransactionPartyList() != null) {
            return this.bookingDetail.getEnrichedAttributes().getTransactionPartyList().stream().filter(Objects::nonNull)
                    .filter(party -> partyRole.equals(party.calcPartyRole())).findFirst();
        }
        return Optional.empty();
    }

    private String getServiceType() {
        return bookingDetail.getPayload().calcEquipment().stream()
                .filter(Objects::nonNull)
                .map(Equipment::calcServiceType)
                .filter(Objects::nonNull)
                .map(ServiceType::getDescription)
                .findFirst().orElse(null);
    }


    private String getMoveType() {
        MoveType moveType = null;
        if(bookingDetail.getPayload() instanceof BookingRequestContract) {
            moveType = ((BookingRequestContract) bookingDetail.getPayload()).getMoveType();
        } else if (bookingDetail.getPayload() instanceof ConfirmPendingMessage) {
            moveType = ((ConfirmPendingMessage) bookingDetail.getPayload()).getMoveType();
        }
        return moveType != null ? moveType.name() : null;
    }

    private List<TransportLeg> fetchMainCarriages() {
        return bookingDetail.getPayload().calcTrasnportLegs()
                .stream()
                .filter(FeedPredicates.MAIN_CARRIAGE)
                .collect(Collectors.toList());
    }

    private BookingLocation getBookingLocation(Location location) {
        return new BookingLocation(versionId, partitionDateTime, location, bookingDetail.getEnrichedAttributes().getLocationAdditionalInfoForLocation(location).orElse(null));
    }

    /**
     * Fetch PlaceOfReceipt
     *  Place Of Receipt
     *      - R/A -> HeaderLocations[LocationType=PlaceOfReceipt]
     *      - P/C -> First TransportLeg/StartLocation
     * @return
     */
    private Optional<Location> fetchPlaceOfReceipt() {
        switch(bookingDetail.getState()) {
            case REQUEST:
            case AMEND:
                return getHeaderLocation(FeedPredicates.PLACE_OF_RECEIPT);

            case PENDING:
            case CONFIRM:
                return fetchFirstLeg().isPresent() ? fetchFirstLeg().map(TransportLeg::getStartLocation) : Optional.empty();

            default:
                return Optional.empty();
        }
    }

    /**
     * Fetch PlaceOfDelivery
     *  Place Of Delivery
     *      - R/A -> HeaderLocations[LocationType=PlaceOfDelivery]
     *      - P/C -> Last TransportLeg/EndLocation
     * @return
     */
    private Optional<Location> fetchPlaceOfDelivery() {
        switch(bookingDetail.getState()) {
            case REQUEST:
            case AMEND:
                return getHeaderLocation(FeedPredicates.PLACE_OF_DELIVERY);

            case PENDING:
            case CONFIRM:
                return fetchLastLeg().isPresent() ? fetchLastLeg().map(TransportLeg::getEndLocation) : Optional.empty();

            default:
                return Optional.empty();
        }
    }


    /**
     * Get Named Header Location.
     * @param locationPredicate
     * @return
     */
    private Optional<Location> getHeaderLocation(Predicate<Location> locationPredicate) {
        List<Location> headerLocations = bookingDetail.getPayload().getTransactionLocations();
        if (headerLocations != null && !headerLocations.isEmpty()) {
            return headerLocations.stream()
                    .filter(locationPredicate)
                    .findFirst();
        }
        return Optional.empty();
    }

    private Optional<TransportLeg> fetchFirstLeg() {
        return bookingDetail.getPayload().calcTrasnportLegs()
                .stream()
                .findFirst();
    }

    private Optional<TransportLeg> fetchLastLeg() {
        return Optional.ofNullable(Iterables.getLast(bookingDetail.getPayload().calcTrasnportLegs(), null));

    }

    public boolean versionNeedsBookerInfoSupplementation() {
        // Supplementation for booker details is only done in Carrier transactions (Booker is optional here)
        return this.bookingDetail.getState().isCarrierStatus() &&
                (Strings.isNullOrEmpty(this.bookingVersion.getBookerId()) ||  Strings.isNullOrEmpty(this.bookingVersion.getBookerCountryName()));
    }

    private int getTotalContainerCount() {
        List<Equipment> equipmentList = bookingDetail.getPayload().calcEquipment()
                .stream().filter(Objects::nonNull).collect(Collectors.toList());
        if (equipmentList != null && !equipmentList.isEmpty()) {
            return equipmentList.stream().filter(equipment ->  equipment.getCount() != null)
                    .map(equipment -> equipment.getCount()).reduce(0, Integer::sum);
        }
        return 0;
    }
}

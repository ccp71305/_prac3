package com.inttra.mercury.reportbridge.booking.services;

import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.Common.Artifacts.Address;
import com.inttra.mercury.booking.model.Common.Artifacts.Country;
import com.inttra.mercury.booking.model.Common.Artifacts.Equipment;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Common.Artifacts.TransportLeg;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails;
import com.inttra.mercury.booking.model.INTTRACommon.Types.MoveType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.model.INTTRACommon.Types.ServiceType;
import com.inttra.mercury.reportbridge.booking.persistence.model.BookingAdditionalDetails;
import com.inttra.mercury.reportbridge.booking.persistence.model.BookingCurrentVersion;
import com.inttra.mercury.reportbridge.booking.persistence.model.BookingLocation;
import com.inttra.mercury.reportbridge.booking.persistence.model.BookingParty;
import com.inttra.mercury.reportbridge.booking.persistence.model.BookingVersion;
import com.inttra.mercury.util.CollectionSupport;
import lombok.Data;

import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

@Data
public class BookingFeedDetail {

    private BookingDetail bookingDetail;

    private BookingVersion bookingVersion;
    private BookingCurrentVersion bookingCurrentVersion;
    private List<BookingLocation> bookingLocationList;
    private List<BookingParty> bookingPartyList;
    private BookingAdditionalDetails bookingAdditionalDetails;

    private Date partitionDateTime;


    public BookingFeedDetail(BookingDetail bookingDetail) {
        this.bookingDetail = bookingDetail;
        partitionDateTime = new Date(OffsetDateTime.now(Clock.systemUTC()).toInstant().toEpochMilli());
        if(bookingDetail.getAudit() != null && bookingDetail.getAudit().getCreatedDateUtc() != null) {
            long epochMillSec =  bookingDetail.getAudit().getCreatedDateUtc().toInstant().toEpochMilli();
            partitionDateTime = new Date(epochMillSec);
        }

        populateInfo();
    }

    private void populateInfo() {
        populateBookingVersion();
        populateBookingParties();
        populateBookingLocations();
    }

    private void populateBookingLocations() {
        if (this.bookingDetail.getEnrichedAttributes() != null && this.bookingDetail.getEnrichedAttributes().getTransactionLocationInfoList() != null) {

        }
    }

    private void populateBookingParties() {
        if (this.bookingDetail.getEnrichedAttributes() != null && this.bookingDetail.getEnrichedAttributes().getTransactionPartyList() != null) {
            this.bookingPartyList = this.bookingDetail.getEnrichedAttributes().getTransactionPartyList().stream()
                                    .filter(Objects::nonNull)
                                    .map(transactionParty -> getBookingFeedPaty(transactionParty, bookingDetail.getUniqueVersionId()))
                                    .filter(Objects::nonNull)
                                    .collect(Collectors.toList());
        }
    }

    private BookingParty getBookingFeedPaty(TransactionParty transactionParty, long versionId) {
        Country country = transactionParty.getAddress() != null ? transactionParty.getAddress().getCountry();
        return BookingParty.builder()
                .versionId(versionId)
                .partyType(transactionParty.getPartyRole())
                .inttraCompanyId(transactionParty.getPartyINTTRACompanyId())
                .name(transactionParty.getPartyName())
                .scac(transactionParty.getPartyScac())
                .cityname(transactionParty.getAddress() != null ? transactionParty.getAddress().getCity() : null)
                .subdivision(transactionParty.getAddress() != null ? transactionParty.getAddress().getState() : null)
                .countryName(country != null ? country.getCountryName() : null)
                .build();
    }

    private void populateBookingVersion() {

        TransportLeg firstMainCarriageLeg = CollectionSupport.firstOrNull(fetchMainCarriages(), Function.identity());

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
                .totalContainerCount(bookingDetail.getPayload().calcEquipment().size())
                .hazmatFlag(bookingDetail.getPayload().calcPackageDetails().stream().anyMatch(PackageDetails::hasDangerousGoods))
                .reeferFlag(bookingDetail.getPayload().calcEquipment().stream().anyMatch(equipment -> equipment.getReeferHandling() != null))
                .nonInttraBooking(bookingDetail.isNonInttraBooking())
                .build();
    }

    private String getPartyId(PartyRole partyRole) {
        return getNamedParty(partyRole).map(TransactionParty::getPartyINTTRACompanyId).orElse(null);
    }

    private String getPartyCountryName(PartyRole partyRole) {
        return getNamedParty(partyRole).map(TransactionParty::getAddress).map(Address::getCountry).map(Country::getCountryName).orElse(null);
    }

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
}

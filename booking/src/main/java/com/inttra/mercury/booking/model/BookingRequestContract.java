package com.inttra.mercury.booking.model;

import java.util.List;
import java.util.Optional;

import javax.validation.Valid;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIgnore;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConvertedEnum;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.inttra.mercury.booking.model.request.artifacts.BRProperties;
import com.inttra.mercury.booking.model.request.artifacts.BRTransaction;
import com.inttra.mercury.booking.model.request.artifacts.BRTransactionParty;
import com.inttra.mercury.booking.model.INTTRACommon.Types.BookingRequestStateType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;

import lombok.Data;
import lombok.NoArgsConstructor;

@DynamoDBDocument
@Data
@NoArgsConstructor
public class BookingRequestContract implements Contract {

    @DynamoDBTypeConvertedEnum 
    private BookingRequestStateType bookingState;

    @Valid
    private BRProperties properties;

    @Valid
    private BRTransaction transaction;

    private boolean perContainerReleaseFlag;

    @DynamoDBIgnore
    @JsonIgnore
    public Optional<BRTransactionParty> getSinglePartyOfType(PartyRole pr) {
        return this.transaction.getParties().stream().filter(x -> x.getPartyRole() == pr).findFirst();
    }

    @DynamoDBIgnore
    public String getPartyID(PartyRole pr) {
        return getSinglePartyOfType(pr).map(x -> x.getPartyINTTRACompanyId()).orElse(null);
    }

    @DynamoDBIgnore
    @JsonIgnore
    public String getCarrierId() {
        return getPartyID(PartyRole.Carrier);
    }

    @DynamoDBIgnore
    @JsonIgnore
    public String getShipperId() {
        return getPartyID(PartyRole.Shipper);
    }

    @DynamoDBIgnore
    @JsonIgnore
    public String getForwarderId() {
        return getPartyID(PartyRole.Forwarder);
    }

    @DynamoDBIgnore
    @JsonIgnore
    public String getBookerId() {
        return getPartyID(PartyRole.Booker);
    }

    @Override
    @DynamoDBIgnore
    @JsonIgnore
    public Party getCarrier() {
        Optional<BRTransactionParty> party = getSinglePartyOfType(PartyRole.Carrier);
        if (party.isPresent()) {
            return party.get();
        }
        return null;
    }

    @Override
    @DynamoDBIgnore
    @JsonIgnore
    public String getBookingId() {
        return this.properties.getBookingId();
    }

    @Override
    @DynamoDBIgnore
    @JsonIgnore
    public void setBookingId(String bookingId) {
        if (properties == null) {
            this.properties = new BRProperties();
        }
        this.properties.setBookingId(bookingId);
    }

    @DynamoDBIgnore
    @JsonIgnore
    public Party getBooker() {
        Optional<BRTransactionParty> party = getSinglePartyOfType(PartyRole.Booker);
        if (party.isPresent()) {
            return party.get();
        }
        return null;
    }

    @Override
    @DynamoDBIgnore
    @JsonIgnore
    public BookingState getBookingStateValue() {
        return this.getBookingState().getValue();
    }

    @Override
    @DynamoDBIgnore
    @JsonIgnore
    public String getCarrierReferenceNumber() {
        return this.properties.getCarrierReferenceNumber();
    }

    @Override
    @DynamoDBIgnore
    @JsonIgnore
    public String getShipmentId() {
        return this.properties.getShipmentId();
    }

    @DynamoDBIgnore
    @JsonIgnore
    public List<BRTransactionParty> getPartyList()
    {
        return this.transaction.getParties();
    }

    @DynamoDBIgnore
    @JsonIgnore
    public Party getParty(PartyRole partyRole) {
        Optional<BRTransactionParty> party = getSinglePartyOfType(partyRole);
        if (party.isPresent()) {
            return party.get();
        }
        return null;
    }
}

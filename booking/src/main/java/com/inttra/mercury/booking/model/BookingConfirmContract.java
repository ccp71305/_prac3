package com.inttra.mercury.booking.model;

import java.util.Optional;

import javax.validation.Valid;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIgnore;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConvertedEnum;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.inttra.mercury.booking.model.confirmation.artifacts.BCProperties;
import com.inttra.mercury.booking.model.confirmation.artifacts.BCTransaction;
import com.inttra.mercury.booking.model.confirmation.artifacts.BCTransactionParty;
import com.inttra.mercury.booking.model.INTTRACommon.Types.BookingConfirmationStateType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;

import com.inttra.mercury.booking.model.request.artifacts.BRTransactionParty;
import lombok.Data;
import lombok.NoArgsConstructor;

@DynamoDBDocument
@Data
@NoArgsConstructor
public class BookingConfirmContract implements Contract {

    @DynamoDBTypeConvertedEnum private BookingConfirmationStateType bookingState;

    @Valid
    private BCProperties properties;

    @Valid
    private BCTransaction transaction;

    @DynamoDBIgnore
    public Optional<BCTransactionParty> getSinglePartyOfType(PartyRole pr) {
        return transaction.getParties().stream().filter(x -> x.getPartyRole() == pr).findFirst();
    }

    @DynamoDBIgnore
    public String getPartyID(PartyRole pr) {
        return getSinglePartyOfType(pr).map(x -> x.getPartyINTTRACompanyId()).orElse(null);
    }

    @Override
    public String getCarrierId() {
        return getPartyID(PartyRole.Carrier);
    }

    @Override
    public String getShipperId() {
        return getPartyID(PartyRole.Shipper);
    }

    @Override
    public String getForwarderId() {
        return getPartyID(PartyRole.Forwarder);
    }

    @Override
    public String getBookerId() {
        return getPartyID(PartyRole.Booker);
    }

    @Override
    public Party getCarrier() {
        Optional<BCTransactionParty> party = getSinglePartyOfType(PartyRole.Carrier);
        if (party.isPresent()) {
            return party.get();
        }
        return null;
    }

    @Override
    public String getBookingId() {
    	if (properties != null) {
    		return properties.getBookingId();
    	}
    	else {
    		return null;
    	}
    }

    @Override
    public void setBookingId(String bookingId) {
    	if (properties != null) {
    		this.properties.setBookingId(bookingId);
    	}
    }

    public Party getBooker() {
        Optional<BCTransactionParty> party = getSinglePartyOfType(PartyRole.Booker);
        if (party.isPresent()) {
            return party.get();
        }
        return null;
    }

    @Override
    public BookingState getBookingStateValue() {
    	if (bookingState != null) {
    		return bookingState.getValue();
    	}
    	else {
    		return null;
    	}
    }

    @Override
    public String getCarrierReferenceNumber() {
    	if (properties != null) {
    		return getProperties().getCarrierReferenceNumber();
    	}
    	else {
    		return null;
    	}
    }

    @Override
    public String getShipmentId() {
    	if (properties != null) {
    		return getProperties().getShipmentId();
    	}
    	else {
    		return null;
    	}
    }

    @DynamoDBIgnore
    @JsonIgnore
    public Party getParty(PartyRole partyRole) {
        Optional<BCTransactionParty> party = getSinglePartyOfType(partyRole);
        if (party.isPresent()) {
            return party.get();
        }
        return null;
    }
}

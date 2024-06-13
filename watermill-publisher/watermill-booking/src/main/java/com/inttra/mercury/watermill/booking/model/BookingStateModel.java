package com.inttra.mercury.watermill.booking.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Channel;
import com.inttra.mercury.booking.model.Common.Artifacts.Contact;
import com.inttra.mercury.booking.model.Common.Artifacts.Date;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.model.Party;

import jakarta.validation.Valid;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class BookingStateModel implements Contract {

    @JsonProperty
    @Valid
    private BookingState bookingState;

    @JsonProperty
    @Valid
    private String inttraReference;


    @Override
    public String getCarrierId() {
        return null;
    }

    @Override
    public String getShipperId() {
        return null;
    }

    @Override
    public String getForwarderId() {
        return null;
    }

    @Override
    public String getBookerId() {
        return null;
    }

    @Override
    public Party getCarrier() {
        return null;
    }

    @Override
    public String getInttraReference() {
        return this.inttraReference;
    }

    @Override
    public void setInttraReference(String inttraReference) {
        this.inttraReference=inttraReference;

    }

    @Override
    public BookingState getBookingStateValue() {
        return this.bookingState;
    }
    @Override
    public String getCarrierReferenceNumber() {
        return null;
    }

    @Override
    public String getShipmentId() {
        return null;
    }

    @Override
    public Party getBooker() {
        return null;
    }

    @Override
    public Party getParty(PartyRole partyRole) {
        return null;
    }

    @Override
    public List<? extends Party> getParties() {
        return null;
    }

    @Override
    public List<TransactionParty> getTransactionParties() {
        return null;
    }

    @Override
    public List<Location> getTransactionLocations() {
        return null;
    }

    @Override
    public Contact getTransactionContact() {
        return null;
    }

    @Override
    public Date getCreationDate() {
        return null;
    }

    @Override
    public void setCreationDate(Date date) {

    }

    @Override
    public Date getMessageDate() {
        return null;
    }

    @Override
    public void setMessageDate(Date date) {

    }

    @Override
    public String getPayloadID() {
        return null;
    }

    @Override
    public void setPayloadID(String s) {

    }

    @Override
    public String getGlobalId() {
        return null;
    }

    @Override
    public void setGlobalId(String s) {

    }

    @Override
    public List<String> getGeneralComments() {
        return null;
    }

    @Override
    public void setGeneralComments(List<String> list) {

    }

    @Override
    public Channel getChannel() {
        return null;
    }

    @Override
    public void setChannel(Channel channel) {

    }
}

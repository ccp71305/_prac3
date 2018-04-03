package com.inttra.mercury.booking.model;

import com.inttra.mercury.booking.model.Common.Artifacts.Contact;
import com.inttra.mercury.booking.model.Common.Artifacts.Date;
import com.inttra.mercury.booking.model.Common.Artifacts.Equipment;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionReference;
import com.inttra.mercury.booking.model.Common.Artifacts.TransportLeg;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.CargoLine;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import javax.validation.Valid;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIgnore;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.http.MethodNotSupportedException;

@Data
@DynamoDBDocument
@AllArgsConstructor
@NoArgsConstructor
public class CancelMessage implements Contract {

    @JsonProperty
    private String bookingState;

    @JsonProperty
    private String senderID;

    @JsonProperty
    private String payloadID;

    @JsonProperty
    @Valid
    private Date messageDate;

    @JsonProperty
    @Valid
    private Date creationDate;

    @JsonProperty
    private String inttraReference;

    @JsonProperty
    private String shipmentId;

    @JsonProperty
    private String contractVersion;

    @JsonProperty
    @Valid
    private Contact transactionContact;

    @JsonProperty
    @Valid
    private List<String> generalComments = new ArrayList<String>();

    @JsonProperty
    @Valid
    private List<TransactionParty> parties = new ArrayList<TransactionParty>();


    @JsonIgnore
    @DynamoDBIgnore
    private TransactionParty getSingleParty(PartyRole partyRole){
        return this.parties.stream()
            .filter(party -> party.getPartyRole().equals(partyRole))
            .findFirst()
            .orElse(null);
    }

    public void addParty(TransactionParty party){
        if(this.parties == null){
            this.parties = new ArrayList<TransactionParty>();
        }
        this.parties.add(party);
    }





    @Override
    @JsonIgnore
    @DynamoDBIgnore
    public String getCarrierId() {
        TransactionParty party = getSingleParty(PartyRole.Carrier);
        if(party != null){
            return party.getPartyId();
        }
        return null;

    }

    @Override
    @JsonIgnore
    @DynamoDBIgnore
    public String getShipperId() {
        TransactionParty party = getSingleParty(PartyRole.Shipper);
        if(party != null){
            return party.getPartyId();
        }
        return null;
    }

    @Override
    @JsonIgnore
    @DynamoDBIgnore
    public String getForwarderId() {
        TransactionParty party = getSingleParty(PartyRole.Forwarder);
        if(party != null){
            return party.getPartyId();
        }
        return null;
    }

    @Override
    @JsonIgnore
    @DynamoDBIgnore
    public String getBookerId() {
        TransactionParty party = getSingleParty(PartyRole.Booker);
        if(party != null){
            return party.getPartyId();
        }
        return null;
    }

    @Override
    @JsonIgnore
    @DynamoDBIgnore
    public Party getCarrier() {
        return getSingleParty(PartyRole.Carrier);
    }

    @Override
    @JsonIgnore
    @DynamoDBIgnore
    public BookingState getBookingStateValue() {
        return Arrays.stream(BookingState.values())
            .filter(value -> value.toString().equalsIgnoreCase(this.bookingState))
            .findFirst()
            .orElse(null);
    }

    @Override
    @JsonIgnore
    @DynamoDBIgnore
    public String getCarrierReferenceNumber() {
        return null;
    }

    @Override
    @JsonIgnore
    @DynamoDBIgnore
    public Party getBooker() {
        return getSingleParty(PartyRole.Booker);
    }

    @Override
    @JsonIgnore
    @DynamoDBIgnore
    public Party getParty(PartyRole partyRole) {
        return  getSingleParty(partyRole);
    }

    @Override
    @JsonIgnore
    @DynamoDBIgnore
    public List<TransactionParty> getTransactionParties() {
        return this.parties;
    }

    @Override
    public List<Location> getTransactionLocations() {
        return null;
    }

    public void addGeneralComment(String comment) {
        if (this.generalComments == null) {
            this.generalComments = new ArrayList<String>();
        }
        this.generalComments.add(comment);
    }
    
    @Override
    @JsonIgnore
    @DynamoDBIgnore
    public List<TransactionReference> calcTransactionReferences() {
    	return Collections.emptyList();
    }
    
    @Override
    @JsonIgnore
    @DynamoDBIgnore
    public List<TransportLeg> calcTrasnportLegs() {
    	return Collections.emptyList();
    }


    @Override
    @JsonIgnore
    @DynamoDBIgnore
    public List<CargoLine> getCargoLines() { return Collections.emptyList(); }

    @DynamoDBIgnore
    @JsonIgnore
    @Override
    public List<Equipment> getEquipments() throws MethodNotSupportedException {
        throw new MethodNotSupportedException("Equipment Not Supported");
    }
}

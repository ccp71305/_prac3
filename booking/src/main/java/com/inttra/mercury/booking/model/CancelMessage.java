package com.inttra.mercury.booking.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIgnore;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.inttra.mercury.booking.model.Common.Artifacts.Contact;
import com.inttra.mercury.booking.model.Common.Artifacts.Date;
import com.inttra.mercury.booking.model.Common.Artifacts.Error;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.CargoLine;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.Valid;
import javax.validation.constraints.Min;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Data
@DynamoDBDocument
@AllArgsConstructor
@NoArgsConstructor
public class CancelMessage implements Contract {

    @JsonProperty
    private final BookingState bookingState = BookingState.CANCEL;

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

    @Min(0)
    private List<Error> errors;


    @JsonIgnore
    @DynamoDBIgnore
    private TransactionParty getSingleParty(PartyRole partyRole){
        return this.parties.stream()
            .filter(party -> party.calcPartyRole().equals(partyRole))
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
        return bookingState;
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

    @JsonIgnore
    public void addTransactionParty(TransactionParty transactionParty) {
        if (this.parties == null) {
            this.parties = new ArrayList<>();
        }
        this.parties.add(transactionParty);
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
    public List<CargoLine> getCargoLines() { return Collections.emptyList(); }

    public Date getCreationDate() {
        if (creationDate == null) {
            return new Date(LocalDateTime.now());
        } else {
            return creationDate;
        }
    }

    @Override
    @JsonIgnore
    @DynamoDBIgnore
    public List<Error> getErrors(){
        return errors;
    }

    @Override
    @JsonIgnore
    @DynamoDBIgnore
    public void setErrors(List<Error> errors){
        this.errors = errors;
    }

}

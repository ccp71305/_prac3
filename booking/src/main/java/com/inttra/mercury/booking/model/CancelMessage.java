package com.inttra.mercury.booking.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIgnore;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConvertedEnum;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.inttra.mercury.booking.model.Common.Artifacts.Contact;
import com.inttra.mercury.booking.model.Common.Artifacts.Date;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Common.Types.DateFormat;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.util.StringListPattern;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.Valid;
import javax.validation.constraints.Size;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@DynamoDBDocument
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class CancelMessage implements Contract {

    @JsonIgnore
    public static final String ERROR_999990 = "999990";

    @JsonProperty
    private final BookingState bookingState = BookingState.CANCEL;

    @JsonProperty
    private String senderID;

    @JsonProperty
    private String payloadID;

    @JsonProperty
    @DynamoDBTypeConvertedEnum
    @ApiModelProperty(readOnly = true, value ="Submitted channel")
    private Channel channel;

    @JsonProperty
    @Valid
    private Date messageDate;

    @JsonProperty
    @Valid
    private Date creationDate;

    @JsonProperty
    private String inttraReference;

    @JsonProperty
    @Size(max = 35, message = ERROR_999990)
    private String shipmentId;

    @JsonProperty
    private String contractVersion;

    @JsonProperty
    @Valid
    private Contact transactionContact;

    @JsonProperty
    @Valid
    @StringListPattern(max = 1024 , message = ERROR_999990)
    private List<String> generalComments = new ArrayList<String>();

    @JsonProperty
    @Valid
    private List<TransactionParty> parties = new ArrayList<TransactionParty>();

    @JsonProperty
    private String carrierReferenceNumber;
    
    @JsonProperty
    private String globalId;

    @JsonIgnore
    @DynamoDBIgnore
    public TransactionParty getSingleParty(PartyRole partyRole){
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

    public Date getCreationDate() {
        if (creationDate == null) {
            return new Date(DateFormat.CCYYMMDDHHMM.toString(LocalDateTime.now()),
                    DateFormat.CCYYMMDDHHMM);
        } else {
            return creationDate;
        }
    }
    @JsonProperty
    @DynamoDBIgnore
    List<TransactionParty> refinedParties = this.parties;
}

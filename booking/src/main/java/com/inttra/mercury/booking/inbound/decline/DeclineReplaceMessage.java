package com.inttra.mercury.booking.inbound.decline;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIgnore;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConvertedEnum;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.inttra.mercury.booking.inbound.confirmation.artifacts.Split;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Common.Artifacts.Contact;
import com.inttra.mercury.booking.model.Common.Artifacts.Date;
import com.inttra.mercury.booking.model.Common.Artifacts.Error;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionReference;
import com.inttra.mercury.booking.model.Common.Artifacts.TransportLeg;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.CargoLine;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.model.Party;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import javax.validation.Valid;

import com.inttra.mercury.booking.util.StringListPattern;
import lombok.Data;
import lombok.NoArgsConstructor;

@DynamoDBDocument
@Data
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class DeclineReplaceMessage implements Contract {
    @JsonIgnore
    public static final String ERROR_999990 = "999990";

    @DynamoDBTypeConvertedEnum
    @JsonProperty
    @Valid
    private BookingState bookingState;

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
    @Valid
    private List<TransactionParty> parties = new ArrayList<>();

    @JsonProperty
    private String carrierReferenceNumber;

    @Valid
    @JsonProperty
    private Contact transactionContact;

    @Valid
    @StringListPattern(max = 1024 , message = ERROR_999990)
    private List<String> generalComments = new ArrayList<>();
    
    @Valid
    @JsonProperty
    private boolean split;

    @Valid
    @JsonProperty
    private Split splitDetails;

  @JsonIgnore
  @DynamoDBIgnore
  private TransactionParty getSingleParty(PartyRole partyRole) {
    return this.parties
        .stream()
        .filter(party -> party.calcPartyRole().equals(partyRole))
        .findFirst()
        .orElse(null);
  }

    @DynamoDBIgnore
    @JsonIgnore
    public BookingState getBookingStateValue() {
        if (bookingState != null) {
            return bookingState;
        } else {
            return null;
        }
    }

  @Override
  @JsonIgnore
  @DynamoDBIgnore
  public String getCarrierId() {
    TransactionParty party = getSingleParty(PartyRole.Carrier);
    if (party != null) {
      return party.getPartyId();
    }
    return null;
  }

  @Override
  @JsonIgnore
  @DynamoDBIgnore
  public String getShipperId() {
    return null;
  }

  @Override
  @JsonIgnore
  @DynamoDBIgnore
  public String getForwarderId() {
    return null;
  }

  @Override
  @JsonIgnore
  @DynamoDBIgnore
  public String getBookerId() {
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
  public String getCarrierReferenceNumber() {
    return this.carrierReferenceNumber;
  }

  @Override
  @JsonIgnore
  @DynamoDBIgnore
  public Party getBooker() {
    return null;
  }

  @Override
  @JsonIgnore
  @DynamoDBIgnore
  public Party getParty(PartyRole partyRole) {
    return getSingleParty(partyRole);
  }

  @Override
  @JsonIgnore
  @DynamoDBIgnore
  public List<TransactionParty> getTransactionParties() {
    return this.parties;
  }

  @JsonIgnore
  public void addTransactionParty(TransactionParty transactionParty) {
    if (this.parties == null) {
        this.parties = new ArrayList<>();
    }
        this.parties.add(transactionParty);
    }

  @Override
  public List<Location> getTransactionLocations() {
    return null;
  }

  @Override
  public String getShipmentId() {
    return null;
  }

  @Override
  public List<TransactionReference> calcTransactionReferences() {
    return Collections.emptyList();
  }

  @Override
  public List<TransportLeg> calcTrasnportLegs() {
    return Collections.emptyList();
  }

  @Override
  @JsonIgnore
  @DynamoDBIgnore
  public List<CargoLine> getCargoLines() { return Collections.emptyList(); }

  @Override
  public boolean isSplit() {
  	return split;
  }

  @Override
  @JsonIgnore
  @DynamoDBIgnore
  public List<Error> getErrors(){
      return Collections.emptyList();
  }

  @Override
  @JsonIgnore
  @DynamoDBIgnore
  public void setErrors(List<Error> errors){
      //do nothing as there is not errors in this contract
  }

}

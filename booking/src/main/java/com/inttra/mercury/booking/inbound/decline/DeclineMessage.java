package com.inttra.mercury.booking.inbound.decline;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIgnore;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConvertedEnum;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Common.Artifacts.Contact;
import com.inttra.mercury.booking.model.Common.Artifacts.Date;
import com.inttra.mercury.booking.model.Common.Artifacts.Equipment;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionReference;
import com.inttra.mercury.booking.model.Common.Artifacts.TransportLeg;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.CargoLine;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Types.BookingConfirmationStateType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.model.Party;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import javax.validation.Valid;
import lombok.Data;
import lombok.NoArgsConstructor;

@DynamoDBDocument
@Data
@NoArgsConstructor
public class DeclineMessage implements Contract {

    @DynamoDBTypeConvertedEnum
    @JsonProperty
    @Valid
    private BookingConfirmationStateType bookingState;

    @JsonProperty
    private String senderID;

    @JsonProperty
    private String payloadID;

    @JsonProperty
    private Date messageDate;

    @JsonProperty
    private Date creationDate;

    @JsonProperty
    private String inttraReference;

    @JsonProperty
    @Valid
    private List<TransactionParty> parties = new ArrayList<TransactionParty>();

    @JsonProperty
    private String carrierReferenceNumber;

    @Valid
    @JsonProperty
    private Contact transactionContact;

    @JsonProperty
    @Valid
    private List<String> carrierComments = new ArrayList<String>();

    @JsonProperty
    private Boolean splitIndicator;

    @JsonProperty
    private String splitParentInttraReference;

    @JsonProperty
    private String splitReason;

    @JsonProperty
    private String splitDescription;

    @JsonProperty
    private String splitSpecifics;

  @JsonIgnore
  @DynamoDBIgnore
  private TransactionParty getSingleParty(PartyRole partyRole) {
    return this.parties
        .stream()
        .filter(party -> party.getPartyRole().equals(partyRole))
        .findFirst()
        .orElse(null);
  }

  @DynamoDBIgnore
  @JsonIgnore
  public BookingState getBookingStateValue() {
    if (bookingState != null) {
      return bookingState.getValue();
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

  @Override
  public List<Location> getTransactionLocations() {
    return null;
  }

  @Override
  public String getShipmentId() {
    return null;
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
  public List<CargoLine> getCargoLines() {
    return Collections.emptyList();
  }

  @DynamoDBIgnore
  @JsonIgnore
  @Override
  public List<Equipment> getEquipments(){
        return Collections.emptyList();
    }

}

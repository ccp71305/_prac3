package com.inttra.mercury.booking.inbound.decline;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIgnore;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConvertedEnum;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.inttra.mercury.booking.inbound.confirmation.artifacts.BCReference;
import com.inttra.mercury.booking.inbound.confirmation.artifacts.Split;
import com.inttra.mercury.booking.inbound.confirmation.types.BCReferenceType;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Channel;
import com.inttra.mercury.booking.model.Common.Artifacts.Contact;
import com.inttra.mercury.booking.model.Common.Artifacts.Date;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionReference;
import com.inttra.mercury.booking.model.Common.Artifacts.TransportLeg;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.model.Party;
import com.inttra.mercury.booking.util.StringListPattern;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.Valid;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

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

    /**
     * Hack to send shipment ID outbound in Decline Replace messages
     * Should not be part of incoming contract as carrier will never send. 
     */
    @DynamoDBIgnore
    @JsonProperty
    private String shipmentId;

    @Valid
    @JsonProperty
    private String globalId;

    @Valid
    @JsonProperty
    private List<BCReference> references = new ArrayList<>();
    
    @JsonIgnore
    @DynamoDBIgnore
    public TransactionParty getSingleParty(PartyRole partyRole) {
        return this.parties
                .stream()
                .filter(party -> party.calcPartyRole().equals(partyRole))
                .findFirst()
                .orElse(null);
    }

    @DynamoDBIgnore
    @JsonIgnore
    @Override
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
      Optional<TransactionParty> party = getSinglePartyOfType(PartyRole.Booker);
      return party.orElse(null);
  }

    @DynamoDBIgnore
    @JsonIgnore
    public Optional<TransactionParty> getSinglePartyOfType(PartyRole pr) {
        return this.parties.stream().filter(x -> x.calcPartyRole() == pr).findFirst();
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
      if (references != null) {
          return references.stream()
                  .filter(x -> x.getReferenceType() == BCReferenceType.ShipmentID)
                  .findFirst()
                  .map(BCReference::getReferenceValue)
                  .orElse(null);
      }
      return null;
  }

  @Override
  public List<TransactionReference> calcTransactionReferences() {
      return Optional.ofNullable(references)
          .orElse(Collections.emptyList())
          .stream()
          .collect(Collectors.toList());
  }

  @Override
  public List<TransportLeg> calcTrasnportLegs() {
    return Collections.emptyList();
  }

  @Override
  public boolean isSplit() {
  	return split;
  }

  public void addReference(BCReference reference) {
      if (this.references == null) {
        this.references = new ArrayList<BCReference>();
      }
      this.references.add(reference);
  }

  @JsonProperty
  @DynamoDBIgnore
  List<TransactionParty> refinedParties = this.parties;
}

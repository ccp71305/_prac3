package com.inttra.mercury.booking.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIgnore;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.inttra.mercury.booking.model.Common.Artifacts.Contact;
import com.inttra.mercury.booking.model.Common.Artifacts.Date;
import com.inttra.mercury.booking.model.Common.Types.DateFormat;
import com.inttra.mercury.booking.model.Common.Types.VolumeType;
import com.inttra.mercury.booking.model.Common.Types.WeightType;
import com.inttra.mercury.booking.model.INTTRABookingRequest.Artifacts.*;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.*;
import com.inttra.mercury.booking.model.INTTRACommon.Types.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Data
@NoArgsConstructor
public class BookingRequestContract implements Contract {

private BRProperties brProperties;

private BRTransaction brTransaction;


  @DynamoDBIgnore
  public Optional<BRTransactionParty> getSinglePartyOfType(PartyRole pr) {
    return  this.brTransaction.getParties().stream().filter(x -> x.getPartyRole() == pr).findFirst();
  }

  @DynamoDBIgnore
  public String getPartyID(PartyRole pr) {
    return getSinglePartyOfType(pr)
        .map(x -> x.getPartyINTTRACompanyId())
        .orElse(null);
  }

  @DynamoDBIgnore
  @JsonIgnore
  public String getCarrierId() {
    return getPartyID(PartyRole.Carrier);
  }

  @DynamoDBIgnore
  public String getShipperId() {
    return getPartyID(PartyRole.Shipper);
  }

  @DynamoDBIgnore
  public String getForwarderId() {
    return getPartyID(PartyRole.Forwarder);
  }

  @DynamoDBIgnore
  public String getBookerId() {
    return getPartyID(PartyRole.Booker);
  }

  @Override
  public Party getCarrier() {
    Optional<BRTransactionParty> party = getSinglePartyOfType(PartyRole.Carrier);
    if (party.isPresent()) {
      return party.get();
    }
    return null;
  }

  @Override
  public String getBookingId() {
    return this.brProperties.getBookingId();
  }

  public Party getBooker(){
    Optional<BRTransactionParty> party = getSinglePartyOfType(PartyRole.Booker);
    if (party.isPresent()) {
      return party.get();
    }
    return null;
  }

  @Override
  public BookingState getBookingStateValue() {
    return this.brProperties.getBookingState().getValue();
  }

  @Override
  public String getCarrierReferenceNumber() {
    return this.brProperties.getCarrierReferenceNumber();
  }

  @Override
  public String getShipmentId() {
    return this.brProperties.getShipmentId();
  }

  @Override
  public void setBookingId(String bookingId) {
    this.brProperties.setBookingId(bookingId);
  }
}

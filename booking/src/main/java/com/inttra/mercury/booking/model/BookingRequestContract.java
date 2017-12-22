package com.inttra.mercury.booking.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIgnore;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.inttra.mercury.booking.model.INTTRABookingRequest.Artifacts.BRProperties;
import com.inttra.mercury.booking.model.INTTRABookingRequest.Artifacts.BRTransaction;
import com.inttra.mercury.booking.model.INTTRABookingRequest.Artifacts.BRTransactionParty;
import com.inttra.mercury.booking.model.INTTRACommon.Types.BookingRequestStateType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Optional;

@Data
@NoArgsConstructor
public class BookingRequestContract implements Contract {

  private BookingRequestStateType bookingState;

  private BRProperties brProperties;

  private BRTransaction brTransaction;

  @DynamoDBIgnore
  public Optional<BRTransactionParty> getSinglePartyOfType(PartyRole pr) {
    return this.brTransaction.getParties().stream().filter(x -> x.getPartyRole() == pr).findFirst();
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

  public Party getBooker() {
    Optional<BRTransactionParty> party = getSinglePartyOfType(PartyRole.Booker);
    if (party.isPresent()) {
      return party.get();
    }
    return null;
  }

  @Override
  public BookingState getBookingStateValue() {
    return this.getBookingState().getValue();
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
    if(brProperties == null){
      this.brProperties = new BRProperties();
    }
    this.brProperties.setBookingId(bookingId);
  }
}

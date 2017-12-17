package com.inttra.mercury.booking.validation;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.INTTRABookingRequest.Artifacts.BRTransactionParty;
import com.inttra.mercury.booking.model.INTTRABookingRequest.Types.BRTransactionPartyRole;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.model.Party;
import com.inttra.mercury.booking.service.BookingService;

public class ValidationContext {

  private BookingService bookingService;

  private Principal actor;

  private Booking booking;

  private List<Party> resolvedParties = new ArrayList<Party>();

  public ValidationContext(
      BookingService bookingService,
      Principal actor,
      Booking booking,
      List<Party> resolvedParties) {
    this.bookingService = bookingService;
    this.actor = actor;
    this.booking = booking;
    this.resolvedParties = resolvedParties;
  }

  public BookingService getBookingService() {
    return bookingService;
  }

  public Principal getActor() {
    return actor;
  }

  public Booking getBooking() {
    return booking;
  }

  public Optional<Party> getSingleResolvedPartyOfType(PartyRole pr) {
    return resolvedParties.stream().filter(x -> x.getPartyRole() == pr).findFirst();
  }

  public Party getCarrier() {
    return getSingleResolvedPartyOfType(PartyRole.Carrier).orElse(null);
  }

  public Party getSubmitter() {
    return getSingleResolvedPartyOfType(PartyRole.Booker).orElse(null);
  }
}

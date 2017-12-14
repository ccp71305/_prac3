package com.inttra.mercury.booking.validation;

import java.security.Principal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Party;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRoleType;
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

  public Optional<Party> getSingleResolvedPartyOfType(PartyRoleType pr) {
    return resolvedParties.stream().filter(x -> x.getRole() == pr).findFirst();
  }

  public Party getCarrier() {
    return getSingleResolvedPartyOfType(PartyRoleType.CARRIER).orElse(null);
  }

  public Party getSubmitter() {
    return getSingleResolvedPartyOfType(PartyRoleType.SUBMITTER).orElse(null);
  }
}

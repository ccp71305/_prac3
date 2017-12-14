package com.inttra.mercury.booking.validation;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import javax.inject.Inject;

import com.inttra.mercury.booking.dao.BookingDao;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.util.MessageSupport;

public class SubmitterValidations {

  private static final MessageSupport messages = new MessageSupport("SubmitterValidations");

  private BookingDao bookingDao;

  @Inject
  public SubmitterValidations(BookingDao bookingDao) {
    this.bookingDao = bookingDao;
  }

  public List<ValidationError> carrierReferenceNumberMustMatch(
      Input input, ValidationContext context) {

    List<ValidationError> errors = new ArrayList<ValidationError>();

    Booking booking = context.getBooking();

    String inputCarrierReferenceNumber = input.getCarrierReferenceNumber();
    String bookingCarrierReferenceNumber = booking.getCarrierReferenceNumber();

    if (inputCarrierReferenceNumber == null && bookingCarrierReferenceNumber == null) {
      // ok
    } else if (inputCarrierReferenceNumber != null
        && bookingCarrierReferenceNumber != null
        && inputCarrierReferenceNumber.equals(bookingCarrierReferenceNumber)) {
      // ok
    } else {
      errors.add(
          new ValidationError(
              "SV-1",
              messages.resolveMessage(
                  "SV-1", MessageSupport.newELContext("input", input, "context", context))));
    }

    return errors;
  }

  public List<ValidationError> carrierReferenceNumberMustBeUnique(
      Input input, ValidationContext context) throws Exception {

    List<ValidationError> errors = new ArrayList<ValidationError>();

    if (input.getCarrierReferenceNumber() != null) {
      List<Booking> bookings =
          bookingDao.findByCarrierIdAndCarrierReferenceNumber(
              context.getCarrier().getPartyId(), input.getCarrierReferenceNumber());
      if (bookings != null && bookings.size() > 0) {
        if (bookings
                .stream()
                .filter(x -> x.getState().isActive())
                .collect(Collectors.toList())
                .size()
            > 0) {
          errors.add(
              new ValidationError(
                  "SV-2",
                  messages.resolveMessage(
                      "SV-2", MessageSupport.newELContext("input", input, "context", context))));
        }
      }
    }

    return errors;
  }
}

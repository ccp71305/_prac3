package com.inttra.mercury.booking.validation;

import java.util.ArrayList;
import java.util.List;

import javax.inject.Singleton;

import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.util.MessageSupport;

@Singleton
public class CarrierValidations {

  private static final MessageSupport messages = new MessageSupport("CarrierValidations");

  public List<ValidationError> bookingMustExist(BookingRequestContract input, ValidationContext validationContext) {
    List<ValidationError> errors = new ArrayList<ValidationError>();
    if (validationContext.getBooking() == null) {
      if (input.getCarrierReferenceNumber() != null) {
        errors.add(
            new ValidationError(
                "CV-1",
                messages.resolveMessage(
                    "",
                    MessageSupport.newELContext("input", input, "context", validationContext))));
      } else if (input.getBookingId() != null) {
        errors.add(
            new ValidationError(
                "CV-2",
                messages.resolveMessage(
                    "",
                    MessageSupport.newELContext("input", input, "context", validationContext))));
      }
    }
    return errors;
  }

  public List<ValidationError> bookingMustNotExist(
		  BookingRequestContract input, ValidationContext validationContext) {
    List<ValidationError> errors = new ArrayList<ValidationError>();
    if (validationContext.getBooking() != null) {
      errors.add(
          new ValidationError(
              "CV-3",
              messages.resolveMessage(
                  "", MessageSupport.newELContext("input", input, "context", validationContext))));
    }
    return errors;
  }
}

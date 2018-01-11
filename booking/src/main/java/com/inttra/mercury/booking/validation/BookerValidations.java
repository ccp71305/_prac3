package com.inttra.mercury.booking.validation;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import javax.inject.Inject;

import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.service.BookingLocator;
import com.inttra.mercury.booking.util.MessageSupport;

public class BookerValidations {

    private static final MessageSupport messages = new MessageSupport("BookerValidations");

    private BookingLocator bookingLocator;

    @Inject
    public BookerValidations(BookingLocator bookingLocator) {
        this.bookingLocator = bookingLocator;
    }

    public List<ValidationError> carrierReferenceNumberMustMatch(
        Contract contract, ValidationContext context) {

        List<ValidationError> errors = new ArrayList<ValidationError>();

        Booking booking = context.getBooking();

        String inputCarrierReferenceNumber = contract.getCarrierReferenceNumber();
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
                        "SV-1", MessageSupport.newELContext("input", contract, "context", context))));
        }

        return errors;
    }

    public List<ValidationError> carrierReferenceNumberMustBeUnique(
        Contract contract, ValidationContext context) throws Exception {

        List<ValidationError> errors = new ArrayList<ValidationError>();

        if (contract.getCarrierReferenceNumber() != null) {
            List<Booking> bookings =
                bookingLocator.findByCarrierIdAndCarrierReferenceNumber(
                    context.getCarrier().getPartyId(), contract.getCarrierReferenceNumber());
            if (bookings != null && bookings.size() > 0) {
                if (bookings
                    .stream()
                    .filter(x -> x.calcState().isActive())
                    .collect(Collectors.toList())
                    .size()
                    > 0) {
                    errors.add(
                        new ValidationError(
                            "SV-2",
                            messages.resolveMessage(
                                "SV-2", MessageSupport.newELContext("input", contract, "context", context))));
                }
            }
        }

        return errors;
    }
}

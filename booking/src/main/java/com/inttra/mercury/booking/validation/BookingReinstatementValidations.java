package com.inttra.mercury.booking.validation;

import com.google.inject.Inject;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.Party;
import com.inttra.mercury.booking.service.BookingLocator;
import com.inttra.mercury.booking.util.MessageSupport;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class BookingReinstatementValidations {

    BookingLocator bookingLocator;

    private static final MessageSupport bookingLocatorMessages = new MessageSupport("BookingLocator");
    static final String ERROR_221001 = "221001";
    static final String ERROR_221104 = "221104";
    static final String ERROR_221105 = "221105";

    @Inject
    public BookingReinstatementValidations(BookingLocator bookingLocator){
        this.bookingLocator = bookingLocator;
    }

    public List<ValidationError> shipmentIdMustBeUnique(
            String shipmentId, Party booker,boolean provided) {
        List<ValidationError> errors = new ArrayList<>();
        if (StringUtils.isNotBlank(shipmentId)) {
            List<Booking> bookings = bookingLocator.findByBookerIdAndShipmentId(booker.getPartyId(),
                    shipmentId);
            if (bookings != null && bookings.size() > 0) {
                List<Booking> activeBookings = bookings.stream()
                        .filter(x -> x.calcState().isActive())
                        .collect(Collectors.toList());
                if(activeBookings != null && activeBookings.size() > 0) {
                    if(provided) {
                        errors.add(ValidationError.builder(bookingLocatorMessages, ERROR_221001).build());
                    }
                    else{
                        errors.add(ValidationError.builder(bookingLocatorMessages, ERROR_221104).invalidFieldValue(shipmentId).build());
                    }
                }
            }
        }
        return errors;
    }


    public List<ValidationError> carrierReferenceNumberMustBeUnique(String carrierBookingNumber, ValidationContext context) {

        List<ValidationError> errors = new ArrayList<>();

        if (StringUtils.isNotEmpty(carrierBookingNumber)) {
            List<Booking> bookings =
                    bookingLocator.findByCarrierIdAndCarrierReferenceNumber(context.getCarrier().getPartyId(),carrierBookingNumber);
            if (bookings != null && bookings.size() > 0) {
                if (bookings
                        .stream()
                        .filter(x -> x.calcState().isActive() &&
                                (x.getCarrierId().equals(context.getCarrier().getPartyId())
                                        && x.getCarrierReferenceNumber().equals(carrierBookingNumber)))
                        .collect(Collectors.toList())
                        .size()
                        > 0) {
                    errors.add(ValidationError.builder(bookingLocatorMessages, ERROR_221105)
                            .invalidFieldValue(carrierBookingNumber).build());
                }
            }
        }

        return errors;
    }

}

package com.inttra.mercury.booking.validation;

import com.google.inject.Inject;
import com.inttra.mercury.booking.model.Booking;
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
    static final String CODE_221005 = "221005";

    @Inject
    public BookingReinstatementValidations(BookingLocator bookingLocator){
        this.bookingLocator = bookingLocator;
    }

    public List<ValidationError> shipmentIdMustBeUnique(
            String shipmentId, Party booker) {
        List<ValidationError> errors = new ArrayList<>();
        if (StringUtils.isNotBlank(shipmentId)) {
            List<Booking> bookings = bookingLocator.findByBookerIdAndShipmentId(booker.getPartyId(),
                    shipmentId);
            if (bookings != null && bookings.size() > 0) {
                List<Booking> activeBookings = bookings.stream()
                        .filter(x -> x.calcState().isActive())
                        .collect(Collectors.toList());
                if(activeBookings != null && activeBookings.size() > 0) {
                    errors.add(ValidationError.builder(bookingLocatorMessages, CODE_221005).identifierValue(shipmentId)
                            .name(booker.getPartyName()).build());
                }
            }
        }
        return errors;
    }

}

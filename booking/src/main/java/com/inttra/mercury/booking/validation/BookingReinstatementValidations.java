package com.inttra.mercury.booking.validation;

import com.google.inject.Inject;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.Party;
import com.inttra.mercury.booking.service.BookingLocator;
import com.inttra.mercury.booking.util.MessageSupport;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
public class BookingReinstatementValidations {

    BookingLocator bookingLocator;

    private static final MessageSupport bookingLocatorMessages = new MessageSupport("BookingLocator");
    static final String ERROR_221001 = "221001";
    static final String ERROR_221104 = "221104";

    @Inject
    public BookingReinstatementValidations(BookingLocator bookingLocator){
        this.bookingLocator = bookingLocator;
    }

    public List<ValidationError> shipmentIdMustBeUnique(
            String shipmentId, Party booker,boolean provided) {
        List<ValidationError> errors = new ArrayList<>();
        if (StringUtils.isNotBlank(shipmentId) && booker != null && booker.getPartyId() != null) {
            List<Booking> bookings = bookingLocator.findByBookerIdAndShipmentId(booker.getPartyId(),
                    shipmentId);
            if (bookings != null && bookings.size() > 0) {
                log.info("Bookings exist for shipmentId {}", shipmentId);
                List<Booking> activeBookings = bookings.stream()
                        .filter(x -> x.calcState().isActive())
                        .collect(Collectors.toList());
                if(activeBookings != null && activeBookings.size() > 0) {
                    log.info("Active Bookings exist for shipmentId {}", shipmentId);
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

}

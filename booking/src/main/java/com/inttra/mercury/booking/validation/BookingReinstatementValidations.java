package com.inttra.mercury.booking.validation;

import com.google.inject.Inject;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingDetail;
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
            String shipmentId, String bookerId, String inttraRef, String originalInttraRef, boolean provided) {
        List<ValidationError> errors = new ArrayList<>();
        if (StringUtils.isNotBlank(shipmentId) && StringUtils.isNotBlank(bookerId)) {
            List<Booking> bookings = bookingLocator.findByBookerIdAndShipmentId(bookerId,
                    shipmentId);
            if (bookings != null && !bookings.isEmpty()) {
                log.info("Bookings exist for shipmentId {}", shipmentId);
                List<Booking> activeBookings = bookings.stream()
                        .filter(x -> x.calcState().isActive())
                        .toList();

                if(!activeBookings.isEmpty()) {
                    boolean isDuplicate = activeBookings.stream().noneMatch(booking -> {
                        String activeBkOriginalInttraRef = booking.getDetails().stream()
                                .map(BookingDetail::getOriginalInttraReferenceNumber)
                                .filter(StringUtils::isNotBlank)
                                .findFirst()
                                .orElse(null);

                        log.info("Active booking originalInttraRef {} and inttraRef {}", activeBkOriginalInttraRef, inttraRef);
                                /**Check if the originalInttraRef of the booking being reinstated  matches the inttraRef of the existing booking 
                                - this means a split of original is being reinstated **/
                        return (StringUtils.isNotBlank(originalInttraRef) && originalInttraRef.equals(booking.getInttraReferenceNumber())) ||
                                /**Check if the inttra ref of the booking being reinstated  matches the originalInttraRef of the existing booking 
                                 - this means the original is being reinstated **/
                                (StringUtils.isNotBlank(activeBkOriginalInttraRef) && inttraRef.equals(activeBkOriginalInttraRef)) ||
                                 /**Check if the originalInttraRef of the booking being reinstated  matches the originalInttraRef
                                 * of the existing booking - this means both bookings are splits of another og booking **/
                                (StringUtils.isNotBlank(activeBkOriginalInttraRef) && StringUtils.isNotBlank(originalInttraRef) 
                                        && activeBkOriginalInttraRef.equals(originalInttraRef));

                    });
                    if(isDuplicate) {
                        log.info("Non-split active Bookings exist for shipmentId {}", shipmentId);
                        if (provided) {
                            errors.add(ValidationError.builder(bookingLocatorMessages, ERROR_221001).build());
                        } else {
                            errors.add(ValidationError.builder(bookingLocatorMessages, ERROR_221104).invalidFieldValue(shipmentId).build());
                        }
                    }
                }
            }
        }
        return errors;
    }

}

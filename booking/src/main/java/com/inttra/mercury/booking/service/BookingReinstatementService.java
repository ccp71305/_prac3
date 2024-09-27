package com.inttra.mercury.booking.service;

import com.google.inject.Inject;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;
import com.inttra.mercury.booking.util.MessageSupport;
import com.inttra.mercury.booking.validation.BookerValidations;
import com.inttra.mercury.booking.validation.BookingReinstatementValidations;
import com.inttra.mercury.booking.validation.ValidationContext;
import com.inttra.mercury.booking.validation.ValidationError;
import jakarta.inject.Singleton;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.util.List;

@Singleton
@Slf4j
public class BookingReinstatementService {

    BookerValidations bookerValidations;
    BookingReinstatementValidations bookingReinstatementValidations;

    @Inject
    public BookingReinstatementService(BookerValidations bookerValidations,BookingReinstatementValidations bookingReinstatementValidations){
        this.bookerValidations = bookerValidations;
        this.bookingReinstatementValidations = bookingReinstatementValidations;
    }


    public void validateIfReinstatement(Contract contract, ValidationContext context, EnrichedAttributes attributes){
        Booking booking = context.getBooking();
        if(booking != null) {
            BookingState fromState = booking.calcState();
            switch (fromState) {
                case DECLINE, CANCEL -> {
                    contract.setReinstated(true);
                    List<ValidationError> errors = bookerValidations.carrierReferenceNumberMustBeUnique(contract, context);
                    errors.addAll(bookingReinstatementValidations.shipmentIdMustBeUnique(contract.getShipmentId(),context.getBooker()));
                    List<BookingDetail> bookingDetails = booking.getDetails();
                    if(bookingDetails.size() > 0) {
                        for (BookingDetail detail : bookingDetails) {
                            if(StringUtils.isNotBlank(detail.getShipmentId())){
                                errors.addAll(bookingReinstatementValidations.shipmentIdMustBeUnique(detail.getShipmentId(),context.getBooker()));
                            }
                        }
                    }
                    if(errors != null && errors.size() > 0) {
                        throw new BookingValidationException("Validation errors in reinstatement from "+fromState+
                                "to "+contract.getBookingStateValue(), context.getValidationErrors(),
                                contract, attributes);
                    }
                }
            }
        }
    }
}

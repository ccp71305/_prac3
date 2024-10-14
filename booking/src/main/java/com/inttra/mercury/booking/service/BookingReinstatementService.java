package com.inttra.mercury.booking.service;

import com.google.inject.Inject;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;
import com.inttra.mercury.booking.util.MetaData;
import com.inttra.mercury.booking.validation.BookingReinstatementValidations;
import com.inttra.mercury.booking.validation.ValidationContext;
import com.inttra.mercury.booking.validation.ValidationError;
import jakarta.inject.Singleton;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.util.Collections;
import java.util.List;

@Singleton
@Slf4j
public class BookingReinstatementService {

    BookingReinstatementValidations bookingReinstatementValidations;

    @Inject
    public BookingReinstatementService(BookingReinstatementValidations bookingReinstatementValidations){
        this.bookingReinstatementValidations = bookingReinstatementValidations;
    }


    public void validateReinstatement(MetaData metaData, Contract contract, ValidationContext context, EnrichedAttributes attributes){
        Booking booking = context.getBooking();
        if(booking != null) {
            BookingState fromState = booking.calcState();
            switch (fromState) {
                case DECLINE, CANCEL -> {
                    contract.setReinstated(true);
                    log.info("---Validating Reinstatement for workflowId---"+Booking.getWorkflowId(metaData));
                    List<ValidationError> errors = bookingReinstatementValidations.shipmentIdMustBeUnique(contract.getShipmentId(), context.getBooker(), true);
                    List<BookingDetail> bookingDetails = booking.getDetails();
                    if(bookingDetails != null && bookingDetails.size() > 0) {
                        Collections.reverse(bookingDetails);
                        String latestCustomerShipmentId = bookingDetails.stream()
                                .filter(detail->(detail.getState()==BookingState.REQUEST || detail.getState()==BookingState.AMEND
                                        || detail.getState()==BookingState.CANCEL) && StringUtils.isNotBlank(detail.getShipmentId())).map(BookingDetail::getShipmentId).findFirst().orElse(null);

                        log.info("Latest shipment Id for workflowId {} is {}", Booking.getWorkflowId(metaData), latestCustomerShipmentId);
                        if(StringUtils.isNotBlank(latestCustomerShipmentId)){
                            errors.addAll(bookingReinstatementValidations.shipmentIdMustBeUnique(latestCustomerShipmentId,context.getBooker(),false));
                        }
                    }
                    if(errors != null && !errors.isEmpty()) {
                        errors.forEach(x -> x.calcMessage(contract, context));
                        log.error("---Errors while validating reinstatement for workflowId---"+Booking.getWorkflowId(metaData));
                        throw new BookingValidationException("Validation errors in reinstatement from "+fromState+
                                "to "+contract.getBookingStateValue(), errors,
                                contract, attributes);
                    }
                }
            }
        }
    }
}

package com.inttra.mercury.booking.service;

import com.google.inject.Inject;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;
import com.inttra.mercury.booking.util.MetaData;
import com.inttra.mercury.booking.validation.BookerValidations;
import com.inttra.mercury.booking.validation.BookingReinstatementValidations;
import com.inttra.mercury.booking.validation.ValidationContext;
import com.inttra.mercury.booking.validation.ValidationError;
import jakarta.inject.Singleton;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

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


    public void validateReinstatement(MetaData metaData, Contract contract, ValidationContext context, EnrichedAttributes attributes){
        Booking booking = context.getBooking();
        if(booking != null) {
            BookingState fromState = booking.calcState();
            switch (fromState) {
                case DECLINE, CANCEL -> {
                    contract.setReinstated(true);
                    log.info("---Validating Reinstatment for workflowId---"+Booking.getWorkflowId(metaData));
                    List<ValidationError> errors = bookingReinstatementValidations.shipmentIdMustBeUnique(contract.getShipmentId(),context.getBooker(),true);
                    List<BookingDetail> bookingDetails = booking.getDetails();
                    if(bookingDetails != null && bookingDetails.size() > 0) {
                        Set<String> shipmentIds = bookingDetails.stream().map(BookingDetail::getShipmentId).collect(Collectors.toSet());
                        Set<String> carrierBookingNumbers = bookingDetails.stream().map(BookingDetail::getCarrierReferenceNumber).collect(Collectors.toSet());
                        for (String shipmentId : shipmentIds) {
                            if(StringUtils.isNotBlank(shipmentId)){
                                errors.addAll(bookingReinstatementValidations.shipmentIdMustBeUnique(shipmentId,context.getBooker(),true));
                                break;
                            }
                        }

                        for(String ocbn : carrierBookingNumbers){
                            if(StringUtils.isNotBlank(ocbn)){
                                errors.addAll(bookingReinstatementValidations.carrierReferenceNumberMustBeUnique(ocbn,context));
                            }
                        }
                    }
                    if(errors != null && !errors.isEmpty()) {
                        errors.forEach(x -> x.calcMessage(contract, context));
                        log.error("---Errors while validating reinstatment for workflowId---"+Booking.getWorkflowId(metaData));
                        throw new BookingValidationException("Validation errors in reinstatement from "+fromState+
                                "to "+contract.getBookingStateValue(), errors,
                                contract, attributes);
                    }
                }
            }
        }
    }
}

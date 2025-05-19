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

import java.util.ArrayList;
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
                    log.info("---Validating Reinstatement for workflowId---{}", Booking.getWorkflowId(metaData));
                    List<ValidationError> errors = new ArrayList<>();
                    List<BookingDetail> bookingDetails = booking.getDetails();
                    if(bookingDetails != null && !bookingDetails.isEmpty()) {
                        List<BookingDetail> bookingDetailsCopy = new ArrayList<>(bookingDetails);
                        Collections.reverse(bookingDetailsCopy);
                        BookingDetail latestCustomerVersionWithShipmentId = bookingDetailsCopy.stream()
                                .filter(detail->(detail.getState()==BookingState.REQUEST || detail.getState()==BookingState.AMEND
                                        || detail.getState()==BookingState.CANCEL) && StringUtils.isNotBlank(detail.getShipmentId())).findFirst().orElse(null);
                        if(latestCustomerVersionWithShipmentId != null) {
                            String bookerId = latestCustomerVersionWithShipmentId.getBookerId();
                            String latestCustomerShipmentId = latestCustomerVersionWithShipmentId.getShipmentId();
                            String inttraRef = latestCustomerVersionWithShipmentId.getOriginalInttraReferenceNumber();
                            //get originalInttra ref if any
                            String originalInttraRef = bookingDetails.stream()
                                    .map(BookingDetail::getOriginalInttraReferenceNumber)
                                    .filter(StringUtils::isNotBlank)
                                    .findFirst()
                                    .orElse(null);
                            log.info("Latest shipment Id for bookerId {} for workflowId {} is {}", bookerId, Booking.getWorkflowId(metaData), latestCustomerShipmentId);
                            if(StringUtils.isNotBlank(latestCustomerShipmentId) && StringUtils.isNotBlank(bookerId) 
                                    && StringUtils.isNotBlank(inttraRef)) {
                                errors.addAll(bookingReinstatementValidations.shipmentIdMustBeUnique(latestCustomerShipmentId,bookerId,inttraRef,originalInttraRef,false));
                            }
                        }


                    }
                    if(!errors.isEmpty()) {
                        errors.forEach(x -> x.calcMessage(contract, context));
                        log.error("---Errors while validating reinstatement for workflowId---{}", Booking.getWorkflowId(metaData));
                        throw new BookingValidationException("Validation errors in reinstatement from "+fromState+
                                "to "+contract.getBookingStateValue(), errors,
                                contract, attributes);
                    }
                }
            }
        }
    }
}

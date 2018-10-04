package com.inttra.mercury.booking.inbound.confirmation.validation;

import com.google.common.base.Strings;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.inbound.confirmation.types.BCReferenceType;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.service.BookingLocator;
import com.inttra.mercury.booking.util.MessageSupport;
import com.inttra.mercury.booking.validation.ValidationContext;
import com.inttra.mercury.booking.validation.ValidationError;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import javax.inject.Inject;
import javax.inject.Singleton;

import org.apache.commons.lang3.StringUtils;

import lombok.Getter;
import lombok.NoArgsConstructor;

@Singleton
@NoArgsConstructor
public class ReferenceValidations {

    private static final String ReferencesValidationsSupport = "ReferenceValidations";
    private static final MessageSupport messages = new MessageSupport(ReferencesValidationsSupport);
    @Getter
    private static final String ERROR_224165 = "224165";
    @Getter
    private static final String ERROR_215351 = "215351";
    @Getter
    private static final String ERROR_224160 = "224160";
    @Getter
    private static final String ERROR_206065 = "206065";
    private static final String ERROR_999990 = "999990";

    private static final List<String> validListForError_224165 = Arrays.asList(BCReferenceType.LocalBookingNumber.toString(),
        BCReferenceType.BillOfLadingNumber.toString(), BCReferenceType.ContainerReleaseNumber.toString());

    private static final int limitForErrorCode_224165 = 30;

    private static final List<String> validListForError_215351 = Arrays.asList(BCReferenceType.ContractPartyReferenceNumber.toString(),
        BCReferenceType.VehicleIdentificationNumber.toString(), BCReferenceType.ConsigneeReferenceNumber.toString(),
        BCReferenceType.FreightForwarderRefNumber.toString(), BCReferenceType.PurchaseOrderNumber.toString(),
        BCReferenceType.ShipperReferenceNumber.toString());

    private static final int limitForErrorCode_215351 = 60;

    private BookingLocator bookingLocator;

    @Inject
    public ReferenceValidations(BookingLocator bookingLocator) {
        this.bookingLocator = bookingLocator;
    }

    public List<ValidationError> checkReferencesTypeLimit(ConfirmPendingMessage confirmPendingMessage,
                                                           ValidationContext validationContext) {
        List<ValidationError> errors = new ArrayList<>();
        long referenceCount = confirmPendingMessage.getReferences().stream().filter(
            reference -> validListForError_224165.contains(reference.getReferenceType())).count();
        if (referenceCount > limitForErrorCode_224165) {
            errors.add(ValidationError.builder(messages, ERROR_224165).build());
        }
        referenceCount = confirmPendingMessage.getReferences().stream().filter(
            reference -> validListForError_215351.contains(reference.getReferenceType())).count();
        if (referenceCount > limitForErrorCode_215351) {
            errors.add(ValidationError.builder(messages, ERROR_215351).build());
        }
        return errors;
    }

    public List<ValidationError> carrierBookingNumberMustExist(ConfirmPendingMessage confirmPendingMessage,
                                                               ValidationContext validationContext) {
        if(!confirmPendingMessage.getReferences().stream()
            .anyMatch(reference -> BCReferenceType.BookingNumber.toString()
                .equals(reference.getReferenceType()) && !Strings.isNullOrEmpty(reference.getReferenceValue()))) {
            return Arrays.asList(ValidationError.builder(messages,ERROR_224160).build());
        }
        return Collections.emptyList();
    }

    public List<ValidationError> checkReferenceLength(ConfirmPendingMessage confirmPendingMessage, ValidationContext validationContext) {
        List<ValidationError> errors = new ArrayList<>();
        confirmPendingMessage.calcTransactionReferences().stream().forEach(reference -> {
                    switch (reference.calcReferenceType()) {
                        case "UniqueConsignmentNumber":
                        case "CanadianCargoControlNumber":
                            if (StringUtils.isNotBlank(reference.getReferenceValue()) && reference.getReferenceValue().length() > 45) {
                                errors.add(ValidationError.builder(messages, ERROR_999990)
                                        .name(BCReferenceType.valueOf(reference.calcReferenceType()).getDescription())
                                        .actualLength(45)
                                        .identifierValue(reference.getReferenceValue().substring(0, 25))
                                        .build());
                            }
                            break;
                        case "CarrierSourceBookingNumber":
                        case "BookingNumber":
                            if (StringUtils.isNotBlank(reference.getReferenceValue()) && reference.getReferenceValue().length() > 30) {
                                errors.add(ValidationError.builder(messages, ERROR_999990)
                                        .name(BCReferenceType.valueOf(reference.calcReferenceType()).getDescription())
                                        .actualLength(30)
                                        .identifierValue(reference.getReferenceValue().substring(0, 25))
                                        .build());
                            }
                            break;
                        default:
                            if (StringUtils.isNotBlank(reference.getReferenceValue()) && reference.getReferenceValue().length() > 35) {
                                errors.add(ValidationError.builder(messages, ERROR_999990)
                                        .name(BCReferenceType.valueOf(reference.calcReferenceType()).getDescription())
                                        .actualLength(35)
                                        .identifierValue(reference.getReferenceValue().substring(0, 25))
                                        .build());
                            }
                            break;

                    }
                }
        );
        return errors;
    }
    
    // 206065 -- carrier reference number must be unique
    public List<ValidationError> carrierReferenceNumberMustBeUnique(ConfirmPendingMessage confirmPendingMessage, ValidationContext context) {

    	List<ValidationError> errors = new ArrayList<>();

    	Booking booking = context.getBooking();
    	
    	if (booking != null && StringUtils.isNotBlank(confirmPendingMessage.getInttraReference())) {

    		// a booking was located by inttra ref but might not have
    		// triggered the logic in BookingLocator for detecting multiple
    		// active bookings

    		String actualCarrierReferenceNumber = booking.getCarrierReferenceNumber();
    		String suppliedCarrierReferenceNumber = confirmPendingMessage.getCarrierReferenceNumber();  

    		if (StringUtils.isNotBlank(suppliedCarrierReferenceNumber)) {

    			if (StringUtils.isBlank(actualCarrierReferenceNumber) || confirmPendingMessage.isSplit()) {
    				// make sure no other active booking has this value
    				List<Booking> otherBookings  =
            	                    Optional.ofNullable(bookingLocator.findByCarrierIdAndCarrierReferenceNumber(context.getCarrier().getPartyId(), confirmPendingMessage.getCarrierReferenceNumber()))
            	                    .orElse(Collections.emptyList())
            	                    .stream()
            	                    .filter(x -> x.calcState().isActive() && !x.getInttraReferenceNumber().equals(booking.getInttraReferenceNumber()))
            	                    .collect(Collectors.toList());
    				if (otherBookings.size() > 0) {
    					errors.add(ValidationError.builder(messages, ERROR_206065).build());
    				}
    			}
    			else if (!actualCarrierReferenceNumber.equals(suppliedCarrierReferenceNumber)) {
    				errors.add(ValidationError.builder(messages, ERROR_206065).build());
    			}	
    		}
    	}
    	

        return errors;
    }
}

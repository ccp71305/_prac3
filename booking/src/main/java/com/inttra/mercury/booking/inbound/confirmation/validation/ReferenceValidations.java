package com.inttra.mercury.booking.inbound.confirmation.validation;

import com.google.common.base.Strings;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.inbound.confirmation.types.BCReferenceType;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.service.BookingLocator;
import com.inttra.mercury.booking.util.MessageSupport;
import com.inttra.mercury.booking.validation.ValidationContext;
import com.inttra.mercury.booking.validation.ValidationError;
import lombok.NoArgsConstructor;
import org.apache.commons.lang3.StringUtils;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Singleton
@NoArgsConstructor
public class ReferenceValidations {
    static final String ERROR_224160 = "224160";
    static final String ERROR_206065 = "206065";
    static final String ERROR_999990 = "999990";
    private static final String ReferencesValidationsSupport = "ReferenceValidations";
    private static final MessageSupport messages = new MessageSupport(ReferencesValidationsSupport);


    private BookingLocator bookingLocator;

    @Inject
    public ReferenceValidations(BookingLocator bookingLocator) {
        this.bookingLocator = bookingLocator;
    }

    public List<ValidationError> carrierBookingNumberMustExist(ConfirmPendingMessage confirmPendingMessage,
                                                               ValidationContext validationContext) {
        if(!confirmPendingMessage.getReferences().stream()
            .anyMatch(reference -> reference.getReferenceType() == BCReferenceType.BookingNumber
                    && !Strings.isNullOrEmpty(reference.getReferenceValue()))) {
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

        if (StringUtils.isNotEmpty(confirmPendingMessage.getCarrierReferenceNumber())) {
            List<Booking> bookings =
                    bookingLocator.findByCarrierIdAndCarrierReferenceNumber(context.getCarrier().getPartyId(), confirmPendingMessage.getCarrierReferenceNumber());
            String inttraRef = context.getBooking() != null ? context.getBooking().getInttraReferenceNumber() : confirmPendingMessage.getInttraReference();
            if (bookings != null && bookings.size() > 0) {
                if (bookings
                        .stream()
                        .filter(x -> x.calcState().isActive()
                                && !x.isCoreBooking()
                                && (x.getCarrierId().equals(context.getCarrier().getPartyId()) && x.getCarrierReferenceNumber().equals(confirmPendingMessage.getCarrierReferenceNumber()))
                                && !x.getInttraReferenceNumber().equals(inttraRef))
                        .collect(Collectors.toList())
                        .size()
                        > 0) {
                    errors.add(ValidationError.builder(messages, ERROR_206065).build());
                }
            }
        }

        return errors;
    }
}

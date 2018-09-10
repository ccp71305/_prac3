package com.inttra.mercury.booking.validation;

import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.inbound.confirmation.types.BCReferenceType;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.request.artifacts.BRReference;
import com.inttra.mercury.booking.model.request.types.BRReferenceType;
import com.inttra.mercury.booking.util.MessageSupport;

import java.util.*;
import javax.inject.Singleton;
import lombok.NoArgsConstructor;
import org.apache.commons.lang3.StringUtils;

@Singleton
@NoArgsConstructor
public class ReferenceValidations {

    private static final String ReferencesValidationsSupport = "ReferenceValidations";
    private static final MessageSupport messages = new MessageSupport(ReferencesValidationsSupport);
    private static final String ERROR_200061 = "200061";
    private static final String ERROR_999990 = "999990";

    public List<ValidationError> checkNotBothExistContractNumberTarrifNumber(BookingRequestContract bookingRequestContract,
                                                                             ValidationContext validationContext) {
        Optional<BRReference> contractNumber =
                bookingRequestContract.getReferences()
                        .stream()
                        .filter(brReference ->
                                brReference.getReferenceType().name()
                                        .equals(BRReferenceType.ContractNumber.toString()))
                        .findAny();

        Optional<BRReference> tariffNumber =
                bookingRequestContract.getReferences()
                        .stream()
                        .filter(brReference ->
                                brReference.getReferenceType().name()
                                        .equals(BRReferenceType.FreightTariffNumber.toString()))
                        .findAny();
        if (contractNumber.isPresent() && tariffNumber.isPresent()) {
            return Arrays.asList(ValidationError.builder(messages, ERROR_200061).build());
        }
        return Collections.emptyList();
    }

    public List<ValidationError> checkReferenceLength(BookingRequestContract bookingRequestContract, ValidationContext validationContext) {
        List<ValidationError> errors = new ArrayList<>();
        bookingRequestContract.calcTransactionReferences().stream().forEach(reference -> {
                    switch (reference.calcReferenceType()) {
                        case "UniqueConsignmentNumber":
                        case "CanadianCargoControlNumber":
                            if (StringUtils.isNotBlank(reference.getReferenceValue()) && reference.getReferenceValue().length() > 45) {
                                errors.add(ValidationError.builder(messages, ERROR_999990)
                                        .name(BRReferenceType.valueOf(reference.calcReferenceType()).getDescription())
                                        .actualLength(45)
                                        .identifierValue(reference.getReferenceValue().substring(0, 25))
                                        .build());
                            }
                            break;
                        case "CarrierSourceBookingNumber":
                        case "BookingNumber":
                            if (StringUtils.isNotBlank(reference.getReferenceValue()) && reference.getReferenceValue().length() > 30) {
                                errors.add(ValidationError.builder(messages, ERROR_999990)
                                        .name(BRReferenceType.valueOf(reference.calcReferenceType()).getDescription())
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
}
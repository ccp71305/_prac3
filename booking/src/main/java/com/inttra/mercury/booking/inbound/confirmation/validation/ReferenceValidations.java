package com.inttra.mercury.booking.inbound.confirmation.validation;

import com.google.common.base.Strings;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.inbound.confirmation.artifacts.BCReference;
import com.inttra.mercury.booking.inbound.confirmation.types.BCReferenceType;
import com.inttra.mercury.booking.util.MessageSupport;
import com.inttra.mercury.booking.validation.ValidationContext;
import com.inttra.mercury.booking.validation.ValidationError;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import javax.inject.Singleton;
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
    private static final String ERROR_206034 = "206034";
    @Getter
    private static final String ERROR_206031 = "206031";

    private static final List<String> validListForError_224165 = Arrays.asList(BCReferenceType.LocalBookingNumber.toString(),
        BCReferenceType.BillOfLadingNumber.toString(), BCReferenceType.ContainerReleaseNumber.toString());

    private static final int limitForErrorCode_224165 = 30;

    private static final List<String> validListForError_215351 = Arrays.asList(BCReferenceType.ContractPartyReferenceNumber.toString(),
        BCReferenceType.VehicleIdentificationNumber.toString(), BCReferenceType.ConsigneeReferenceNumber.toString(),
        BCReferenceType.FreightForwarderRefNumber.toString(), BCReferenceType.PurchaseOrderNumber.toString(),
        BCReferenceType.ShipperReferenceNumber.toString());

    private static final int limitForErrorCode_215351 = 60;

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

    public List<ValidationError> checkCandianControlNumberLength(ConfirmPendingMessage confirmPendingMessage,
                                                                  ValidationContext validationContext) {
        Optional<BCReference> references = confirmPendingMessage.getReferences()
                .stream()
                .filter(
                        ref -> ref.getReferenceType()
                                .equals(BCReferenceType.CanadianCargoControlNumber.toString()))
                .findAny();
        if (references.isPresent()) {
            if (references.get().getReferenceValue().length() > 45) {
                return Arrays.asList(ValidationError.builder(messages, ERROR_206034).build());
            }
        }

        return Collections.emptyList();
    }

    public List<ValidationError> checkUniqueConsignmentNumberLength(ConfirmPendingMessage confirmPendingMessage,
                                                                  ValidationContext validationContext) {
        Optional<BCReference> references = confirmPendingMessage.getReferences()
                .stream()
                .filter(
                        ref -> ref.getReferenceType()
                                .equals(BCReferenceType.UniqueConsignmentNumber.toString()))
                .findAny();
        if (references.isPresent()) {
            if (references.get().getReferenceValue().length() > 45) {
                return Arrays.asList(ValidationError.builder(messages, ERROR_206031).build());
            }
        }

        return Collections.emptyList();
    }
}

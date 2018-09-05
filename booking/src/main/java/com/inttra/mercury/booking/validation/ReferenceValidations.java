package com.inttra.mercury.booking.validation;

import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.request.artifacts.BRReference;
import com.inttra.mercury.booking.model.request.types.BRReferenceType;
import com.inttra.mercury.booking.util.MessageSupport;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import javax.inject.Singleton;
import lombok.NoArgsConstructor;

@Singleton
@NoArgsConstructor
public class ReferenceValidations {

    private static final String ReferencesValidationsSupport = "ReferenceValidations";
    private static final MessageSupport messages = new MessageSupport(ReferencesValidationsSupport);
    private static final String ERROR_200061 = "200061";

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
}
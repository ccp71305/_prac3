package com.inttra.mercury.booking.validation;

import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.util.MessageSupport;

import javax.inject.Singleton;
import java.util.ArrayList;
import java.util.List;

@Singleton
public class CarrierValidations {
    static final String ERROR_200118 = "200118";

    private static final MessageSupport messages = new MessageSupport("CarrierValidations");

    public List<ValidationError> bookingMustExist(
        Contract contract, ValidationContext validationContext) {
        List<ValidationError> errors = new ArrayList<ValidationError>();
        if (validationContext.getBooking() == null) {
            if (contract.getCarrierReferenceNumber() != null) {
                errors.add(ValidationError.builder(messages, "CV-1").build());
            } else if (contract.getInttraReference() != null) {
                errors.add(ValidationError.builder(messages, "CV-2").build());
            }
        }
        return errors;
    }

    public List<ValidationError> bookingMustNotExist(
        Contract contract, ValidationContext validationContext) {
        List<ValidationError> errors = new ArrayList<ValidationError>();
        if (validationContext.getBooking() != null) {
            errors.add(ValidationError.builder(messages, "CV-2").build());
        }
        return errors;
    }

    public List<ValidationError> matchCarrierOnRecord(Contract contract, ValidationContext validationContext) {
        List<ValidationError> errors = new ArrayList<>();
        boolean calcCarrierMatch = false;
        boolean origCarrierMatch = false;
        TransactionParty resolvedCarrier = validationContext.getResolvedParties().get(PartyRole.Carrier);
        if (resolvedCarrier.getPartyINTTRACompanyId().equals(validationContext.getBooking().calcCarrier().getPartyINTTRACompanyId())) {
            calcCarrierMatch = true;
        }

        if (resolvedCarrier.getPartyINTTRACompanyId().equals(validationContext.getBooking().getDetails().get(0).getCarrierId())) {
            origCarrierMatch = true;
        }

        if (!(origCarrierMatch || calcCarrierMatch)) {
            errors.add(ValidationError.builder(messages, ERROR_200118)
                    .name(resolvedCarrier.getPartyName())
                    .invalidFieldName(validationContext.getBooking().calcCarrier().getPartyName())
                    .build());
        }

        return errors;
    }
}

package com.inttra.mercury.booking.validation;

import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.util.MessageSupport;
import java.util.ArrayList;
import java.util.List;
import javax.inject.Singleton;

@Singleton
public class CarrierValidations {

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
}

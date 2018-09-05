package com.inttra.mercury.booking.service;

import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;
import com.inttra.mercury.booking.validation.ValidationError;
import lombok.Data;
import lombok.Getter;

import java.util.List;

/**
 *
 */
@Getter
public class BookingValidationException extends RuntimeException {

    Contract contract;
    List<ValidationError> errors;
    EnrichedAttributes enrichedAttributes;

    @Override
    public String getMessage() {
        return super.getMessage();
    }

    public BookingValidationException(String s, List<ValidationError> errors, Contract contract, EnrichedAttributes enrichedAttributes) {
        super(s);
        this.contract = contract;
        this.errors = errors;
        this.enrichedAttributes = enrichedAttributes;
    }

    public List<ValidationError> getErrors() {
        return errors;
    }

}

package com.inttra.mercury.booking.validation;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.Contract;

import java.io.Serializable;
import java.util.List;

@FunctionalInterface
@JsonSerialize(using = ValidationRuleSerializer.class)
public interface RequestAmendValidationRule extends Serializable {

    List<ValidationError> apply(BookingRequestContract contract, ValidationContext validationContext)
        throws Exception;
    
}

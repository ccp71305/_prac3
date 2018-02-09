package com.inttra.mercury.booking.validation;

import java.io.Serializable;
import java.util.List;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.inttra.mercury.booking.model.Contract;

@FunctionalInterface
@JsonSerialize(using = ValidationRuleSerializer.class)
public interface ValidationRule extends Serializable {

    List<ValidationError> apply(Contract contract, ValidationContext validationContext)
        throws Exception;
    
}

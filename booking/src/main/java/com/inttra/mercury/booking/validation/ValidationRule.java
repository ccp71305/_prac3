package com.inttra.mercury.booking.validation;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import java.io.Serializable;
import java.util.List;

@FunctionalInterface
@JsonSerialize(using = ValidationRuleSerializer.class)
public interface ValidationRule<T> extends Serializable {
    
    List<ValidationError> apply(T contract, ValidationContext validationContext) throws Exception;
}

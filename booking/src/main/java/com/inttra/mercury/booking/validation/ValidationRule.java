package com.inttra.mercury.booking.validation;

import java.util.List;

import com.inttra.mercury.booking.model.Input;

@FunctionalInterface
public interface ValidationRule {
	
	List<ValidationError> apply(Input input, ValidationContext validationContext);
	
}

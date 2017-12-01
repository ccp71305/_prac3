package com.inttra.mercury.booking.validation;

import java.io.Serializable;
import java.util.List;

import com.inttra.mercury.booking.model.Input;

@FunctionalInterface
public interface ValidationRule extends Serializable {
	
	List<ValidationError> apply(Input input, ValidationContext validationContext) throws Exception;
	
}

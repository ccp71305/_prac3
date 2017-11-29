package com.inttra.mercury.booking.validation;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import javax.validation.ConstraintViolation;
import javax.validation.Validation;
import javax.validation.Validator;
import javax.validation.ValidatorFactory;

import com.inttra.mercury.booking.model.Input;

public class ValidationSupport {
	
	private static final ValidatorFactory jsr303ValidatorFactory = Validation.buildDefaultValidatorFactory();

	public static final boolean notNullNotEmpty(String s) {
		return s != null && !"".equals(s.trim());
	}
	
	public static final List<ValidationError> mustBeJsr303Valid(Input input, ValidationContext context) {
		Validator validator = jsr303ValidatorFactory.getValidator();
		Set<ConstraintViolation<Input>> errors = validator.validate(input);
		return errors.stream().map(cv -> new ValidationError(cv.getMessageTemplate(), cv.getMessage())).collect(Collectors.toList());
	}
	
}

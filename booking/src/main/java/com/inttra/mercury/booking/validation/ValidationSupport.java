package com.inttra.mercury.booking.validation;

import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.util.MessageSupport;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Set;

import javax.validation.ConstraintViolation;
import javax.validation.Valid;
import javax.validation.Validation;
import javax.validation.Validator;
import javax.validation.ValidatorFactory;

public class ValidationSupport {

    private static final ValidatorFactory jsr303ValidatorFactory =
        Validation.buildDefaultValidatorFactory();

    private static final MessageSupport messages = new MessageSupport("ValidationSupport");

    public static final boolean notNullNotEmpty(String s) {
        return s != null && !"".equals(s.trim());
    }

    public static final List<ValidationError> mustBeJsr303Valid(
        @Valid Contract contract, ValidationContext context) {
        Validator validator = jsr303ValidatorFactory.getValidator();
        Set<ConstraintViolation<Contract>> cvs = validator.validate(contract);
        List<ValidationError> errors = new ArrayList<ValidationError>();
        for (ConstraintViolation<Contract> cv : cvs) {
            errors.add(ValidationError.builder(messages, cv).build());
        }
        // return JSR validations in a predictable order, sorting by code then
        // property path
        Collections.sort(errors, new Comparator<ValidationError>() {
			@Override
			public int compare(ValidationError o1, ValidationError o2) {
				String code1 = o1.getCode() != null ? o1.getCode() : "";
				String code2 = o2.getCode() != null ? o2.getCode() : "";
				int codeCompare = code1.compareTo(code2);
				if (codeCompare == 0) {
					String propertyPath1 = o1.getConstraintViolation().getPropertyPath() != null ? String.valueOf(o1.getConstraintViolation().getPropertyPath()) : "";
					String propertyPath2 = o2.getConstraintViolation().getPropertyPath() != null ? String.valueOf(o2.getConstraintViolation().getPropertyPath()) : "";
					return propertyPath1.compareTo(propertyPath2);
				}
				else {
					return codeCompare;
				}
			}
        	
        });
        return errors;
    }
}

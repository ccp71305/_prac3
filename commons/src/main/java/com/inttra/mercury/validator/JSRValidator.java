package com.inttra.mercury.validator;

import javax.validation.ConstraintViolation;
import javax.validation.Validation;
import javax.validation.ValidationException;
import javax.validation.ValidatorFactory;
import java.util.Set;
import java.util.stream.Collectors;

public class JSRValidator {

    private static final ValidatorFactory jsrValidatorFactory =
            Validation.buildDefaultValidatorFactory();

    public static final <T> Set<ConstraintViolation<T>> validate(T obj) {
       return jsrValidatorFactory.getValidator().validate(obj);
    }

    public static <T> void validateAndThrow(T obj) {
        Set<ConstraintViolation<T>> validationErrors = validate(obj);
        if(validationErrors != null && !validationErrors.isEmpty()) {
            String errorText = validationErrors.stream().map(ConstraintViolation::getMessage).collect(Collectors.joining(System.lineSeparator()));
            throw new ValidationException(errorText);
        }
    }

    public static <T> void validateAndThrow(T obj, String nullObjectErrorMessage) {
        if (obj == null) {
            throw new RuntimeException(nullObjectErrorMessage);
        } else {
            validateAndThrow(obj);
        }
    }
}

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

    public static final <T> Set<ConstraintViolation<T>> validate(Class<T> tClass, T obj) {
       return jsrValidatorFactory.getValidator().validate(obj, tClass);
    }

    public static <T> void validateAndThrow(Class<T> tClass, T obj) {
        Set<ConstraintViolation<T>> validationErrors = validate(tClass, obj);
        if(validationErrors != null && !validationErrors.isEmpty()) {
            String errorText = validationErrors.stream().map(ConstraintViolation::getMessage).collect(Collectors.joining(System.lineSeparator()));
            throw new ValidationException(errorText);
        }
    }
}

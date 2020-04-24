package com.inttra.mercury.registration.service;

import lombok.extern.slf4j.Slf4j;

import javax.validation.ConstraintViolation;
import javax.validation.Validation;
import javax.validation.ValidationException;
import javax.validation.Validator;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
public class ValidationSupport {

    static final Validator annotationValidator = Validation.buildDefaultValidatorFactory().getValidator();

    public static <T> Set<ValidationException> validateFields(T object) {
        Set<ConstraintViolation<T>> cvs = annotationValidator.validate(object);
        return cvs.stream().map(cv -> new ValidationException(cv.getMessage())).collect(Collectors.toSet());
    }
}

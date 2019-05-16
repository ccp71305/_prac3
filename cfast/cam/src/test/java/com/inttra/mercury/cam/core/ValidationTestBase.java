package com.inttra.mercury.cam.core;

import com.inttra.mercury.cam.core.validation.ValidYearAndWeek;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.ConstraintViolation;
import javax.validation.Validation;
import javax.validation.Validator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;


public abstract class ValidationTestBase<T> {
    private static final String MAY_NOT_BE_EMPTY = "may not be empty";
    public static final String MAY_NOT_BE_NULL = "may not be null";
    public static final String MIN_1_VIOLATION = "must be greater than or equal to 1";
    public static final String YEAR_AND_WEEK_IS_INVALID = ValidYearAndWeek.INVALID_MESSAGE;

    protected final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();


    protected List<ValidationError> convertToValidationErrors(final Set<ConstraintViolation<T>> validationResults) {
        return validationResults.stream()
                .map(this::toValidationError)
                .collect(Collectors.toList());
    }

    protected ValidationError toValidationError(final ConstraintViolation<T> violation) {
        return new ValidationError(violation.getPropertyPath().toString(), violation.getMessage());
    }

    protected ValidationError emptyError(final String property) {
        return new ValidationError(property, MAY_NOT_BE_EMPTY);
    }

    protected ValidationError nullError(final String property) {
        return new ValidationError(property, MAY_NOT_BE_NULL);
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    protected class ValidationError {
        private String propertyPath;
        private String message;
    }
}

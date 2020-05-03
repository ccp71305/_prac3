package com.inttra.mercury.registration.model;

import lombok.Data;
import lombok.extern.slf4j.Slf4j;

import javax.validation.ValidationException;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Data
public class AggregatedValidationException extends ValidationException {
    Set<ValidationException> validationExceptionSet;

    public AggregatedValidationException(Set<ValidationException> validationExceptions) {
        super(String.join(",", validationExceptions.stream().map(ex -> ex.getMessage()).collect(Collectors.toList())));
        this.validationExceptionSet = validationExceptions;
    }
}

package com.inttra.mercury.cam.core.validation;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@Data
@EqualsAndHashCode(callSuper = false)
public class ValidationException extends RuntimeException {

    private final List<String> errors;

    @Override
    public String getMessage() {
        return "Validation errors: " + errors.toString();
    }
}

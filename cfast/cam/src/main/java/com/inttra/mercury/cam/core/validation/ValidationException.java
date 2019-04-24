package com.inttra.mercury.cam.core.validation;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class ValidationException extends RuntimeException {

    private List<String> errors;

    @Override
    public String getMessage() {
        return "Validation errors: " + errors.toString();
    }
}

package com.inttra.mercury.booking.validation;

import lombok.ToString;

@ToString
public class ValidationError {

    private String key;

    private String message;

    public ValidationError(String key, String message) {
        this.key = key;
        this.message = message;
    }

    public String getKey() {
        return key;
    }

    public String getMessage() {
        return message;
    }
}

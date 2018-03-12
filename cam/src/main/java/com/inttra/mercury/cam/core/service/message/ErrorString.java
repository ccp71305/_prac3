package com.inttra.mercury.cam.core.service.message;


import lombok.Value;

@Value
public class ErrorString {
    private final String errorMessageKey;
    private final Object[] payload;

    public static ErrorString wrap(String errorMessageKey, Object... payload) {
        return new ErrorString(errorMessageKey, payload);
    }
}

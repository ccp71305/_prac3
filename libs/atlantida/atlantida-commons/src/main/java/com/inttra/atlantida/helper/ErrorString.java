package com.inttra.atlantida.helper;


import lombok.Value;

@Value
public class ErrorString {
    private final String errorMessageKey;
    private final Object[] payload;

    public static ErrorString wrap(String errorMessageKey, Object... payload) {
        return new ErrorString(errorMessageKey, payload);
    }

    public String asString() {
        return String.format(errorMessageKey, payload);
    }
}

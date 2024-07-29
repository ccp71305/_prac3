package com.inttra.mercury.booking.bridge.exceptions;

import lombok.Getter;

/**
 *
 */
@Getter
public class InternalException extends RuntimeException {
    public static final String EXCEPTION = "Exception";

    private Throwable exception;


    public InternalException(String message) {
        super(message);
    }

    public InternalException(String message, Throwable exception) {
        super(message);
        this.exception = exception;
    }

}


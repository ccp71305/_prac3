package com.inttra.mercury.booking.exceptions;

/**
 *
 */
public class InternalException extends RuntimeException {

    private Throwable exception;

    public InternalException(String message) {
        super(message);
    }

    public InternalException(String message, Throwable exception) {
        super(message);
        this.exception = exception;
    }
}

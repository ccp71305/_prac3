package com.inttra.mercury.booking.externalwrapper.exception;

public class RecoverableException extends RuntimeException {

    public RecoverableException(String message, Throwable e) {
        super(message, e);
    }
}

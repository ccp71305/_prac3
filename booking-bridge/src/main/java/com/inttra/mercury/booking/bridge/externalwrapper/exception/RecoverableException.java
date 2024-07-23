package com.inttra.mercury.booking.bridge.externalwrapper.exception;

public class RecoverableException extends RuntimeException {

    public RecoverableException(String message, Throwable e) {
        super(message, e);
    }
}

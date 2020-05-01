package com.inttra.mercury.csbooking.service;

public class RecoverableException extends RuntimeException {
    public RecoverableException(String message, Throwable ex) {
        super(message, ex);
    }

    public RecoverableException(Throwable ex) {
        super(ex);
    }

    public RecoverableException(String message) {
        super(message);
    }
}

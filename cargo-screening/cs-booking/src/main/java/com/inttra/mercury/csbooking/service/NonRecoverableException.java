package com.inttra.mercury.csbooking.service;

public class NonRecoverableException extends RuntimeException {
    public NonRecoverableException(String message, Throwable ex) {
        super(message, ex);
    }

    public NonRecoverableException(Throwable ex) {
        super(ex);
    }
}

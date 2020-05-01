package com.inttra.mercury.csbooking.service;

public class RequiredFieldException extends RuntimeException {
    public RequiredFieldException(String message, Throwable ex) {
        super(message, ex);
    }

    public RequiredFieldException(Throwable ex) {
        super(ex);
    }

    public RequiredFieldException(String message) {
        super(message);
    }
}
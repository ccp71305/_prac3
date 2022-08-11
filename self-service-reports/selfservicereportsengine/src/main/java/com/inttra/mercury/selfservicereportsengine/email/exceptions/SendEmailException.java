package com.inttra.mercury.selfservicereportsengine.email.exceptions;

public class SendEmailException extends RuntimeException {
    public SendEmailException(String message) {
        super(message);
    }
}

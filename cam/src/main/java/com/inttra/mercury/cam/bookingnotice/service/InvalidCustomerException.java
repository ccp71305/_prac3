package com.inttra.mercury.cam.bookingnotice.service;

public class InvalidCustomerException extends RuntimeException {
    public InvalidCustomerException(String message) {
        super(message);
    }
}

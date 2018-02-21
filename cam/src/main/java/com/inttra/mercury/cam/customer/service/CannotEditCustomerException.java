package com.inttra.mercury.cam.customer.service;

public class CannotEditCustomerException extends RuntimeException {

    public CannotEditCustomerException(String message) {
        super(message);
    }

}

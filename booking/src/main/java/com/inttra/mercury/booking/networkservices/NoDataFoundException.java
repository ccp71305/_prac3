package com.inttra.mercury.booking.networkservices;

/**
 * Generic network services exception
 */
public class NoDataFoundException extends RuntimeException {
    public NoDataFoundException(String message) {
        super(message);
    }
}

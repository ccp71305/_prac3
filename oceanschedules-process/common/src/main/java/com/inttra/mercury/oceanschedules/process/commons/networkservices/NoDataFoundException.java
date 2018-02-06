package com.inttra.mercury.oceanschedules.process.commons.networkservices;

/**
 * Generic network services exception
 */
public class NoDataFoundException extends RuntimeException {
    public NoDataFoundException(String message) {
        super(message);
    }
}

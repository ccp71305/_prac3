package com.inttra.mercury.oceanschedules.process.common.networkservices;

/**
 * Generic network services exception
 */
public class NoDataFoundException extends RuntimeException {
    public NoDataFoundException(String message) {
        super(message);
    }
}

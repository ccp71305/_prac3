package com.inttra.mercury.oceanschedules.exception;

/**
 * Exception specific to failures when calling Network Services
 * (Network Services refers to INTTRA APIs on AWS platform)
 */
public class NetworkServiceException extends RuntimeException {

    public NetworkServiceException(String message) {
        super(message);
    }

    public NetworkServiceException(String message, Throwable throwable) {
        super(message, throwable);
    }
}

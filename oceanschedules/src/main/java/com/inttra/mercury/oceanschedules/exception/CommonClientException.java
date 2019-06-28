package com.inttra.mercury.oceanschedules.exception;

/**
 * Exception specific to failures when calling an API, could be
 * 1. Network Service API - INTTRA APIs on AWS platform
 * 2. External API - Any non-Network Services API
 */
public class CommonClientException extends RuntimeException {

    public CommonClientException(String message) {
        super(message);
    }

    public CommonClientException(String message, Throwable throwable) {
        super(message, throwable);
    }
}

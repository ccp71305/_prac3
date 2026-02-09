package com.inttra.mercury.booking.bridge.externalwrapper.exception;

/**
 * Exception thrown when an AWS operation fails with a non-retryable error.
 */
public class UnrecoverableAWSException extends RuntimeException {
    public UnrecoverableAWSException(String message, Throwable e) {
        super(message, e);
    }
}

package com.inttra.mercury.booking.externalwrapper.exception;

/**
 * Exception thrown when an AWS operation fails with a non-retryable error.
 * Migrated from AWS SDK 1.x SdkClientException to accept any Exception cause.
 */
public class UnrecoverableAWSException extends RuntimeException {
    public UnrecoverableAWSException(String message, Exception e) {
        super(message, e);
    }
}

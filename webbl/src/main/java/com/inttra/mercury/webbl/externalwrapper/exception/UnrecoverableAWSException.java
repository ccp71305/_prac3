package com.inttra.mercury.webbl.externalwrapper.exception;

/**
 * Exception indicating an unrecoverable AWS error that should not be retried.
 */
public class UnrecoverableAWSException extends RuntimeException {
    public UnrecoverableAWSException(String message, Exception e) {
        super(message, e);
    }

    public UnrecoverableAWSException(String message) {
        super(message);
    }
}

package com.inttra.mercury.booking.bridge.externalwrapper.exception;

import com.amazonaws.SdkClientException;

public class UnrecoverableAWSException extends RuntimeException {
    public UnrecoverableAWSException(String message, SdkClientException e) {
        super(message, e);
    }
}

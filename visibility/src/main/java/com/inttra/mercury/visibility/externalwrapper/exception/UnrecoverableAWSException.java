package com.inttra.mercury.visibility.externalwrapper.exception;

import com.amazonaws.SdkClientException;

public class UnrecoverableAWSException extends RuntimeException {
    public UnrecoverableAWSException(String message, SdkClientException e) {
        super(message, e);
    }
}

package com.inttra.mercury.watermill.commons.task;

import com.amazonaws.SdkClientException;

public class UnrecoverableAWSException extends RuntimeException {
    public UnrecoverableAWSException(String message, SdkClientException e) {
        super(message, e);
    }
}

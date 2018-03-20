package com.inttra.mercury.cfast.dashboards.core;

public class StreamConsumerFailureException extends RuntimeException {
    public StreamConsumerFailureException(Throwable throwable) {
        super(throwable);
    }
}

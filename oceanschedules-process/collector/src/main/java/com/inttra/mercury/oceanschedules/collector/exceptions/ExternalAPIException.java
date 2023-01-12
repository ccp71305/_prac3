package com.inttra.mercury.oceanschedules.collector.exceptions;

public class ExternalAPIException extends RuntimeException {


    public ExternalAPIException(String errorMessage, Throwable throwable) {
        super(errorMessage, throwable);
    }

    public ExternalAPIException(String errorMessage) {
        super(errorMessage);
    }
}

package com.inttra.mercury.oceanschedules.collector.exceptions;

import lombok.Getter;

public class ExternalAPIException extends RuntimeException {
    @Getter
    private int httpStatusCode;
    public ExternalAPIException(String errorMessage, Throwable throwable,int httpStatusCode) {
        super(errorMessage, throwable);
        this.httpStatusCode=httpStatusCode;
    }

    public ExternalAPIException(String errorMessage) {
        super(errorMessage);
    }

}

package com.inttra.mercury.oceanschedules.exception;

public class ProcessException extends RuntimeException {
    public ProcessException(String message) {
        super(message);
    }

    public ProcessException(String message, Throwable throwable) {
        super(message, throwable);
    }

    public ProcessException(Throwable throwable) {
        super(throwable);
    }

}

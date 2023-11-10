package com.inttra.mercury.visibility.common.processor.exception;

public class RecoverableException extends RuntimeException {
    public RecoverableException(String message, Throwable e) {
        super(message, e);
    }

    public RecoverableException(String message) {
        super(message);
    }
}

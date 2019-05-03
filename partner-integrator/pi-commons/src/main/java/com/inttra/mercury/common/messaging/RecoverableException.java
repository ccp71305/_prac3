package com.inttra.mercury.common.messaging;

public class RecoverableException extends RuntimeException {

    public RecoverableException(String message, Throwable e) {
        super(message, e);
    }

    public RecoverableException(Throwable e) {
        super(e);
    }
}

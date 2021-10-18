package com.inttra.mercury.watermill.commons.s3;

public class RecoverableException extends RuntimeException {

    public RecoverableException(String message, Throwable e) {
        super(message, e);
    }

    public RecoverableException(Throwable e) {
        super(e);
    }
}

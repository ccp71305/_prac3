package com.inttra.mercury.oceanschedules.process.common.externalwrapper.exception;

public class RecoverableException extends RuntimeException {

    public RecoverableException(String message, Throwable e) {
        super(message, e);
    }
}

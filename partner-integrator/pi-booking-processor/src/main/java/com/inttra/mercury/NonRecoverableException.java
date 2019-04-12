package com.inttra.mercury;

public class NonRecoverableException extends Exception {
    public NonRecoverableException(String message, Throwable ex) {
        super(message, ex);
    }

    public NonRecoverableException(Throwable ex) {
        super(ex);
    }
}

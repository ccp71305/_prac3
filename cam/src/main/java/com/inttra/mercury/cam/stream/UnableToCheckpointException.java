package com.inttra.mercury.cam.stream;

public class UnableToCheckpointException extends RuntimeException {
    public UnableToCheckpointException(String message, Throwable e) {
        super(message, e);
    }
}

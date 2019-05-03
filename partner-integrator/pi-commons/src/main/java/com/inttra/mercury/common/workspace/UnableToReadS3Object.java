package com.inttra.mercury.common.workspace;

public class UnableToReadS3Object extends RuntimeException {

    public UnableToReadS3Object(String message, Throwable cause) {
        super(message, cause);
    }
}

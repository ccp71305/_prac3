package com.inttra.mercury.watermill.commons.s3;

public class UnableToWriteToFile extends RuntimeException {

    public UnableToWriteToFile(String message, Throwable cause) {
        super(message, cause);
    }
}

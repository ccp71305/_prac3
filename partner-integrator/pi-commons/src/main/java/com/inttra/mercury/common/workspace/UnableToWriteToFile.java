package com.inttra.mercury.common.workspace;

public class UnableToWriteToFile extends RuntimeException {

    public UnableToWriteToFile(String message, Throwable cause) {
        super(message, cause);
    }
}

package com.inttra.mercury.oceanschedules.process.common.s3;

public class UnableToReadS3Object extends RuntimeException {

    public UnableToReadS3Object(String message, Throwable cause) {
        super(message, cause);
    }
}

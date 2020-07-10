package com.inttra.mercury.shippinginstruction.lambda;

public class S3ArchiveHandlerException extends RuntimeException {
    public S3ArchiveHandlerException() {
        super();
    }

    public S3ArchiveHandlerException(String message) {
        super(message);
    }

    public S3ArchiveHandlerException(String message, Throwable throwable) {
        super(message, throwable);
    }

    public S3ArchiveHandlerException(Throwable throwable) {
        super(throwable);
    }
}

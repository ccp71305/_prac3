package com.inttra.mercury.visibility.lambda;

public class VisibilityS3ArchiveException extends RuntimeException{
    public VisibilityS3ArchiveException() {
        super();
    }

    public VisibilityS3ArchiveException(String message) {
        super(message);
    }

    public VisibilityS3ArchiveException(String message, Throwable cause) {
        super(message, cause);
    }
}

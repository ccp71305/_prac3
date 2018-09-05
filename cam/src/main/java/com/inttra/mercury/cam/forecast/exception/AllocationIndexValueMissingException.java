package com.inttra.mercury.cam.forecast.exception;

public class AllocationIndexValueMissingException extends RuntimeException {
    public AllocationIndexValueMissingException() {
        super("Should save with values for indexing");
    }
}

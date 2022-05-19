package com.inttra.mercury.connections.model.PTUI;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class DuplicateRequestException extends RuntimeException{

    public DuplicateRequestException(String errorMessage, Throwable throwable) {
        super(errorMessage, throwable);
    }

    public DuplicateRequestException(String errorMessage) {
        super(errorMessage);
    }
}

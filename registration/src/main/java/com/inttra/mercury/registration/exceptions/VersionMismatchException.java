package com.inttra.mercury.registration.exceptions;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class VersionMismatchException extends RuntimeException {

    public VersionMismatchException(String message) {
        super(message);
    }
}

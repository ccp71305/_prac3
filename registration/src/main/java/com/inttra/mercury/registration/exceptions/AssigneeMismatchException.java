package com.inttra.mercury.registration.exceptions;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class AssigneeMismatchException extends RuntimeException {
    public AssigneeMismatchException(String message) {
        super(message);
        log.error("Assignee mismatch: {}", message);
    }
}

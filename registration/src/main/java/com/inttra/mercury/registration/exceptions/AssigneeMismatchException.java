package com.inttra.mercury.registration.exceptions;

import lombok.extern.slf4j.Slf4j;

import jakarta.ws.rs.NotAuthorizedException;

@Slf4j
public class AssigneeMismatchException extends NotAuthorizedException {
    public AssigneeMismatchException(String message) {
        super(message);
    }
}

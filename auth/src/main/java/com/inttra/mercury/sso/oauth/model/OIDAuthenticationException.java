package com.inttra.mercury.sso.oauth.model;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class OIDAuthenticationException extends RuntimeException{

    public OIDAuthenticationException(String message, Throwable throwable) {
        super(message, throwable);
        log.error(message, throwable);
    }

    public OIDAuthenticationException(String message) {
        super(message);
        log.error(message);
    }
    public OIDAuthenticationException(Throwable throwable) {
        super(throwable);
        log.error(throwable.getMessage(), throwable);
    }
}

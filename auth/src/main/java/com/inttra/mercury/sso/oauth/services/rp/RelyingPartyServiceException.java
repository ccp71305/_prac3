package com.inttra.mercury.sso.oauth.services.rp;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class RelyingPartyServiceException extends RuntimeException{

    public RelyingPartyServiceException(String errorMessage, Throwable throwable) {
        super(errorMessage, throwable);
    }
}

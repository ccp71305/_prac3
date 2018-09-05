package com.inttra.mercury.cam.contract.exceptions;

public class AccountIsNotFoundException extends RuntimeException {

    public AccountIsNotFoundException(String accountKey) {
        super(String.format("Account %s is not found.", accountKey));
    }
}

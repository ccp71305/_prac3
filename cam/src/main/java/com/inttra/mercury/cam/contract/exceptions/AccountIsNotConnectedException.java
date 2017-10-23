package com.inttra.mercury.cam.contract.exceptions;

public class AccountIsNotConnectedException extends RuntimeException {
    public AccountIsNotConnectedException(Integer accountId) {
        super(String.format("Account %d is not connected to user's company", accountId));
    }
}

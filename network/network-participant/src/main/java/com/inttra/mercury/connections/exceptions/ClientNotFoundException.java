package com.inttra.mercury.connections.exceptions;

public class ClientNotFoundException extends Exception {

    public static final String MESSAGE = "Cannot find specific client";

    public ClientNotFoundException() {
        super(MESSAGE);
    }

    public ClientNotFoundException(final Integer inttraCompanyId) {
        super(MESSAGE + ": " + inttraCompanyId);
    }
}

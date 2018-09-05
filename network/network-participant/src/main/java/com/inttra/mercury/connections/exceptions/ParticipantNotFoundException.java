package com.inttra.mercury.connections.exceptions;

public class ParticipantNotFoundException extends Exception {

    public static final String MESSAGE = "Cannot find specific pariticpant";

    public ParticipantNotFoundException() {
        super(MESSAGE);
    }

    public ParticipantNotFoundException(final Integer inttraCompanyId) {
        super(MESSAGE + ": " + inttraCompanyId);
    }
}

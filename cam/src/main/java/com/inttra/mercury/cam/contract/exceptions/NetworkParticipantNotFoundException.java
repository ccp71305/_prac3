package com.inttra.mercury.cam.contract.exceptions;

public class NetworkParticipantNotFoundException extends Exception {

    public static final String MESSAGE = "Cannot find network participant by inttraCompanyId: ";

    public NetworkParticipantNotFoundException(final Integer inttraCompanyId) {
        super(MESSAGE + inttraCompanyId);
    }

}

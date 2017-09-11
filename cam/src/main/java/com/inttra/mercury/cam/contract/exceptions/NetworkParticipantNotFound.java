package com.inttra.mercury.cam.contract.exceptions;

public class NetworkParticipantNotFound extends Exception {

    public static final String MESSAGE = "Cannot find network participant by inttraCompanyId: ";

    public NetworkParticipantNotFound(final Integer inttraCompanyId) {
        super(MESSAGE + inttraCompanyId);
    }

}

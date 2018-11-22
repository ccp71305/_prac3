package com.inttra.mercury.cfast.networkclients.participant;

public class NetworkParticipantNotFoundException extends RuntimeException {

    public static final String MESSAGE = "Cannot find network participant by inttraCompanyId: ";

    public NetworkParticipantNotFoundException(final Integer inttraCompanyId) {
        super(MESSAGE + inttraCompanyId);
    }

}

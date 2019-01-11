package com.inttra.mercury.cam.forecast.validator;

import com.google.inject.Inject;
import com.inttra.mercury.cam.core.service.external.ConnectionType;
import com.inttra.mercury.cam.core.service.external.NetworkParticipantServiceClient;

import java.util.Map;

import static java.util.Collections.singletonList;

public class PartnershipValidator {

    private final NetworkParticipantServiceClient networkParticipantServiceClient;

    @Inject
    public PartnershipValidator(NetworkParticipantServiceClient networkParticipantServiceClient) {
        this.networkParticipantServiceClient = networkParticipantServiceClient;
    }

    public boolean hasPartnership(Integer globalParticipantId, ConnectionType type, Integer participantId) {
        Map<Integer, Boolean> participantConnected = networkParticipantServiceClient
                .verifyConnectionBetweenParticipants(globalParticipantId, type.getType(), singletonList(participantId));

        return participantConnected.getOrDefault(participantId, false);
    }

    public boolean hasCarrierPartnership(Integer globalParticipantId, Integer participantId) {
        return hasPartnership(globalParticipantId, ConnectionType.CARRIER, participantId);
    }
}

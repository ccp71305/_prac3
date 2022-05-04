package com.inttra.mercury.connections.service;

import com.google.inject.Inject;
import com.inttra.mercury.connections.model.ConnectionApproval;
import com.inttra.mercury.connections.model.ParticipantConnection;
import com.inttra.mercury.networkparticipant.model.ModuleType;

import java.util.List;

public class ConnectionMercuryService {

    private final ConnectionInvitationService connectionInvitationService;


    @Inject
    public ConnectionMercuryService(ConnectionInvitationService connectionInvitationService) {
        this.connectionInvitationService = connectionInvitationService;
    }


    public void approveCustomerConnection(List<ParticipantConnection> participantConnections) {
        participantConnections.forEach(participantConnection -> {
            connectionInvitationService.connect(participantConnection);
        });
    }
}

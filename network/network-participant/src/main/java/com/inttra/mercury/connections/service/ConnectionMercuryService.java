package com.inttra.mercury.connections.service;

import com.google.inject.Inject;
import com.inttra.mercury.connections.model.ParticipantConnection;
import com.inttra.mercury.util.JsonSupport;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Slf4j
public class ConnectionMercuryService {

    private final ConnectionInvitationService connectionInvitationService;
    private final ConnectionSearchService connectionSearchService;


    @Inject
    public ConnectionMercuryService(ConnectionInvitationService connectionInvitationService, ConnectionSearchService connectionSearchService) {
        this.connectionInvitationService = connectionInvitationService;
        this.connectionSearchService = connectionSearchService;
    }


    public void approveCustomerConnection(List<ParticipantConnection> participantConnections) {
        participantConnections.forEach(participantConnection -> {
            connectionInvitationService.connect(participantConnection);
        });
    }

    public void deleteCustomerConnection(List<ParticipantConnection> participantConnections) {
        participantConnections.forEach(participantConnection -> {
            if(connectionSearchService.foundConnection(participantConnection)) {
                log.info("Delete connection Request: " + JsonSupport.toJson(participantConnection));
                connectionInvitationService.delete(participantConnection);
            }
        });
    }
}

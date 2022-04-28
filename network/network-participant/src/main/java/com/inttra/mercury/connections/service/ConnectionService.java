package com.inttra.mercury.connections.service;

import com.google.inject.Inject;
import com.inttra.mercury.connections.model.ConnectionApproval;
import com.inttra.mercury.connections.model.ConnectionType;
import com.inttra.mercury.connections.model.ParticipantConnection;
import com.inttra.mercury.networkparticipant.model.ModuleType;
import org.mybatis.guice.transactional.Transactional;

import java.util.LinkedList;
import java.util.List;

public class ConnectionService {

    private final ConnectionMercuryService connectionMercuryService;
    private final ConnectionInttraService connectionInttraService;


    @Inject
    public ConnectionService(ConnectionMercuryService connectionMercuryService,
                             ConnectionInttraService connectionInttraService) {
        this.connectionMercuryService = connectionMercuryService;
        this.connectionInttraService = connectionInttraService;
    }


    @Transactional
    public void approveCustomerConnection(ConnectionApproval connectionApproval) {

        List<ParticipantConnection> participantConnections = this.getParticipantConnections(connectionApproval);
        connectionMercuryService.approveCustomerConnection(participantConnections);
        connectionInttraService.approveCustomerConnection(connectionApproval);
    }


    private List<ParticipantConnection> getParticipantConnections(ConnectionApproval connectionApproval) {
        List<ParticipantConnection> participantConnections = new LinkedList<>();

        connectionApproval.getConnections().forEach(customerConnection -> {
            List<String> moduleTypes = connectionInttraService.getModuleTypes(customerConnection);

            moduleTypes.forEach(module -> {
                ParticipantConnection participantConnection = ParticipantConnection.builder()
                        .sourceINTTRACompanyId(Integer.valueOf(customerConnection.getCustomerInttraCompanyId()))
                        .targetINTTRACompanyId(Integer.valueOf(customerConnection.getCarrierInttraCompanyId()))
                        .alias(customerConnection.getCompanyAlias())
                        .module(ModuleType.fromLegacyCode(module))
                        .type(ConnectionType.CARRIER)
                        .active(true)
                        .build();

                participantConnections.add(participantConnection);
            });
        });

        return participantConnections;
    }

}

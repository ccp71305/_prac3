package com.inttra.mercury.connections.service;

import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.connections.model.ConnectionApproval;
import com.inttra.mercury.connections.model.ConnectionType;
import com.inttra.mercury.connections.model.ParticipantConnection;
import com.inttra.mercury.networkparticipant.model.ModuleType;
import org.mybatis.guice.transactional.Transactional;

import java.util.ArrayList;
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
    public void approveCustomerConnection(InttraPrincipal loggedInUser, ConnectionApproval connectionApproval) {
        List<ParticipantConnection> participantConnections = getParticipantConnections(connectionApproval);
        validateUserForConnectionApproval(loggedInUser, participantConnections);
        connectionMercuryService.approveCustomerConnection(participantConnections);
        connectionInttraService.approveCustomerConnection(connectionApproval);
    }

    private void validateUserForConnectionApproval(InttraPrincipal loggedInUser, List<ParticipantConnection> participantConnections) {
        // Todo::
        /*
        1. LoggedIn User has to either Inttra Admin (Network Admin + 1000 Company)
        2. Or
           User with Company_User_Admin role and companyfunction should be carrier.(Carrier_VO/ Carrier_NVO)
           Else throw UserNotAuthorized error

           If Carrier, he should approve only the connection requests for this company

        * */
    }


    private List<ParticipantConnection> getParticipantConnections(ConnectionApproval connectionApproval) {
        List<ParticipantConnection> participantConnections = new ArrayList<>();

        connectionApproval.getConnections().forEach(customerConnection -> {
            List<ModuleType> moduleTypes = connectionInttraService.getModuleTypes(customerConnection);

            moduleTypes.forEach(moduleType -> {
                ParticipantConnection participantConnection = ParticipantConnection.builder()
                        .sourceINTTRACompanyId(Integer.valueOf(customerConnection.getCustomerInttraCompanyId()))
                        .targetINTTRACompanyId(Integer.valueOf(customerConnection.getCarrierInttraCompanyId()))
                        .alias(customerConnection.getCompanyAlias())
                        .module(moduleType)
                        .type(ConnectionType.CARRIER)
                        .active(true)
                        .build();

                participantConnections.add(participantConnection);
            });
        });

        return participantConnections;
    }

}

package com.inttra.mercury.connections.service;

import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.connections.model.ConnectionApproval;
import com.inttra.mercury.connections.model.ConnectionType;
import com.inttra.mercury.connections.model.CustomerConnection;
import com.inttra.mercury.connections.model.ParticipantConnection;
import com.inttra.mercury.networkparticipant.model.ModuleType;
import com.inttra.mercury.networkparticipant.model.NetworkFunction;
import com.inttra.mercury.networkparticipant.model.NetworkFunctionCodeType;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantService;
import org.mybatis.guice.transactional.Transactional;

import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Response;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class ConnectionService {

    public static final Integer INTTRA_COMPANY_ID = 1000;
    public static final String NETWORK_ADMIN = "NETWORK_ADMIN";
    public static final String COMPANY_USER_ADMIN = "COMPANY_USER_ADMIN";
    public static final String CARRIER_VO_FUNCTION = "Carrier_VO";
    public static final String CARRIER_NVO_FUNCTION = "Carrier_NVO";

    private final ConnectionMercuryService connectionMercuryService;
    private final ConnectionInttraService connectionInttraService;
    private final NetworkParticipantService networkParticipantService;

    @Inject
    public ConnectionService(ConnectionMercuryService connectionMercuryService,
                             ConnectionInttraService connectionInttraService,
                             NetworkParticipantService networkParticipantService) {
        this.connectionMercuryService = connectionMercuryService;
        this.connectionInttraService = connectionInttraService;
        this.networkParticipantService = networkParticipantService;
    }


    @Transactional
    public void approveCustomerConnection(InttraPrincipal loggedInUser, ConnectionApproval connectionApproval) {
        List<ParticipantConnection> participantConnections = getParticipantConnections(connectionApproval);
        validateConnectionApprovalRequest(loggedInUser, participantConnections, connectionApproval);
        connectionMercuryService.approveCustomerConnection(participantConnections);
        connectionInttraService.approveCustomerConnection(connectionApproval);
    }


    private void validateConnectionApprovalRequest(InttraPrincipal loggedInUser,
                                                   List<ParticipantConnection> participantConnections,
                                                   ConnectionApproval connectionApproval) {
        validateUserForConnectionApproval(loggedInUser, participantConnections);
        validateConnectionApprovalRequest(connectionApproval);
    }


    private void validateUserForConnectionApproval(InttraPrincipal loggedInUser, List<ParticipantConnection> participantConnections) {

        if(INTTRA_COMPANY_ID.equals(loggedInUser.getCompanyId()) && loggedInUser.getRoles().contains(NETWORK_ADMIN)) {
            return;
        } else if(loggedInUser.getRoles().contains(COMPANY_USER_ADMIN)) {
            List<NetworkFunction> companyFunctions = networkParticipantService.getNetworkParticipant(loggedInUser.getCompanyId().toString()).getNetworkFunction();
            if(companyFunctions != null && companyFunctions.size() > 0
                    && (companyFunctions.stream()
                            .anyMatch(function -> NetworkFunctionCodeType.Carrier_VO.equals(function.getFunctionCode()) ||
                                                  NetworkFunctionCodeType.Carrier_NVO.equals(function.getFunctionCode())) )) {
                for (ParticipantConnection participantConnection : participantConnections) {
                    if (!participantConnection.getTargetINTTRACompanyId().equals(loggedInUser.getCompanyId())) {
                        throw new WebApplicationException("Logged in user is not authorized to approve this request.", Response.Status.FORBIDDEN);
                    }
                }
                return;
            }
        }
        throw new WebApplicationException("Logged in user should be either Inttra Admin or Company User Admin", Response.Status.FORBIDDEN);
    }


    private void validateConnectionApprovalRequest(ConnectionApproval connectionApproval) {
        if (!hasDuplicateCompanyAlias(connectionApproval.getConnections())
                && !requestAliasFoundInDB(connectionApproval.getConnections())) {
            return;
        }
        throw new WebApplicationException("Connection approval request has duplicate company alias.", Response.Status.BAD_REQUEST);
    }


    private boolean hasDuplicateCompanyAlias(List<CustomerConnection> connections) {
        //for each carrier company & customer company pair should have unique company alias
        //so for duplicate company alias request is not valid.
        return connections.stream().map(CustomerConnection::getCompanyAlias).distinct().count() == connections.size();
    }


    private boolean requestAliasFoundInDB(List<CustomerConnection> connections) {
        return connections.stream().filter(
                Objects::nonNull).anyMatch(connection -> connectionInttraService.aliasMappingExists(connection));
    }


    private List<ParticipantConnection> getParticipantConnections(ConnectionApproval connectionApproval) {
        List<ParticipantConnection> participantConnections = new ArrayList<>();

        connectionApproval.getConnections().forEach(customerConnection -> {
            List<ModuleType> moduleTypes = connectionInttraService.getModuleTypesForLegacyModules(customerConnection);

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

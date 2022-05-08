package com.inttra.mercury.connections.service;

import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.connections.model.BulkConnectionRequest;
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
    public void approveCustomerConnection(InttraPrincipal loggedInUser, BulkConnectionRequest bulkConnectionRequest) {
        List<ParticipantConnection> participantConnections = getParticipantConnections(bulkConnectionRequest);
        validateConnectionApprovalRequest(loggedInUser, participantConnections, bulkConnectionRequest);
        connectionMercuryService.approveCustomerConnection(participantConnections);
        connectionInttraService.approveBulkCustomerConnections(bulkConnectionRequest);
    }



    private void validateConnectionApprovalRequest(InttraPrincipal loggedInUser,
                                                   List<ParticipantConnection> participantConnections,
                                                   BulkConnectionRequest BulkConnectionRequest) {
        validateUserForConnectionApproval(loggedInUser, participantConnections);
        validateConnectionApprovalRequest(BulkConnectionRequest);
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


    private void validateConnectionApprovalRequest(BulkConnectionRequest bulkConnectionRequest) {
        if (!hasDuplicateCompanyAlias(bulkConnectionRequest.getConnections())) {
            throw new WebApplicationException("Connection approval request has duplicate company alias.", Response.Status.BAD_REQUEST);
        }
        else {
            for (CustomerConnection conn : bulkConnectionRequest.getConnections()) {
                if(connectionInttraService.aliasMappingExists(conn)) {
                    throw new WebApplicationException(String.format("This Alias %s is already being used by carrier %s and customer %s", conn.getCompanyAlias(), conn.getCarrierInttraCompanyId(), conn.getCustomerInttraCompanyId()));
                }
            }
        }
    }


    private boolean hasDuplicateCompanyAlias(List<CustomerConnection> connections) {
        //for each carrier company & customer company pair should have unique company alias
        //so for duplicate company alias request is not valid.
        return connections.stream().map(CustomerConnection::getCompanyAlias).distinct().count() == connections.size();
    }


    private List<ParticipantConnection> getParticipantConnections(BulkConnectionRequest BulkConnectionRequest) {
        List<ParticipantConnection> participantConnections = new ArrayList<>();

        BulkConnectionRequest.getConnections().forEach(customerConnection -> {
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

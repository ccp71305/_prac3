package com.inttra.mercury.connections.service;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.connections.model.BulkConnectionRequest;
import com.inttra.mercury.connections.model.ConnectionRequest;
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

import static com.inttra.mercury.connections.service.ConnectionInttraService.DEFAULT;
import static com.inttra.mercury.connections.service.ConnectionInttraService.USER_ACTION_APPROVED;
import static com.inttra.mercury.connections.service.ConnectionInttraService.USER_ACTION_DECLINED;
import static com.inttra.mercury.connections.service.ConnectionInttraService.USER_ACTION_PENDING_ADD_INFO;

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
    public void bulkApproveConnections(InttraPrincipal loggedInUser, BulkConnectionRequest bulkConnectionRequest) {
        List<ParticipantConnection> participantConnections = getParticipantConnections(bulkConnectionRequest);
        validateConnectionApprovalRequest(loggedInUser, participantConnections, bulkConnectionRequest);
        connectionMercuryService.approveCustomerConnection(participantConnections);
        connectionInttraService.bulkApproveConnections(bulkConnectionRequest);
    }

    @Transactional
    public void bulkDeclineConnections(InttraPrincipal loggedInUser, BulkConnectionRequest bulkConnectionRequest) {
        List<ParticipantConnection> participantConnections = getParticipantConnections(bulkConnectionRequest);
        connectionMercuryService.deleteCustomerConnection(participantConnections);
        connectionInttraService.bulkDeclineConnections(bulkConnectionRequest);
    }

    @Transactional
    public void manageCustomerConnection(InttraPrincipal loggedInUser, ConnectionRequest connectionRequest) {
        connectionInttraService.prepConnectionRequest(connectionRequest);
        List<ParticipantConnection> participantConnections = getParticipantConnections(connectionRequest);
        validateManageConnectionRequest(loggedInUser, participantConnections, connectionRequest);
        manageMercuryConnections(connectionRequest, participantConnections);
        connectionInttraService.manageCustomerConnectionRequest(connectionRequest);

    }

    private void manageMercuryConnections(ConnectionRequest connectionRequest, List<ParticipantConnection> participantConnections) {
        if(!USER_ACTION_APPROVED.equalsIgnoreCase(connectionRequest.getCurrentMappingStatus())) {
            switch (connectionRequest.getApprovalAction()) {
                case USER_ACTION_DECLINED:
                    connectionMercuryService.deleteCustomerConnection(participantConnections);
                    break;

                case USER_ACTION_APPROVED:
                case USER_ACTION_PENDING_ADD_INFO:
                    connectionMercuryService.approveCustomerConnection(participantConnections);
                    break;

                default:
                    throw new IllegalArgumentException("Invalid user action");

            }
        }
    }


    private void validateConnectionApprovalRequest(InttraPrincipal loggedInUser,
                                                   List<ParticipantConnection> participantConnections,
                                                   BulkConnectionRequest bulkConnectionRequest) {
        validateUserForConnectionApproval(loggedInUser, participantConnections);
        validateConnectionApprovalRequest(bulkConnectionRequest);
    }

    private void validateManageConnectionRequest(InttraPrincipal loggedInUser, List<ParticipantConnection> participantConnections, ConnectionRequest connectionRequest) {
        validateUserForConnectionApproval(loggedInUser, participantConnections);
        validateConnectionRequest(connectionRequest);
    }

    private void validateConnectionRequest(ConnectionRequest connReq) {
        if(!Strings.isNullOrEmpty(connReq.getExistingSharedAlias())  && connReq.getDefaultSharedAlias().equalsIgnoreCase(connReq.getExistingSharedAlias())) {
            throw new IllegalArgumentException(String.format("The shared alias %s is already assigned to this account", connReq.getExistingSharedAlias()));

        } else if(!Strings.isNullOrEmpty(connReq.getNewSharedAlias()) && connReq.getNonDefaultSharedAlias().equalsIgnoreCase(connReq.getNewSharedAlias())) {
            throw new IllegalArgumentException(String.format("The shared alias %s is already assigned to this account", connReq.getNewSharedAlias()));

        }else if(DEFAULT.equalsIgnoreCase(connReq.getSharedAliasOperation()) &&
                !Strings.isNullOrEmpty(connReq.getDefaultSharedAlias())
                && Strings.isNullOrEmpty(connReq.getNewSharedAlias())
                && connectionInttraService.companyHasSharedAlias(connReq.getCarrierId(), connReq.getDefaultSharedAlias())) {
            // For default option,
            //      Default Shared Alias is present
            //      New Shared Alias is empty (requesting to delete)
            //      carrier has default shared alias mapping with other customers
            throw new IllegalArgumentException(String.format("This default Shared Alias %s cannot be deleted as it has already been assigned to other companies. " +
                    "Please contact Customer Experience Team for any updates.", connReq.getDefaultSharedAlias()));
        }else if(DEFAULT.equalsIgnoreCase(connReq.getSharedAliasOperation()) &&
                !Strings.isNullOrEmpty(connReq.getDefaultSharedAlias())
                && !Strings.isNullOrEmpty(connReq.getNewSharedAlias())
                && !connReq.getDefaultSharedAlias().equalsIgnoreCase(connReq.getNewSharedAlias())
                && connectionInttraService.companyHasSharedAlias(connReq.getCarrierId(), connReq.getDefaultSharedAlias())) {
            // For default option,
            //      Default Shared Alias is present
            //      New Shared Alias is preset (requesting to change)
            //      carrier has default shared alias mapping with other customers
            throw new IllegalArgumentException(String.format("This default Shared Alias %s cannot be changed as it has already been assigned to other companies. " +
                    "Please contact Customer Experience Team for any updates.", connReq.getDefaultSharedAlias()));
        }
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
                if(!Strings.isNullOrEmpty(conn.getCompanyAlias()) && connectionInttraService.aliasMappingExists(conn)) {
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

    private List<ParticipantConnection> getParticipantConnections(ConnectionRequest connectionRequest) {
        List<ParticipantConnection> participantConnections = new ArrayList<>();
        List<ModuleType> moduleTypes = connectionInttraService.getModuleTypesForLegacyServices(connectionRequest);

        moduleTypes.forEach(moduleType -> {
            ParticipantConnection participantConnection = ParticipantConnection.builder()
                    .sourceINTTRACompanyId(Integer.valueOf(connectionRequest.getPartnerCompanyId()))
                    .targetINTTRACompanyId(Integer.valueOf(connectionRequest.getCarrierId()))
                    .alias(connectionRequest.getNewCompanyAlias())
                    .module(moduleType)
                    .type(ConnectionType.CARRIER)
                    .active(true)
                    .build();
            participantConnections.add(participantConnection);
        });
        return participantConnections;

    }

}

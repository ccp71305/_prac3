package com.inttra.mercury.connections.service;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.connections.model.BulkConnectionRequest;
import com.inttra.mercury.connections.model.ConnectionRequest;
import com.inttra.mercury.connections.model.ConnectionType;
import com.inttra.mercury.connections.model.CustomerConnection;
import com.inttra.mercury.connections.model.PTUI.CarrierSettingsResponse;
import com.inttra.mercury.connections.model.PTUI.DuplicateRequestException;
import com.inttra.mercury.connections.model.PTUI.PTUIConnection;
import com.inttra.mercury.connections.model.PTUI.Payload;
import com.inttra.mercury.connections.model.PTUI.ServiceResponse;
import com.inttra.mercury.connections.model.ParticipantConnection;
import com.inttra.mercury.networkparticipant.model.ModuleType;
import com.inttra.mercury.networkparticipant.model.NetworkFunction;
import com.inttra.mercury.networkparticipant.model.NetworkFunctionCodeType;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantService;
import org.mybatis.guice.transactional.Transactional;

import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Response;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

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

        // Validate request
        validateUserForConnectionRequest(loggedInUser, participantConnections);
        if(!getDuplicateConnectionsFromRequest(bulkConnectionRequest).isEmpty()) {
            throw new DuplicateRequestException("Duplicate Requests Or Already existing request found.");
        }
        connectionMercuryService.approveCustomerConnection(participantConnections);
        connectionInttraService.bulkApproveConnections(bulkConnectionRequest);
    }

    @Transactional
    public void bulkDeclineConnections(InttraPrincipal loggedInUser, BulkConnectionRequest bulkConnectionRequest) {
        List<ParticipantConnection> participantConnections = getParticipantConnections(bulkConnectionRequest);
        validateUserForConnectionRequest(loggedInUser, participantConnections);
        connectionMercuryService.deleteCustomerConnection(participantConnections);
        connectionInttraService.bulkDeclineConnections(bulkConnectionRequest);
    }

    @Transactional
    public void manageCustomerConnection(InttraPrincipal loggedInUser, ConnectionRequest connectionRequest) {
        connectionInttraService.prepConnectionRequest(connectionRequest);
        List<ParticipantConnection> participantConnections = getParticipantConnections(connectionRequest);
        validateUserForConnectionRequest(loggedInUser, participantConnections);
        validateConnectionRequest(connectionRequest);
        manageMercuryConnections(connectionRequest, participantConnections);
        connectionInttraService.manageCustomerConnectionRequest(connectionRequest);

    }

    public ServiceResponse getPTUIServiceResponseForDuplicates(BulkConnectionRequest bulkConnectionRequest) {
        CarrierSettingsResponse response = CarrierSettingsResponse.builder()
                .duplicateAliases(getDuplicateConnectionsFromRequest(bulkConnectionRequest).stream()
                        .map(conn -> PTUIConnection.builder()
                                .companyAlias(conn.getCompanyAlias())
                                .customerId(conn.getCarrierInttraCompanyId())
                                .customerId(conn.getCustomerInttraCompanyId())
                                .build())
                        .collect(Collectors.toList()))
                .operationSuccessFlag("Duplicate")
                .build();

        return ServiceResponse.builder()
                .content(Payload.builder()
                        .carrierSettingsResponse(response)
                        .build())
                .build();
    }

    private void manageMercuryConnections(ConnectionRequest connectionRequest, List<ParticipantConnection> participantConnections) {
        if(!USER_ACTION_APPROVED.equalsIgnoreCase(connectionRequest.getCurrentMappingStatus())) {
            switch (connectionRequest.getApprovalAction()) {
                case USER_ACTION_DECLINED:
                    connectionMercuryService.deleteCustomerConnection(participantConnections);
                    break;

                case USER_ACTION_APPROVED:
                    connectionMercuryService.approveCustomerConnection(participantConnections);
                    break;

                case USER_ACTION_PENDING_ADD_INFO:
                    // Do nothing as mercury does not have request yet.
                    break;

                default:
                    throw new IllegalArgumentException("Invalid user action");

            }
        }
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



    private void validateUserForConnectionRequest(InttraPrincipal loggedInUser, List<ParticipantConnection> participantConnections) {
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
                        throw new WebApplicationException("Logged in user is not authorized for this request.", Response.Status.FORBIDDEN);
                    }
                }
                return;
            }
        }
        throw new WebApplicationException("Logged in user should be either Inttra Admin or Company User Admin", Response.Status.FORBIDDEN);
    }


    public List<CustomerConnection> getDuplicateConnectionsFromRequest(BulkConnectionRequest bulkConnectionRequest) {
        return Stream.of(getDuplicateRequestConnections(bulkConnectionRequest), getExistingConnectionsFromRequest(bulkConnectionRequest))
                .flatMap(Collection::stream)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    private List<CustomerConnection> getDuplicateRequestConnections(BulkConnectionRequest bulkConnectionRequest) {

        /** Group by CarrierId & Alias (as key) and number of occurances as value
         * Filter entries were occurances are more than 1 (duplicate)
        */
        final Map<String, Long> carrierIdAliasCountMap = bulkConnectionRequest.getConnections().stream()
                .filter(conn -> !Strings.isNullOrEmpty(conn.getCompanyAlias()))
                .collect(Collectors.groupingBy(CustomerConnection::getCarrierIdAliasConnectionFormat, Collectors.counting()))
                .entrySet()
                .stream().filter(entry -> entry.getValue() > 1)
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));

        return carrierIdAliasCountMap.isEmpty() ? Collections.emptyList() : bulkConnectionRequest.getConnections().stream()
                .filter(conn -> !Strings.isNullOrEmpty(conn.getCompanyAlias()))
                .filter(conn ->  carrierIdAliasCountMap.containsKey(conn.getCarrierIdAliasConnectionFormat()))
                .collect(Collectors.toList());

    }

    private List<CustomerConnection> getExistingConnectionsFromRequest(BulkConnectionRequest bulkConnectionRequest) {
        return bulkConnectionRequest.getConnections().stream()
                .filter(conn -> !Strings.isNullOrEmpty(conn.getCompanyAlias()))
                .filter(conn -> connectionInttraService.aliasMappingExists(conn))
                .collect(Collectors.toList());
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

package com.inttra.mercury.connections.service;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.alias.model.Alias;
import com.inttra.mercury.alias.model.OwnerEntityType;
import com.inttra.mercury.alias.service.ParticipantAliasMercuryService;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.connections.model.ConnectionType;
import com.inttra.mercury.connections.model.ParticipantConnection;
import com.inttra.mercury.connections.model.carrierconnections.BulkApprovalRequest;
import com.inttra.mercury.connections.model.carrierconnections.BulkDeclineRequest;
import com.inttra.mercury.connections.model.carrierconnections.CarrierConnectionDetail;
import com.inttra.mercury.connections.model.carrierconnections.CarrierConnectionRequest;
import com.inttra.mercury.networkparticipant.model.NetworkFunction;
import com.inttra.mercury.networkparticipant.model.NetworkFunctionCodeType;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.model.ParticipantHierarchy;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantService;
import com.inttra.mercury.util.CollectionSupport;
import com.inttra.mercury.util.JsonSupport;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Response;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

import static com.inttra.mercury.connections.service.Utils.hasCarrierApprovalRoles;
import static com.inttra.mercury.util.CommonConstants.INTTRA_COMPANY_ID_INTEGER;
import static com.inttra.mercury.util.CommonConstants.NETWORK_ADMIN_ROLE;

@Slf4j
public class ConnectionMercuryService {

    private final ConnectionInvitationService connectionInvitationService;
    private final ConnectionSearchService connectionSearchService;
    private final ParticipantAliasMercuryService participantAliasMercuryService;
    private final NetworkParticipantService networkParticipantService;

    @Inject
    public ConnectionMercuryService(ConnectionInvitationService connectionInvitationService,
                                    ConnectionSearchService connectionSearchService,
                                    ParticipantAliasMercuryService participantAliasMercuryService,
                                    NetworkParticipantService networkParticipantService) {
        this.connectionInvitationService = connectionInvitationService;
        this.connectionSearchService = connectionSearchService;
        this.participantAliasMercuryService = participantAliasMercuryService;
        this.networkParticipantService = networkParticipantService;
    }



    private void createSharedAlias(InttraPrincipal loggedInUser, String sharedAlias, List<CarrierConnectionDetail> connectionDetailList) {
        if(connectionDetailList != null && !Strings.isNullOrEmpty(sharedAlias)) {
            for (CarrierConnectionDetail connectionDetail : connectionDetailList) {
                CarrierConnectionRequest carrierConnectionRequest = connectionDetail.getCarrierConnectionRequest();
                if (carrierConnectionRequest == null) {
                    throw new IllegalStateException("Missing carrier connection request details");
                }

                List<Alias> aliasesFound = participantAliasMercuryService.findIfAliasExists(carrierConnectionRequest.getCarrierNetworkParticipantId(), carrierConnectionRequest.getCustomerNetworkParticipantId(), sharedAlias);
                if(aliasesFound != null && !aliasesFound.isEmpty()) {
                    aliasesFound.stream().forEach(alias -> {
                        alias.setLastModifiedBy(loggedInUser.getName());
                        participantAliasMercuryService.updateAliasAsShared(alias);
                    });
                }
                else{

                    Optional<Alias> alias = participantAliasMercuryService.create(Alias.builder()
                            .ownerType(OwnerEntityType.PARTICIPANT)
                            .ownerId(carrierConnectionRequest.getCarrierNetworkParticipantId())
                            .refId(carrierConnectionRequest.getCustomerNetworkParticipantId())
                            .alias(sharedAlias)
                            .active(true)
                            .defaultCompany(false)
                            .prime(false)
                            .lastModifiedBy(loggedInUser.getName())
                            .build());
                    participantAliasMercuryService.updateAliasAsShared(alias.get());
                }

            }
        }
    }

    /**
     * Create shared Alias for bulk Approval requests.
     * @param loggedInUser
     * @param bulkApprovalRequest
     */
    public void createSharedAlias(InttraPrincipal loggedInUser, BulkApprovalRequest bulkApprovalRequest) {
        String sharedAlias = !Strings.isNullOrEmpty(bulkApprovalRequest.getExistingSharedAlias()) ? bulkApprovalRequest.getExistingSharedAlias() : bulkApprovalRequest.getNewSharedAlias();
        if (!Strings.isNullOrEmpty(sharedAlias)) {
            createSharedAlias(loggedInUser, sharedAlias, bulkApprovalRequest.getConnectionDetails());
        }
    }

    public void bulkApproveConnections(InttraPrincipal loggedInUser, BulkApprovalRequest bulkApprovalRequest) {
        // Create Shared Alias is mercury
        if(!Strings.isNullOrEmpty(bulkApprovalRequest.getExistingSharedAlias()) || !Strings.isNullOrEmpty(bulkApprovalRequest.getNewSharedAlias())) {
            createSharedAlias(loggedInUser, bulkApprovalRequest);
        }
        approveCustomerConnection(loggedInUser, getParticipantConnections(bulkApprovalRequest));
    }

    // Manage connection
    public void approveConnection(InttraPrincipal loggedInUser, CarrierConnectionDetail connectionDetail) {
        String sharedAlias =  !Strings.isNullOrEmpty(connectionDetail.getExistingSharedAlias()) ? connectionDetail.getExistingSharedAlias() : connectionDetail.getNewSharedAlias();
        if (!Strings.isNullOrEmpty(sharedAlias)) {
            createSharedAlias(loggedInUser, sharedAlias, Collections.singletonList(connectionDetail));
        }
        approveCustomerConnection(loggedInUser, getParticipantConnections(connectionDetail));
    }

    public void approveCustomerConnection(InttraPrincipal loggedInUser, List<ParticipantConnection> participantConnections) {
        for (ParticipantConnection participantConnection : participantConnections) {
            if(!connectionSearchService.foundConnection(participantConnection)) {
                connectionInvitationService.addConnection(loggedInUser,participantConnection);
            }
        }
    }

    public void deleteCustomerConnection(List<ParticipantConnection> participantConnections) {
        participantConnections.forEach(participantConnection -> {
            if(connectionSearchService.foundConnection(participantConnection)) {
                log.info("Delete connection Request: " + JsonSupport.toJson(participantConnection));
                connectionInvitationService.delete(participantConnection);
            }
        });
    }

    public void validateBulkApproveConnections(InttraPrincipal loggedInUser, BulkApprovalRequest bulkApprovalRequest) {
        validateUserForConnectionRequest(loggedInUser, bulkApprovalRequest.getCarrierINTTRACompanyIdList());
    }

    public void validateManageConnections(InttraPrincipal loggedInUser, CarrierConnectionDetail carrierConnectionDetail) {
        validateUserForConnectionRequest(loggedInUser, Collections.singletonList(carrierConnectionDetail.getCarrierConnectionRequest().getCarrierINTTRACompanyId()));
    }

    public void validateBulkDeclineConnections(InttraPrincipal loggedInUser, BulkDeclineRequest bulkDeclineRequest) {
        validateUserForConnectionRequest(loggedInUser, bulkDeclineRequest.getCarrierINTTRACompanyIdList());
    }

    /**
     * Validate if logged-in user is authorized to perform action on mapping
     * 1. User has to Network Admin Or
     * 2. Carrier Function && Carrier Allowed Roles && request either belongs to current or child carrier company
     * @param loggedInUser
     * @param carrierINTTRACompanyIdList
     */
    private void validateUserForConnectionRequest(InttraPrincipal loggedInUser, List<Integer> carrierINTTRACompanyIdList) {
        if(carrierINTTRACompanyIdList == null || carrierINTTRACompanyIdList.isEmpty()) {
            throw new IllegalArgumentException("Atleast one carrier INTTRA CompanyId is required.");
        }

        if (INTTRA_COMPANY_ID_INTEGER.equals(loggedInUser.getCompanyId()) && loggedInUser.getAllRoles().contains(NETWORK_ADMIN_ROLE)) {
            return;
        } else {
            // Validate roles
            if(!hasCarrierApprovalRoles(loggedInUser)) {
                throw new WebApplicationException("Logged in user is not authorized for this request. - Missing role", Response.Status.FORBIDDEN);
            }

            NetworkParticipant networkParticipant = networkParticipantService.getNetworkParticipant(loggedInUser.getCompanyId().toString());

            // Validate Carrier Function
            List<NetworkFunctionCodeType> companyFunctionCodeTypes = (networkParticipant != null && networkParticipant.getNetworkFunction() != null) ?
                    networkParticipant.getNetworkFunction().stream().map(NetworkFunction::getFunctionCode).collect(Collectors.toList()) : Collections.emptyList();
            if(!Arrays.asList(NetworkFunctionCodeType.Carrier_VO,
                    NetworkFunctionCodeType.Carrier_NVO).stream()
                    .anyMatch(allowedFunctionType -> CollectionSupport.collectionHas(companyFunctionCodeTypes, allowedFunctionType))) {
                throw new WebApplicationException("Logged in user is not authorized for this request. - Missing Company Function", Response.Status.FORBIDDEN);
            }

            List<Integer> loggedInUserCompanyList = new ArrayList<>();
            loggedInUserCompanyList.add(loggedInUser.getCompanyId()); // add the primary company
            loggedInUserCompanyList.addAll(networkParticipantService.getAllChildren(loggedInUser.getCompanyId())
                    .stream().map(ParticipantHierarchy::getChildInttraCompanyId).collect(Collectors.toList())); // Add child companies


            if(carrierINTTRACompanyIdList != null) {
                carrierINTTRACompanyIdList.stream().forEach(carrierINTTRACompanyId -> {
                    if(!CollectionSupport.collectionHas(loggedInUserCompanyList, carrierINTTRACompanyId)) {
                        throw new WebApplicationException("Logged in user is not authorized for this request - Parent missing", Response.Status.FORBIDDEN);
                    }
                });
            }

            return;
        }
    }

    private List<ParticipantConnection> getParticipantConnections(BulkApprovalRequest bulkApprovalRequest) {
        if (bulkApprovalRequest != null && bulkApprovalRequest.getConnectionDetails() != null) {
            return bulkApprovalRequest.getConnectionDetails().stream().filter(Objects::nonNull)
                    .map(this::getParticipantConnections)
                    .flatMap(List::stream)
                    .collect(Collectors.toList());
        }
        return Collections.emptyList();
    }

    private List<ParticipantConnection> getParticipantConnections(CarrierConnectionDetail connectionDetail) {
        List<ParticipantConnection> participantConnections = new ArrayList<>();
        CarrierConnectionRequest carrierConnectionRequest = connectionDetail.getCarrierConnectionRequest();
        if (carrierConnectionRequest == null) {
            throw new IllegalStateException("Missing carrier connection request details");
        }

        // Create ParticipantConnection For each module
        carrierConnectionRequest.getModules().stream().forEach(moduleType -> {
            ParticipantConnection participantConnection = ParticipantConnection.builder()
                    .sourceNetworkParticipantId(carrierConnectionRequest.getCustomerNetworkParticipantId())
                    .sourceINTTRACompanyId(carrierConnectionRequest.getCustomerINTTRACompanyId())
                    .targetNetworkParticipantId(carrierConnectionRequest.getCarrierNetworkParticipantId())
                    .targetINTTRACompanyId(carrierConnectionRequest.getCarrierINTTRACompanyId())
                    .alias(connectionDetail.getCompanyAlias())
                    .module(moduleType)
                    .type(ConnectionType.CARRIER)
                    .active(true)
                    .build();
            participantConnections.add(participantConnection);
        });
        return participantConnections;
    }

}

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
import com.inttra.mercury.connections.model.carrierconnections.BulkApprovalRequest;
import com.inttra.mercury.connections.model.carrierconnections.BulkDeMapRequest;
import com.inttra.mercury.connections.model.carrierconnections.BulkDeclineRequest;
import com.inttra.mercury.connections.model.carrierconnections.CarrierConnectionDetail;
import com.inttra.mercury.connections.model.carrierconnections.CarrierConnectionRequest;
import com.inttra.mercury.connections.model.carrierconnections.ConnectionRequestStatus;
import com.inttra.mercury.connections.model.carrierconnections.ConnectionRequestStatusType;
import com.inttra.mercury.connections.model.carrierconnections.StatusReason;
import com.inttra.mercury.networkparticipant.model.ModuleType;
import com.inttra.mercury.networkparticipant.model.NetworkFunction;
import com.inttra.mercury.networkparticipant.model.NetworkFunctionCodeType;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.model.ParticipantHierarchy;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantService;
import com.inttra.mercury.util.CollectionSupport;
import com.inttra.mercury.util.JsonSupport;
import lombok.extern.slf4j.Slf4j;
import org.mybatis.guice.transactional.Transactional;

import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Response;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.inttra.mercury.connections.model.carrierconnections.ConnectionRequestStatusType.APPROVED;
import static com.inttra.mercury.connections.model.carrierconnections.ConnectionRequestStatusType.DECLINED;
import static com.inttra.mercury.connections.model.carrierconnections.ConnectionRequestStatusType.DE_MAPPED;
import static com.inttra.mercury.connections.service.ConnectionInttraService.DEFAULT;
import static com.inttra.mercury.connections.service.ConnectionInttraService.USER_ACTION_APPROVED;
import static com.inttra.mercury.connections.service.ConnectionInttraService.USER_ACTION_DECLINED;
import static com.inttra.mercury.connections.service.ConnectionInttraService.USER_ACTION_PENDING_ADD_INFO;
import static com.inttra.mercury.connections.service.Utils.addCarrierCommentsDataFieldToConnectionRequest;
import static com.inttra.mercury.connections.service.Utils.addCompanyAliasDataFieldToConnectionRequest;
import static com.inttra.mercury.connections.service.Utils.addSharedAliasDataFieldToConnectionRequest;
import static com.inttra.mercury.connections.service.Utils.validateLoggedInUserAsINTTRAAdmin;
import static com.inttra.mercury.connections.service.Utils.validateLoggedInUserForLegacyOperations;
import static com.inttra.mercury.util.CommonConstants.CARRIER_ACCOUNT_APPROVAL_LEGACY_ROLE;
import static com.inttra.mercury.util.CommonConstants.CARRIER_SECURITY_ADMINISTRATOR_LEGACY_ROLE;
import static com.inttra.mercury.util.CommonConstants.CARRIER_SUPER_USER_LEGACY_ROLE;
import static com.inttra.mercury.util.CommonConstants.COMPANY_USER_ADMIN_ROLE;
import static com.inttra.mercury.util.CommonConstants.INTTRA_COMPANY_ID_INTEGER;
import static com.inttra.mercury.util.CommonConstants.NETWORK_ADMIN_ROLE;

@Slf4j
public class ConnectionService {

    private final ConnectionMercuryService connectionMercuryService;
    private final ConnectionInttraService connectionInttraService;
    private final NetworkParticipantService networkParticipantService;
    private final CarrierConnectionService carrierConnectionService;

    @Inject
    public ConnectionService(ConnectionMercuryService connectionMercuryService,
                             ConnectionInttraService connectionInttraService,
                             NetworkParticipantService networkParticipantService,
                             CarrierConnectionService carrierConnectionService) {
        this.connectionMercuryService = connectionMercuryService;
        this.connectionInttraService = connectionInttraService;
        this.networkParticipantService = networkParticipantService;
        this.carrierConnectionService = carrierConnectionService;
    }

    @Transactional
    public void bulkApproveConnections(InttraPrincipal loggedInUser, BulkConnectionRequest bulkConnectionRequest) {
        List<ParticipantConnection> participantConnections = getParticipantConnections(bulkConnectionRequest);

        // Validate request
        validateUserForConnectionRequest(loggedInUser, participantConnections);
        if(!getDuplicateConnectionsFromRequest(bulkConnectionRequest).isEmpty()) {
            throw new DuplicateRequestException("Duplicate Requests Or Already existing request found.");
        }
        connectionMercuryService.approveCustomerConnection(loggedInUser, participantConnections);
        connectionInttraService.bulkApproveConnections(bulkConnectionRequest);
    }

    /**
     * Approve Connections in Bulk V2 (new process)
     * 1. Create Connections in Networks.
     * 2. Create ConnectionRequest in Legacy
     * 3. Approve ConnectionRequest in Legacy
     * 4. Set the ConnectionRequest to Approved
     * @param bulkApprovalRequest
     */
    @Transactional
    public void approveConnectionsInBulk(InttraPrincipal loggedInUser, BulkApprovalRequest bulkApprovalRequest) {
        log.info("Bulk Approval Request - " + JsonSupport.toJson(bulkApprovalRequest));
        try {
            validateLoggedInUserForLegacyOperations(loggedInUser);
            loadAndValidateDetails(bulkApprovalRequest);

            connectionMercuryService.validateBulkApproveConnections(loggedInUser, bulkApprovalRequest);
            connectionInttraService.validateBulkApprovalConnections(bulkApprovalRequest);

            // create connections in network
            connectionMercuryService.bulkApproveConnections(loggedInUser, bulkApprovalRequest);

            // create connection requests
            createLegacyConnectionRequests(loggedInUser, bulkApprovalRequest);
            // create connections in legacy
            connectionInttraService.bulkApproveConnections(loggedInUser, bulkApprovalRequest);

            // Set all connections to approved
            bulkApprovalRequest.getConnectionDetails().stream()
                    .filter(Objects::nonNull)
                    .forEach(connectionDetail -> {
                        connectionDetail.setStatus(APPROVED);
                        connectionDetail.setNewSharedAlias(bulkApprovalRequest.getNewSharedAlias());
                        connectionDetail.setExistingSharedAlias(bulkApprovalRequest.getExistingSharedAlias());
                        connectionDetail.setCarrierComments(bulkApprovalRequest.getCarrierComments());
                        updateConnectionStatus(loggedInUser, connectionDetail);
                    });
        }
        catch (Exception ex) {
            log.error(String.format("Exception during bulk approval: %s -  Error: %s", JsonSupport.toJson(bulkApprovalRequest), ex.getMessage()), ex);
            throw ex;
        }
    }


    @Transactional
    public void declineConnectionsInBulk(InttraPrincipal loggedInUser, BulkDeclineRequest bulkDeclineRequest) {
        log.info("Bulk Decline Request - " + JsonSupport.toJson(bulkDeclineRequest));
        try {
            validateLoggedInUserForLegacyOperations(loggedInUser);
            loadAndValidateDetails(bulkDeclineRequest);
            connectionMercuryService.validateBulkDeclineConnections(loggedInUser, bulkDeclineRequest);

            // decline status update
            bulkDeclineRequest.getConnectionDetails().stream()
                    .filter(Objects::nonNull)
                    .forEach(connectionDetail -> {
                        connectionDetail.setStatus(DECLINED);
                        connectionDetail.setStatusReasonIds(bulkDeclineRequest.getDeclineReasonIds());
                        connectionDetail.setCarrierComments(bulkDeclineRequest.getCarrierComments());
                        updateConnectionStatus(loggedInUser, connectionDetail);
                    });
        }
        catch (Exception ex) {
            log.error(String.format("Exception during bulk decline: %s -  Error: %S", JsonSupport.toJson(bulkDeclineRequest), ex.getMessage()), ex);
            throw ex;
        }
    }

    @Transactional
    public void manageConnections(InttraPrincipal loggedInUser, CarrierConnectionDetail carrierConnectionDetail) {
        log.info("Manage connection request - " + JsonSupport.toJson(carrierConnectionDetail));
        try {
            validateLoggedInUserForLegacyOperations(loggedInUser);
            loadAndValidateDetails(carrierConnectionDetail);

            switch (carrierConnectionDetail.getStatus()) {
                case APPROVED:
                    approveConnection(loggedInUser, carrierConnectionDetail);
                    break;

                case PENDING_ADDITIONAL_INFO:
                    requestForAdditionalInfo(loggedInUser, carrierConnectionDetail);
                    break;

                case DECLINED:
                    declineConnection(loggedInUser, carrierConnectionDetail);
                    break;

                case DE_MAPPED:
                    de_mapConnection(loggedInUser, carrierConnectionDetail);
                    break;

                default:
                    throw new IllegalStateException("Invalid state");
            }
        }
        catch (Exception ex) {
            log.error(String.format("Exception during manage: %s -  Error: %s", JsonSupport.toJson(carrierConnectionDetail), ex.getMessage()), ex);
            throw ex;
        }
    }

    /**
     * Demap connections already approved.
     * @param loggedInUser
     * @param bulkDemapRequest
     */
    public void deMapConnectionsInBulk(InttraPrincipal loggedInUser, BulkDeMapRequest bulkDemapRequest) {
        log.info("Bulk Demap Request - " + JsonSupport.toJson(bulkDemapRequest));
        try {
            validateLoggedInUserForLegacyOperations(loggedInUser);
            validateLoggedInUserAsINTTRAAdmin(loggedInUser);
            loadAndValidateDetails(bulkDemapRequest);

            // decline status update
            bulkDemapRequest.getConnectionDetails().stream()
                    .filter(Objects::nonNull)
                    .forEach(connectionDetail -> {
                        connectionDetail.setCarrierComments(bulkDemapRequest.getCarrierComments());
                        de_mapConnection(loggedInUser, connectionDetail);
                    });
        }
        catch (Exception ex) {
            log.error(String.format("Exception during bulk demap: %s -  Error: %s", JsonSupport.toJson(bulkDemapRequest), ex.getMessage()), ex);
            throw ex;
        }
    }

    /**
     * Approves Connection (Single)
     * 1. validate the request in both Mercury & INTTRA
     * 2. Approve the connection (mercury)
     * 3. Approve the connection (create request and approve in INTTRA)
     * 4. Update status.
     * @param loggedInUser
     * @param carrierConnectionDetail
     */
    private void approveConnection(InttraPrincipal loggedInUser, CarrierConnectionDetail carrierConnectionDetail) {
        // Validation
        connectionMercuryService.validateManageConnections(loggedInUser, carrierConnectionDetail);
        connectionInttraService.validateApproveConnection(carrierConnectionDetail);

        // approve in mercury
        connectionMercuryService.approveConnection(loggedInUser, carrierConnectionDetail);

        // create request in INTTRA and Approve the connection.
        connectionInttraService.createOrUpdateBusinessPartnership(loggedInUser, carrierConnectionDetail.getCarrierConnectionRequest());
        connectionInttraService.approveConnection(loggedInUser, carrierConnectionDetail);

        // update connection request
        updateConnectionStatus(loggedInUser, carrierConnectionDetail);
    }


    private void requestForAdditionalInfo(InttraPrincipal loggedInUser, CarrierConnectionDetail carrierConnectionDetail) {
        // update connection request
        connectionMercuryService.validateManageConnections(loggedInUser, carrierConnectionDetail);
        updateConnectionStatus(loggedInUser, carrierConnectionDetail);
    }

    private void declineConnection(InttraPrincipal loggedInUser, CarrierConnectionDetail carrierConnectionDetail) {
        // update connection request
        connectionMercuryService.validateManageConnections(loggedInUser, carrierConnectionDetail);
        updateConnectionStatus(loggedInUser, carrierConnectionDetail);
    }

    /**
     * Demap Carrier connections previously approved.
     * @param loggedInUser
     * @param carrierConnectionDetail
     */
    private void de_mapConnection(InttraPrincipal loggedInUser, CarrierConnectionDetail carrierConnectionDetail) {
        validateLoggedInUserAsINTTRAAdmin(loggedInUser);
        log.info(String.format("De-map request initiated: CarrierConnectionRequestId: %s ", carrierConnectionDetail.getCarrierConnectionRequestId()));
        connectionMercuryService.deMapConnections(carrierConnectionDetail);

        connectionInttraService.deMapConnection(loggedInUser, carrierConnectionDetail);

        // update connection request
        updateConnectionStatus(loggedInUser, carrierConnectionDetail);
        log.info(String.format("De-map request ended: CarrierConnectionRequestId: %s ", carrierConnectionDetail.getCarrierConnectionRequestId()));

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
        manageMercuryConnections(loggedInUser, connectionRequest, participantConnections);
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

    private void updateConnectionStatus(InttraPrincipal inttraPrincipal, CarrierConnectionDetail connectionDetail) {
        CarrierConnectionRequest carrierConnectionRequest = connectionDetail.getCarrierConnectionRequest();
        if (carrierConnectionRequest == null) {
            throw new IllegalStateException("Missing carrier connection request details");
        }
        if (connectionDetail.getStatus() != null) {
            carrierConnectionRequest.setStatus(ConnectionRequestStatus.statusBuilder(connectionDetail.getStatus()).build());
        }

        if (connectionDetail.getStatusReasonIds() != null && !connectionDetail.getStatusReasonIds().isEmpty()) {
            carrierConnectionRequest.setReasonIds(connectionDetail.getStatusReasonIds());
        }

        addCarrierCommentsDataFieldToConnectionRequest(carrierConnectionRequest, connectionDetail.getCarrierComments());

        // Aliases are created or persisted only during Approvals.
        if(APPROVED.equals(connectionDetail.getStatus())) {
            String sharedAlias = !Strings.isNullOrEmpty(connectionDetail.getNewSharedAlias()) ? connectionDetail.getNewSharedAlias() : connectionDetail.getExistingSharedAlias();
            if(!Strings.isNullOrEmpty(sharedAlias)) {
                addSharedAliasDataFieldToConnectionRequest(carrierConnectionRequest, sharedAlias);
            }

            if(!Strings.isNullOrEmpty(connectionDetail.getCompanyAlias())) {
                addCompanyAliasDataFieldToConnectionRequest(carrierConnectionRequest, connectionDetail.getCompanyAlias());
            }
        }

        carrierConnectionService.updateCarrierConnectionStatus(inttraPrincipal, carrierConnectionRequest);
    }

    private void loadAndValidateDetails(BulkApprovalRequest bulkApprovalRequest) {
        if (bulkApprovalRequest.getConnectionDetails() != null) {
            for (CarrierConnectionDetail connectionDetail : bulkApprovalRequest.getConnectionDetails()) {
                CarrierConnectionRequest carrierConnectionRequest = carrierConnectionService.getCarrierConnectionRequestById(connectionDetail.getCarrierConnectionRequestId());

                // Validation 1: CarrierConnection Request should be present.
                if (carrierConnectionRequest == null) {
                    throw new IllegalArgumentException( "No carrier connection request found for requestId: " + connectionDetail.getCarrierConnectionRequestId());
                }

                // Validation 2: Only allowed state is "Pending Approval or Pending Info"
                List<ConnectionRequestStatusType> statusesAllowedForApproval = ConnectionRequestStatusType.getAllowedTransitionStatusesFor(APPROVED);
                if (!CollectionSupport.collectionHas(statusesAllowedForApproval, carrierConnectionRequest.getStatus().getType())) {
                    throw new IllegalArgumentException(String.format("Given Request %s is in %s status, Approval is only allowed for %s",
                            connectionDetail.getCarrierConnectionRequestId(),
                            carrierConnectionRequest.getStatus().getType().getDisplayValue(),
                            String.join(", ", statusesAllowedForApproval.stream().map(ConnectionRequestStatusType::getDisplayValue).collect(Collectors.toList()))));
                }

                carrierConnectionRequest.setMappingStatusReasons(new ArrayList<>()); // Flush the mappin reasons.

                connectionDetail.setCarrierConnectionRequest(carrierConnectionRequest);
            }

            // Validation 3. Either Existing or Shared Alias has to be present, not both.
            if (!Strings.isNullOrEmpty(bulkApprovalRequest.getExistingSharedAlias()) && !Strings.isNullOrEmpty(bulkApprovalRequest.getNewSharedAlias())) {
                throw new IllegalArgumentException("Either Existing SharedAlias Or New SharedAlias can be provided. Both at the same time is not allowed.");
            }
        }
    }

    private void loadAndValidateDetails(BulkDeclineRequest bulkDeclineRequest) {
        if(bulkDeclineRequest != null) {
            List<Integer> declineReasonIds = new ArrayList<>();
            if(bulkDeclineRequest.getDeclineReasonIds() != null) {
                declineReasonIds = bulkDeclineRequest.getDeclineReasonIds().stream().filter(Objects::nonNull).collect(Collectors.toList());
            }

            // Validation 1: Atleast 1 decline reason id is must
            if(declineReasonIds == null || declineReasonIds.isEmpty()) {
                throw new IllegalArgumentException("Must provide at least one reasonId");
            }

            List<StatusReason> declineMastStatusReasonList = carrierConnectionService.getStatusReasonList(ConnectionRequestStatusType.DECLINED);
            List<Integer> declinedMasterReasonIdList = declineMastStatusReasonList.stream().map(StatusReason::getReasonId).collect(Collectors.toList());

            // Validation 2: Must be a valid reason id
            if(declineReasonIds.stream().anyMatch(declineRequestReasonId -> !CollectionSupport.collectionHas(declinedMasterReasonIdList, declineRequestReasonId))) {
                throw new IllegalArgumentException(String.format("Invalid requestId found: Allowed reasonIds are : %s",
                        declinedMasterReasonIdList.stream().map(x -> x.toString()).collect(Collectors.joining(", "))));
            }

            for (CarrierConnectionDetail connectionDetail : bulkDeclineRequest.getConnectionDetails()) {
                CarrierConnectionRequest carrierConnectionRequest = carrierConnectionService.getCarrierConnectionRequestById(connectionDetail.getCarrierConnectionRequestId());

                // Validation 3: CarrierConnection Request should be present.
                if (connectionDetail == null) {
                    throw new IllegalArgumentException( "No carrier connection request found for requestId: " + connectionDetail.getCarrierConnectionRequestId());
                }

                // Populate Mapping Reasons
                List<String> mappingReasons = declineReasonIds.stream()
                        .map(declineReasonIdFromRequest -> getStatusReasonFor(declineMastStatusReasonList, declineReasonIdFromRequest))
                        .filter(Optional::isPresent)
                        .map(Optional::get)
                        .map(StatusReason::getReasonDescription)
                        .collect(Collectors.toList());
                carrierConnectionRequest.setMappingStatusReasons(mappingReasons);

                // Validation 4: Only allowed state is "Pending Approval or Pending Info"
                List<ConnectionRequestStatusType> statusesAllowedForDecline = ConnectionRequestStatusType.getAllowedTransitionStatusesFor(DECLINED);
                if (!CollectionSupport.collectionHas(statusesAllowedForDecline, carrierConnectionRequest.getStatus().getType())) {
                    throw new IllegalArgumentException(String.format("Given Request %s is in %s status, Decline is only allowed for %s",
                            connectionDetail.getCarrierConnectionRequestId(),
                            carrierConnectionRequest.getStatus().getType().getDisplayValue(),
                            String.join(", ", statusesAllowedForDecline.stream().map(ConnectionRequestStatusType::getDisplayValue).collect(Collectors.toList()))));
                }

                connectionDetail.setCarrierConnectionRequest(carrierConnectionRequest);
            }
        }
    }

    private void loadAndValidateDetails(CarrierConnectionDetail carrierConnectionDetail) {

        if (carrierConnectionDetail != null) {
            CarrierConnectionRequest carrierConnectionRequest = carrierConnectionService.getCarrierConnectionRequestById(carrierConnectionDetail.getCarrierConnectionRequestId());

            // Validation 1: CarrierConnection Request should be present.
            if (carrierConnectionDetail == null) {
                throw new IllegalArgumentException("No carrier connection request found for requestId: " + carrierConnectionDetail.getCarrierConnectionRequestId());
            }

            carrierConnectionDetail.validateForManageOperation();

            List<StatusReason> statusReasonsFromDB = carrierConnectionService.getStatusReasonList(carrierConnectionDetail.getStatus());
            List<Integer> statusReasonIdsFromRequest = carrierConnectionDetail.getStatusReasonIds();
            if(statusReasonsFromDB != null && !statusReasonsFromDB.isEmpty()
                    && statusReasonIdsFromRequest != null && !statusReasonIdsFromRequest.isEmpty()) {

                // Get ReasonIdList
                List<Integer> statusReasonIdsFromDB = statusReasonsFromDB.stream().map(StatusReason::getReasonId).collect(Collectors.toList());;
                if(carrierConnectionDetail.getStatusReasonIds().stream().anyMatch(statusReasonId -> !CollectionSupport.collectionHas(statusReasonIdsFromDB, statusReasonId))) {
                    throw new IllegalArgumentException(String.format("Invalid requestId found: Allowed reasonIds are : %s",
                            statusReasonIdsFromDB.stream().map(x -> x.toString()).collect(Collectors.joining(", "))));
                }

                // Populate Mapping Reasons
                List<String> mappingReasons = statusReasonIdsFromRequest.stream()
                        .map(statusReasonIdFromRequest -> getStatusReasonFor(statusReasonsFromDB, statusReasonIdFromRequest))
                        .filter(Optional::isPresent)
                        .map(Optional::get)
                        .map(StatusReason::getReasonDescription)
                        .collect(Collectors.toList());
                carrierConnectionRequest.setMappingStatusReasons(mappingReasons);
            }


            // Validation 4: Allowed Status validation
            List<ConnectionRequestStatusType> statusAllowed = ConnectionRequestStatusType.getAllowedTransitionStatusesFor(carrierConnectionDetail.getStatus());
            if (!CollectionSupport.collectionHas(statusAllowed, carrierConnectionRequest.getStatus().getType())) {
                throw new IllegalArgumentException(String.format("Given Request %s is in %s status, %s is only allowed for %s",
                        carrierConnectionDetail.getCarrierConnectionRequestId(),
                        carrierConnectionDetail.getStatus().getDisplayValue(),
                        carrierConnectionDetail.getStatus().getDisplayValue(),
                        String.join(", ", statusAllowed.stream().map(ConnectionRequestStatusType::getDisplayValue).collect(Collectors.toList()))));
            }

            // override modules for manage operations
            carrierConnectionRequest.setModules(carrierConnectionDetail.getServiceModules());
            carrierConnectionDetail.setCarrierConnectionRequest(carrierConnectionRequest);
        }
    }

    private Optional<StatusReason> getStatusReasonFor(List<StatusReason> statusReasonFromDB, Integer statusReasonId) {
        if(statusReasonFromDB == null || statusReasonId == null || statusReasonId <= 0) {
            return  Optional.empty();
        }
        return statusReasonFromDB.stream().filter(statusReason -> statusReason.getReasonId() == statusReasonId.intValue())
                .findFirst();
    }


    private void loadAndValidateDetails(BulkDeMapRequest bulkDeMapRequest) {
        if(bulkDeMapRequest != null) {
            List<Integer> demapReasonIds = new ArrayList<>();
            if(bulkDeMapRequest.getDemapReasonIds() != null) {
                demapReasonIds = bulkDeMapRequest.getDemapReasonIds().stream().filter(Objects::nonNull).collect(Collectors.toList());
            }

            // Validation 1: Atleast 1 demap reason id is must
            if(demapReasonIds == null || demapReasonIds.isEmpty()) {
                throw new IllegalArgumentException("Must provide at least one reasonId");
            }

            List<StatusReason> demapMasterStatusReasonList = carrierConnectionService.getStatusReasonList(ConnectionRequestStatusType.DE_MAPPED);
            List<Integer> demapMasterReasonIds = demapMasterStatusReasonList.stream().map(StatusReason::getReasonId).collect(Collectors.toList());

            // Validation 2: Must be a valid reason id
            if(demapReasonIds.stream().anyMatch(demapRequestReasonId -> !CollectionSupport.collectionHas(demapMasterReasonIds, demapRequestReasonId))) {
                throw new IllegalArgumentException(String.format("Invalid requestId found: Allowed reasonIds are : %s",
                        demapMasterReasonIds.stream().map(x -> x.toString()).collect(Collectors.joining(", "))));
            }

            for (CarrierConnectionDetail connectionDetail : bulkDeMapRequest.getConnectionDetails()) {
                CarrierConnectionRequest carrierConnectionRequest = carrierConnectionService.getCarrierConnectionRequestById(connectionDetail.getCarrierConnectionRequestId());

                // Validation 3: CarrierConnection Request should be present.
                if (connectionDetail == null) {
                    throw new IllegalArgumentException( "No carrier connection request found for requestId: " + connectionDetail.getCarrierConnectionRequestId());
                }

                // Populate Mapping Reasons
                List<String> mappingReasons = demapReasonIds.stream()
                        .map(demapReasonIdFromRequest -> getStatusReasonFor(demapMasterStatusReasonList, demapReasonIdFromRequest))
                        .filter(Optional::isPresent)
                        .map(Optional::get)
                        .map(StatusReason::getReasonDescription)
                        .collect(Collectors.toList());
                carrierConnectionRequest.setMappingStatusReasons(mappingReasons);

                // Validation 4: Only allowed state is "Approved"
                List<ConnectionRequestStatusType> statusesAllowedForDecline = ConnectionRequestStatusType.getAllowedTransitionStatusesFor(DE_MAPPED);
                if (!CollectionSupport.collectionHas(statusesAllowedForDecline, carrierConnectionRequest.getStatus().getType())) {
                    throw new IllegalArgumentException(String.format("Given Request %s is in %s status, Decline is only allowed for %s",
                            connectionDetail.getCarrierConnectionRequestId(),
                            carrierConnectionRequest.getStatus().getType().getDisplayValue(),
                            String.join(", ", statusesAllowedForDecline.stream().map(ConnectionRequestStatusType::getDisplayValue).collect(Collectors.toList()))));
                }

                connectionDetail.setCarrierConnectionRequest(carrierConnectionRequest);
                connectionDetail.setServiceModules(carrierConnectionRequest.getModules());
                connectionDetail.setStatusReasonIds(demapReasonIds);
                connectionDetail.setStatus(DE_MAPPED);
            }
        }
    }

    private void createLegacyConnectionRequests(InttraPrincipal loggedInUser, BulkApprovalRequest bulkApprovalRequest) {
        if (bulkApprovalRequest.getConnectionDetails() != null) {
            bulkApprovalRequest.getConnectionDetails().stream()
                    .filter(Objects::nonNull)
                    .forEach(connectionDetail -> {
                            connectionInttraService.createOrUpdateBusinessPartnership(loggedInUser, connectionDetail.getCarrierConnectionRequest());
                    });
        }
    }

    private void manageMercuryConnections(InttraPrincipal loggedInUser, ConnectionRequest connectionRequest, List<ParticipantConnection> participantConnections) {
        if(!USER_ACTION_APPROVED.equalsIgnoreCase(connectionRequest.getCurrentMappingStatus())) {
            switch (connectionRequest.getApprovalAction()) {
                case USER_ACTION_DECLINED:
                    connectionMercuryService.deleteCustomerConnection(participantConnections);
                    break;

                case USER_ACTION_APPROVED:
                    connectionMercuryService.approveCustomerConnection(loggedInUser, participantConnections);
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


    /**
     * Validate if logged-in user is authorized to perform action on mapping
     * 1. User has to Network Admin Or
     * 2. Carrier Function && Carrier Allowed Roles && request either belongs to current or child carrier company
     * @param loggedInUser
     * @param participantConnections
     */
    private void validateUserForConnectionRequest(InttraPrincipal loggedInUser, List<ParticipantConnection> participantConnections) {
        if(INTTRA_COMPANY_ID_INTEGER.equals(loggedInUser.getCompanyId()) && loggedInUser.getAllRoles().contains(NETWORK_ADMIN_ROLE)) {
            return;
        } else {
            // Validate roles
            if(!hasCarrierAllowedRole(loggedInUser)) {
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

            for (ParticipantConnection participantConnection : participantConnections) {
                if(!CollectionSupport.collectionHas(loggedInUserCompanyList, participantConnection.getTargetINTTRACompanyId())) {
                    throw new WebApplicationException("Logged in user is not authorized for this request - Parent missing", Response.Status.FORBIDDEN);
                }
            }

            return;
        }
    }

    private boolean hasCarrierAllowedRole(InttraPrincipal loggedInUser) {
        return Arrays.asList(COMPANY_USER_ADMIN_ROLE, CARRIER_ACCOUNT_APPROVAL_LEGACY_ROLE,
                CARRIER_SECURITY_ADMINISTRATOR_LEGACY_ROLE, CARRIER_SUPER_USER_LEGACY_ROLE)
                .stream()
                .anyMatch(allowedRole -> CollectionSupport.collectionHas(loggedInUser.getAllRoles(), allowedRole));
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

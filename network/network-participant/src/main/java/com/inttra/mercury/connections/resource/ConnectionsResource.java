package com.inttra.mercury.connections.resource;

import com.codahale.metrics.annotation.Timed;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.connections.exceptions.ClientNotFoundException;
import com.inttra.mercury.connections.exceptions.ParticipantNotFoundException;
import com.inttra.mercury.connections.model.BulkConnectionRequest;
import com.inttra.mercury.connections.model.Connection;
import com.inttra.mercury.connections.model.ConnectionRequest;
import com.inttra.mercury.connections.model.ConnectionType;
import com.inttra.mercury.connections.model.PTUI.CarrierSettingsResponse;
import com.inttra.mercury.connections.model.PTUI.CustomerConnectionManageResponse;
import com.inttra.mercury.connections.model.PTUI.DuplicateRequestException;
import com.inttra.mercury.connections.model.PTUI.PTUIConnection;
import com.inttra.mercury.connections.model.PTUI.Payload;
import com.inttra.mercury.connections.model.PTUI.ServiceResponse;
import com.inttra.mercury.connections.model.ParticipantConnection;
import com.inttra.mercury.connections.persistence.model.mercury.ConnectionsAuditTrail;
import com.inttra.mercury.connections.persistence.model.mercury.Feature;
import com.inttra.mercury.connections.service.ConnectionInvitationService;
import com.inttra.mercury.connections.service.ConnectionSearchService;
import com.inttra.mercury.connections.service.ConnectionService;
import com.inttra.mercury.connections.service.ConnectionsAuditTrailService;
import com.inttra.mercury.connections.service.InvitationValidationService;
import com.inttra.mercury.networkparticipant.model.ModuleType;
import com.inttra.mercury.util.JsonSupport;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.validator.constraints.NotEmpty;

import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.SecurityContext;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import static com.inttra.mercury.util.CommonConstants.CARRIER_ACCOUNT_APPROVAL_LEGACY_ROLE;
import static com.inttra.mercury.util.CommonConstants.CARRIER_SECURITY_ADMINISTRATOR_LEGACY_ROLE;
import static com.inttra.mercury.util.CommonConstants.CARRIER_SUPER_USER_LEGACY_ROLE;
import static com.inttra.mercury.util.CommonConstants.COMPANY_USER_ADMIN_ROLE;
import static com.inttra.mercury.util.CommonConstants.NETWORK_ADMIN_ROLE;

@Singleton
@Path("/connections")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Slf4j
public class ConnectionsResource {

    private final ConnectionSearchService connectionSearchService;
    private final ConnectionInvitationService connectionInvitationService;
    private final InvitationValidationService invitationValidationService;
    private final ConnectionService connectionService;
    private final ConnectionsAuditTrailService connAuditTrailService;

    private static final String SUCCESS_RESPONSE_MESSAGE = "Success";
    private static final String FAILED_RESPONSE_MESSAGE = "Failed";
    private static final String DUPLICATE_RESPONSE_MESSAGE = "Duplicate";

    private static final String CONNECTION_MAPPING_SUCCESS_FORMAT = "Connection Mapping succeeded via - %s with request %s";
    private static final String CONNECTION_MAPPING_ERRORED_FORMAT = "Connection Mapping Errored via - %s with request %s and exception: %s";

    @Inject
    public ConnectionsResource(final ConnectionSearchService connectionSearchService,
                               ConnectionInvitationService connectionInvitationService,
                               InvitationValidationService invitationValidationService,
                               ConnectionService connectionService,
                               ConnectionsAuditTrailService connAuditTrailService) {
        this.connectionSearchService = connectionSearchService;
        this.connectionInvitationService = connectionInvitationService;
        this.invitationValidationService = invitationValidationService;
        this.connectionService = connectionService;
        this.connAuditTrailService = connAuditTrailService;
    }


    /**
     * Search for user connections based on multiple criteria.
     *
     * @param type                - find only connections of specified type
     * @param module              - Which module
     * @param name                - name pattern to filter network participants names (optional)
     * @param includeSourceGlobal - return list of based on global hq of user's company if one exists.
     * @param onlyGlobalCompanies - search among global customers only (target participant is global)
     * @return list of connections which meet specified search criteria
     * @throws 404 if no result found, 400 if params are invalid
     */
    @GET
    @Timed
    public List<Connection> searchConnections(@Context SecurityContext securityContext,
                                              @NotNull @QueryParam("type") final ConnectionType type,
                                              @NotNull @QueryParam("module") String module,
                                              @QueryParam("name") final String name,
                                              @QueryParam("includeSourceGlobal") boolean includeSourceGlobal,
                                              @QueryParam("onlyGlobal") boolean onlyGlobalCompanies) {

        final InttraPrincipal principal = (InttraPrincipal) securityContext.getUserPrincipal();
        try {
            final Integer inttraCompanyId = Optional.ofNullable(principal)
                    .map(InttraPrincipal::getCompanyId)
                    .orElseThrow(ClientNotFoundException::new);

            ModuleType moduleType = ModuleType.fromCode(module);

            return connectionSearchService.search(type, moduleType, name, inttraCompanyId, includeSourceGlobal, onlyGlobalCompanies);
        } catch (ClientNotFoundException e) {
            throw new NotFoundException(e.getMessage());
        }
    }

    @GET
    @Timed
    @Path("/verify")
    public Map<Integer, Boolean> verifyConnection(
            @QueryParam("globalParticipantId") Integer globalParticipantId,
            @QueryParam("sourceId") Integer sourceId,
            @NotNull @QueryParam("type") ConnectionType type,
            @NotNull @QueryParam("module") String module,
            @NotEmpty @QueryParam("targetId") Set<Integer> idsToVerify) {
        ModuleType moduleType = ModuleType.fromCode(module);
        return connectionSearchService.
                verifyConnectionBetweenParticipants(globalParticipantId, sourceId, type, moduleType, idsToVerify);
    }
    

    @POST
    @Timed
    @Path("/link")
    @RolesAllowed({"NETWORK_ADMIN"})
    public Optional<Connection> connect(@Context SecurityContext securityContext, @NotNull @Valid ParticipantConnection participantConnection) {
        final InttraPrincipal principal = (InttraPrincipal) securityContext.getUserPrincipal();
        try {
            return connectionInvitationService.connect(principal, participantConnection);
        } catch (ParticipantNotFoundException e) {
            throw new NotFoundException(e.getMessage());
        }
    }

    @POST
    @Timed
    @Path("/unlink")
    @RolesAllowed({"NETWORK_ADMIN"})
    public void deleteConnection(@NotNull @Valid ParticipantConnection participantConnection) {
        try {
            connectionInvitationService.delete(participantConnection);
        } catch (ParticipantNotFoundException e) {
            throw new NotFoundException(e.getMessage());
        }
    }


    @POST
    @Path("/bulkapprove")
    @RolesAllowed({NETWORK_ADMIN_ROLE,
            COMPANY_USER_ADMIN_ROLE,
            CARRIER_ACCOUNT_APPROVAL_LEGACY_ROLE,
            CARRIER_SECURITY_ADMINISTRATOR_LEGACY_ROLE,
            CARRIER_SUPER_USER_LEGACY_ROLE})
    public ServiceResponse bulkApproveConnections(@Context SecurityContext context, @NotNull @Valid BulkConnectionRequest bulkConnectionRequest) {
        try {
            final InttraPrincipal principal = (InttraPrincipal) context.getUserPrincipal();
            connectionService.bulkApproveConnections(principal, bulkConnectionRequest);
            log.info(String.format(CONNECTION_MAPPING_SUCCESS_FORMAT, "BULK-APPROVAL", JsonSupport.toJson(bulkConnectionRequest)));
            return getServiceResponse(CarrierSettingsResponse.builder()
                    .operationSuccessFlag(SUCCESS_RESPONSE_MESSAGE)
                    .build());
        }
        catch (DuplicateRequestException dupEx) {
            log.error(String.format(CONNECTION_MAPPING_ERRORED_FORMAT, "BULK-APPROVAL", JsonSupport.toJson(bulkConnectionRequest), dupEx));
            CarrierSettingsResponse response = CarrierSettingsResponse.builder()
                    .duplicateAliases(connectionService.getDuplicateConnectionsFromRequest(bulkConnectionRequest).stream()
                            .map(conn -> PTUIConnection.builder()
                                    .companyAlias(conn.getCompanyAlias())
                                    .carrierId(conn.getCarrierInttraCompanyId())
                                    .customerId(conn.getCustomerInttraCompanyId())
                                    .build())
                            .collect(Collectors.toList()))
                    .operationSuccessFlag(DUPLICATE_RESPONSE_MESSAGE)
                    .build();
            return getServiceResponse(response);
        }
        catch (Exception ex) {
            log.error(String.format(CONNECTION_MAPPING_ERRORED_FORMAT, "BULK-APPROVAL", JsonSupport.toJson(bulkConnectionRequest), ex));
            return getServiceResponse(CarrierSettingsResponse.builder()
                    .operationSuccessFlag(FAILED_RESPONSE_MESSAGE)
                    .errorList(Arrays.asList(ex.getMessage()))
                    .build());
        }
    }

    @POST
    @Path("/bulkdecline")
    @RolesAllowed({NETWORK_ADMIN_ROLE,
            COMPANY_USER_ADMIN_ROLE,
            CARRIER_ACCOUNT_APPROVAL_LEGACY_ROLE,
            CARRIER_SECURITY_ADMINISTRATOR_LEGACY_ROLE,
            CARRIER_SUPER_USER_LEGACY_ROLE})
    public ServiceResponse bulkDeclineConnections(@Context SecurityContext context, @NotNull @Valid BulkConnectionRequest bulkConnectionRequest) {
        try {
            final InttraPrincipal principal = (InttraPrincipal) context.getUserPrincipal();
            connectionService.bulkDeclineConnections(principal, bulkConnectionRequest);
            log.info(String.format(CONNECTION_MAPPING_SUCCESS_FORMAT, "BULK-DECLINE", JsonSupport.toJson(bulkConnectionRequest)));
            return getServiceResponse(CarrierSettingsResponse.builder()
                    .operationSuccessFlag(SUCCESS_RESPONSE_MESSAGE)
                    .build());
        }
        catch (Exception ex) {
            log.error(String.format(CONNECTION_MAPPING_ERRORED_FORMAT, "BULK-DECLINE", JsonSupport.toJson(bulkConnectionRequest), ex));
            return getServiceResponse(CarrierSettingsResponse.builder()
                    .operationSuccessFlag(FAILED_RESPONSE_MESSAGE)
                    .errorList(Arrays.asList(ex.getMessage()))
                    .build());
        }
    }

    @POST
    @Path("/manage")
    @RolesAllowed({NETWORK_ADMIN_ROLE,
            COMPANY_USER_ADMIN_ROLE,
            CARRIER_ACCOUNT_APPROVAL_LEGACY_ROLE,
            CARRIER_SECURITY_ADMINISTRATOR_LEGACY_ROLE,
            CARRIER_SUPER_USER_LEGACY_ROLE})
    public ServiceResponse manageConnection(@Context SecurityContext context, @NotNull @Valid ConnectionRequest connectionRequest) {
        try {
            final InttraPrincipal principal = (InttraPrincipal) context.getUserPrincipal();
            connectionService.manageCustomerConnection(principal, connectionRequest);
            log.info(String.format(CONNECTION_MAPPING_SUCCESS_FORMAT, "MANAGE-CONNECTION", JsonSupport.toJson(connectionRequest)));
            return getServiceResponse(CustomerConnectionManageResponse.builder()
                    .operationStatus(SUCCESS_RESPONSE_MESSAGE)
                    .build());
        }
        catch (Exception ex) {
            log.error(String.format(CONNECTION_MAPPING_ERRORED_FORMAT, "MANAGE-CONNECTION", JsonSupport.toJson(connectionRequest), ex));
            return getServiceResponse(CustomerConnectionManageResponse.builder()
                    .errorMessage(ex.getMessage())
                    .operationStatus(FAILED_RESPONSE_MESSAGE)
                    .build());
        }
    }


    @GET
    @Timed
    @Path("/audittrail")
    @RolesAllowed({"NETWORK_ADMIN", "COMPANY_USER_ADMIN"})
    public List<ConnectionsAuditTrail> getConnectionsAuditTrail(@Context SecurityContext securityConText,
                                                                @Valid @NotNull @QueryParam("audittrailId") String auditTrailId,
                                                                @Valid @NotBlank @QueryParam("feature") String featureStr) {
        return connAuditTrailService.getConnectionsAuditTrail(auditTrailId, Feature.fromCode(featureStr));
    }

    private ServiceResponse getServiceResponse (Object response) {
        Payload payload = Payload.builder().build();
        if(response instanceof CarrierSettingsResponse) {
            payload.setCarrierSettingsResponse((CarrierSettingsResponse) response);
        }
        else if(response instanceof CustomerConnectionManageResponse) {
            payload.setCustomerConnectionManageResponse((CustomerConnectionManageResponse) response);
        }
        return ServiceResponse.builder().content(payload).build();
    }
}


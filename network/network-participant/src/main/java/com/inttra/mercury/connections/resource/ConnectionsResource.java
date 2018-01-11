package com.inttra.mercury.connections.resource;

import com.codahale.metrics.annotation.Timed;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.connections.exceptions.ClientNotFoundException;
import com.inttra.mercury.connections.exceptions.InputValidationException;
import com.inttra.mercury.connections.exceptions.ParticipantNotFoundException;
import com.inttra.mercury.connections.model.*;
import com.inttra.mercury.connections.service.ConnectionInvitationService;
import com.inttra.mercury.connections.service.ConnectionSearchService;
import com.inttra.mercury.connections.service.InvitationValidationService;
import com.inttra.mercury.networkparticipant.model.ModuleType;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.validator.constraints.NotEmpty;

import javax.annotation.security.RolesAllowed;
import javax.inject.Inject;
import javax.inject.Singleton;
import javax.validation.Valid;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import javax.ws.rs.*;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.SecurityContext;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

@Singleton
@Path("/connections")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Slf4j
public class ConnectionsResource {

    private final ConnectionSearchService connectionSearchService;
    private final ConnectionInvitationService connectionInvitationService;
    private final InvitationValidationService invitationValidationService;

    @Inject
    public ConnectionsResource(final ConnectionSearchService connectionSearchService, ConnectionInvitationService connectionInvitationService, InvitationValidationService invitationValidationService) {
        this.connectionSearchService = connectionSearchService;
        this.connectionInvitationService = connectionInvitationService;
        this.invitationValidationService = invitationValidationService;
    }


    /**
     * Search for user connections based on multiple criteria.
     *
     * @param type                - find only connections of specified type
     * @param name                - name pattern to filter network participants names (optional)
     * @param onlyGlobalCustomers - search among global customers only (target participant is global)
     * @return list of connections which meet specified search criteria
     * @throws 404 if no result found, 400 if params are invalid
     */
    @GET
    @Timed
    public List<Connection> searchConnections(@Context SecurityContext securityContext,
                                              @NotNull @QueryParam("type") final ConnectionType type,
                                              @QueryParam("module") ModuleType module,
                                              @QueryParam("name") final String name,
                                              @QueryParam("onlyGlobal") boolean onlyGlobalCustomers) {

        //TODO: Remove the Hardcode of Module to CAM
        if (module == null) {
            module = ModuleType.ContainerAllocationManagement;
        }

        final InttraPrincipal principal = (InttraPrincipal) securityContext.getUserPrincipal();
        try {
            final Integer inttraCompanyId = Optional.ofNullable(principal)
                    .map(InttraPrincipal::getCompanyId)
                    .orElseThrow(ClientNotFoundException::new);
            return connectionSearchService.search(type, module, name, inttraCompanyId, onlyGlobalCustomers);
        } catch (ClientNotFoundException e) {
            throw new NotFoundException(e.getMessage());
        }
    }

    @GET
    @Timed
    @Path("verify")
    public Map<Integer, Boolean> verifyConnection(
            @NotNull @QueryParam("globalParticipantId") Integer globalParticipantId,
            @NotNull @QueryParam("type") ConnectionType type,
            @NotNull @QueryParam("module") ModuleType module,
            @NotEmpty @QueryParam("targetId") Set<Integer> idsToVerify) {

        //TODO: Remove the Hardcode of Module to CAM
        if (module == null) {
            module = ModuleType.ContainerAllocationManagement;
        }

        return connectionSearchService.
                verifyConnectionBetweenParticipants(globalParticipantId, type, module, idsToVerify);
    }

    @POST
    @Timed
    @Path("/invite")
    @RolesAllowed({"CONNECTION_EDIT"})
    public Optional<Connection> inviteCustomer(@Context SecurityContext securityContext,
                                               @NotNull @Valid ParticipantInvitation invitation) {
        try {
            final InttraPrincipal principal = (InttraPrincipal) securityContext.getUserPrincipal();
            final Integer inttraCompanyId = Optional.ofNullable(principal)
                    .map(InttraPrincipal::getCompanyId)
                    .orElseThrow(ClientNotFoundException::new);
            validateInvitation(invitation, inttraCompanyId);
            return connectionInvitationService.invite(inttraCompanyId, invitation);
        } catch (ClientNotFoundException e) {
            throw new NotFoundException(e.getMessage());
        }
    }

    private void validateInvitation(ParticipantInvitation invitation, Integer inttraCompanyId) {
        Set<String> validate = invitationValidationService.validate(inttraCompanyId, invitation);
        if (!validate.isEmpty()) {
            log.info("Validation Exceptions:");
            validate.forEach(log::info);
            throw new InputValidationException(validate);
        }
    }

    @GET
    @Path("/list-customers")
    public List<MigrationCustomer> getCustomers(@NotNull @Min(0) @QueryParam("from") Integer from,
                                                @NotNull @Min(1) @QueryParam("size") Integer size) {
        return connectionSearchService.getCustomers(from, size);
    }

    @POST
    @Timed
    @Path("/link")
    @RolesAllowed({"CONNECTION_EDIT"})
    public Optional<Connection> connect(@Context SecurityContext securityContext,
                                        @NotNull @Valid ParticipantConnection participantConnection) {
        try {
            final InttraPrincipal principal = (InttraPrincipal) securityContext.getUserPrincipal();
            final Integer inttraCompanyId = Optional.ofNullable(principal)
                    .map(InttraPrincipal::getCompanyId)
                    .orElseThrow(ClientNotFoundException::new);

            return connectionInvitationService.connect(inttraCompanyId, participantConnection);
        } catch (ClientNotFoundException | ParticipantNotFoundException e) {
            throw new NotFoundException(e.getMessage());
        }
    }

    @POST
    @Timed
    @Path("/unlink")
    @RolesAllowed({"CONNECTION_EDIT"})
    public void deleteConnection(@Context SecurityContext securityContext,
                                                @NotNull @Valid ParticipantConnection participantConnection) {
        try {
            final InttraPrincipal principal = (InttraPrincipal) securityContext.getUserPrincipal();
            final Integer inttraCompanyId = Optional.ofNullable(principal)
                    .map(InttraPrincipal::getCompanyId)
                    .orElseThrow(ClientNotFoundException::new);

            connectionInvitationService.delete(inttraCompanyId, participantConnection);
        } catch (ClientNotFoundException e) {
            throw new NotFoundException(e.getMessage());
        }
    }
}


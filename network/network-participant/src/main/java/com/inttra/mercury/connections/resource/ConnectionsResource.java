package com.inttra.mercury.connections.resource;

import com.codahale.metrics.annotation.Timed;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.connections.exceptions.ClientNotFoundException;
import com.inttra.mercury.connections.exceptions.InputValidationException;
import com.inttra.mercury.connections.exceptions.ParticipantNotFoundException;
import com.inttra.mercury.connections.model.Connection;
import com.inttra.mercury.connections.model.ConnectionType;
import com.inttra.mercury.connections.model.ParticipantConnection;
import com.inttra.mercury.connections.model.ParticipantInvitation;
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
import javax.validation.constraints.NotNull;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.NotFoundException;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.SecurityContext;
import java.awt.*;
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

            //For backward compatibility
            //TODO refactor cam server/ui to provide globalParent explicitly.
            if (moduleType == ModuleType.ContainerAllocationManagement) {
                includeSourceGlobal = true;
            }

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
            @NotNull @QueryParam("module") ModuleType module,
            @NotEmpty @QueryParam("targetId") Set<Integer> idsToVerify) {

        return connectionSearchService.
                verifyConnectionBetweenParticipants(globalParticipantId, sourceId, type, module, idsToVerify);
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

    @POST
    @Timed
    @Path("/link")
    @RolesAllowed({"NETWORK_ADMIN"})
    public Optional<Connection> connect(@NotNull @Valid ParticipantConnection participantConnection) {
        try {
            return connectionInvitationService.connect(participantConnection);
        } catch (ClientNotFoundException | ParticipantNotFoundException e) {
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
        } catch (ClientNotFoundException e) {
            throw new NotFoundException(e.getMessage());
        }
    }
}


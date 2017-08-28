package com.inttra.mercury.connections.resource;

import com.codahale.metrics.annotation.Timed;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.connections.exceptions.ClientNotFoundException;
import com.inttra.mercury.connections.model.Connection;
import com.inttra.mercury.connections.model.ConnectionType;
import com.inttra.mercury.connections.model.ParticipantInvitation;
import com.inttra.mercury.connections.service.ConnectionInvitationService;
import com.inttra.mercury.connections.service.ConnectionSearchService;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import javax.inject.Singleton;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import javax.ws.rs.BadRequestException;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.HeaderParam;
import javax.ws.rs.NotFoundException;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.HttpHeaders;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.SecurityContext;
import java.util.List;
import java.util.Optional;

@Singleton
@Path("/connections")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Slf4j
public class ConnectionsResource {

    private final ConnectionSearchService connectionSearchService;
    private final ConnectionInvitationService connectionInvitationService;

    @Inject
    public ConnectionsResource(final ConnectionSearchService connectionSearchService, ConnectionInvitationService connectionInvitationService) {
        this.connectionSearchService = connectionSearchService;
        this.connectionInvitationService = connectionInvitationService;
    }


    /**
     * Search for user connections based on multiple criteria.
     *
     * @param type        - find only connections of specified type
     * @param namePattern - name pattern to filter network participants names (optional)
     * @return list of connections which meet specified search criteria
     * @throws 404 if no result found, 400 if params are invalid
     */
    @GET
    @Timed
    public List<Connection> searchConnections(@Context SecurityContext securityContext,
                                              @HeaderParam(HttpHeaders.AUTHORIZATION) String token,
                                              @NotNull @QueryParam("type") final ConnectionType type,
                                              @QueryParam("name") final String namePattern) {
        if (ConnectionType.CUSTOMER.equals(type)) {
            final User user = (User) securityContext.getUserPrincipal();
            try {
                final Integer inttraCompanyId = Optional.ofNullable(user)
                        .map(User::getCompanyId)
                        .orElseThrow(ClientNotFoundException::new);
                return connectionSearchService.search(type, namePattern, inttraCompanyId, token);
            } catch (ClientNotFoundException e) {
                throw new NotFoundException(e.getMessage());
            }
        } else {
            throw new BadRequestException("Connection type not supported");
        }
    }

    @POST
    @Timed
    @Path("/invite")
    public Connection inviteCustomer(@Context SecurityContext securityContext,
                                     @HeaderParam(HttpHeaders.AUTHORIZATION) String token,
                                     @NotNull @Valid ParticipantInvitation invitation) {
        try {
            final User user = (User) securityContext.getUserPrincipal();
            final Integer inttraCompanyId = Optional.ofNullable(user)
                    .map(User::getCompanyId)
                    .orElseThrow(ClientNotFoundException::new);

            return connectionInvitationService.invite(inttraCompanyId, invitation, token);
        } catch (ClientNotFoundException e) {
            throw new NotFoundException(e.getMessage());
        }
    }
}


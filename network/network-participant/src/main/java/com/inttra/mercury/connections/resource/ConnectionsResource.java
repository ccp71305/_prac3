package com.inttra.mercury.connections.resource;

import com.codahale.metrics.annotation.Timed;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.connections.exceptions.ClientNotFoundException;
import com.inttra.mercury.connections.model.Connection;
import com.inttra.mercury.connections.model.ConnectionType;
import com.inttra.mercury.connections.model.ConnectionsSearchCriteria;
import com.inttra.mercury.connections.service.ConnectionsService;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import javax.inject.Singleton;
import javax.validation.constraints.NotNull;
import javax.ws.rs.BadRequestException;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.HeaderParam;
import javax.ws.rs.NotFoundException;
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

    private final ConnectionsService connectionsService;

    @Inject
    public ConnectionsResource(final ConnectionsService connectionsService) {
        this.connectionsService = connectionsService;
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

                final ConnectionsSearchCriteria criteria = new ConnectionsSearchCriteria(
                        type,
                        inttraCompanyId,
                        namePattern
                );
                
                return connectionsService.searchConnectionsByCriteria(criteria, token);
            } catch (ClientNotFoundException e) {
                throw new NotFoundException(e.getMessage());
            }
        } else {
            throw new BadRequestException("Connection type not supported");
        }
    }

}


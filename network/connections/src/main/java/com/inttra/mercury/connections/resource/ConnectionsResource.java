package com.inttra.mercury.connections.resource;

import com.codahale.metrics.annotation.Timed;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.connections.model.Connection;
import com.inttra.mercury.connections.model.ConnectionType;
import com.inttra.mercury.connections.persistence.ConnectionsDao;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import javax.inject.Singleton;
import javax.validation.constraints.NotNull;
import javax.ws.rs.BadRequestException;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.SecurityContext;
import java.util.List;

@Singleton
@Path("/connections")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Slf4j
public class ConnectionsResource {

    private final ConnectionsDao connectionsDao;

    @Inject
    public ConnectionsResource(final ConnectionsDao connectionsDao) {
        this.connectionsDao = connectionsDao;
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
    public List<Connection> searchConnections(@NotNull @QueryParam("type") final String type,
                                              @QueryParam("name") final String namePattern,
                                              @Context SecurityContext securityContext) {
        final String connectionType = type.toUpperCase();
        if (ConnectionType.CUSTOMER.name().equals(connectionType)) {
            final User user = (User) securityContext.getUserPrincipal();
            return connectionsDao.searchConnections(user.getCompanyId(), connectionType, namePattern);
        } else {
            throw new BadRequestException("Connection type not supported");
        }
    }
}

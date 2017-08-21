package com.inttra.mercury.connections.resource;

import com.codahale.metrics.annotation.Timed;
import com.google.common.collect.ImmutableList;
import com.inttra.mercury.aliases.model.Alias;
import com.inttra.mercury.aliases.model.OwnerEntityType;
import com.inttra.mercury.aliases.model.ReferencedEntityType;
import com.inttra.mercury.aliases.persistence.AliasesDao;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.connections.model.Connection;
import com.inttra.mercury.connections.model.ConnectionType;
import com.inttra.mercury.connections.persistence.ConnectionsDao;
import com.inttra.mercury.model.Identifier;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.model.NetworkParticipantIdentifierType;
import com.inttra.mercury.networkparticipant.persistence.NetworkParticipantDao;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import javax.inject.Singleton;
import javax.validation.constraints.NotNull;
import javax.ws.rs.BadRequestException;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.NotFoundException;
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
    private final NetworkParticipantDao networkParticipantDao;
    private final AliasesDao aliasesDao;

    @Inject
    public ConnectionsResource(final ConnectionsDao connectionsDao,
                               final NetworkParticipantDao networkParticipantDao,
                               final AliasesDao aliasesDao) {
        this.connectionsDao = connectionsDao;
        this.networkParticipantDao = networkParticipantDao;
        this.aliasesDao = aliasesDao;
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
                                              @NotNull @QueryParam("type") final ConnectionType type,
                                              @QueryParam("name") final String namePattern) {
        if (ConnectionType.CUSTOMER.equals(type)) {
            final User user = (User) securityContext.getUserPrincipal();
            final Integer inttraCompanyId = user.getCompanyId();
            if (inttraCompanyId != null) {
                final NetworkParticipant modelParticipant = createNetworkParticipantWithInttraCompanyId(inttraCompanyId);
                final List<NetworkParticipant> clients = networkParticipantDao.getNetworkParticipant(modelParticipant);
                if (clients != null) {
                    final NetworkParticipant client = clients.stream()
                            .findFirst()
                            .orElse(null);
                    if (client != null) {
                        final List<Connection> connections = findConnectionsForClient(client, type, namePattern);
                        return updateConnectionsWithAliasInformation(connections);
                    }
                }
            }
            throw new NotFoundException("Cannot find specific client");
        } else {
            throw new BadRequestException("Connection type not supported");
        }
    }

    private NetworkParticipant createNetworkParticipantWithInttraCompanyId(final Integer inttraCompanyId) {
        final NetworkParticipant modelParticipant = new NetworkParticipant();
        final Identifier<NetworkParticipantIdentifierType> tIdentifier = new Identifier<>();
        tIdentifier.setType(NetworkParticipantIdentifierType.inttraCompanyId);
        tIdentifier.setValue(String.valueOf(inttraCompanyId));
        modelParticipant.setIdentifier(ImmutableList.of(tIdentifier));
        return modelParticipant;
    }

    private List<Connection> findConnectionsForClient(final NetworkParticipant client,
                                                      final ConnectionType connectionType,
                                                      final String namePattern) {
        Integer globalParentId = client.getGlobalParentId();
        if (globalParentId == null) {
            globalParentId = client.getId();
        }
        return connectionsDao.searchConnections(globalParentId, connectionType, namePattern);
    }

    private List<Connection> updateConnectionsWithAliasInformation(final List<Connection> connections) {
        for (Connection connection : connections) {
            final int managingParticipantId = connection.getManagingParticipant().getId();
            final int targetParticipantId = connection.getParticipant().getId();
            final Alias alias = aliasesDao.getPrimaryAlias(OwnerEntityType.PARTICIPANT, managingParticipantId,
                                                     ReferencedEntityType.PARTICIPANT, targetParticipantId);
            if (alias != null) {
                connection.setAlias(alias.getAlias());
            }
        }
        return connections;
    }
}


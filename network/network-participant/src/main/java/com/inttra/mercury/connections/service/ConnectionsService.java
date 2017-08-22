package com.inttra.mercury.connections.service;

import com.amazonaws.util.CollectionUtils;
import com.google.common.collect.ImmutableList;
import com.google.inject.Inject;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.connections.exceptions.ClientNotFoundException;
import com.inttra.mercury.connections.model.Alias;
import com.inttra.mercury.connections.model.Connection;
import com.inttra.mercury.connections.model.ConnectionDetails;
import com.inttra.mercury.connections.model.ConnectionsSearchCriteria;
import com.inttra.mercury.connections.persistence.ConnectionsDao;
import com.inttra.mercury.model.Identifier;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.model.NetworkParticipantIdentifierType;
import com.inttra.mercury.networkparticipant.persistence.NetworkParticipantDao;
import com.inttra.mercury.rest.ServiceLocator;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.client.Client;
import javax.ws.rs.client.Invocation;
import javax.ws.rs.core.HttpHeaders;
import javax.ws.rs.core.MediaType;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
public class ConnectionsService {

    private static final String ALIAS_SERVICE = "alias";
    private static final String PARTICIPANT = "PARTICIPANT";

    private final ConnectionsDao connectionsDao;
    private final NetworkParticipantDao networkParticipantDao;
    private final Client jerseyClient;
    private final ServiceDefinition aliasService;

    @Inject
    public ConnectionsService(final ConnectionsDao connectionsDao,
                              final NetworkParticipantDao networkParticipantDao,
                              final Client jerseyClient,
                              final ServiceLocator serviceLocator) {
        this.connectionsDao = connectionsDao;
        this.networkParticipantDao = networkParticipantDao;
        this.jerseyClient = jerseyClient;
        this.aliasService = serviceLocator.findService(ALIAS_SERVICE, "GET")
                .orElseThrow(() -> new RuntimeException("Cannot find alias service"));
    }

    public List<Connection> searchConnectionsByCriteria(final ConnectionsSearchCriteria criteria,
                                                        final String auth_token) throws ClientNotFoundException {
        final NetworkParticipant client = findNetworkParticipantByInttraCompanyId(criteria.getGlobalParentId());
        final List<ConnectionDetails> connectionDetailsList = searchConnectionDetailsByCriteria(client, criteria);

        final Map<Integer, NetworkParticipant> localCache = new HashMap<>();
        return connectionDetailsList.stream()
                .map(connectionDetails -> toConnection(connectionDetails, localCache))
                .map(connectionDetails -> updateAliasInformation(connectionDetails, auth_token))
                .collect(Collectors.toList());
    }

    private NetworkParticipant findNetworkParticipantByInttraCompanyId(final Integer inttraCompanyId) throws ClientNotFoundException {
        final NetworkParticipant modelParticipant = createNetworkParticipantWithInttraCompanyId(inttraCompanyId);
        final List<NetworkParticipant> results = networkParticipantDao.getNetworkParticipant(modelParticipant);
        if (CollectionUtils.isNullOrEmpty(results)) {
            throw new ClientNotFoundException(inttraCompanyId);
        } else {
            return results.get(0);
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

    private List<ConnectionDetails> searchConnectionDetailsByCriteria(final NetworkParticipant client,
                                                                      ConnectionsSearchCriteria criteria) {
        if (client.getGlobalParentId() == null) {
            criteria = new ConnectionsSearchCriteria(
                    criteria.getConnectionType(),
                    client.getId(),
                    criteria.getNamePattern());
        }
        return connectionsDao.searchConnectionDetails(criteria);
    }

    private Connection toConnection(final ConnectionDetails connectionDetails,
                                    final Map<Integer, NetworkParticipant> localCache) {
        final Connection connection = new Connection();
        connection.setManagingParticipant(fromCache(localCache, connectionDetails.getManagingParticipantId()));
        connection.setParticipant(fromCache(localCache, connectionDetails.getParticipantId()));
        return connection;
    }

    private NetworkParticipant fromCache(final Map<Integer, NetworkParticipant> localCache,
                                         final Integer networkParticipantId) {
        return localCache.computeIfAbsent(networkParticipantId, networkParticipantDao::getNetworkParticipantById);
    }

    private Connection updateAliasInformation(final Connection connection, final String auth_token) {
        final int managingParticipantId = connection.getManagingParticipant().getId();
        final int targetParticipantId = connection.getParticipant().getId();
        final String alias = getAliasBetweenNetworkParticipants(managingParticipantId, targetParticipantId, auth_token);
        if (alias != null) {
            connection.setAlias(alias);
        }
        return connection;
    }

    private String getAliasBetweenNetworkParticipants(final int aliasOwnerId,
                                                      final int aliasRefId,
                                                      final String auth_token) {
        final Invocation.Builder request = jerseyClient.target(aliasService.getUri())
                .resolveTemplate("owner", PARTICIPANT)
                .resolveTemplate("ownerId", aliasOwnerId)
                .resolveTemplate("refType", PARTICIPANT)
                .queryParam("refId", aliasRefId)
                .request(MediaType.APPLICATION_JSON_TYPE)
                .header(HttpHeaders.AUTHORIZATION, auth_token);

        try {
            final Alias alias = request.method(aliasService.getMethod(), Alias.class);
            return alias.getAlias();
        } catch (Exception ex) {
            log.error("Cannot get alias between participants: " + aliasOwnerId + " and " + aliasRefId, ex);
            return null;
        }
    }
}

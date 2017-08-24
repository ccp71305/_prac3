package com.inttra.mercury.connections.service;

import com.amazonaws.util.CollectionUtils;
import com.google.common.collect.ImmutableList;
import com.google.inject.Inject;
import com.inttra.mercury.connections.exceptions.ClientNotFoundException;
import com.inttra.mercury.connections.model.Alias;
import com.inttra.mercury.connections.model.Connection;
import com.inttra.mercury.connections.model.ConnectionDetails;
import com.inttra.mercury.connections.model.ConnectionType;
import com.inttra.mercury.connections.model.ConnectionsSearchCriteria;
import com.inttra.mercury.connections.persistence.ConnectionsDao;
import com.inttra.mercury.model.Identifier;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.model.NetworkParticipantIdentifierType;
import com.inttra.mercury.networkparticipant.persistence.NetworkParticipantDao;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public class ConnectionsService {

    private final ConnectionsDao connectionsDao;
    private final NetworkParticipantDao networkParticipantDao;
    private final AliasServiceClient aliasServiceClient;

    @Inject
    public ConnectionsService(final ConnectionsDao connectionsDao,
                              final NetworkParticipantDao networkParticipantDao,
                              final AliasServiceClient aliasServiceClient) {
        this.connectionsDao = connectionsDao;
        this.networkParticipantDao = networkParticipantDao;
        this.aliasServiceClient = aliasServiceClient;
    }

    public List<Connection> searchConnectionsByCriteria(final ConnectionType type,
                                                        final String name,
                                                        final Integer inttraCompanyId,
                                                        final String auth_token) throws ClientNotFoundException {
        final NetworkParticipant client = findNetworkParticipantByInttraCompanyId(inttraCompanyId);

        ConnectionsSearchCriteria criteria = new ConnectionsSearchCriteria(
                type,
                (client.getGlobalParentId() == null) ? client.getId() : client.getGlobalParentId(),
                name);

        final List<ConnectionDetails> connectionDetailsList = connectionsDao.searchConnectionDetails(criteria);

        final Map<Integer, NetworkParticipant> localCache = new HashMap<>();
        return connectionDetailsList.stream()
                .map(connectionDetails -> toConnection(connectionDetails, localCache))
                .map(connectionDetails -> updateAliasInformation(connectionDetails, auth_token))
                .collect(Collectors.toList());
    }

    private NetworkParticipant findNetworkParticipantByInttraCompanyId(final int inttraCompanyId) throws ClientNotFoundException {
        final NetworkParticipant modelParticipant = createNetworkParticipantWithInttraCompanyId(inttraCompanyId);
        final List<NetworkParticipant> results = networkParticipantDao.getNetworkParticipant(modelParticipant);
        if (CollectionUtils.isNullOrEmpty(results)) {
            throw new ClientNotFoundException(inttraCompanyId);
        }
        return results.get(0);
    }

    private NetworkParticipant createNetworkParticipantWithInttraCompanyId(final Integer inttraCompanyId) {
        final NetworkParticipant modelParticipant = new NetworkParticipant();
        final Identifier<NetworkParticipantIdentifierType> tIdentifier = new Identifier<>();
        tIdentifier.setType(NetworkParticipantIdentifierType.inttraCompanyId);
        tIdentifier.setValue(String.valueOf(inttraCompanyId));
        modelParticipant.setIdentifier(ImmutableList.of(tIdentifier));
        return modelParticipant;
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
        final Optional<Alias> aliasOpt = aliasServiceClient.getAliasBetweenNetworkParticipants(
                managingParticipantId,
                targetParticipantId,
                auth_token);
        aliasOpt.ifPresent(alias -> connection.setAlias(alias.getAlias()));
        return connection;
    }
}

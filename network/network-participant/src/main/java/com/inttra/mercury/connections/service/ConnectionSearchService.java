package com.inttra.mercury.connections.service;

import com.google.inject.Inject;
import com.inttra.mercury.connections.exceptions.ClientNotFoundException;
import com.inttra.mercury.connections.model.Alias;
import com.inttra.mercury.connections.model.Connection;
import com.inttra.mercury.connections.model.ConnectionDetails;
import com.inttra.mercury.connections.model.ConnectionType;
import com.inttra.mercury.connections.model.ConnectionsSearchCriteria;
import com.inttra.mercury.connections.persistence.ConnectionsDao;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantService;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

import static org.apache.commons.lang3.ObjectUtils.firstNonNull;

public class ConnectionSearchService {
    private final ConnectionsDao connectionsDao;
    private final NetworkParticipantService networkParticipantService;
    private final AliasServiceClient aliasServiceClient;

    @Inject
    public ConnectionSearchService(final ConnectionsDao connectionsDao,
                                   final NetworkParticipantService networkParticipantService,
                                   final AliasServiceClient aliasServiceClient) {
        this.connectionsDao = connectionsDao;
        this.networkParticipantService = networkParticipantService;
        this.aliasServiceClient = aliasServiceClient;
    }

    public List<Connection> search(final ConnectionType type,
                                   final String name,
                                   final Integer inttraCompanyId,
                                   final boolean onlyGlobalCustomers,
                                   final String accessToken) throws ClientNotFoundException {
        final Optional<NetworkParticipant> clientOptional = networkParticipantService.findNetworkParticipant(
                inttraCompanyId);
        NetworkParticipant client = clientOptional.orElseThrow(() -> new ClientNotFoundException(inttraCompanyId));
        ConnectionsSearchCriteria criteria = new ConnectionsSearchCriteria(
                type,
                firstNonNull(client.getGlobalParentId(), client.getId()),
                name,
                onlyGlobalCustomers);

        final List<ConnectionDetails> connectionDetailsList = connectionsDao.searchConnectionDetails(criteria);

        final Map<Integer, NetworkParticipant> localCache = new HashMap<>();
        return connectionDetailsList.stream()
                .map(connectionDetails -> toConnection(connectionDetails, localCache))
                .map(connectionDetails -> updateAliasInformation(connectionDetails, accessToken))
                .collect(Collectors.toList());
    }

    public Map<Integer, Boolean> verifyConnectionBetweenParticipants(final Integer globalParticipantId,
                                                                     final ConnectionType type,
                                                                     final List<Integer> idsToVerify) {
        final ConnectionsSearchCriteria criteria = new ConnectionsSearchCriteria(
                type,
                globalParticipantId,
                null,
                false
        );
        final List<ConnectionDetails> connectionDetails = connectionsDao.searchConnectionDetails(criteria);
        final List<Integer> connectedEntities = connectionDetails.stream()
                .map(ConnectionDetails::getTargetNetworkParticipantId)
                .collect(Collectors.toList());

        return idsToVerify.stream()
                .collect(Collectors.toMap(Function.identity(), connectedEntities::contains));
    }

    private Connection toConnection(final ConnectionDetails connectionDetails,
                                    final Map<Integer, NetworkParticipant> localCache) {
        final Connection connection = new Connection();
        connection.setManagingParticipant(fromCache(localCache, connectionDetails.getSourceNetworkParticipantId()));
        NetworkParticipant refParticipant = fromCache(localCache, connectionDetails.getTargetNetworkParticipantId());
        connection.setParticipant(refParticipant);
        if (refParticipant.getGlobalParentId() != null) {
            connection.setParentParticipant(fromCache(localCache, refParticipant.getGlobalParentId()));
        }
        return connection;
    }

    private NetworkParticipant fromCache(final Map<Integer, NetworkParticipant> localCache,
                                         final Integer networkParticipantId) {
        return localCache.computeIfAbsent(networkParticipantId, networkParticipantService::getNetworkParticipantById);
    }

    private Connection updateAliasInformation(final Connection connection, final String accessToken) {
        final int globalParticipantId = NetworkParticipantService.getGlobalParentId(connection.getManagingParticipant());
        final int targetParticipantId = connection.getParticipant().getId();
        final Optional<Alias> aliasOpt = aliasServiceClient.getAliasBetweenNetworkParticipants(
                globalParticipantId,
                targetParticipantId,
                accessToken);
        aliasOpt.ifPresent(alias -> connection.setAlias(alias.getAlias()));
        return connection;
    }
}

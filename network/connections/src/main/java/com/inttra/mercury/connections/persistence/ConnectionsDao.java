package com.inttra.mercury.connections.persistence;

import com.google.inject.Inject;
import com.inttra.mercury.connections.model.Connection;
import com.inttra.mercury.connections.model.ConnectionDetails;
import com.inttra.mercury.connections.model.ConnectionType;
import com.inttra.mercury.connections.persistence.mapper.ConnectionsMapper;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.persistence.mapper.aurora.NetworkParticipantMapper;
import org.apache.commons.lang3.StringUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;

public class ConnectionsDao {

    private final ConnectionsMapper connectionsMapper;
    private final NetworkParticipantMapper networkParticipantMapper;

    @Inject
    public ConnectionsDao(final ConnectionsMapper connectionsMapper,
                          final NetworkParticipantMapper networkParticipantMapper) {
        this.connectionsMapper = connectionsMapper;
        this.networkParticipantMapper = networkParticipantMapper;
    }

    public List<Connection> searchConnections(final Integer globalParentId,
                                              final ConnectionType connectionType,
                                              final String name) {
        String namePattern = null;
        if (StringUtils.isNotBlank(name)) {
            namePattern = "%" + name + "%";
        }
        final List<ConnectionDetails> connectionDetails = connectionsMapper.search(
                globalParentId,
                connectionType.name().toLowerCase(),
                namePattern);

        return fetchResults(connectionDetails);
    }

    private List<Connection> fetchResults(final List<ConnectionDetails> connectionDetails) {
        final Map<Integer, NetworkParticipant> localCache = new HashMap<>();
        final List<Connection> resultList = new CopyOnWriteArrayList<>();
        
        connectionDetails.forEach(cDetails -> {
            putIfNotExists(localCache, cDetails.getManagingParticipantId());
            putIfNotExists(localCache, cDetails.getParticipantId());

            final Connection connection = new Connection();
            connection.setManagingParticipant(localCache.get(cDetails.getManagingParticipantId()));
            connection.setParticipant(localCache.get(cDetails.getParticipantId()));
            resultList.add(connection);
        });
        
        return resultList;
    }

    private void putIfNotExists(final Map<Integer, NetworkParticipant> localCache,
                                final Integer networkParticipantId) {
        localCache.computeIfAbsent(networkParticipantId, networkParticipantMapper::selectById);
    }
}


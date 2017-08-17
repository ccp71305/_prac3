package com.inttra.mercury.connections.persistence;

import com.google.inject.Inject;
import com.inttra.mercury.connections.model.Connection;
import com.inttra.mercury.connections.persistence.mapper.ConnectionsMapper;

import java.util.List;

public class ConnectionsDao {

    private final ConnectionsMapper connectionsMapper;

    @Inject
    public ConnectionsDao(final ConnectionsMapper connectionsMapper) {
        this.connectionsMapper = connectionsMapper;
    }

    public List<Connection> searchConnections(final Integer globalParentId,
                                              final String connectionType,
                                              final String namePattern) {
        return connectionsMapper.search(globalParentId, connectionType.toLowerCase(), namePattern);
    }
}

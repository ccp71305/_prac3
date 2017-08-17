package com.inttra.mercury.connections.persistence;

import com.google.inject.Inject;
import com.inttra.mercury.connections.model.Connection;
import com.inttra.mercury.connections.persistence.mapper.ConnectionsMapper;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.persistence.mapper.aurora.NetworkParticipantMapper;

import java.util.List;

public class ConnectionsDao {

    private final ConnectionsMapper connectionsMapper;
    private final NetworkParticipantMapper networkParticipantMapper;

    @Inject
    public ConnectionsDao(final ConnectionsMapper connectionsMapper,
                          final NetworkParticipantMapper networkParticipantMapper) {
        this.connectionsMapper = connectionsMapper;
        this.networkParticipantMapper = networkParticipantMapper;
    }

    public List<Connection> searchConnections(final Integer inttraCompanyId,
                                              final String connectionType,
                                              final String namePattern) {

        final NetworkParticipant client = networkParticipantMapper.findByInttraCompanyId(String.valueOf(inttraCompanyId));
        return connectionsMapper.search();
//        return Collections.emptyList();
    }
}

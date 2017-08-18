package com.inttra.mercury.connections.persistence;

import com.google.inject.Inject;
import com.inttra.mercury.aliases.model.Alias;
import com.inttra.mercury.aliases.model.OwnerEntityType;
import com.inttra.mercury.aliases.model.ReferencedEntityType;
import com.inttra.mercury.aliases.persistence.mapper.AliasesMapper;
import com.inttra.mercury.connections.model.Connection;
import com.inttra.mercury.connections.model.ConnectionType;
import com.inttra.mercury.connections.persistence.mapper.ConnectionsMapper;
import com.inttra.mercury.networkparticipant.persistence.mapper.aurora.NetworkParticipantMapper;
import org.apache.commons.lang3.StringUtils;

import java.util.List;

public class ConnectionsDao {

    private final ConnectionsMapper connectionsMapper;

    @Inject
    public ConnectionsDao(final ConnectionsMapper connectionsMapper) {
        this.connectionsMapper = connectionsMapper;
    }

    public List<Connection> searchConnections(final Integer globalParentId,
                                              final ConnectionType connectionType,
                                              final String name) {
        String namePattern = null;
        if (StringUtils.isNotBlank(name)) {
            namePattern = "%" + namePattern + "%";
        }
        return connectionsMapper.search(globalParentId, connectionType.name().toLowerCase(), namePattern);
    }
}

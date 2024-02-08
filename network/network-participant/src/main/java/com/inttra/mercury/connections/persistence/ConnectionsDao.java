package com.inttra.mercury.connections.persistence;

import com.google.inject.Inject;
import com.inttra.mercury.connections.model.ConnectionDetails;
import com.inttra.mercury.connections.model.ConnectionType;
import com.inttra.mercury.connections.model.ConnectionsSearchCriteria;
import com.inttra.mercury.connections.persistence.mapper.ConnectionsMapper;
import com.inttra.mercury.util.JsonSupport;
import jakarta.validation.constraints.NotNull;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.util.List;

@Slf4j
public class ConnectionsDao {

    private final ConnectionsMapper connectionsMapper;

    @Inject
    public ConnectionsDao(final ConnectionsMapper connectionsMapper) {
        this.connectionsMapper = connectionsMapper;
    }

    public List<ConnectionDetails> searchConnectionDetails(final ConnectionsSearchCriteria criteria) {
        String namePattern = criteria.getNamePattern();
        if (StringUtils.isNotBlank(namePattern)) {
            namePattern = namePattern + "%";
        }
        return connectionsMapper.search(
                criteria.getGlobalParticipantId(),
                criteria.getSourceParticipantId(),
                criteria.getConnectionType().name().toLowerCase(),
                criteria.getModuleType().name(),
                namePattern,
                criteria.isOnlyGlobalCompanies());
    }

    public void insert(ConnectionDetails connectionDetails) {
        connectionsMapper.insert(connectionDetails);
    }

    public void delete(ConnectionDetails connectionDetails) {
        log.info("Deleting connection: " + JsonSupport.toJson(connectionDetails));
        connectionsMapper.delete(connectionDetails);
    }

    public boolean foundConnectionInDB(String module, ConnectionType connectionType, int sourceNetworkParticipantId, int targetNetworkParticipantId) {
        return connectionsMapper.getConnectionsCount(module, connectionType, sourceNetworkParticipantId, targetNetworkParticipantId) > 0;
    }

    public List<ConnectionDetails> getConnections(@NotNull ConnectionType connectionType, int sourceNetworkParticipantId) {
        return connectionsMapper.getConnections(connectionType.name().toLowerCase(), sourceNetworkParticipantId);
    }
}


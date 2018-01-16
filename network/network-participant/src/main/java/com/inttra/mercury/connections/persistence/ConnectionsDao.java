package com.inttra.mercury.connections.persistence;

import com.google.inject.Inject;
import com.inttra.mercury.connections.model.ConnectionDetails;
import com.inttra.mercury.connections.model.ConnectionsSearchCriteria;
import com.inttra.mercury.connections.model.MigrationCustomer;
import com.inttra.mercury.connections.persistence.mapper.ConnectionsMapper;
import org.apache.commons.lang3.StringUtils;

import java.util.List;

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
                criteria.getConnectionType().name().toLowerCase(),
                criteria.getModuleType().name(),
                namePattern,
                criteria.isOnlyGlobalCustomers());
    }

    public void insert(ConnectionDetails connectionDetails) {
        connectionsMapper.insert(connectionDetails);
    }

    public List<MigrationCustomer> fetchCustomers(Integer from, Integer size) {
        return connectionsMapper.fetchMigrationCustomers(from, size);
    }

    public void delete(ConnectionDetails connectionDetails) {
        connectionsMapper.delete(connectionDetails);
    }
}


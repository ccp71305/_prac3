package com.inttra.mercury.connections.service;

import com.google.inject.Inject;
import com.inttra.mercury.connections.persistence.ConnectionsAuditTrailDao;
import com.inttra.mercury.connections.persistence.model.mercury.ConnectionsAuditTrail;
import com.inttra.mercury.connections.persistence.model.mercury.Feature;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Slf4j
public class ConnectionsAuditTrailService {

    private ConnectionsAuditTrailDao dao;

    @Inject
    public ConnectionsAuditTrailService(ConnectionsAuditTrailDao dao) {
        this.dao = dao;
    }

    public List<ConnectionsAuditTrail> getConnectionsAuditTrail(String auditTrailId, Feature feature) {
        return dao.getConnectionsAuditTrail(auditTrailId, feature);
    }

    public ConnectionsAuditTrail save(ConnectionsAuditTrail connectionsAuditTrail) {
        return dao.save(connectionsAuditTrail);
    }
}

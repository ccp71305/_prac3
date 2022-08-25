package com.inttra.mercury.connections.service;

import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.connections.persistence.ConnectionsAuditTrailDao;
import com.inttra.mercury.connections.persistence.model.mercury.ConnectionsAuditTrail;
import com.inttra.mercury.connections.persistence.model.mercury.Feature;
import com.inttra.mercury.connections.persistence.model.mercury.Field;
import lombok.extern.slf4j.Slf4j;

import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Slf4j
public class ConnectionsAuditTrailService {

    private static final String SEQUENCE_FORMAT = "%s_%s";

    private ConnectionsAuditTrailDao dao;

    @Inject
    public ConnectionsAuditTrailService(ConnectionsAuditTrailDao dao) {
        this.dao = dao;
    }

    public List<ConnectionsAuditTrail> getConnectionsAuditTrail(String auditTrailId, Feature feature) {
        return dao.getConnectionsAuditTrail(auditTrailId, feature);
    }

    private ConnectionsAuditTrail save(ConnectionsAuditTrail connectionsAuditTrail) {
        return dao.save(connectionsAuditTrail);
    }

    public ConnectionsAuditTrail save(InttraPrincipal inttraPrincipal, ConnectionsAuditTrail connectionsAuditTrail) {
        connectionsAuditTrail.setAudit(inttraPrincipal);
        return save(connectionsAuditTrail);
    }

    public ConnectionsAuditTrail save(InttraPrincipal inttraPrincipal, Feature feature, List<Field> updatedFieldList) {
        return save(UUID.randomUUID().toString(), inttraPrincipal, feature, updatedFieldList);
    }

    public ConnectionsAuditTrail save(String auditTrailId, InttraPrincipal inttraPrincipal, Feature feature, List<Field> updatedFieldList) {
        return save(ConnectionsAuditTrail.builder()
                .auditTrailId(auditTrailId)
                .sequence(String.format(SEQUENCE_FORMAT, feature, OffsetDateTime.now(Clock.systemUTC()).toEpochSecond()))
                .feature(feature)
                .updates(updatedFieldList)
                .createdBy(inttraPrincipal.calcFullName())
                .createdDate(OffsetDateTime.now(Clock.systemUTC()))
                .build());
    }
}

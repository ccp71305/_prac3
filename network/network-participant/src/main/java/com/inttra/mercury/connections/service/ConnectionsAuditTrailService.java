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
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
public class ConnectionsAuditTrailService {

    private ConnectionsAuditTrailDao dao;

    @Inject
    public ConnectionsAuditTrailService(ConnectionsAuditTrailDao dao) {
        this.dao = dao;
    }

    /**
     * Return ConnectionsAuditTrails list - Sorted by desc order.
     * @param auditTrailId
     * @param feature
     * @return
     */
    public List<ConnectionsAuditTrail> getConnectionsAuditTrail(String auditTrailId, Feature feature) {
        List<ConnectionsAuditTrail> results = dao.getConnectionsAuditTrail(auditTrailId, feature);
        return results != null && !results.isEmpty() ? results.stream().sorted(Comparator.comparingLong(ConnectionsAuditTrail::getKeyToSortByEpoch).reversed())
                .collect(Collectors.toList()) : Collections.emptyList();
    }

    private ConnectionsAuditTrail save(ConnectionsAuditTrail connectionsAuditTrail) {
        if (connectionsAuditTrail.getUpdates() != null && !connectionsAuditTrail.getUpdates().isEmpty()) {
            // Add to details only when updates are present.
            return dao.save(connectionsAuditTrail);
        }
        return connectionsAuditTrail;
    }

    public ConnectionsAuditTrail save(InttraPrincipal inttraPrincipal, ConnectionsAuditTrail connectionsAuditTrail) {
        connectionsAuditTrail.setAudit(inttraPrincipal);
        return save(connectionsAuditTrail);
    }

    public ConnectionsAuditTrail save(InttraPrincipal inttraPrincipal, Feature feature, List<Field> updatedFieldList) {
        return save(UUID.randomUUID().toString(), inttraPrincipal, feature, updatedFieldList);
    }

    public ConnectionsAuditTrail save(String auditTrailId, InttraPrincipal inttraPrincipal, Feature feature, List<Field> updatedFieldList) {
        OffsetDateTime dateTime = OffsetDateTime.now(Clock.systemUTC());
        return save(ConnectionsAuditTrail.builder()
                .auditTrailId(auditTrailId)
                .sequence(String.format(ConnectionsAuditTrail.SEQUENCE_FORMAT, feature, dateTime.toEpochSecond(), dateTime.getNano()))
                .feature(feature)
                .updates(updatedFieldList)
                .createdBy(inttraPrincipal.calcFullName())
                .createdDate(OffsetDateTime.now(Clock.systemUTC()))
                .build());
    }

    public void delete(String auditTrailId, String sequence) {
        delete(ConnectionsAuditTrail.builder().auditTrailId(auditTrailId).sequence(sequence).build());
    }

    public void delete(ConnectionsAuditTrail connectionsAuditTrail) {
        dao.delete(connectionsAuditTrail);
    }

}

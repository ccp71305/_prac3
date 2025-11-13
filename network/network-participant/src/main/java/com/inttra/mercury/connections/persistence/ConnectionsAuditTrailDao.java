package com.inttra.mercury.connections.persistence;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.cloudsdk.database.api.DatabaseRepository;
import com.inttra.mercury.cloudsdk.database.api.QuerySpec;
import com.inttra.mercury.cloudsdk.database.api.id.DefaultCompositeKey;
import com.inttra.mercury.cloudsdk.database.impl.DefaultQuerySpec;
import com.inttra.mercury.cloudsdk.database.model.CloudAttributeValue;
import com.inttra.mercury.connections.persistence.model.mercury.ConnectionsAuditTrail;
import com.inttra.mercury.connections.persistence.model.mercury.Feature;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * DAO for ConnectionsAuditTrail operations using cloud-sdk DatabaseRepository.
 * Migrated from AWS SDK 1.x to AWS SDK 2.x.
 * Uses composite key: auditTrailId (partition) + sequence (sort).
 */
@Singleton
@Slf4j
public class ConnectionsAuditTrailDao {

    private final DatabaseRepository<ConnectionsAuditTrail, DefaultCompositeKey<String, String>> repository;

    @Inject
    public ConnectionsAuditTrailDao(DatabaseRepository<ConnectionsAuditTrail, DefaultCompositeKey<String, String>> repository) {
        if (repository == null) {
            throw new IllegalArgumentException("repository must not be null");
        }
        this.repository = repository;
    }

    /**
     * Gets connections audit trail by audit trail ID and feature.
     *
     * @param auditTrailId the audit trail ID
     * @param feature the feature type
     * @return list of audit trail records matching the criteria
     */
    public List<ConnectionsAuditTrail> getConnectionsAuditTrail(String auditTrailId, Feature feature) {
        if (auditTrailId == null) {
            throw new IllegalArgumentException("auditTrailId must not be null");
        }
        if (feature == null) {
            throw new IllegalArgumentException("feature must not be null");
        }

        QuerySpec querySpec = DefaultQuerySpec.builder()
                .partitionKeyValue(CloudAttributeValue.ofString(auditTrailId))
                .filterExpression("auditTrailId = :hashKeyValue")
                .build();

        List<ConnectionsAuditTrail> results = repository.query(querySpec);
        
        if (results == null) {
            return List.of();
        }

        return results.stream()
                .filter(Objects::nonNull)
                .filter(auditTrail -> feature.equals(auditTrail.getFeature()))
                .collect(Collectors.toList());
    }

    /**
     * Saves a connections audit trail record.
     *
     * @param connectionsAuditTrail the audit trail to save
     * @return the saved audit trail
     */
    public ConnectionsAuditTrail save(ConnectionsAuditTrail connectionsAuditTrail) {
        if (connectionsAuditTrail == null) {
            throw new IllegalArgumentException("connectionsAuditTrail must not be null");
        }
        return repository.save(connectionsAuditTrail);
    }

    /**
     * Deletes a connections audit trail record.
     *
     * @param connectionsAuditTrail the audit trail to delete
     */
    public void delete(ConnectionsAuditTrail connectionsAuditTrail) {
        if (connectionsAuditTrail == null) {
            throw new IllegalArgumentException("connectionsAuditTrail must not be null");
        }
        if (connectionsAuditTrail.getAuditTrailId() == null || connectionsAuditTrail.getSequence() == null) {
            throw new IllegalArgumentException("auditTrailId and sequence must not be null");
        }
        repository.deleteById(new DefaultCompositeKey<>(
                connectionsAuditTrail.getAuditTrailId(),
                connectionsAuditTrail.getSequence()
        ));
    }
}

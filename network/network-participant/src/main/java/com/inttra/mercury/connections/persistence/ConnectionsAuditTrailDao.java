package com.inttra.mercury.connections.persistence;


import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.connections.persistence.model.mercury.ConnectionsAuditTrail;
import com.inttra.mercury.connections.persistence.model.mercury.Feature;
import com.inttra.mercury.dynamo.respository.DynamoDBCrudRepository;
import com.inttra.mercury.dynamo.respository.DynamoRepositoryConfig;
import com.inttra.mercury.dynamo.respository.id.DynamoHashAndSortKey;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Singleton
@Slf4j
public class ConnectionsAuditTrailDao extends DynamoDBCrudRepository<ConnectionsAuditTrail, DynamoHashAndSortKey<String, String>> {

    @Inject
    public ConnectionsAuditTrailDao(DynamoDBMapper dynamoDBMapper, DynamoDBMapperConfig dynamoDBMapperConfig) {
        super(dynamoDBMapper, dynamoDBMapperConfig,
                DynamoRepositoryConfig
                        .builder()
                        .domainType(ConnectionsAuditTrail.class)
                        .build());
    }

    public List<ConnectionsAuditTrail> getConnectionsAuditTrail(String auditTrailId, Feature feature) {
        List<ConnectionsAuditTrail> results = query(auditTrailId, "auditTrailId = :hashKeyValue");
        return results.stream()
                .filter(Objects::nonNull)
                .filter(auditTrail -> feature.equals(auditTrail.getFeature()))
                .collect(Collectors.toList());
    }
}

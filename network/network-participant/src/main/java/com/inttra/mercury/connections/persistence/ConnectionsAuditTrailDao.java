package com.inttra.mercury.connections.persistence;


import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.connections.persistence.model.mercury.ConnectionsAuditTrail;
import com.inttra.mercury.connections.persistence.model.mercury.Feature;
import com.inttra.mercury.dynamo.respository.DYNAMO_READ_BEHAVIOUR;
import com.inttra.mercury.dynamo.respository.DynamoDBCrudRepository;
import com.inttra.mercury.dynamo.respository.DynamoRepositoryConfig;
import com.inttra.mercury.dynamo.respository.id.DynamoHashAndSortKey;
import lombok.extern.slf4j.Slf4j;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.inttra.mercury.connections.persistence.model.mercury.ConnectionsAuditTrail.AUDIT_TRAIL_ID_FEATURE_INDEX;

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
        String indexedExpression = "hashKey = :auditTrailId and feature = :feature";
        final Map<String, AttributeValue> expressionAttributeValues = new HashMap<>();
        expressionAttributeValues.put(":auditTrailId", new AttributeValue().withS(auditTrailId));
        expressionAttributeValues.put(":feature", new AttributeValue().withS(feature.getCode()));

        List<ConnectionsAuditTrail> results = query(AUDIT_TRAIL_ID_FEATURE_INDEX, expressionAttributeValues, indexedExpression, null, DYNAMO_READ_BEHAVIOUR.NOT_CONSISTENT);
        return results != null ?  results : Collections.emptyList();
    }
}

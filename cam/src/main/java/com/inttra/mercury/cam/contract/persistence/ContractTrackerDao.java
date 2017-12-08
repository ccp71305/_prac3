package com.inttra.mercury.cam.contract.persistence;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBQueryExpression;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTableMapper;
import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.cam.contract.model.ContractTracker;
import com.inttra.mercury.cam.core.repository.AbstractDynamoDBRepository;
import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Singleton
public class ContractTrackerDao extends AbstractDynamoDBRepository<ContractTracker, String> {

    @Inject
    public ContractTrackerDao(final DynamoDBMapper dynamoDBMapper) {
        super(dynamoDBMapper.newTableMapper(ContractTracker.class));
    }

    public ContractTrackerDao(DynamoDBTableMapper<ContractTracker, String, ?> mapper) {
        super(mapper);
    }

    public List<ContractTracker> findByForecastId(final String forecastId) {
        final Map<String, AttributeValue> eav = new HashMap<>();
        eav.put(":val1", new AttributeValue().withS(forecastId));

        final DynamoDBQueryExpression<ContractTracker> queryExpression = new DynamoDBQueryExpression<ContractTracker>()
                .withIndexName("forecastId-index")
                .withConsistentRead(false)
                .withKeyConditionExpression("forecastId = :val1")
                .withExpressionAttributeValues(eav);

        return query(queryExpression);
    }

    public List<ContractTracker> findBySupplyId(final String supplyId) {
        final Map<String, AttributeValue> eav = new HashMap<>();
        eav.put(":val1", new AttributeValue().withS(supplyId));

        final DynamoDBQueryExpression<ContractTracker> queryExpression = new DynamoDBQueryExpression<ContractTracker>()
                .withIndexName("supplyId-index")
                .withConsistentRead(false)
                .withKeyConditionExpression("supplyId = :val1")
                .withExpressionAttributeValues(eav);

        return query(queryExpression);
    }

    public boolean contractIdExists(final String contractId) {
        final Map<String, AttributeValue> eav = new HashMap<>();
        eav.put(":val1", new AttributeValue().withS(contractId));

        final DynamoDBQueryExpression<ContractTracker> queryExpression = new DynamoDBQueryExpression<ContractTracker>()
                .withIndexName("contractId-index")
                .withConsistentRead(false)
                .withKeyConditionExpression("contractId = :val1")
                .withExpressionAttributeValues(eav)
                .withProjectionExpression("uniqueId, contractId");

        return exists(queryExpression);
    }

}

package com.inttra.mercury.cam.contract.persistence;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBQueryExpression;
import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.cam.contract.model.ContractAssociation;
import com.inttra.mercury.cam.core.repository.AbstractDynamoDBRepository;
import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Singleton
public class ContractAssociationDao extends AbstractDynamoDBRepository<ContractAssociation, String> {

    @Inject
    public ContractAssociationDao(final DynamoDBMapper dynamoDBMapper) {
        super(dynamoDBMapper.newTableMapper(ContractAssociation.class));
    }

    public List<ContractAssociation> findByForecastId(final String forecastId) {
        final Map<String, AttributeValue> eav = new HashMap<>();
        eav.put(":val1", new AttributeValue().withS(forecastId));

        final DynamoDBQueryExpression<ContractAssociation> queryExpression = new DynamoDBQueryExpression<ContractAssociation>()
                .withIndexName("forecastId-index")
                .withConsistentRead(false)
                .withKeyConditionExpression("forecastId = :val1")
                .withExpressionAttributeValues(eav);

        return query(queryExpression);
    }

    public List<ContractAssociation> findBySupplyId(final String supplyId) {
        final Map<String, AttributeValue> eav = new HashMap<>();
        eav.put(":val1", new AttributeValue().withS(supplyId));

        final DynamoDBQueryExpression<ContractAssociation> queryExpression = new DynamoDBQueryExpression<ContractAssociation>()
                .withIndexName("supplyId-index")
                .withConsistentRead(false)
                .withKeyConditionExpression("supplyId = :val1")
                .withExpressionAttributeValues(eav);

        return query(queryExpression);
    }

    public List<ContractAssociation> findByContractId(final String contractId) {
        final Map<String, AttributeValue> eav = new HashMap<>();
        eav.put(":val1", new AttributeValue().withS(contractId));

        final DynamoDBQueryExpression<ContractAssociation> queryExpression = new DynamoDBQueryExpression<ContractAssociation>()
                .withIndexName("contractId-index")
                .withConsistentRead(false)
                .withKeyConditionExpression("contractId = :val1")
                .withExpressionAttributeValues(eav);

        return query(queryExpression);
    }

}

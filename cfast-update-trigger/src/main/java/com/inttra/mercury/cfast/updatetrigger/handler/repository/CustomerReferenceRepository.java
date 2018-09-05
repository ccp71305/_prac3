package com.inttra.mercury.cfast.updatetrigger.handler.repository;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBQueryExpression;
import com.amazonaws.services.dynamodbv2.datamodeling.PaginatedQueryList;
import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.google.common.collect.ImmutableMap;
import com.inttra.mercury.cfast.updatetrigger.handler.model.CustomerReference;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import static java.util.Collections.singletonMap;

public class CustomerReferenceRepository {

    private final DynamoDBMapper mapper;

    public CustomerReferenceRepository(DynamoDBMapper mapper) {
        this.mapper = mapper;
    }

    public void save(CustomerReference customerReference) {
        mapper.save(customerReference);
    }

    public void saveAll(Collection<CustomerReference> customerReferences) {
        mapper.batchSave(customerReferences);
    }

    public void delete(CustomerReference customerReference) {
        mapper.delete(customerReference);
    }

    public void deleteAll(Collection<CustomerReference> customerReferences) {
        mapper.batchDelete(customerReferences);
    }

    public List<CustomerReference> findByForecastId(String forecastId) {
        DynamoDBQueryExpression<CustomerReference> query = new DynamoDBQueryExpression<>();
        query
                .withIndexName(CustomerReference.FORECAST_ID_INDEX)
                .withConsistentRead(false)
                .withKeyConditionExpression(CustomerReference.FORECAST_ID_ATTR + " = :forecastKey")
                .withExpressionAttributeValues(singletonMap(":forecastKey", new AttributeValue(forecastId)));

        PaginatedQueryList<CustomerReference> result = mapper.query(CustomerReference.class, query);
        return new ArrayList<>(result);
    }

    public List<CustomerReference> findByContractId(String contractKey) {
        DynamoDBQueryExpression<CustomerReference> queryExpression = new DynamoDBQueryExpression<>();
        queryExpression
                .withIndexName(CustomerReference.CONTRACT_ID_INDEX)
                .withConsistentRead(false)
                .withKeyConditionExpression(CustomerReference.CONTRACT_ID_ATTR + " = :contractId")
                .withExpressionAttributeValues(singletonMap(":contractId", new AttributeValue(contractKey)));

        PaginatedQueryList<CustomerReference> result = mapper.query(CustomerReference.class, queryExpression);
        return new ArrayList<>(result);
    }

    public List<CustomerReference> findByCustomerContract(String contractKey, String customerKey) {
        ImmutableMap<String, AttributeValue> attributeValues = ImmutableMap.<String, AttributeValue>builder()
                .put(":contractKey", new AttributeValue(contractKey))
                .put(":customerKey", new AttributeValue(customerKey))
                .build();

        DynamoDBQueryExpression<CustomerReference> query = new DynamoDBQueryExpression<CustomerReference>()
                .withIndexName(CustomerReference.CONTRACT_ID_INDEX)
                .withConsistentRead(false)
                .withKeyConditionExpression(
                        CustomerReference.CONTRACT_ID_ATTR + " = :contractKey and " +
                                CustomerReference.CUSTOMER_ID_ATTR + " = :customerKey"
                )
                .withExpressionAttributeValues(attributeValues);

        PaginatedQueryList<CustomerReference> result = mapper.query(CustomerReference.class, query);
        return new ArrayList<>(result);
    }
}

package com.inttra.mercury.cam.customer.persistence;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBQueryExpression;
import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.cam.core.repository.AbstractDynamoDBRepository;
import com.inttra.mercury.cam.customer.model.CustomerReference;

import static java.util.Collections.singletonMap;

@Singleton
public class CustomerReferenceDao extends AbstractDynamoDBRepository<CustomerReference, String> {

    @Inject
    public CustomerReferenceDao(DynamoDBMapper dynamoDBMapper) {
        super(dynamoDBMapper.newTableMapper(CustomerReference.class));
    }

    public boolean hasReferences(String customerId) {
        DynamoDBQueryExpression<CustomerReference> query = new DynamoDBQueryExpression<>();
        query
                .withIndexName(CustomerReference.CUSTOMER_ID_INDEX)
                .withConsistentRead(false)
                .withKeyConditionExpression(CustomerReference.CUSTOMER_ID_ATTR + " = :customerId")
                .withExpressionAttributeValues(singletonMap(":customerId", new AttributeValue(customerId)));
        return exists(query);
    }
}

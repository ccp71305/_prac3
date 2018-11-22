package com.inttra.mercury.cam.customer.persistence;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBQueryExpression;
import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.cam.core.repository.AbstractDynamoDBRepository;
import com.inttra.mercury.cam.customer.model.Customer;
import org.apache.commons.lang3.StringUtils;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import static com.inttra.mercury.cam.customer.model.Customer.PARENT_KEY_INDEX;

@Singleton
public class CustomerDao extends AbstractDynamoDBRepository<Customer, String> {

    @Inject
    public CustomerDao(DynamoDBMapper dynamoDBMapper) {
        super(dynamoDBMapper.newTableMapper(Customer.class));
    }

    public Optional<Customer> findByAlias(String aliasKey) {
        final Map<String, AttributeValue> eav = new HashMap<>();
        eav.put(":aliasKey", new AttributeValue().withS(aliasKey));

        final DynamoDBQueryExpression<Customer> queryExpression = new DynamoDBQueryExpression<Customer>()
                .withIndexName(Customer.ALIAS_KEY_INDEX)
                .withConsistentRead(false)
                .withKeyConditionExpression("aliasKey = :aliasKey")
                .withExpressionAttributeValues(eav);

        List<Customer> result = query(queryExpression);
        return result.stream().findFirst();
    }

    public List<Customer> findByKeys(List<String> customerKeys) {
        if (customerKeys.isEmpty()) {
            return Collections.emptyList();
        }
        List<Customer> customers = customerKeys.stream()
                .filter(StringUtils::isNotBlank)
                .distinct()
                .map(key -> {
                    Customer customer = new Customer();
                    customer.setCustomerKey(key);
                    return customer;
                }).collect(Collectors.toList());
        return tableMapper.batchLoad(customers);
    }

    public boolean hasChildren(String customerKey) {
        DynamoDBQueryExpression<Customer> query = new DynamoDBQueryExpression<>();
        query
                .withIndexName(PARENT_KEY_INDEX)
                .withConsistentRead(false)
                .withKeyConditionExpression("parentCustomerKey = :parentCustomerKey")
                .withExpressionAttributeValues(Collections.singletonMap(":parentCustomerKey", new AttributeValue(customerKey)));

        return exists(query);
    }
}

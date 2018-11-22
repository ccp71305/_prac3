package com.inttra.mercury.cfast.dashboards.core;

import com.amazonaws.services.dynamodbv2.AbstractAmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.amazonaws.services.dynamodbv2.model.AttributeValueUpdate;
import com.amazonaws.services.dynamodbv2.model.CreateTableRequest;
import com.amazonaws.services.dynamodbv2.model.CreateTableResult;
import com.amazonaws.services.dynamodbv2.model.DeleteItemRequest;
import com.amazonaws.services.dynamodbv2.model.DeleteItemResult;
import com.amazonaws.services.dynamodbv2.model.DescribeTableRequest;
import com.amazonaws.services.dynamodbv2.model.DescribeTableResult;
import com.amazonaws.services.dynamodbv2.model.ExpectedAttributeValue;
import com.amazonaws.services.dynamodbv2.model.GetItemRequest;
import com.amazonaws.services.dynamodbv2.model.GetItemResult;
import com.amazonaws.services.dynamodbv2.model.PutItemRequest;
import com.amazonaws.services.dynamodbv2.model.PutItemResult;
import com.amazonaws.services.dynamodbv2.model.ScanRequest;
import com.amazonaws.services.dynamodbv2.model.ScanResult;
import com.amazonaws.services.dynamodbv2.model.TableDescription;
import com.amazonaws.services.dynamodbv2.model.TableStatus;
import com.amazonaws.services.dynamodbv2.model.UpdateItemRequest;
import com.amazonaws.services.dynamodbv2.model.UpdateItemResult;
import com.amazonaws.services.kinesis.leases.impl.LeaseSerializer;
import lombok.extern.slf4j.Slf4j;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
public class LeaseManagerDynamoClientStub extends AbstractAmazonDynamoDB {
    public static final String LEASE_KEY_KEY = new LeaseSerializer().LEASE_KEY_KEY;
    private Map<String, Map<String, AttributeValue>> table = new ConcurrentHashMap<>();

    @Override
    public CreateTableResult createTable(CreateTableRequest request) {
        log.debug("Lease manager stub table {} created.", request.getTableName());
        return new CreateTableResult()
                .withTableDescription(new TableDescription()
                        .withTableName(request.getTableName()));
    }

    @Override
    public DescribeTableResult describeTable(DescribeTableRequest request) {
        return new DescribeTableResult()
                .withTable(new TableDescription()
                        .withTableName(request.getTableName())
                        .withTableStatus(TableStatus.ACTIVE)
                );
    }

    @Override
    public ScanResult scan(ScanRequest request) {
        log.debug("Scanned table {}.", request.getTableName());
        return new ScanResult().withItems(table.values());
    }

    @Override
    public PutItemResult putItem(PutItemRequest request) {
        Map<String, AttributeValue> item = request.getItem();
        String leaseKey = item.get(LEASE_KEY_KEY).getS();

        Map<String, ExpectedAttributeValue> expected = request.getExpected();
        ExpectedAttributeValue expectedAttributeValue = expected.get(LEASE_KEY_KEY);
        if (expectedAttributeValue != null && !expectedAttributeValue.getExists()) {
            log.debug("Putting item with condition to {}.", request.getTableName());
            table.putIfAbsent(leaseKey, item);
        } else {
            log.debug("Putting item to {}.", request.getTableName());
            table.put(leaseKey, item);
        }
        return new PutItemResult();
    }

    @Override
    public GetItemResult getItem(GetItemRequest request) {
        String leaseKey = request.getKey().get(LEASE_KEY_KEY).getS();
        log.debug("Getting item by key {} from {}.", leaseKey, request.getTableName());
        return new GetItemResult().withItem(table.get(leaseKey));
    }

    @Override
    public UpdateItemResult updateItem(UpdateItemRequest request) {
        String leaseKey = request.getKey().get(LEASE_KEY_KEY).getS();
        log.debug("Updating attribute for {} in {}.", leaseKey, request.getTableName());
        if (table.containsKey(leaseKey)) {
            Map<String, AttributeValue> item = table.get(leaseKey);
            Map<String, AttributeValueUpdate> attributeUpdates = request.getAttributeUpdates();
            Map<String, ExpectedAttributeValue> expected = request.getExpected();
            for (Map.Entry<String, AttributeValueUpdate> entry : attributeUpdates.entrySet()) {
                String key = entry.getKey();
                AttributeValue attributeValue = item.get(key);
                AttributeValueUpdate valueUpdate = entry.getValue();
                ExpectedAttributeValue expectedValue = expected.get(key);
                if (attributeValue == null) {
                    item.put(key, valueUpdate.getValue());
                } else {
                    if (expectedValue != null) {
                        if (expectedValue.getValue().equals(attributeValue)) {
                            updateAttribute(attributeValue, valueUpdate);
                            log.debug("Updated attributes with expected for {} in {}.", leaseKey, request.getTableName());
                        }
                    } else {
                        updateAttribute(attributeValue, valueUpdate);
                        log.debug("Updated attributes for {} in {}.", leaseKey, request.getTableName());
                    }
                }
            }
        }
        return new UpdateItemResult();
    }

    private void updateAttribute(AttributeValue attr, AttributeValueUpdate update) {
        attr.withB(update.getValue().getB())
                .withBS(update.getValue().getBS())
                .withN(update.getValue().getN())
                .withNS(update.getValue().getNS())
                .withS(update.getValue().getS())
                .withSS(update.getValue().getSS())
                .withM(update.getValue().getM())
                .withL(update.getValue().getL())
                .withNULL(update.getValue().getNULL())
                .withBOOL(update.getValue().getBOOL());
    }

    @Override
    public DeleteItemResult deleteItem(DeleteItemRequest request) {
        String leaseKey = request.getKey().get(LEASE_KEY_KEY).getS();
        log.debug("Deleted attributes for {} in {}.", leaseKey, request.getTableName());
        Map<String, AttributeValue> attributes = table.remove(leaseKey);
        return new DeleteItemResult().withAttributes(attributes);
    }
}

package com.inttra.mercury.cam.config.ddbmigrations;

import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperTableModel;
import com.amazonaws.services.dynamodbv2.model.AttributeDefinition;
import com.amazonaws.services.dynamodbv2.model.CreateGlobalSecondaryIndexAction;
import com.amazonaws.services.dynamodbv2.model.DescribeTableResult;
import com.amazonaws.services.dynamodbv2.model.GlobalSecondaryIndex;
import com.amazonaws.services.dynamodbv2.model.GlobalSecondaryIndexDescription;
import com.amazonaws.services.dynamodbv2.model.GlobalSecondaryIndexUpdate;
import com.amazonaws.services.dynamodbv2.model.ProvisionedThroughput;
import com.amazonaws.services.dynamodbv2.model.ResourceInUseException;
import com.amazonaws.services.dynamodbv2.model.ScalarAttributeType;
import com.amazonaws.services.dynamodbv2.model.TableDescription;
import com.amazonaws.services.dynamodbv2.model.UpdateTableRequest;
import com.amazonaws.services.dynamodbv2.model.UpdateTableResult;
import com.google.common.util.concurrent.Uninterruptibles;
import com.inttra.mercury.cam.config.DynamoDbConfig;
import com.inttra.mercury.cam.customer.model.Customer;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;

import static java.util.stream.Collectors.toList;

@Slf4j
public class CustomerAddParentKeyIndexMigration implements Migration {
    @Override
    public void migrate(AmazonDynamoDB client, DynamoDBMapper dynamoDBMapper, DynamoDbConfig config) {

        DynamoDBMapperTableModel<Customer> customerTableModel = dynamoDBMapper.getTableModel(Customer.class);
        final String customerTableName = config.getTableName(Customer.class);

        if (getParentKeyIndex(client, customerTableName).isPresent()) {
            log.info(Customer.PARENT_KEY_INDEX + " already exists.");
            return;
        }

        GlobalSecondaryIndex parentKeyIndex = customerTableModel.globalSecondaryIndex(Customer.PARENT_KEY_INDEX);
        CreateGlobalSecondaryIndexAction createRequest = createIndexRequestFromModel(parentKeyIndex);
        boolean indexActive = updateTable(client, customerTableName, customerTableModel, createRequest);
        log.info("Index is active: " + indexActive);
    }

    private CreateGlobalSecondaryIndexAction createIndexRequestFromModel(GlobalSecondaryIndex parentKeyIndex) {
        return new CreateGlobalSecondaryIndexAction()
                .withIndexName(parentKeyIndex.getIndexName())
                .withProjection(parentKeyIndex.getProjection())
                .withKeySchema(parentKeyIndex.getKeySchema())
                .withProvisionedThroughput(new ProvisionedThroughput(10L, 5L));
    }

    private boolean updateTable(AmazonDynamoDB client, String customerTableName, DynamoDBMapperTableModel<Customer> customerModel, CreateGlobalSecondaryIndexAction createRequest) {
        try {
            List<AttributeDefinition> attributeDefinitions = Stream.of(
                    customerModel.field("parentCustomerKey")
            ).map(field -> new AttributeDefinition()
                    .withAttributeType(ScalarAttributeType.valueOf(field.attributeType().name()))
                    .withAttributeName(field.name())
            ).collect(toList());

            UpdateTableRequest updateTableRequest = new UpdateTableRequest()
                    .withTableName(customerTableName)
                    .withAttributeDefinitions(attributeDefinitions)
                    .withGlobalSecondaryIndexUpdates(new GlobalSecondaryIndexUpdate()
                            .withCreate(createRequest));


            UpdateTableResult updateTableResult = client.updateTable(updateTableRequest);

            TableDescription tableDescription = updateTableResult.getTableDescription();
            log.info("Index request sent: " + tableDescription.getGlobalSecondaryIndexes());

            return awaitIndexActive(client, customerTableName);
        } catch (ResourceInUseException e) {
            log.info("Index already exists: " + createRequest.getIndexName());
        }
        return false;
    }

    private boolean awaitIndexActive(AmazonDynamoDB client, String tableName) {
        for (int i = 0; i < 40; i++) { //try for 40*30sec = 20min max

            Optional<GlobalSecondaryIndexDescription> allocatedForecastsIdx = getParentKeyIndex(client, tableName);
            if (allocatedForecastsIdx.isPresent()) {
                GlobalSecondaryIndexDescription idx = allocatedForecastsIdx.get();
                if (idx.isBackfilling() != null && idx.isBackfilling() || !"ACTIVE".equals(idx.getIndexStatus())) {
                    log.info("Index status: " + idx.getIndexStatus() + ". Waiting 30 sec to refresh status.");
                    Uninterruptibles.sleepUninterruptibly(30, TimeUnit.SECONDS);
                } else {
                    log.info("Index is active: " + idx);
                    return true;
                }
            } else {
                log.info("Waiting 30 sec to see index creating.");
                Uninterruptibles.sleepUninterruptibly(30, TimeUnit.SECONDS);
            }
        }
        return false;
    }

    private Optional<GlobalSecondaryIndexDescription> getParentKeyIndex(AmazonDynamoDB client, String tableName) {
        DescribeTableResult describeTableResult = client.describeTable(tableName);
        return describeTableResult.getTable().getGlobalSecondaryIndexes().stream()
                .filter(index -> Customer.PARENT_KEY_INDEX.equals(index.getIndexName())).findFirst();
    }
}

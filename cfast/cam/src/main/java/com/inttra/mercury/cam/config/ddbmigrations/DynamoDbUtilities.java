package com.inttra.mercury.cam.config.ddbmigrations;

import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperTableModel;
import com.amazonaws.services.dynamodbv2.model.AttributeDefinition;
import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.amazonaws.services.dynamodbv2.model.CreateGlobalSecondaryIndexAction;
import com.amazonaws.services.dynamodbv2.model.DeleteGlobalSecondaryIndexAction;
import com.amazonaws.services.dynamodbv2.model.DescribeTableResult;
import com.amazonaws.services.dynamodbv2.model.GlobalSecondaryIndex;
import com.amazonaws.services.dynamodbv2.model.GlobalSecondaryIndexDescription;
import com.amazonaws.services.dynamodbv2.model.GlobalSecondaryIndexUpdate;
import com.amazonaws.services.dynamodbv2.model.ProvisionedThroughput;
import com.amazonaws.services.dynamodbv2.model.ResourceInUseException;
import com.amazonaws.services.dynamodbv2.model.ReturnConsumedCapacity;
import com.amazonaws.services.dynamodbv2.model.ScalarAttributeType;
import com.amazonaws.services.dynamodbv2.model.ScanRequest;
import com.amazonaws.services.dynamodbv2.model.ScanResult;
import com.amazonaws.services.dynamodbv2.model.TableDescription;
import com.amazonaws.services.dynamodbv2.model.UpdateTableRequest;
import com.amazonaws.services.dynamodbv2.model.UpdateTableResult;
import com.amazonaws.services.dynamodbv2.util.TableUtils;
import com.google.common.util.concurrent.RateLimiter;
import com.google.common.util.concurrent.Uninterruptibles;
import com.inttra.mercury.cam.config.DynamoDbConfig;
import com.inttra.mercury.cam.core.model.TypedEntity;
import com.inttra.mercury.cam.forecast.model.Forecast;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

import static java.util.stream.Collectors.toList;

@Slf4j
public final class DynamoDbUtilities {

    public static <T> void scan(int pace, @NonNull DynamoDbConfig config, Class<T> entityClass, Consumer<T> entityConsumer) {
        DynamoDBMapper mapper = config.createMapper();
        DynamoDBMapperTableModel<T> tableModel = mapper.getTableModel(entityClass);

        // Initialize the rate limiter to allow X read capacity units / sec
        RateLimiter rateLimiter = RateLimiter.create(pace);

        // Track how much throughput we consume on each page
        int permitsToConsume = 1;

        // Initialize the pagination token
        Map<String, AttributeValue> exclusiveStartKey = null;
        do {
            // Let the rate limiter wait until our desired throughput "recharges"
            double waitTime = rateLimiter.acquire(permitsToConsume);
            log.info("Rate limiter wait: " + waitTime + "s");

            // Do the scan
            ScanRequest scan = new ScanRequest()
                    .withTableName(config.getTableName(entityClass))
                    .withLimit(100)
                    .withReturnConsumedCapacity(ReturnConsumedCapacity.TOTAL)
                    .withExclusiveStartKey(exclusiveStartKey);
            if (entityClass.getName().equals(Forecast.class.getName())) {
                final Map<String, AttributeValue> eav = new HashMap<>();
                eav.put(":entityType", new AttributeValue().withS(TypedEntity.MAIN_ENTITY_TYPE));
                scan.withFilterExpression("distinguishedName = :entityType");
                scan.withExpressionAttributeValues(eav);
            }
            ScanResult result = config.getClient().scan(scan);

            log.info("Scanned count: " + result.getScannedCount());
            result.getItems().stream().map(tableModel::unconvert)
                    .forEach(entityConsumer);

            exclusiveStartKey = result.getLastEvaluatedKey();

            // Account for the rest of the throughput we consumed,
            // now that we know how much that scan request cost
            double consumedCapacity = result.getConsumedCapacity().getCapacityUnits();
            permitsToConsume = (int) (consumedCapacity);
            log.info("Consumed: " + consumedCapacity + ", app rate: " + rateLimiter.getRate());
            if (permitsToConsume <= 0) {
                permitsToConsume = 1;
            }

        } while (exclusiveStartKey != null);
        log.info("Done scanning.");
    }

    public static int getRCU(Class<?> classItem, @NonNull AmazonDynamoDB client, @NonNull DynamoDbConfig config) {
        String tableName = config.getTableName(classItem);
        return client.describeTable(tableName)
                .getTable().getProvisionedThroughput()
                .getReadCapacityUnits().intValue();
    }

    public static int get90PercentOfWCUFor(Class<?> classItem, @NonNull AmazonDynamoDB client, @NonNull DynamoDbConfig config) {
        String tableName = config.getTableName(classItem);
        Long writeCapacityUnits = client.describeTable(tableName)
                .getTable().getProvisionedThroughput()
                .getWriteCapacityUnits();
        int floor = (int) (Math.floor(writeCapacityUnits * 0.9));
        return floor == 0 ? 1 : floor;
    }

    public static <T> void deleteGsiIfExists(Class<T> entityClass, String gsiName, @NonNull AmazonDynamoDB client,
                                             DynamoDBMapper dynamoDBMapper, @NonNull DynamoDBMapperConfig config) {
        String tableName = new DynamoDBMapperConfig.DefaultTableNameResolver().getTableName(entityClass, config);
        Optional<GlobalSecondaryIndexDescription> gsiIndexOrEmpty = getGsiIndex(gsiName, client, tableName);
        gsiIndexOrEmpty.ifPresent(gsiIndex -> {
            DeleteGlobalSecondaryIndexAction deleteGlobalSecondaryIndexAction = new DeleteGlobalSecondaryIndexAction()
                    .withIndexName(gsiIndex.getIndexName());

            UpdateTableRequest updateTableRequest = new UpdateTableRequest()
                    .withTableName(tableName)
                    .withGlobalSecondaryIndexUpdates(new GlobalSecondaryIndexUpdate()
                            .withDelete(deleteGlobalSecondaryIndexAction));
            client.updateTable(updateTableRequest);
        });
    }

    public static <T> void addGsiIfNotExists(Class<T> entityClass, String gsiName, @NonNull AmazonDynamoDB client,
                                             DynamoDBMapper dynamoDBMapper, @NonNull DynamoDBMapperConfig config) {
        DynamoDBMapperTableModel<T> tableModel = dynamoDBMapper.getTableModel(entityClass);

        final String tableName = new DynamoDBMapperConfig.DefaultTableNameResolver().getTableName(entityClass, config);

        if (getGsiIndex(gsiName, client, tableName).isPresent()) {
            log.info(tableName + "." + gsiName + " already exists.");
            return;
        }

        waitTableReady(client, tableName);

        GlobalSecondaryIndex gsi = tableModel.globalSecondaryIndex(gsiName);
        CreateGlobalSecondaryIndexAction createRequest = createIndexRequestFromModel(gsi);
        boolean indexActive = updateTable(client, tableName, tableModel, createRequest, gsiName);
        log.info("Index is active: " + indexActive);
    }


    public static boolean waitTableReady(AmazonDynamoDB client, String tableName) {
        try {
            TableUtils.waitUntilExists(client, tableName);
            TableUtils.waitUntilActive(client, tableName);
        } catch (InterruptedException e) {
            log.error(tableName + " - Unable to wait for table ready", e);
            return false;
        }
        return true;
    }

    private static CreateGlobalSecondaryIndexAction createIndexRequestFromModel(GlobalSecondaryIndex gsi) {
        return new CreateGlobalSecondaryIndexAction()
                .withIndexName(gsi.getIndexName())
                .withProjection(gsi.getProjection())
                .withKeySchema(gsi.getKeySchema())
                .withProvisionedThroughput(new ProvisionedThroughput(10L, 5L));
    }

    private static <T> boolean updateTable(AmazonDynamoDB client, String tableName, DynamoDBMapperTableModel<T> model,
                                           CreateGlobalSecondaryIndexAction createRequest, String gsiName) {
        try {
            List<AttributeDefinition> attributeDefinitions = createRequest.getKeySchema().stream()
                    .map(keySchemaElement -> model.field(keySchemaElement.getAttributeName()))
                    .map(field -> new AttributeDefinition()
                            .withAttributeType(ScalarAttributeType.valueOf(field.attributeType().name()))
                            .withAttributeName(field.name()))
                    .collect(toList());

            UpdateTableRequest updateTableRequest = new UpdateTableRequest()
                    .withTableName(tableName)
                    .withAttributeDefinitions(attributeDefinitions)
                    .withGlobalSecondaryIndexUpdates(new GlobalSecondaryIndexUpdate().withCreate(createRequest));

            UpdateTableResult updateTableResult = client.updateTable(updateTableRequest);

            TableDescription tableDescription = updateTableResult.getTableDescription();
            log.info("Index request sent: " + tableDescription.getGlobalSecondaryIndexes());

            return awaitIndexActive(client, tableName, gsiName);
        } catch (ResourceInUseException e) {
            log.info("Index already exists: " + createRequest.getIndexName());
        }
        return false;
    }

    private static boolean awaitIndexActive(AmazonDynamoDB client, String tableName, String gsiName) {
        for (int i = 0; i < 40; i++) {
            Optional<GlobalSecondaryIndexDescription> allocatedForecastsIdx = getGsiIndex(gsiName, client, tableName);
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

    private static Optional<GlobalSecondaryIndexDescription> getGsiIndex(String gsiName, AmazonDynamoDB client, String tableName) {
        DescribeTableResult describeTableResult = client.describeTable(tableName);
        if (describeTableResult.getTable().getGlobalSecondaryIndexes() != null) {
            return describeTableResult.getTable().getGlobalSecondaryIndexes().stream()
                    .filter(index -> gsiName.equals(index.getIndexName())).findFirst();
        }

        return Optional.empty();
    }
}

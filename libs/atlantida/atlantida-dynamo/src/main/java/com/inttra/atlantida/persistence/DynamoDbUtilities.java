package com.inttra.atlantida.persistence;

import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperTableModel;
import com.amazonaws.services.dynamodbv2.model.AttributeDefinition;
import com.amazonaws.services.dynamodbv2.model.CreateGlobalSecondaryIndexAction;
import com.amazonaws.services.dynamodbv2.model.CreateTableRequest;
import com.amazonaws.services.dynamodbv2.model.DeleteGlobalSecondaryIndexAction;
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
import com.amazonaws.services.dynamodbv2.util.TableUtils;
import com.google.common.util.concurrent.Uninterruptibles;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

import static java.util.stream.Collectors.toList;

@Slf4j
public class DynamoDbUtilities {

    public static CreateTableRequest createTableRequest(
            DynamoDBMapper dynamoDBMapper,
            ProvisionedThroughput throughput,
            Class<?> model) {
        CreateTableRequest createTableRequest = dynamoDBMapper.generateCreateTableRequest(model);
        createTableRequest.setProvisionedThroughput(throughput);

        if (createTableRequest.getGlobalSecondaryIndexes() != null) {
            for (final GlobalSecondaryIndex gsi : createTableRequest.getGlobalSecondaryIndexes()) {
                gsi.setProvisionedThroughput(throughput);
            }
        }

        return createTableRequest;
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

    public static <T> void deleteGsiIfExists(Class<T> entityClass, String gsiName, @NonNull AmazonDynamoDB client,
                                             @NonNull DynamoDBMapperConfig config) {
        final String tableName = new DynamoDBMapperConfig.DefaultTableNameResolver().getTableName(entityClass, config);
        Optional<GlobalSecondaryIndexDescription> gsiIndexOrEmpty = getGsiIndex(gsiName, client, tableName);

        if (gsiIndexOrEmpty.isPresent()) {
            GlobalSecondaryIndexDescription index = gsiIndexOrEmpty.get();
            DeleteGlobalSecondaryIndexAction deleteGlobalSecondaryIndexAction = new DeleteGlobalSecondaryIndexAction()
                    .withIndexName(index.getIndexName());
            UpdateTableRequest updateTableRequest = new UpdateTableRequest()
                    .withTableName(tableName)
                    .withGlobalSecondaryIndexUpdates(new GlobalSecondaryIndexUpdate()
                            .withDelete(deleteGlobalSecondaryIndexAction));
            client.updateTable(updateTableRequest);

            log.info(gsiName + " successfully deleted from table " + tableName);
        } else {
            log.info("There is no index " + gsiName + " in " + tableName + " table");
        }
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

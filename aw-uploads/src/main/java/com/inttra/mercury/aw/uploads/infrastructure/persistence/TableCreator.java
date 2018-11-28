package com.inttra.mercury.aw.uploads.infrastructure.persistence;

import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.amazonaws.services.dynamodbv2.model.CreateTableRequest;
import com.amazonaws.services.dynamodbv2.model.ProvisionedThroughput;
import com.amazonaws.services.dynamodbv2.util.TableUtils;
import com.inttra.mercury.aw.uploads.infrastructure.utils.Result;
import lombok.extern.slf4j.Slf4j;

import java.util.Collections;
import java.util.List;

import static com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig.TableNameOverride.withTableNamePrefix;
import static com.google.common.base.Preconditions.checkNotNull;

@Slf4j
public class TableCreator {
    private static final ProvisionedThroughput PROVISIONED_THROUGHPUT =
            new ProvisionedThroughput(5L, 5L);

    private final DynamoDBMapper dynamoDBMapper;
    private final AmazonDynamoDB amazonDynamoDB;

    public TableCreator(DynamoDBMapper dynamoDBMapper, AmazonDynamoDB amazonDynamoDB) {
        this.dynamoDBMapper = checkNotNull(dynamoDBMapper, "dynamoDBMapper");
        this.amazonDynamoDB = checkNotNull(amazonDynamoDB, "amazonDynamoDB");
    }

    public static TableCreator createFrom(AmazonDynamoDB amazonDynamoDB, String tablePrefix) {
        return new TableCreator(
                new DynamoDBMapper(
                        amazonDynamoDB,
                        DynamoDBMapperConfig.builder()
                                .withTableNameOverride(withTableNamePrefix(tablePrefix))
                                .build()
                ),
                amazonDynamoDB
        );
    }

    public void run() {
        List<CreateTableRequest> createTableRequests = Collections.singletonList(
                createTableRequest(UploadStatusDynamoDB.class));

        createTableRequests.parallelStream().forEach(this::createTable);
    }

    private void createTable(CreateTableRequest createTableRequest) {
        String tableName = createTableRequest.getTableName();

        boolean tableCreated = TableUtils.createTableIfNotExists(amazonDynamoDB, createTableRequest);
        if (!tableCreated) {
            log.error("Could not create table " + tableName);
            return;
        }

        Result<Void> tableReady = waitUntilTableReady(tableName);
        if (tableReady.isFailure()) {
            log.error(tableReady.getErrorString());
            return;
        }

        log.info("Successfully created table " + tableName);
    }

    private Result<Void> waitUntilTableReady(String tableName) {
        try {
            TableUtils.waitUntilExists(amazonDynamoDB, tableName);
            TableUtils.waitUntilActive(amazonDynamoDB, tableName);
            return Result.success();
        } catch (InterruptedException e) {
            return Result.failure("Could not verify if " + tableName + " table has been created", e.getMessage());
        }
    }

    private CreateTableRequest createTableRequest(Class<?> clazz) {
        CreateTableRequest createTableRequest = dynamoDBMapper.generateCreateTableRequest(clazz);

        createTableRequest.setProvisionedThroughput(PROVISIONED_THROUGHPUT);

        if (createTableRequest.getGlobalSecondaryIndexes() != null) {
            createTableRequest.getGlobalSecondaryIndexes()
                    .forEach(globalSecondaryIndex -> globalSecondaryIndex.setProvisionedThroughput(PROVISIONED_THROUGHPUT));
        }

        return createTableRequest;
    }
}

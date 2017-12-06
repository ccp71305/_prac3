package com.inttra.mercury.cam.config.ddbmigrations;

import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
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
import com.inttra.mercury.cam.forecast.model.Forecast;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;

import static java.util.stream.Collectors.toList;

/**
 * Adds allocatedKey index to existing dynamodb tables and updates items.
 * Class and ForecastAllocatedIndexUpdateMigration
 *      should be removed once all existing envs are updated.
 */
@Slf4j
public class ForecastAllocatedIndexCreationMigration implements Migration {
    @Override
    public void migrate(AmazonDynamoDB client, DynamoDBMapper dynamoDBMapper, DynamoDBMapperConfig config) {
        DynamoDBMapperTableModel<Forecast> forecastModel = dynamoDBMapper.getTableModel(Forecast.class);
        final String forecastTableName = config.getTableNameResolver().getTableName(Forecast.class, config);

        if (getAllocatedForecastIdx(client, forecastTableName).isPresent()) {
            log.info(Forecast.IS_ALLOCATED_INDEX + " already exists.");
            return;
        }
        GlobalSecondaryIndex allocatedForecastIndex = forecastModel.globalSecondaryIndex(Forecast.IS_ALLOCATED_INDEX);
        CreateGlobalSecondaryIndexAction createRequest = createIndexRequestFromModel(allocatedForecastIndex);
        boolean indexActive = updateTable(client, forecastTableName, forecastModel, createRequest);

        if (indexActive) {
            new ForecastAllocatedIndexUpdateMigration().migrate(client, dynamoDBMapper, config);
        }
    }

    private CreateGlobalSecondaryIndexAction createIndexRequestFromModel(GlobalSecondaryIndex allocatedForecastIndex) {
        return new CreateGlobalSecondaryIndexAction()
                .withIndexName(allocatedForecastIndex.getIndexName())
                .withProjection(allocatedForecastIndex.getProjection())
                .withKeySchema(allocatedForecastIndex.getKeySchema())
                .withProvisionedThroughput(new ProvisionedThroughput(10L, 5L));
    }

    private boolean updateTable(AmazonDynamoDB client, String forecastTableName, DynamoDBMapperTableModel<Forecast> forecastModel, CreateGlobalSecondaryIndexAction createRequest) {
        try {

            List<AttributeDefinition> attributeDefinitions = Stream.of(
                    forecastModel.field("allocatedKey"),
                    forecastModel.field("yearAndWeek")
            ).map(field -> new AttributeDefinition()
                    .withAttributeType(ScalarAttributeType.valueOf(field.attributeType().name()))
                    .withAttributeName(field.name())
            ).collect(toList());

            UpdateTableRequest updateTableRequest = new UpdateTableRequest()
                    .withTableName(forecastTableName)
                    .withAttributeDefinitions(attributeDefinitions)
                    .withGlobalSecondaryIndexUpdates(new GlobalSecondaryIndexUpdate()
                            .withCreate(createRequest));

            UpdateTableResult updateTableResult = client.updateTable(updateTableRequest);

            TableDescription tableDescription = updateTableResult.getTableDescription();
            log.info("Index request sent: " + tableDescription.getGlobalSecondaryIndexes());

            return awaitIndexActive(client, forecastTableName);
        } catch (ResourceInUseException e) {
            log.info("Index already exists: " + createRequest.getIndexName());
        }
        return false;
    }

    private boolean awaitIndexActive(AmazonDynamoDB client, String tableName) {
        for (int i = 0; i < 40; i++) { //try for 40*30sec = 20min max

            Optional<GlobalSecondaryIndexDescription> allocatedForecastsIdx = getAllocatedForecastIdx(client, tableName);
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

    private Optional<GlobalSecondaryIndexDescription> getAllocatedForecastIdx(AmazonDynamoDB client, String tableName) {
        DescribeTableResult describeTableResult = client.describeTable(tableName);
        return describeTableResult.getTable().getGlobalSecondaryIndexes().stream()
                .filter(idx -> Forecast.IS_ALLOCATED_INDEX.equals(idx.getIndexName()))
                .findFirst();
    }
}

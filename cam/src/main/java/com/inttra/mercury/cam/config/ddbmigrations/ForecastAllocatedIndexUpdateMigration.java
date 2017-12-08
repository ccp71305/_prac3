package com.inttra.mercury.cam.config.ddbmigrations;

import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBScanExpression;
import com.amazonaws.services.dynamodbv2.datamodeling.PaginatedScanList;
import com.amazonaws.services.dynamodbv2.model.ConditionalCheckFailedException;
import com.google.common.util.concurrent.Uninterruptibles;
import com.inttra.mercury.cam.forecast.model.Forecast;
import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.TimeUnit;

/**
 * Adds allocatedKey index to existing dynamodb tables.
 * Should be removed once all existing envs are updated
 */
@Slf4j
public class ForecastAllocatedIndexUpdateMigration implements Migration {
    @Override
    public void migrate(AmazonDynamoDB client, DynamoDBMapper dynamoDBMapper, DynamoDBMapperConfig config) {
        PaginatedScanList<Forecast> scan = dynamoDBMapper.scan(Forecast.class,
                new DynamoDBScanExpression()
                        .withFilterExpression("attribute_exists(allocations)"));

        scan.loadAllResults();
        log.info("Found " + scan.size() + " items.");

        // save item to just update index
        for (Forecast forecast : scan) {
            try {
                dynamoDBMapper.save(forecast);
            } catch (ConditionalCheckFailedException e) {
                log.info("Forecast outdated, updating fresh one.");
                String freshForecast = dynamoDBMapper.load(forecast.getUniqueId());
                dynamoDBMapper.save(freshForecast);
            }
            log.info("Updated " + forecast.getUniqueId());
            Uninterruptibles.sleepUninterruptibly(500, TimeUnit.MILLISECONDS);
        }
        log.info("Done updating forecasts.");
    }
}

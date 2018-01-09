package com.inttra.mercury.cam.config.ddbmigrations;

import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBScanExpression;
import com.amazonaws.services.dynamodbv2.datamodeling.PaginatedScanList;
import com.amazonaws.services.dynamodbv2.model.ConditionalCheckFailedException;
import com.google.common.collect.ImmutableMap;
import com.google.common.util.concurrent.Uninterruptibles;
import com.inttra.mercury.cam.config.DynamoDbConfig;
import com.inttra.mercury.cam.core.model.Alias;
import com.inttra.mercury.cam.core.service.external.NetworkParticipantServiceClient;
import com.inttra.mercury.cam.customer.model.Customer;
import com.inttra.mercury.cam.customer.service.CustomerService;
import com.inttra.mercury.cam.forecast.model.Forecast;
import com.inttra.mercury.cam.forecast.model.ForecastDetails;
import lombok.extern.slf4j.Slf4j;

import java.util.Optional;
import java.util.concurrent.TimeUnit;

@Slf4j
public class ForecastCustomerKeyMigration implements Migration {
    private final CustomerService customerService;
    private final NetworkParticipantServiceClient serviceClient;

    public ForecastCustomerKeyMigration(CustomerService customerService, NetworkParticipantServiceClient serviceClient) {
        this.customerService = customerService;
        this.serviceClient = serviceClient;
    }

    @Override
    public void migrate(AmazonDynamoDB client, DynamoDBMapper dynamoDBMapper, DynamoDbConfig config) {
        PaginatedScanList<Forecast> scan = dynamoDBMapper.scan(Forecast.class,
                new DynamoDBScanExpression()
                        .withExpressionAttributeNames(
                                ImmutableMap.of("#details", "details",
                                        "#customerKey", "customerKey"))
                        .withFilterExpression("attribute_not_exists(#details.#customerKey)"));

        scan.loadAllResults();
        log.info("Found " + scan.size() + " forecasts.");

        int wcu = get90PercentOfCustomerWCU(client, config);

        for (Forecast forecast : scan) {
            try {
                setKeys(forecast);
                dynamoDBMapper.save(forecast);
            } catch (ConditionalCheckFailedException e) {
                log.info("Forecast outdated, updating fresh one.");
                String freshForecast = dynamoDBMapper.load(forecast.getUniqueId());
                setKeys(forecast);
                dynamoDBMapper.save(freshForecast);
            }
            log.info("Updated " + forecast.getUniqueId());
            Uninterruptibles.sleepUninterruptibly(1000 / wcu, TimeUnit.MILLISECONDS);
        }
        log.info("Done updating forecasts.");
    }

    private void setKeys(Forecast forecast) {
        try {
            ForecastDetails details = forecast.getDetails();
            Optional<Alias> aliasBetween = serviceClient.getAliasBetween(details.getCustomerParticipantId(), forecast.getGlobalParticipantId());
            Alias alias = aliasBetween
                    .orElseThrow(() -> new RuntimeException("Cannot find parent alias. " + details.getCustomerParticipantId() + " <-> " + forecast.getGlobalParticipantId()));
            Optional<Customer> newCustomer = customerService.getByAlias(forecast.getGlobalParticipantId(), alias.getAlias());

            if (newCustomer.isPresent()) {
                details.setCustomerKey(newCustomer.get().getCustomerKey());
            } else {
                throw new RuntimeException("Not found new customer for id: " + details.getCustomerParticipantId() + ", alias: " + alias.getAlias());
            }
        } catch (RuntimeException e) {
            log.error("Unable to migrate forecast: " + forecast.getUniqueId(), e);
        }
    }

    private int get90PercentOfCustomerWCU(AmazonDynamoDB client, DynamoDbConfig config) {
        String tableName = config.getTableName(Forecast.class);
        Long writeCapacityUnits = client.describeTable(tableName)
                .getTable().getProvisionedThroughput()
                .getWriteCapacityUnits();
        int floor = (int) (Math.floor(writeCapacityUnits * 0.9));
        return floor == 0 ? 1 : floor;
    }
}

package com.inttra.mercury.oceanschedules.config;

import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.amazonaws.services.dynamodbv2.model.*;
import com.amazonaws.services.dynamodbv2.util.TableUtils;
import com.google.common.util.concurrent.Uninterruptibles;
import com.inttra.mercury.dynamo.respository.TimeToLive;
import com.inttra.mercury.dynamo.respository.command.AbstractDynamoCommand;
import com.inttra.mercury.oceanschedules.dynamodb.RealTimeCache;
import com.inttra.mercury.oceanschedules.dynamodb.SchedulesProStaging;
import io.dropwizard.core.setup.Bootstrap;
import lombok.extern.slf4j.Slf4j;
import net.sourceforge.argparse4j.inf.Namespace;

import java.util.Arrays;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 *
 */
@Slf4j
public class DynamoTableCommand extends AbstractDynamoCommand<OceanSchedulesConfig> {

    @Override
    public void run(
            Bootstrap<OceanSchedulesConfig> bootstrap,
            Namespace namespace, OceanSchedulesConfig config)
            throws InterruptedException {

        this.execute((client, dynamoDBMapper, dynamoDBMapperConfig) -> {
                    // TODO : Add more command below such as index, tables etc.
                    createTableAndWaitUntilActive(client, dynamoDBMapper, RealTimeCache.class, config.getDynamoDbConfig().isSseEnabled());
                    updateTimeToLiveIfNotExists(RealTimeCache.class, dynamoDBMapper, dynamoDBMapperConfig, client);
                    createOnDemandTableAndWaitUntilActive(client, dynamoDBMapper, SchedulesProStaging.class, config.getDynamoDbConfig().isSseEnabled());
                    updateTimeToLiveIfNotExists(SchedulesProStaging.class, dynamoDBMapper, dynamoDBMapperConfig, client);

                },
                config.getDynamoDbConfig()
        );
    }



    /**
     * Method to enable the TTL properties for a given DynamoTable
     * @param entityClass DynamoTable class.
     * @param mapper DynamoDBMapper
     * @param dynamoDBMapperConfig DynamoDBMapperConfig
     * @param client AmazonDynamoDB
     * @param <T> DynamoTable Class
     */
    private <T> void updateTimeToLiveIfNotExists(Class<T> entityClass,
                                                 DynamoDBMapper mapper,
                                                 DynamoDBMapperConfig dynamoDBMapperConfig,
                                                 AmazonDynamoDB client) {
        final String tableName = dynamoDBMapperConfig.getTableNameResolver().getTableName(entityClass, dynamoDBMapperConfig);
        // Check if table has TTL
        if (!Arrays.asList(entityClass.getInterfaces()).contains(TimeToLive.class)) {
            return;
        }

        // Check if TTL is already enabled on the table.
        if (isTTLEnabled(tableName, client)) {
            log.info(String.format("TTL already enabled on the table : %s", tableName));
            return;
        }

        // UpdateTimeToLive Request.
        UpdateTimeToLiveRequest req = new UpdateTimeToLiveRequest();
        req.setTableName(tableName);
        TimeToLiveSpecification ttlSpec = new TimeToLiveSpecification();
        ttlSpec.setAttributeName(TimeToLive.EXPIRES_ON_ATTRIBUTE_NAME);
        ttlSpec.setEnabled(true);
        req.withTimeToLiveSpecification(ttlSpec);
        client.updateTimeToLive(req);
        log.info(String.format("TTL enabled on the table : %s", tableName));
    }



    private static <T> boolean updateTable(AmazonDynamoDB client, UpdateTableRequest updateTableRequest) {
        try {
            UpdateTableResult updateTableResult = client.updateTable(updateTableRequest);

            TableDescription tableDescription = updateTableResult.getTableDescription();
            log.info("Index request sent: " + tableDescription.getGlobalSecondaryIndexes());

            return awaitIndexActive(client, updateTableResult);
        } catch (Exception e) {
            log.error("Error updating table: ", e);
        }
        return false;
    }

    private static boolean awaitIndexActive(AmazonDynamoDB client, UpdateTableResult result) {

        Set<String> gsiNames = result.getTableDescription().getGlobalSecondaryIndexes()
                .stream().map(gsi -> gsi.getIndexName()).collect(Collectors.toSet());

        for (int i = 0; i < 40; i++) { //try for 40*30sec = 20min max
            DescribeTableResult describeTableResult = client.describeTable(result.getTableDescription().getTableName());
            if (gsiNames.isEmpty()) {
                return true;
            }
            if (describeTableResult.getTable().getGlobalSecondaryIndexes() != null) {
                describeTableResult.getTable().getGlobalSecondaryIndexes().forEach(
                        gsiDesc -> {
                            if (Boolean.TRUE.equals(gsiDesc.isBackfilling()) || !"ACTIVE".equals(gsiDesc.getIndexStatus())) {
                                log.info("Index status: " + gsiDesc.getIndexStatus() + ". Waiting 30 sec to refresh status.");
                                Uninterruptibles.sleepUninterruptibly(30, TimeUnit.SECONDS);
                            } else {
                                log.info("Index is active: " + gsiDesc.getIndexName());
                                gsiNames.remove(gsiDesc.getIndexName());
                                if (gsiNames.isEmpty()) {
                                    return;
                                }
                            }
                        }
                );
            } else {
                log.info("Waiting 30 sec to see index creating.");
                Uninterruptibles.sleepUninterruptibly(30, TimeUnit.SECONDS);
            }
        }
        return false;
    }




    private static boolean isTTLEnabled(String tableName, AmazonDynamoDB client) {
        DescribeTimeToLiveRequest request = new DescribeTimeToLiveRequest();
        request.setTableName(tableName);
        DescribeTimeToLiveResult result = client.describeTimeToLive(request);
        return result.getTimeToLiveDescription().getTimeToLiveStatus().equalsIgnoreCase("ENABLED");
    }


    protected void createOnDemandTableAndWaitUntilActive(AmazonDynamoDB client, DynamoDBMapper dynamoDBMapper, Class clazz,boolean sseEnabled) throws InterruptedException {
        CreateTableRequest createTableRequest = dynamoDBMapper
                .generateCreateTableRequest(clazz).withSSESpecification((new SSESpecification()).withEnabled(sseEnabled))
                .withBillingMode(BillingMode.PAY_PER_REQUEST);
        if (createTableRequest.getGlobalSecondaryIndexes() != null) {
            createTableRequest.getGlobalSecondaryIndexes().forEach((gsi) -> gsi.setProvisionedThroughput(null));
        }

        boolean created = TableUtils.createTableIfNotExists(client, createTableRequest);
        if (created) {
            TableUtils.waitUntilActive(client, createTableRequest.getTableName());
        } else {
            log.info("Table already exists for {} ", clazz.getName());
        }

        log.info("Processed resources: {}", createTableRequest);
    }
}

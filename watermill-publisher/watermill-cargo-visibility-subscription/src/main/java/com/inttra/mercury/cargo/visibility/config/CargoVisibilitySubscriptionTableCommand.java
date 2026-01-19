package com.inttra.mercury.cargo.visibility.config;

import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTable;
import com.amazonaws.services.dynamodbv2.model.DescribeTimeToLiveRequest;
import com.amazonaws.services.dynamodbv2.model.ResourceNotFoundException;
import com.amazonaws.services.dynamodbv2.model.TimeToLiveSpecification;
import com.amazonaws.services.dynamodbv2.model.UpdateTimeToLiveRequest;
import com.inttra.mercury.cargo.visibility.model.CargoVisibilitySubscription;
import com.inttra.mercury.dynamo.respository.command.AbstractDynamoCommand;
import com.inttra.mercury.dynamo.respository.command.DynamoDbTableCreationCommandConfig;
import io.dropwizard.core.setup.Bootstrap;
import lombok.extern.slf4j.Slf4j;
import net.sourceforge.argparse4j.inf.Namespace;

@Slf4j
public class CargoVisibilitySubscriptionTableCommand extends AbstractDynamoCommand<CargoVisibilitySubscriptionConfig> {

    public CargoVisibilitySubscriptionTableCommand() {
        super();
    }

    private static void enableTTLOnTable(CargoVisibilitySubscriptionConfig applicationConfig, AmazonDynamoDB client, DynamoDBMapper dynamoDBMapper) {
        // Enable TTL-based purge on the table (attribute: expiresOn) to allow DynamoDB to remove expired records.
        try {
            if (applicationConfig.getDynamoDbConfig() == null) {
                throw new IllegalStateException("DynamoDbConfig is null in CargoVisibilitySubscriptionConfig");
            }
            String tableName = applicationConfig.getDynamoDbConfig().getEnvironment() + "_";

            // First try to read the table name from the @DynamoDBTable annotation on the model
            DynamoDBTable tableAnnotation = CargoVisibilitySubscription.class.getAnnotation(DynamoDBTable.class);
            if (tableAnnotation != null && tableAnnotation.tableName() != null && !tableAnnotation.tableName().isEmpty()) {
                tableName = tableName + tableAnnotation.tableName();
            }

            // Fallback to using the mapper to generate the create table request (which contains the name)
            if (!tableName.endsWith("_")) {
                try {
                    tableName = dynamoDBMapper.generateCreateTableRequest(CargoVisibilitySubscription.class).getTableName();
                } catch (Exception e) {
                    log.debug("Unable to derive table name from mapper for {}", CargoVisibilitySubscription.class.getSimpleName(), e);
                }
            }

            if (tableName != null) {
                // Check current TTL settings before updating
                try {
                    var ttlDescription = client.describeTimeToLive(
                            new com.amazonaws.services.dynamodbv2.model.DescribeTimeToLiveRequest()
                                    .withTableName(tableName)
                    ).getTimeToLiveDescription();

                    boolean needsUpdate = false;
                    String currentStatus = ttlDescription.getTimeToLiveStatus();
                    String currentAttribute = ttlDescription.getAttributeName();

                    // Check if TTL needs to be enabled or updated
                    if (!"ENABLED".equals(currentStatus) && !"ENABLING".equals(currentStatus)) {
                        needsUpdate = true;
                        log.info("TTL is not enabled on table {}. Current status: {}", tableName, currentStatus);
                    } else if (!"expiresOn".equals(currentAttribute)) {
                        needsUpdate = true;
                        log.info("TTL is enabled on different attribute '{}' for table {}. Need to update to 'expiresOn'", currentAttribute, tableName);
                    } else {
                        log.info("TTL is already enabled with attribute 'expiresOn' on table {}. Skipping update.", tableName);
                    }

                    if (needsUpdate) {
                        UpdateTimeToLiveRequest ttlRequest = new UpdateTimeToLiveRequest()
                                .withTableName(tableName)
                                .withTimeToLiveSpecification(new TimeToLiveSpecification().withAttributeName("expiresOn").withEnabled(true));
                        client.updateTimeToLive(ttlRequest);
                        log.info("Enabled TTL (attribute=expiresOn) for DynamoDB table {}", tableName);
                    }
                } catch (com.amazonaws.services.dynamodbv2.model.ResourceNotFoundException e) {
                    log.warn("Table {} not found when checking TTL status. Skipping TTL enablement.", tableName);
                }
            } else {
                log.warn("Could not determine DynamoDB table name for {}, skipping TTL enablement.", CargoVisibilitySubscription.class.getSimpleName());
            }
        } catch (Exception e) {
            log.error("Failed to enable TTL on table for {}", CargoVisibilitySubscription.class.getSimpleName(), e);
        }
    }

    @Override
    public void run(
            Bootstrap<CargoVisibilitySubscriptionConfig> bootstrap,
            Namespace namespace,
            CargoVisibilitySubscriptionConfig applicationConfig) throws InterruptedException {

        DynamoDbTableCreationCommandConfig cargoVisibilitySubscriptionTableConfig = applicationConfig.getDynamoDbTableCreationCommandConfig().get(0);
        if (cargoVisibilitySubscriptionTableConfig != null) {
            execute((client, dynamoDBMapper) -> {
                createTableAndWaitUntilActive(client, dynamoDBMapper, CargoVisibilitySubscription.class, cargoVisibilitySubscriptionTableConfig.getReadThroughput(), cargoVisibilitySubscriptionTableConfig.getWriteThroughput(), cargoVisibilitySubscriptionTableConfig.getGlobalSecondaryIndexes());
                createGlobalSecondaryIndexesIfNotExist(cargoVisibilitySubscriptionTableConfig.getGlobalSecondaryIndexes(), client, dynamoDBMapper, CargoVisibilitySubscription.class);
                enableTTLOnTable(applicationConfig, client, dynamoDBMapper);

            }, applicationConfig.getDynamoDbConfig());
        } else {
            log.error("MISSING CONFIG FOR {}", "CargoVisibilitySubscription");
        }
    }
}

package com.inttra.mercury.oceanschedules.process.common.dynamo;

import com.amazonaws.SdkClientException;
import com.amazonaws.client.builder.AwsClientBuilder;
import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.AmazonDynamoDBClientBuilder;
import com.amazonaws.services.dynamodbv2.AmazonDynamoDBLockClient;
import com.amazonaws.services.dynamodbv2.AmazonDynamoDBLockClientOptions;
import com.amazonaws.services.dynamodbv2.CreateDynamoDBTableOptions;
import com.amazonaws.services.dynamodbv2.model.ProvisionedThroughput;
import com.amazonaws.services.dynamodbv2.util.TableUtils;
import com.google.common.base.Strings;
import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.TimeUnit;

@Slf4j
public class ProcessLockUtil {
    private final static String LOCK_TABLE_NAME = "lockTable";
    private final static Long READ_UNITS = 25L;
    private final static Long WRITE_UNITS = 25L;
    private final static Long LEASE_DURATION = 10L;
    private final static Long HEARTBEAT_FREQUENCY = 3L;
    private final static Boolean HEARTBEAT_ENABLED = true;


    public static final AmazonDynamoDB newDynamoDBClient(DynamoDbConfig dynamoDbConfig) {
        return newDynamoDBClient(dynamoDbConfig.getRegionEndpoint(), dynamoDbConfig.getSigningRegion());
    }

    public static final AmazonDynamoDB newDynamoDBClient(String regionEndpoint, String signingRegion) {
        AmazonDynamoDB client;
        if (!Strings.isNullOrEmpty(regionEndpoint)) {
            client = AmazonDynamoDBClientBuilder.standard()
                    .withEndpointConfiguration(new AwsClientBuilder.EndpointConfiguration(
                            regionEndpoint, signingRegion))
                    .build();
            log.info("Created client with region endpoint {} and signing region {}", regionEndpoint, signingRegion);
        } else {
            client = AmazonDynamoDBClientBuilder.standard().build();
        }
        return client;
    }

    public static final AmazonDynamoDBLockClient newLockClient(AmazonDynamoDB dynamoDbClient, DynamoDbConfig dynamoDbConfig) {
        return newLockClient(dynamoDbClient, dynamoDbConfig.getLockTableName(), dynamoDbConfig.getLeaseDuration(), dynamoDbConfig.getHeartbeatFrequency(), dynamoDbConfig.getHeartbeatEnabled());
    }


    public static final AmazonDynamoDBLockClient newLockClient(AmazonDynamoDB dynamoDBClient,
                                                               String tableName,
                                                               Long leaseDuration,
                                                               Long heartbeatFrequency,
                                                               Boolean heartbeatEnabled) {
        final String lockTableName = getTableName(tableName);
        final Long lockLeaseDuration = getDuration(leaseDuration);
        final Long lockHeartbeatFreq = getHeartbeatFrequency(heartbeatFrequency);
        final Boolean lockHeartbeatEnabled = getHeartbeatEnabled(heartbeatEnabled);

        return new  AmazonDynamoDBLockClient(
                AmazonDynamoDBLockClientOptions.builder(dynamoDBClient, lockTableName)
                        .withTimeUnit(TimeUnit.SECONDS)
                        .withLeaseDuration(lockLeaseDuration)
                        .withHeartbeatPeriod(lockHeartbeatFreq)
                        .withCreateHeartbeatBackgroundThread(lockHeartbeatEnabled)
                        .build());
    }

    public static final void createLockTable(AmazonDynamoDB dynamoDbClient, DynamoDbConfig dynamoDbConfig) throws InterruptedException {
        createLockTable(dynamoDbClient, dynamoDbConfig.getLockTableName(), dynamoDbConfig.getReadCapacityUnits(), dynamoDbConfig.getWriteCapacityUnits());
    }

    public static final void createLockTable(AmazonDynamoDB dynamoDbClient, String tableName, Long readUnits, Long writeUnits) throws InterruptedException {
        String lockTableName = getTableName(tableName);
        boolean tableMissing = true;
        try {
            TableUtils.waitUntilExists(dynamoDbClient, lockTableName);
            tableMissing = false;
        } catch (SdkClientException e) {
            log.info("Need to create table {}", lockTableName);
        } catch (InterruptedException e) {
            log.error("Error while checking for table existance: {}", lockTableName, e);
            throw e;
        }

        if (tableMissing) {
            ProvisionedThroughput provisionedThroughput = new ProvisionedThroughput(getReadUnits(readUnits), getWriteUnits(writeUnits));
            CreateDynamoDBTableOptions options = CreateDynamoDBTableOptions.builder(dynamoDbClient, provisionedThroughput, lockTableName).build();
            AmazonDynamoDBLockClient.createLockTableInDynamoDB(options);
        }
    }

    private static final String getTableName(String tableName) {
        if (!Strings.isNullOrEmpty(tableName)) {
            return tableName;
        } else {
            return LOCK_TABLE_NAME;
        }
    }

    private static final Long getDuration(Long leaseDuration) {
        if (leaseDuration != null && leaseDuration.longValue() > 0) {
            return leaseDuration;
        } else {
            return LEASE_DURATION;
        }
    }

    private static final Long getHeartbeatFrequency(Long heartbeatFrequency) {
        if (heartbeatFrequency != null && heartbeatFrequency.longValue() > 0) {
            return heartbeatFrequency;
        } else {
            return HEARTBEAT_FREQUENCY;
        }
    }

    private static final Boolean getHeartbeatEnabled(Boolean heartbeatEnabled) {
        if (heartbeatEnabled != null) {
            return heartbeatEnabled;
        } else {
            return HEARTBEAT_ENABLED;
        }
    }

    private static final Long getReadUnits(Long readUnits) {
        if (readUnits != null && readUnits.longValue() > 0) {
            return readUnits;
        } else {
            return READ_UNITS;
        }
    }
    private static final Long getWriteUnits(Long writeUnits) {
        if (writeUnits != null && writeUnits.longValue() > 0) {
            return writeUnits;
        } else {
            return WRITE_UNITS;
        }
    }

}

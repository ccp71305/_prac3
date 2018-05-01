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
public class LockUtil {
    public final static String LOCK_TABLE_NAME = "lockTable";
    private final static Long READ_UNITS = 25L;
    private final static Long WRITE_UNITS = 25L;
    private final static Long LEASE_DURATION = 10L;
    private final static Long HEARTBEAT_FREQUENCY = 3L;
    private final static Boolean HEARTBEAT_ENABLED = true;

    private final DynamoDbConfig dynamoDbConfig;
    private final AmazonDynamoDB amazonDynamoDB;

    public LockUtil(DynamoDbConfig dynamoDbConfig) {
        this.dynamoDbConfig = dynamoDbConfig;
        this.amazonDynamoDB = createAmazonDynamoDB();
    }

    /**
     * Create client access to DynamoDB
     */
    private AmazonDynamoDB createAmazonDynamoDB() {
        String regionEndpoint = dynamoDbConfig.getRegionEndpoint();
        String signingRegion = dynamoDbConfig.getSigningRegion();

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

    public AmazonDynamoDB getAmazonDynamoDB() {
        return amazonDynamoDB;
    }

    /**
     * Create a client, using DynamoDbConfig, to specifically manage entires in LOCK table
     * @return AmazonDynamoDBLockClient - Client access to LOCK table
     */
    public final AmazonDynamoDBLockClient createLockClient() {
        String lockTableName = resolveTableName();
        Long lockLeaseDuration = resolveLeaseDuration();
        Long lockHeartbeatFreq = resolveHeartbeatFrequency();
        Boolean lockHeartbeatEnabled = resolveHeartbeatEnabled();

        return new  AmazonDynamoDBLockClient(
                AmazonDynamoDBLockClientOptions.builder(amazonDynamoDB, lockTableName)
                        .withTimeUnit(TimeUnit.SECONDS)
                        .withLeaseDuration(lockLeaseDuration)
                        .withHeartbeatPeriod(lockHeartbeatFreq)
                        .withCreateHeartbeatBackgroundThread(lockHeartbeatEnabled)
                        .build());
    }

    /**
     * Create a lock table in DynamoDB, if it doesn't already exist
     * Use default lock name if one is not provided
     * @throws InterruptedException - Request was interrupted
     */
    public final void createLockTable() throws InterruptedException {
        String lockTableName = resolveTableName();
        boolean tableMissing = true;
        try {
            TableUtils.waitUntilExists(amazonDynamoDB, lockTableName, 10, 1);
            tableMissing = false;
        } catch (SdkClientException e) {
            log.info("Need to create table {}", lockTableName);
        } catch (InterruptedException e) {
            log.error("Error while checking for table existance: {}", lockTableName, e);
            throw e;
        }

        if (tableMissing) {
            Long readUnits = resolveReadUnits();
            Long writeUnits = resolveWriteUnits();

            ProvisionedThroughput provisionedThroughput = new ProvisionedThroughput(readUnits, writeUnits);
            CreateDynamoDBTableOptions options = CreateDynamoDBTableOptions.builder(amazonDynamoDB, provisionedThroughput, lockTableName).build();
            AmazonDynamoDBLockClient.createLockTableInDynamoDB(options);
            log.info("Created {}", lockTableName);
        } else {
            log.info("{} already exists", lockTableName);
        }
    }

    private String resolveTableName() {
        String tableName = dynamoDbConfig.getEnvironment() + LOCK_TABLE_NAME;
        if (!Strings.isNullOrEmpty(dynamoDbConfig.getLockTableName())) {
            tableName = dynamoDbConfig.getEnvironment() + dynamoDbConfig.getLockTableName();
        }
        return tableName;
    }

    private Long resolveLeaseDuration() {
        Long leaseDuration = dynamoDbConfig.getLeaseDuration();
        if (leaseDuration == null || leaseDuration < 0) {
            return LEASE_DURATION;
        } else {
            return leaseDuration;
        }
    }

    private Long resolveHeartbeatFrequency() {
        Long heartbeatFrequency = dynamoDbConfig.getHeartbeatFrequency();
        if (heartbeatFrequency == null || heartbeatFrequency < 0) {
            return HEARTBEAT_FREQUENCY;
        } else {
            return heartbeatFrequency;
        }
    }

    private Boolean resolveHeartbeatEnabled() {
        Boolean heartbeatEnabled = dynamoDbConfig.getHeartbeatEnabled();
        if (heartbeatEnabled == null) {
            return HEARTBEAT_ENABLED;
        } else {
            return heartbeatEnabled;
        }
    }

    private Long resolveReadUnits() {
        Long readUnits = dynamoDbConfig.getReadCapacityUnits();
        if (readUnits == null || readUnits < 0) {
            return READ_UNITS;
        } else {
            return readUnits;
        }
    }

    private Long resolveWriteUnits() {
        Long writeUnits = dynamoDbConfig.getWriteCapacityUnits();
        if (writeUnits == null || writeUnits < 0) {
            return WRITE_UNITS;
        } else {
            return writeUnits;
        }
    }

}

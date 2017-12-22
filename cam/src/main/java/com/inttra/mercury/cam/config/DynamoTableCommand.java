package com.inttra.mercury.cam.config;

import com.amazonaws.auth.DefaultAWSCredentialsProviderChain;
import com.amazonaws.regions.Regions;
import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.AmazonDynamoDBClientBuilder;
import com.amazonaws.services.dynamodbv2.AmazonDynamoDBLockClient;
import com.amazonaws.services.dynamodbv2.CreateDynamoDBTableOptions;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.model.CreateTableRequest;
import com.amazonaws.services.dynamodbv2.model.GlobalSecondaryIndex;
import com.amazonaws.services.dynamodbv2.model.ProvisionedThroughput;
import com.amazonaws.services.dynamodbv2.model.ResourceInUseException;
import com.amazonaws.services.dynamodbv2.model.StreamSpecification;
import com.amazonaws.services.dynamodbv2.model.StreamViewType;
import com.amazonaws.services.dynamodbv2.util.TableUtils;
import com.google.common.collect.ImmutableList;
import com.inttra.mercury.cam.bookingnotice.LockClient;
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.clientconfig.ClientConfiguration;
import com.inttra.mercury.cam.config.ddbmigrations.Migration;
import com.inttra.mercury.cam.contract.model.Contract;
import com.inttra.mercury.cam.contract.model.ContractTracker;
import com.inttra.mercury.cam.customer.model.Customer;
import com.inttra.mercury.cam.forecast.model.Forecast;
import com.inttra.mercury.cam.supply.model.Supply;
import io.dropwizard.cli.ConfiguredCommand;
import io.dropwizard.setup.Bootstrap;
import lombok.extern.slf4j.Slf4j;
import net.sourceforge.argparse4j.inf.Namespace;
import net.sourceforge.argparse4j.inf.Subparser;

import java.util.ArrayList;
import java.util.List;

import static java.util.stream.Collectors.toList;

/**
 * Dropwizard command that will be executed to generate required DynamoDB Tables.
 */
@Slf4j
public class DynamoTableCommand extends ConfiguredCommand<ContainerAllocationConfig> {

    public DynamoTableCommand() {
        super("dynamo-create", "Create's Dynamo Tables based on dynamoDBPrefix and models.");
    }

    @Override
    public void configure(Subparser subparser) {
        super.configure(subparser);
    }

    @Override
    protected void run(Bootstrap<ContainerAllocationConfig> bootstrap,
                       Namespace namespace, ContainerAllocationConfig config) throws Exception {
        // DynamoDB client
        AmazonDynamoDB client = AmazonDynamoDBClientBuilder.standard()
                .withRegion(Regions.US_EAST_1)
                .withCredentials(new DefaultAWSCredentialsProviderChain())
                .build();

        final String prefix = (config.getDynamoDBPrefix() != null) ? config.getDynamoDBPrefix() : "";

        createResources(client, prefix);
    }

    public static DynamoDbConfig createResources(AmazonDynamoDB client, String prefix) {
        final DynamoDbConfig dynamoDbConfig = new DynamoDbConfig(client, prefix);
        DynamoDBMapper dynamoDBMapper = dynamoDbConfig.createMapper();

        ProvisionedThroughput throughput = new ProvisionedThroughput(25L, 5L);

        List<CreateTableRequest> creationRequests = new ArrayList<>();
        creationRequests.add(createTableRequest(dynamoDBMapper, throughput, Forecast.class, false));
        creationRequests.add(createTableRequest(dynamoDBMapper, throughput, Contract.class, false));
        creationRequests.add(createTableRequest(dynamoDBMapper, throughput, Supply.class, false));
        creationRequests.add(createTableRequest(dynamoDBMapper, throughput, ClientConfiguration.class, false));
        creationRequests.add(createTableRequest(dynamoDBMapper, throughput, BookingNotice.class, false));
        creationRequests.add(createTableRequest(dynamoDBMapper, throughput, ContractTracker.class, false));
        creationRequests.add(createTableRequest(dynamoDBMapper, throughput, Customer.class, true));

        List<Boolean> createdTables = creationRequests.parallelStream()
                .map(createTableRequest -> {
                    boolean created = TableUtils.createTableIfNotExists(client, createTableRequest);
                    String tableName = createTableRequest.getTableName();
                    if (created && waitTableReady(client, tableName)) {
                        log.info(tableName + " created.");
                    }
                    return created;
                })
                .filter(Boolean::booleanValue)
                .collect(toList());

        log.info("Create table request: " + createdTables);

        String lockTableName = (prefix == null ? "" : prefix) + LockClient.LOCK_TABLE;
        createLockTableIfNotExists(client, lockTableName);

        //keep migrations until all envs are up to date
        List<Migration> migrations = ImmutableList.of();
        for (Migration migration : migrations) {
            migration.migrate(client, dynamoDBMapper, dynamoDbConfig);
        }
        return dynamoDbConfig;
    }

    private static boolean waitTableReady(AmazonDynamoDB client, String tableName) {
        try {
            TableUtils.waitUntilExists(client, tableName);
            TableUtils.waitUntilActive(client, tableName);
        } catch (InterruptedException e) {
            log.error(tableName + " - Unable to wait for table creation", e);
            return false;
        }
        return true;
    }

    private static CreateTableRequest createTableRequest(DynamoDBMapper dynamoDBMapper, ProvisionedThroughput throughput, Class model, boolean streamed) {
        CreateTableRequest createTableRequest = dynamoDBMapper.generateCreateTableRequest(model);
        createTableRequest.setProvisionedThroughput(throughput);
        if (createTableRequest.getGlobalSecondaryIndexes() != null) {
            for (final GlobalSecondaryIndex
                    gsi : createTableRequest.getGlobalSecondaryIndexes()) {
                gsi.setProvisionedThroughput(throughput);
            }
        }

        if (streamed) {
            StreamSpecification streamSpecification = new StreamSpecification()
                    .withStreamEnabled(true)
                    .withStreamViewType(StreamViewType.NEW_AND_OLD_IMAGES);
            createTableRequest.withStreamSpecification(streamSpecification);
        }

        return createTableRequest;
    }

    private static void createLockTableIfNotExists(AmazonDynamoDB client, String lockTableName) {
        CreateDynamoDBTableOptions lockTableOptions = CreateDynamoDBTableOptions
                .builder(client, new ProvisionedThroughput(8L, 1L), lockTableName)
                .build();

        try {
            AmazonDynamoDBLockClient.createLockTableInDynamoDB(lockTableOptions);
            waitTableReady(client, lockTableName);
        } catch (final ResourceInUseException e) {
            if (log.isTraceEnabled()) {
                log.trace("Table " + lockTableName + " already exists", e);
            }
        }
    }

}

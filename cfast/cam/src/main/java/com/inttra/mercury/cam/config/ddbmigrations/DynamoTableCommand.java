package com.inttra.mercury.cam.config.ddbmigrations;

import com.amazonaws.auth.DefaultAWSCredentialsProviderChain;
import com.amazonaws.regions.Regions;
import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.AmazonDynamoDBClientBuilder;
import com.amazonaws.services.dynamodbv2.AmazonDynamoDBLockClient;
import com.amazonaws.services.dynamodbv2.CreateDynamoDBTableOptions;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.model.CreateTableRequest;
import com.amazonaws.services.dynamodbv2.model.GlobalSecondaryIndex;
import com.amazonaws.services.dynamodbv2.model.Projection;
import com.amazonaws.services.dynamodbv2.model.ProjectionType;
import com.amazonaws.services.dynamodbv2.model.ProvisionedThroughput;
import com.amazonaws.services.dynamodbv2.model.ResourceInUseException;
import com.amazonaws.services.dynamodbv2.model.StreamSpecification;
import com.amazonaws.services.dynamodbv2.model.StreamViewType;
import com.amazonaws.services.dynamodbv2.model.UpdateTableRequest;
import com.amazonaws.services.dynamodbv2.util.TableUtils;
import com.amazonaws.services.kinesis.clientlibrary.lib.worker.KinesisClientLibConfiguration;
import com.amazonaws.services.kinesis.leases.exceptions.DependencyException;
import com.amazonaws.services.kinesis.leases.exceptions.ProvisionedThroughputException;
import com.amazonaws.services.kinesis.leases.impl.KinesisClientLeaseManager;
import com.inttra.mercury.cam.allocation.model.Allocation;
import com.inttra.mercury.cam.bookingnotice.LockClient;
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.clientconfig.ClientConfiguration;
import com.inttra.mercury.cam.config.ContainerAllocationConfig;
import com.inttra.mercury.cam.config.CustomerStreamWorkerConfig;
import com.inttra.mercury.cam.config.DynamoDbConfig;
import com.inttra.mercury.cam.contract.model.Contract;
import com.inttra.mercury.cam.contract.model.ContractTracker;
import com.inttra.mercury.cam.customer.model.Customer;
import com.inttra.mercury.cam.customer.model.CustomerReference;
import com.inttra.mercury.cam.forecast.model.Forecast;
import com.inttra.mercury.cam.supply.model.Supply;
import io.dropwizard.cli.ConfiguredCommand;
import io.dropwizard.setup.Bootstrap;
import lombok.extern.slf4j.Slf4j;
import net.sourceforge.argparse4j.inf.Namespace;
import net.sourceforge.argparse4j.inf.Subparser;
import org.apache.commons.lang3.tuple.ImmutablePair;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static java.util.stream.Collectors.toMap;

/**
 * Dropwizard command that will be executed to generate required DynamoDB Tables.
 */
@Slf4j
public class DynamoTableCommand extends ConfiguredCommand<ContainerAllocationConfig> {

    private static final StreamSpecification DEFAULT_STREAM_SPEC = new StreamSpecification()
            .withStreamEnabled(true)
            .withStreamViewType(StreamViewType.NEW_AND_OLD_IMAGES);

    public DynamoTableCommand() {
        super("dynamo-create", "Create's Dynamo Tables based on dynamoDBPrefix and models.");
    }

    @Override
    public void configure(Subparser subparser) {
        super.configure(subparser);
    }

    @Override
    protected void run(Bootstrap<ContainerAllocationConfig> bootstrap,
                       Namespace namespace, ContainerAllocationConfig config) {
        try {
            // DynamoDB client
            AmazonDynamoDB client = AmazonDynamoDBClientBuilder.standard()
                    .withRegion(Regions.US_EAST_1)
                    .withCredentials(new DefaultAWSCredentialsProviderChain())
                    .build();

            final String prefix = (config.getDynamoDBPrefix() != null) ? config.getDynamoDBPrefix() : "";

            final DynamoDbConfig dynamoDbConfig = new DynamoDbConfig(client, prefix);
            Map<String, Boolean> resources = createResources(dynamoDbConfig);

            log.info("Processed resources: " + resources);
        } catch (Exception e) {
            log.error("Unable to execute Dropwizard command", e);
            throw e;
        }
    }

    public static Map<String, Boolean> createResources(DynamoDbConfig dynamoDbConfig) {
        DynamoDBMapper dynamoDBMapper = dynamoDbConfig.createMapper();

        ProvisionedThroughput throughput = new ProvisionedThroughput(5L, 5L);

        List<CreateTableRequest> creationRequests = new ArrayList<>();
        // Forecast.java and Allocation.java point to same table, here use Allocation which has an additional GSI(supplyId-index) to create table
        creationRequests.add(createTableRequest(dynamoDBMapper, throughput, Allocation.class, true));
        creationRequests.add(createTableRequest(dynamoDBMapper, throughput, Contract.class, true));
        creationRequests.add(createTableRequest(dynamoDBMapper, throughput, Supply.class, true));
        creationRequests.add(createTableRequest(dynamoDBMapper, throughput, ClientConfiguration.class, false));
        creationRequests.add(createTableRequest(dynamoDBMapper, throughput, BookingNotice.class, false));
        creationRequests.add(createTableRequest(dynamoDBMapper, throughput, ContractTracker.class, false));
        creationRequests.add(createTableRequest(dynamoDBMapper, throughput, Customer.class, true));
        creationRequests.add(createTableRequest(dynamoDBMapper, throughput, CustomerReference.class, false));

        AmazonDynamoDB dynamoDB = dynamoDbConfig.getClient();

        Map<String, Boolean> tableNameToCreated = creationRequests.parallelStream()
                .map(createTableRequest -> {
                    boolean created = TableUtils.createTableIfNotExists(dynamoDB, createTableRequest);
                    String tableName = createTableRequest.getTableName();

                    if (created) {
                        if (waitTableReady(dynamoDB, tableName)) {
                            log.info(tableName + " created.");
                        }
                    } else {
                        if (isStreamRequired(createTableRequest)) {
                            reassureStreamIsEnabled(tableName, dynamoDB);
                        }
                    }
                    return new ImmutablePair<>(tableName, created);
                })
                .collect(toMap(ImmutablePair::getLeft, ImmutablePair::getRight));

        log.info("Create table results: " + tableNameToCreated);

        // Allocation and Forecast use the same table, But Allocation only is used for init idx
        DynamoDbUtilities.addGsiIfNotExists(Allocation.class, Forecast.HEADER_INDEX, dynamoDB,
                dynamoDBMapper, dynamoDbConfig.getDynamoDBMapperConfig());
        DynamoDbUtilities.addGsiIfNotExists(Supply.class, Supply.HEADER_INDEX, dynamoDB,
                dynamoDBMapper, dynamoDbConfig.getDynamoDBMapperConfig());

        DynamoDbUtilities.deleteGsiIfExists(BookingNotice.class, "globalParticipantId-index", dynamoDB,
                dynamoDBMapper, dynamoDbConfig.getDynamoDBMapperConfig());
        DynamoDbUtilities.addGsiIfNotExists(BookingNotice.class, BookingNotice.EXCEPTIONS_INDEX, dynamoDB,
                dynamoDBMapper, dynamoDbConfig.getDynamoDBMapperConfig());

        String workerLockTableName = (dynamoDbConfig.getResourcePrefix() == null ? "" : dynamoDbConfig.getResourcePrefix()) + CustomerStreamWorkerConfig.LOCK_TABLE_NAME;
        String lockTableName = (dynamoDbConfig.getResourcePrefix() == null ? "" : dynamoDbConfig.getResourcePrefix()) + LockClient.LOCK_TABLE;

        createWriterLockTableIfNotExists(dynamoDB, workerLockTableName);
        createLockTableIfNotExists(dynamoDB, lockTableName);

        return tableNameToCreated;
    }

    private static boolean isStreamRequired(CreateTableRequest createTableRequest) {
        StreamSpecification streamSpecification = createTableRequest.getStreamSpecification();
        if (streamSpecification == null) {
            return false;
        }

        return streamSpecification.isStreamEnabled();
    }

    private static void reassureStreamIsEnabled(String tableName, AmazonDynamoDB dynamoDB) {
        StreamSpecification streamSpecification = dynamoDB.describeTable(tableName).getTable().getStreamSpecification();

        if (streamSpecification == null || !streamSpecification.isStreamEnabled()) {
            UpdateTableRequest updateTableRequest = new UpdateTableRequest()
                    .withTableName(tableName)
                    .withStreamSpecification(DEFAULT_STREAM_SPEC);
            dynamoDB.updateTable(updateTableRequest);
        }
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
            for (final GlobalSecondaryIndex gsi : createTableRequest.getGlobalSecondaryIndexes()) {
                gsi.setProvisionedThroughput(throughput);
                if (createTableRequest.getTableName().contains(Forecast.TABLE_NAME)) {
                    gsi.setProjection(new Projection().withProjectionType(ProjectionType.ALL));
                }
            }
        }

        if (streamed) {
            createTableRequest.withStreamSpecification(DEFAULT_STREAM_SPEC);
        }

        return createTableRequest;
    }

    private static void createLockTableIfNotExists(AmazonDynamoDB client, String tableName) {
        CreateDynamoDBTableOptions lockTableOptions = CreateDynamoDBTableOptions
                .builder(client, new ProvisionedThroughput(8L, 1L), tableName)
                .build();

        try {
            AmazonDynamoDBLockClient.createLockTableInDynamoDB(lockTableOptions);
            waitTableReady(client, tableName);
        } catch (final ResourceInUseException e) {
            if (log.isTraceEnabled()) {
                log.trace("Table " + tableName + " already exists", e);
            }
        }
    }

    private static void createWriterLockTableIfNotExists(AmazonDynamoDB dynamoDB, String tableName) {
        KinesisClientLeaseManager leaseManager = new KinesisClientLeaseManager(tableName, dynamoDB);

        try {
            boolean created = leaseManager.createLeaseTableIfNotExists(
                    (long) KinesisClientLibConfiguration.DEFAULT_INITIAL_LEASE_TABLE_READ_CAPACITY,
                    (long) KinesisClientLibConfiguration.DEFAULT_INITIAL_LEASE_TABLE_WRITE_CAPACITY);

            if (!created) {
                log.trace("Table " + tableName + " already exists");
            }

            waitTableReady(dynamoDB, tableName);
        } catch (ProvisionedThroughputException | DependencyException e) {
            throw new RuntimeException("Unable to create table to store workers' locks", e);
        }
    }

}

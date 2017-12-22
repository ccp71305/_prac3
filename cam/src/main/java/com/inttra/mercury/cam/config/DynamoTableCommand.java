package com.inttra.mercury.cam.config;

import com.amazonaws.auth.DefaultAWSCredentialsProviderChain;
import com.amazonaws.regions.Regions;
import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.AmazonDynamoDBClientBuilder;
import com.amazonaws.services.dynamodbv2.AmazonDynamoDBLockClient;
import com.amazonaws.services.dynamodbv2.CreateDynamoDBTableOptions;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.amazonaws.services.dynamodbv2.model.CreateTableRequest;
import com.amazonaws.services.dynamodbv2.model.GlobalSecondaryIndex;
import com.amazonaws.services.dynamodbv2.model.ProvisionedThroughput;
import com.amazonaws.services.dynamodbv2.model.ResourceInUseException;
import com.amazonaws.services.dynamodbv2.util.TableUtils;
import com.google.common.collect.ImmutableList;
import com.inttra.mercury.cam.bookingnotice.LockClient;
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.clientconfig.ClientConfiguration;
import com.inttra.mercury.cam.config.ddbmigrations.ForecastAllocatedIndexCreationMigration;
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
        List<Class<?>> models = new ArrayList<>();
        models.add(Forecast.class);
        models.add(Contract.class);
        models.add(Supply.class);
        models.add(ClientConfiguration.class);
        models.add(BookingNotice.class);
        models.add(ContractTracker.class);
        models.add(Customer.class);

        // DynamoDB client
        AmazonDynamoDB client = AmazonDynamoDBClientBuilder.standard()
                .withRegion(Regions.US_EAST_1)
                .withCredentials(new DefaultAWSCredentialsProviderChain())
                .build();

        final String prefix = (config.getDynamoDBPrefix() != null) ? config.getDynamoDBPrefix() : "";

        DynamoDBMapperConfig.Builder builder = DynamoDBMapperConfig.builder();
        builder.setTableNameResolver((cl, c) -> prefix + cl.getSimpleName().toLowerCase());
        builder.setObjectTableNameResolver((o, c) -> prefix + o.getClass().getSimpleName().toLowerCase());

        DynamoDBMapperConfig dynamoDBMapperConfig = builder.build();

        // Reuse mapper for ORM as documented in aws
        DynamoDBMapper dynamoDBMapper = new DynamoDBMapper(client, dynamoDBMapperConfig);

        ProvisionedThroughput throughput = new ProvisionedThroughput(25L, 5L);

        for (Class model : models) {
            CreateTableRequest createTableRequest = dynamoDBMapper.generateCreateTableRequest(model);
            createTableRequest.setProvisionedThroughput(throughput);
            if (createTableRequest.getGlobalSecondaryIndexes() != null) {
                for (final GlobalSecondaryIndex
                        gsi : createTableRequest.getGlobalSecondaryIndexes()) {
                    gsi.setProvisionedThroughput(throughput);
                }
            }

            boolean created = TableUtils.createTableIfNotExists(client, createTableRequest);
            TableUtils.waitUntilExists(client, createTableRequest.getTableName());
            TableUtils.waitUntilActive(client, createTableRequest.getTableName());

            log.info(model.getSimpleName() + " - created? " + created);
        }

        String lockTableName = prefix + LockClient.LOCK_TABLE;
        createLockTableIfNotExists(client, lockTableName);

        //keep migrations until all envs are up to date
        List<Migration> migrations = ImmutableList.of(
                new ForecastAllocatedIndexCreationMigration()
        );
        for (Migration migration : migrations) {
            migration.migrate(client, dynamoDBMapper, dynamoDBMapperConfig);
        }
    }

    private void createLockTableIfNotExists(AmazonDynamoDB client, String lockTableName) throws InterruptedException {
        CreateDynamoDBTableOptions lockTableOptions = CreateDynamoDBTableOptions
                .builder(client, new ProvisionedThroughput(8L, 1L), lockTableName)
                .build();

        try {
            AmazonDynamoDBLockClient.createLockTableInDynamoDB(lockTableOptions);
            TableUtils.waitUntilExists(client, lockTableName);
            TableUtils.waitUntilActive(client, lockTableName);
        } catch (final ResourceInUseException e) {
            if (log.isTraceEnabled()) {
                log.trace("Table " + lockTableName + " already exists", e);
            }
        }
    }

}

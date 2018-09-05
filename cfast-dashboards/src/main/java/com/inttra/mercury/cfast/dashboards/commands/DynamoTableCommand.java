package com.inttra.mercury.cfast.dashboards.commands;

import com.amazonaws.auth.DefaultAWSCredentialsProviderChain;
import com.amazonaws.regions.Regions;
import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.AmazonDynamoDBClientBuilder;
import com.amazonaws.services.dynamodbv2.util.TableUtils;
import com.amazonaws.services.kinesis.clientlibrary.lib.worker.KinesisClientLibConfiguration;
import com.amazonaws.services.kinesis.leases.exceptions.DependencyException;
import com.amazonaws.services.kinesis.leases.exceptions.ProvisionedThroughputException;
import com.amazonaws.services.kinesis.leases.impl.KinesisClientLeaseManager;
import com.inttra.mercury.cfast.dashboards.config.CfastDashboardsConfig;
import com.inttra.mercury.cfast.dashboards.config.StreamWorkersModule;
import com.inttra.mercury.cfast.ddbmodel.Contract;
import com.inttra.mercury.cfast.ddbmodel.Forecast;
import com.inttra.mercury.cfast.ddbmodel.Supply;
import io.dropwizard.cli.ConfiguredCommand;
import io.dropwizard.setup.Bootstrap;
import lombok.extern.slf4j.Slf4j;
import net.sourceforge.argparse4j.inf.Namespace;
import net.sourceforge.argparse4j.inf.Subparser;

import java.util.List;

import static java.util.Arrays.asList;
import static org.apache.commons.lang3.StringUtils.defaultString;

/**
 * Dropwizard command that will be executed to generate required DynamoDB Tables.
 */
@Slf4j
public class DynamoTableCommand extends ConfiguredCommand<CfastDashboardsConfig> {

    public DynamoTableCommand() {
        super("dynamo-create", "Create's Dynamo Tables required for running Dashboards app");
    }

    @Override
    public void configure(Subparser subparser) {
        super.configure(subparser);
    }

    @Override
    protected void run(Bootstrap<CfastDashboardsConfig> bootstrap,
                       Namespace namespace, CfastDashboardsConfig config) {
        try {
            AmazonDynamoDB client = AmazonDynamoDBClientBuilder.standard()
                    .withRegion(Regions.US_EAST_1)
                    .withCredentials(new DefaultAWSCredentialsProviderChain())
                    .build();

            log.info("Placeholder for dynamodb resources creation. In-memory coordination used.");

        } catch (Exception e) {
            log.error("Unable to execute Dropwizard command", e);
            throw e;
        }
    }

    public static void createResources(CfastDashboardsConfig config, AmazonDynamoDB client) {

        String tableNameTemplate = defaultString(config.getDynamoDBPrefix(), "") + "%s" + StreamWorkersModule.KINESIS_APP_NAME_SUFFIX;

        List<String> tableNames = asList(
                String.format(tableNameTemplate, Contract.TABLE_NAME),
                String.format(tableNameTemplate, Supply.TABLE_NAME),
                String.format(tableNameTemplate, Forecast.TABLE_NAME));

        tableNames.forEach(tableName -> createWriterLockTableIfNotExists(client, tableName));
    }

    private static void waitTableReady(AmazonDynamoDB client, String tableName) {
        try {
            TableUtils.waitUntilExists(client, tableName);
            TableUtils.waitUntilActive(client, tableName);
        } catch (InterruptedException e) {
            throw new RuntimeException(String.format("Unable to verify table's state: %s", tableName), e);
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
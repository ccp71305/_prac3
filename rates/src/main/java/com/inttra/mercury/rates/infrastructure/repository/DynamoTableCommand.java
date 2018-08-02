package com.inttra.mercury.rates.infrastructure.repository;

import com.amazonaws.auth.DefaultAWSCredentialsProviderChain;
import com.amazonaws.regions.Regions;
import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.AmazonDynamoDBClientBuilder;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.model.CreateTableRequest;
import com.amazonaws.services.dynamodbv2.model.ProvisionedThroughput;
import com.amazonaws.services.dynamodbv2.util.TableUtils;
import com.inttra.mercury.rates.domain.model.CanonicalRate;
import com.inttra.mercury.rates.infrastructure.dropwizard.RatesApplicationConfig;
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

@Slf4j
public class DynamoTableCommand extends ConfiguredCommand<RatesApplicationConfig> {

    public DynamoTableCommand() {
        super("create-table", "Create's Dynamo Tables based on dynamoDBPrefix and models.");
    }

    @Override
    public void configure(Subparser subparser) {
        super.configure(subparser);
    }


    @Override
    protected void run(Bootstrap<RatesApplicationConfig> bootstrap,
                       Namespace namespace, RatesApplicationConfig config) {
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
        creationRequests.add(createTableRequest(dynamoDBMapper, throughput, CanonicalRate.class, true));
        AmazonDynamoDB dynamoDB = dynamoDbConfig.getClient();

        Map<String, Boolean> tableNameToCreated = creationRequests.parallelStream()
                .map(createTableRequest -> {
                    boolean created = TableUtils.createTableIfNotExists(dynamoDB, createTableRequest);
                    String tableName = createTableRequest.getTableName();

                    if (created) {
                        if (waitTableReady(dynamoDB, tableName)) {
                            log.info(tableName + " created.");
                        }
                    }
                    return new ImmutablePair<>(tableName, created);
                })
                .collect(toMap(ImmutablePair::getLeft, ImmutablePair::getRight));

        log.info("Create table results: " + tableNameToCreated);

        return tableNameToCreated;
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
        return createTableRequest;
    }
}

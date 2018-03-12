package com.inttra.mercury.dynamodb;

import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.AmazonDynamoDBClientBuilder;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.amazonaws.services.dynamodbv2.model.CreateTableRequest;
import com.amazonaws.services.dynamodbv2.model.ProvisionedThroughput;
import com.amazonaws.services.dynamodbv2.util.TableUtils;
import com.inttra.mercury.NetworkServicesConfig;
import com.inttra.mercury.subscriptions.model.Subscription;
import com.inttra.mercury.util.CollectionSupport;
import io.dropwizard.cli.ConfiguredCommand;
import io.dropwizard.setup.Bootstrap;
import lombok.extern.slf4j.Slf4j;
import net.sourceforge.argparse4j.inf.Namespace;

import java.util.List;

import static com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig.TableNameOverride.withTableNamePrefix;

@Slf4j
public class CreateDynamoTableCommand extends ConfiguredCommand<NetworkServicesConfig> {

    public CreateDynamoTableCommand() {
        super("dynamo-create", "Create's Dynamo Network-services tables.");
    }

    @Override
    protected void run(Bootstrap<NetworkServicesConfig> bootstrap,
                       Namespace namespace, NetworkServicesConfig config) throws InterruptedException {


        this.createTable(CollectionSupport.list(
            // Note of usage: add class below for creating tables
            Subscription.class
        ), config);
    }

    private void createTable(List<Class> classes, NetworkServicesConfig config) throws InterruptedException {
        final AmazonDynamoDB client = AmazonDynamoDBClientBuilder.standard()
            .build();
        final String prefix = (config.getDynamoDBPrefix() != null) ? config.getDynamoDBPrefix() : "";
        final DynamoDBMapperConfig dynamoDBMapperConfig = DynamoDBMapperConfig.builder()
            .withTableNameOverride(withTableNamePrefix(prefix))
            .build();
        final DynamoDBMapper dynamoDBMapper = new DynamoDBMapper(client, dynamoDBMapperConfig);

        for (Class clazz : classes) {
            createAndWait(client, dynamoDBMapper, clazz);
        }

    }

    private void createAndWait(AmazonDynamoDB client, DynamoDBMapper dynamoDBMapper, Class clazz) throws InterruptedException {
        final ProvisionedThroughput throughput = new ProvisionedThroughput(5L, 5L);
        final CreateTableRequest createTableRequest = dynamoDBMapper.generateCreateTableRequest(clazz)
            .withProvisionedThroughput(throughput);

        final boolean created = TableUtils.createTableIfNotExists(client, createTableRequest);
        if (created) {
            TableUtils.waitUntilExists(client, createTableRequest.getTableName());
        } else {
            log.info("Table already exists for {} ", clazz.getName());
        }
        log.info("Processed resources: {}", createTableRequest);
    }
}

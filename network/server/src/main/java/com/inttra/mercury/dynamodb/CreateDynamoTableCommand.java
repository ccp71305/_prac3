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
import io.dropwizard.cli.ConfiguredCommand;
import io.dropwizard.setup.Bootstrap;
import lombok.extern.slf4j.Slf4j;
import net.sourceforge.argparse4j.inf.Namespace;

import static com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig.TableNameOverride.withTableNamePrefix;

@Slf4j
public class CreateDynamoTableCommand extends ConfiguredCommand<NetworkServicesConfig> {

    public CreateDynamoTableCommand() {
        super("dynamo-create", "Create's Dynamo Network-services tables.");
    }

    @Override
    protected void run(Bootstrap<NetworkServicesConfig> bootstrap,
                       Namespace namespace, NetworkServicesConfig config) throws InterruptedException {

        this.createTable(Subscription.class, config);
    }

    protected void createTable(Class clazz, NetworkServicesConfig config) throws InterruptedException {
        ProvisionedThroughput throughput = new ProvisionedThroughput(5L, 5L);

        final AmazonDynamoDB client = AmazonDynamoDBClientBuilder.standard()
            .build();
        final String prefix = (config.getDynamoDBPrefix() != null) ? config.getDynamoDBPrefix() : "";
        DynamoDBMapperConfig dynamoDBMapperConfig = DynamoDBMapperConfig.builder()
            .withTableNameOverride(withTableNamePrefix(prefix))
            .build();
        DynamoDBMapper dynamoDBMapper = new DynamoDBMapper(client, dynamoDBMapperConfig);
        CreateTableRequest createTableRequest = dynamoDBMapper.generateCreateTableRequest(clazz);
        createTableRequest.setProvisionedThroughput(throughput);
        boolean created = TableUtils.createTableIfNotExists(client, createTableRequest);
        if (created) {
            TableUtils.waitUntilExists(client, createTableRequest.getTableName());
        }
        log.info("Processed resources: " + createTableRequest);
    }
}

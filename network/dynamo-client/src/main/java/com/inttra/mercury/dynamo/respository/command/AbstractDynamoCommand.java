package com.inttra.mercury.dynamo.respository.command;

import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.AmazonDynamoDBClientBuilder;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.amazonaws.services.dynamodbv2.model.CreateTableRequest;
import com.amazonaws.services.dynamodbv2.model.ProvisionedThroughput;
import com.amazonaws.services.dynamodbv2.util.TableUtils;
import com.amazonaws.util.StringUtils;
import com.inttra.mercury.dynamo.respository.module.DynamoDbConfig;
import io.dropwizard.Configuration;
import io.dropwizard.cli.ConfiguredCommand;
import lombok.extern.slf4j.Slf4j;

import static com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig.TableNameOverride.withTableNamePrefix;

@Slf4j
public abstract class AbstractDynamoCommand<T extends Configuration> extends ConfiguredCommand<T> {

    public AbstractDynamoCommand() {
        super("dynamo-create", "Create dynamo network-services tables.");
    }

    protected void execute(Command command, DynamoDbConfig dynamoDbConfig) throws InterruptedException {
        if (StringUtils.isNullOrEmpty(dynamoDbConfig.getEnvironment())) {
            throw new IllegalArgumentException("Prefix can not be empty");
        }
        final AmazonDynamoDB client = AmazonDynamoDBClientBuilder.standard().build();
        final String prefix = dynamoDbConfig.getEnvironment() + "_";
        final DynamoDBMapperConfig dynamoDBMapperConfig = DynamoDBMapperConfig.builder()
            .withTableNameOverride(withTableNamePrefix(prefix))
            .build();
        final DynamoDBMapper dynamoDBMapper = new DynamoDBMapper(client, dynamoDBMapperConfig);

        command.run(client, dynamoDBMapper);
    }

    protected void createTableAndWaitUntilActive(
        AmazonDynamoDB client,
        DynamoDBMapper dynamoDBMapper,
        Class clazz) throws InterruptedException {

        final ProvisionedThroughput throughput = new ProvisionedThroughput(5L, 5L);
        final CreateTableRequest createTableRequest = dynamoDBMapper.generateCreateTableRequest(clazz)
            .withProvisionedThroughput(throughput);

        final boolean created = TableUtils.createTableIfNotExists(client, createTableRequest);
        if (created) {
            TableUtils.waitUntilActive(client, createTableRequest.getTableName());
        } else {
            log.info("Table already exists for {} ", clazz.getName());
        }
        log.info("Processed resources: {}", createTableRequest);
    }

    @FunctionalInterface
    protected interface Command {
        void run(
            AmazonDynamoDB client,
            DynamoDBMapper dynamoDBMapper) throws InterruptedException;
    }
}

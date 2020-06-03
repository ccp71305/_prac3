package com.inttra.mercury.dynamo.respository.command;

import com.amazonaws.client.builder.AwsClientBuilder;
import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.AmazonDynamoDBClientBuilder;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.amazonaws.services.dynamodbv2.model.AttributeDefinition;
import com.amazonaws.services.dynamodbv2.model.CreateGlobalSecondaryIndexAction;
import com.amazonaws.services.dynamodbv2.model.CreateTableRequest;
import com.amazonaws.services.dynamodbv2.model.DescribeTableResult;
import com.amazonaws.services.dynamodbv2.model.GlobalSecondaryIndex;
import com.amazonaws.services.dynamodbv2.model.GlobalSecondaryIndexDescription;
import com.amazonaws.services.dynamodbv2.model.GlobalSecondaryIndexUpdate;
import com.amazonaws.services.dynamodbv2.model.KeySchemaElement;
import com.amazonaws.services.dynamodbv2.model.KeyType;
import com.amazonaws.services.dynamodbv2.model.Projection;
import com.amazonaws.services.dynamodbv2.model.ProvisionedThroughput;
import com.amazonaws.services.dynamodbv2.model.SSESpecification;
import com.amazonaws.services.dynamodbv2.model.TableDescription;
import com.amazonaws.services.dynamodbv2.model.UpdateTableRequest;
import com.amazonaws.services.dynamodbv2.util.TableUtils;
import com.amazonaws.util.StringUtils;
import com.google.common.base.Strings;
import com.inttra.mercury.dynamo.respository.module.DynamoDbConfig;
import com.inttra.mercury.dynamo.respository.module.DynamoDbGsiConfig;
import io.dropwizard.Configuration;
import io.dropwizard.cli.ConfiguredCommand;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import static com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig.TableNameOverride.withTableNamePrefix;

@Slf4j
public abstract class AbstractDynamoCommand<T extends Configuration> extends ConfiguredCommand<T> {

    private static final Logger logger = LoggerFactory.getLogger(AbstractDynamoCommand.class);
    public AbstractDynamoCommand() {
        super("dynamo-create", "Create dynamo network-services tables.");
    }

    protected void execute(Command command, DynamoDbConfig dynamoDbConfig) throws InterruptedException {
        if (StringUtils.isNullOrEmpty(dynamoDbConfig.getEnvironment())) {
            throw new IllegalArgumentException("Prefix can not be empty");
        }
        final AmazonDynamoDB client = newClient(dynamoDbConfig.getRegionEndpoint(),dynamoDbConfig.getSigningRegion());
        final String prefix = dynamoDbConfig.getEnvironment() + "_";
        final DynamoDBMapperConfig dynamoDBMapperConfig = DynamoDBMapperConfig.builder()
                .withTableNameOverride(withTableNamePrefix(prefix))
                .withTableNameResolver(DynamoDBMapperConfig.DefaultTableNameResolver.INSTANCE)
                .build();
        final DynamoDBMapper dynamoDBMapper = new DynamoDBMapper(client, dynamoDBMapperConfig);

        command.run(client, dynamoDBMapper);
    }

    protected void execute(CommandWithDynamoDBConfig command, DynamoDbConfig dynamoDbConfig) throws InterruptedException {
        if (StringUtils.isNullOrEmpty(dynamoDbConfig.getEnvironment())) {
            throw new IllegalArgumentException("Prefix can not be empty");
        }
        final AmazonDynamoDB client = newClient(dynamoDbConfig.getRegionEndpoint(),dynamoDbConfig.getSigningRegion());
        final String prefix = dynamoDbConfig.getEnvironment() + "_";
        final DynamoDBMapperConfig dynamoDBMapperConfig = DynamoDBMapperConfig.builder()
                .withTableNameOverride(withTableNamePrefix(prefix))
                .withTableNameResolver(DynamoDBMapperConfig.DefaultTableNameResolver.INSTANCE)
                .build();
        final DynamoDBMapper dynamoDBMapper = new DynamoDBMapper(client, dynamoDBMapperConfig);

        command.run(client, dynamoDBMapper, dynamoDBMapperConfig);
    }

    private  final AmazonDynamoDB newClient(String regionEndpoint, String signingRegion) {
        AmazonDynamoDB client;
    if (!Strings.isNullOrEmpty(regionEndpoint) && !Strings.isNullOrEmpty(signingRegion)) {
            client = AmazonDynamoDBClientBuilder.standard()
                .withEndpointConfiguration(new AwsClientBuilder.EndpointConfiguration(regionEndpoint,
                    signingRegion)).build();
            logger.info(String.format("Created client with region endpoint %s and signing region %s", regionEndpoint, signingRegion));
        } else {
            client = AmazonDynamoDBClientBuilder.standard().build();
        }
        return client;
    }

    protected void createTableAndWaitUntilActive(
            AmazonDynamoDB client,
            DynamoDBMapper dynamoDBMapper,
            Class clazz) throws InterruptedException {

        final ProvisionedThroughput throughput = new ProvisionedThroughput(100L, 100L);
        final CreateTableRequest createTableRequest = dynamoDBMapper.generateCreateTableRequest(clazz)
                .withProvisionedThroughput(throughput);
        
        if (createTableRequest.getGlobalSecondaryIndexes() != null) {
            createTableRequest.getGlobalSecondaryIndexes().forEach(gsi -> gsi.setProvisionedThroughput(throughput));
        }
            
        final boolean created = TableUtils.createTableIfNotExists(client, createTableRequest);
        if (created) {
            TableUtils.waitUntilActive(client, createTableRequest.getTableName());
        } else {
            log.info("Table already exists for {} ", clazz.getName());
        }
        log.info("Processed resources: {}", createTableRequest);
    }

    protected void createTableAndWaitUntilActive(
            AmazonDynamoDB client,
            DynamoDBMapper dynamoDBMapper,
            Class clazz,
            Long readThroughput,
            Long writeThroughput) throws InterruptedException {

        final ProvisionedThroughput throughput = new ProvisionedThroughput(readThroughput, writeThroughput);
        final CreateTableRequest createTableRequest = dynamoDBMapper.generateCreateTableRequest(clazz)
                .withProvisionedThroughput(throughput);

        if (createTableRequest.getGlobalSecondaryIndexes() != null) {
            createTableRequest.getGlobalSecondaryIndexes().forEach(gsi -> gsi.setProvisionedThroughput(throughput));
        }

        final boolean created = TableUtils.createTableIfNotExists(client, createTableRequest);
        if (created) {
            TableUtils.waitUntilActive(client, createTableRequest.getTableName());
        } else {
            log.info("Table already exists for {} ", clazz.getName());
        }
        log.info("Processed resources: {}", createTableRequest);
    }

    protected void createTableAndWaitUntilActive(
            AmazonDynamoDB client,
            DynamoDBMapper dynamoDBMapper,
            Class clazz, boolean sseEnabled) throws InterruptedException {

        final ProvisionedThroughput throughput = new ProvisionedThroughput(100L, 100L);
        final CreateTableRequest createTableRequest = dynamoDBMapper.generateCreateTableRequest(clazz)
                .withProvisionedThroughput(throughput).withSSESpecification(new SSESpecification().withEnabled(sseEnabled));

        if (createTableRequest.getGlobalSecondaryIndexes() != null) {
            createTableRequest.getGlobalSecondaryIndexes().forEach(gsi -> gsi.setProvisionedThroughput(throughput));
        }

        final boolean created = TableUtils.createTableIfNotExists(client, createTableRequest);
        if (created) {
            TableUtils.waitUntilActive(client, createTableRequest.getTableName());
        } else {
            log.info("Table already exists for {} ", clazz.getName());
        }
        log.info("Processed resources: {}", createTableRequest);
    }

    protected void createTableAndWaitUntilActive(
            AmazonDynamoDB client,
            DynamoDBMapper dynamoDBMapper,
            Class clazz,
            Long readThroughput,
            Long writeThroughput,
            boolean sseEnabled) throws InterruptedException {

        final ProvisionedThroughput throughput = new ProvisionedThroughput(readThroughput, writeThroughput);

        CreateTableRequest createTableRequest = dynamoDBMapper.generateCreateTableRequest(clazz)
                .withProvisionedThroughput(throughput).withSSESpecification(new SSESpecification().withEnabled(sseEnabled));

        if (createTableRequest.getGlobalSecondaryIndexes() != null) {
            createTableRequest.getGlobalSecondaryIndexes().forEach(gsi -> gsi.setProvisionedThroughput(throughput));
        }

        final boolean created = TableUtils.createTableIfNotExists(client, createTableRequest);
        if (created) {
            TableUtils.waitUntilActive(client, createTableRequest.getTableName());
        } else {
            log.info("Table already exists for {} ", clazz.getName());
        }
        log.info("Processed resources: {}", createTableRequest);
    }

    protected void createTableAndWaitUntilActive(
            AmazonDynamoDB client,
            DynamoDBMapper dynamoDBMapper,
            Class clazz,
            Long readThroughput,
            Long writeThroughput,
            List<DynamoDbGsiConfig> gsiConfigs) throws InterruptedException {

        if (clazz == null) {
            throw new InterruptedException("Class cannot be null");
        }
        final ProvisionedThroughput throughput = new ProvisionedThroughput(readThroughput, writeThroughput);

        List<GlobalSecondaryIndex> globalSecondaryIndexes = resolveGlobalSecondaryIndexes(gsiConfigs);

        CreateTableRequest createTableRequest = dynamoDBMapper.generateCreateTableRequest(clazz)
                .withProvisionedThroughput(throughput);
        if (!globalSecondaryIndexes.isEmpty()) {
            createTableRequest = createTableRequest.withGlobalSecondaryIndexes(globalSecondaryIndexes);
        }

        final boolean created = TableUtils.createTableIfNotExists(client, createTableRequest);
        if (created) {
            TableUtils.waitUntilActive(client, createTableRequest.getTableName());
        } else {
            log.info("Table already exists for {} ", clazz.getName());
        }
        log.info("Processed resources: {}", createTableRequest);
    }

    private List<GlobalSecondaryIndex> resolveGlobalSecondaryIndexes(List<DynamoDbGsiConfig> gsiConfigs) {
        List<GlobalSecondaryIndex> globalSecondaryIndexes = new ArrayList<>();
        if (gsiConfigs != null) {
            gsiConfigs.forEach((DynamoDbGsiConfig gsiConfig) -> {
                KeySchemaElement hashKeyType = new KeySchemaElement().withAttributeName(gsiConfig.getHashKey()).withKeyType(KeyType.HASH);
                Projection projectionType = new Projection().withProjectionType(gsiConfig.getProjectionType());

                final ProvisionedThroughput throughput = new ProvisionedThroughput(gsiConfig.getReadThroughput(), gsiConfig.getWriteThroughput());
                GlobalSecondaryIndex globalSecondaryIndex = new GlobalSecondaryIndex().withIndexName(gsiConfig.getIndexName())
                        .withProvisionedThroughput(throughput);

                String sortKey = gsiConfig.getSortKey();
                if (sortKey == null) {
                    globalSecondaryIndex = globalSecondaryIndex.withKeySchema(hashKeyType);
                } else {
                    KeySchemaElement sortKeyType = new KeySchemaElement().withAttributeName(sortKey).withKeyType(KeyType.RANGE);
                    globalSecondaryIndex = globalSecondaryIndex.withKeySchema(hashKeyType, sortKeyType);
                }
                globalSecondaryIndexes.add(globalSecondaryIndex.withProjection(projectionType));
            });
        }
        return globalSecondaryIndexes;
    }

    protected void createGlobalSecondaryIndexesIfNotExist(List<DynamoDbGsiConfig> dynamoDbGsiConfigs, AmazonDynamoDB client, DynamoDBMapper dynamoDBMapper, Class clazz) {
        String tableName = getTableNameWithEnvironmentalPrefix(dynamoDBMapper, clazz);
        List<String> existingIndexNames = fetchExistingIndexNames(client, tableName);
        for (DynamoDbGsiConfig dynamoDbGsiConfig : dynamoDbGsiConfigs) {
            if (!existingIndexNames.contains(dynamoDbGsiConfig.getIndexName())) {
                log.info("Creating index {}", dynamoDbGsiConfig.getIndexName());
                createGlobalSecondaryIndex(client, tableName, dynamoDbGsiConfig);
            } else {
                log.info("Index {} already exists", dynamoDbGsiConfig.getIndexName());
            }
        }
    }

    private List<String> fetchExistingIndexNames(AmazonDynamoDB client, String tableName) {
        DescribeTableResult describeTableResult = client.describeTable(tableName);
        TableDescription tableDescription = describeTableResult.getTable();
        List<GlobalSecondaryIndexDescription> globalSecondaryIndexDescriptions = tableDescription.getGlobalSecondaryIndexes();
        if (globalSecondaryIndexDescriptions != null) {
            return globalSecondaryIndexDescriptions.stream().map(GlobalSecondaryIndexDescription::getIndexName).collect(Collectors.toList());
        } else {
            return Collections.emptyList();
        }
    }

    private void createGlobalSecondaryIndex(AmazonDynamoDB client, String tableName, DynamoDbGsiConfig dynamoDbGsiConfig) {
        GlobalSecondaryIndexUpdate gsiUpdates = generateGSIUpdates(dynamoDbGsiConfig);
        List<AttributeDefinition> attributeDefinitions = generateAttributeDefinitions(dynamoDbGsiConfig);
        UpdateTableRequest updateTableRequest = new UpdateTableRequest().withTableName(tableName).withGlobalSecondaryIndexUpdates(gsiUpdates).withAttributeDefinitions(attributeDefinitions);
        try {
            client.updateTable(updateTableRequest);
        } catch (Exception e) {
            log.info("The command will create one index at a time and the rest of the new indexes are ignored. Please wait until the indexing finished for another one." + e.getMessage());
        }
    }

    private List<AttributeDefinition> generateAttributeDefinitions(DynamoDbGsiConfig dynamoDbGsiConfig) {
        List<AttributeDefinition> attributeDefinitions = new ArrayList<>();
        AttributeDefinition hashKeyAttributeDefinition = new AttributeDefinition().withAttributeName(dynamoDbGsiConfig.getHashKey()).withAttributeType("S");
        AttributeDefinition sortKeyAttributeDefinition = new AttributeDefinition().withAttributeName(dynamoDbGsiConfig.getSortKey()).withAttributeType("S");
        attributeDefinitions.add(hashKeyAttributeDefinition);
        if (dynamoDbGsiConfig.getSortKey() != null) {
            attributeDefinitions.add(sortKeyAttributeDefinition);
        }
        return attributeDefinitions;
    }

    private GlobalSecondaryIndexUpdate generateGSIUpdates(DynamoDbGsiConfig gsiConfig) {
        CreateGlobalSecondaryIndexAction createGlobalSecondaryIndexAction = new CreateGlobalSecondaryIndexAction()
                    .withIndexName(gsiConfig.getIndexName())
                    .withProjection(new Projection().withProjectionType(gsiConfig.getProjectionType()))
                    .withProvisionedThroughput(new ProvisionedThroughput(gsiConfig.getReadThroughput(), gsiConfig.getWriteThroughput()));
        KeySchemaElement hashKeyType = new KeySchemaElement().withAttributeName(gsiConfig.getHashKey()).withKeyType(KeyType.HASH);
        if (gsiConfig.getSortKey() == null) {
            createGlobalSecondaryIndexAction.withKeySchema(hashKeyType);
        } else {
            KeySchemaElement sortKeyType = new KeySchemaElement().withAttributeName(gsiConfig.getSortKey()).withKeyType(KeyType.RANGE);
            createGlobalSecondaryIndexAction.withKeySchema(hashKeyType, sortKeyType);
        }
        return new GlobalSecondaryIndexUpdate().withCreate(createGlobalSecondaryIndexAction);
    }

    protected String getTableNameWithEnvironmentalPrefix(DynamoDBMapper dynamoDBMapper, Class clazz) {
        CreateTableRequest createTableRequest = dynamoDBMapper.generateCreateTableRequest(clazz);
        return createTableRequest.getTableName();
    }

    @FunctionalInterface
    protected interface Command {

        void run(
                AmazonDynamoDB client,
                DynamoDBMapper dynamoDBMapper) throws InterruptedException;
    }

    @FunctionalInterface
    protected interface CommandWithDynamoDBConfig {

        void run(
                AmazonDynamoDB client,
                DynamoDBMapper dynamoDBMapper,
                DynamoDBMapperConfig dynamoDBMapperConfig) throws InterruptedException;
    }
}

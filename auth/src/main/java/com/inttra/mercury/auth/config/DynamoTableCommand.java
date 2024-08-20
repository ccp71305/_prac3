package com.inttra.mercury.auth.config;

import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIndexHashKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperTableModel;
import com.amazonaws.services.dynamodbv2.model.AttributeDefinition;
import com.amazonaws.services.dynamodbv2.model.CreateGlobalSecondaryIndexAction;
import com.amazonaws.services.dynamodbv2.model.DescribeTableResult;
import com.amazonaws.services.dynamodbv2.model.DescribeTimeToLiveRequest;
import com.amazonaws.services.dynamodbv2.model.DescribeTimeToLiveResult;
import com.amazonaws.services.dynamodbv2.model.GlobalSecondaryIndex;
import com.amazonaws.services.dynamodbv2.model.GlobalSecondaryIndexDescription;
import com.amazonaws.services.dynamodbv2.model.GlobalSecondaryIndexUpdate;
import com.amazonaws.services.dynamodbv2.model.Projection;
import com.amazonaws.services.dynamodbv2.model.ProjectionType;
import com.amazonaws.services.dynamodbv2.model.ProvisionedThroughput;
import com.amazonaws.services.dynamodbv2.model.ScalarAttributeType;
import com.amazonaws.services.dynamodbv2.model.TableDescription;
import com.amazonaws.services.dynamodbv2.model.TimeToLiveSpecification;
import com.amazonaws.services.dynamodbv2.model.UpdateTableRequest;
import com.amazonaws.services.dynamodbv2.model.UpdateTableResult;
import com.amazonaws.services.dynamodbv2.model.UpdateTimeToLiveRequest;
import com.google.common.util.concurrent.Uninterruptibles;
import com.inttra.mercury.AuthServiceConfig;
import com.inttra.mercury.auth.model.DynamoTTL;
import com.inttra.mercury.auth.model.SamlMessageDetail;
import com.inttra.mercury.auth.model.TokenWrapper;
import com.inttra.mercury.dynamo.respository.command.AbstractDynamoCommand;
import com.inttra.mercury.sso.common.model.SSOMessageDetail;
import com.inttra.mercury.sso.oauth.model.OAuthMetadata;
import com.inttra.mercury.sso.saml.model.SAMLMetadata;
import io.dropwizard.core.setup.Bootstrap;
import lombok.extern.slf4j.Slf4j;
import net.sourceforge.argparse4j.inf.Namespace;
import org.apache.commons.lang3.tuple.Pair;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 *
 */
@Slf4j
public class DynamoTableCommand extends AbstractDynamoCommand<AuthServiceConfig> {

    @Override
    public void run(
            Bootstrap<AuthServiceConfig> bootstrap,
            Namespace namespace, AuthServiceConfig config)
            throws InterruptedException {

        this.execute((client, dynamoDBMapper, dynamoDBMapperConfig) -> {
                    // TODO : Add more command below such as index, tables etc.
                    createTableAndWaitUntilActive(client, dynamoDBMapper, TokenWrapper.class, config.getDynamoDbConfig().isSseEnabled());
                    addGsiIfNotExists(TokenWrapper.class, dynamoDBMapper, dynamoDBMapperConfig, client);

                    // Add new Table SamlMessageDetail , also enable TTL
                    createTableAndWaitUntilActive(client, dynamoDBMapper, SamlMessageDetail.class, 25L, 25L, config.getDynamoDbConfig().isSseEnabled());
                    updateTimeToLiveIfNotExists(SamlMessageDetail.class, dynamoDBMapper, dynamoDBMapperConfig, client);

                    createTableAndWaitUntilActive(client, dynamoDBMapper, SAMLMetadata.class, 25L, 25L, config.getDynamoDbConfig().isSseEnabled());
                    addGsiIfNotExists(SAMLMetadata.class, dynamoDBMapper, dynamoDBMapperConfig, client);

                    // Add table for SSO - OAuth Metadata configuration
                    createTableAndWaitUntilActive(client, dynamoDBMapper, OAuthMetadata.class, 10L, 10L, config.getDynamoDbConfig().isSseEnabled());
                    addGsiIfNotExists(OAuthMetadata.class, dynamoDBMapper, dynamoDBMapperConfig, client);

                    // Add new Table SSOMessageDetail , also enable TTL
                    createTableAndWaitUntilActive(client, dynamoDBMapper, SSOMessageDetail.class, 25L, 25L, config.getDynamoDbConfig().isSseEnabled());
                    updateTimeToLiveIfNotExists(SSOMessageDetail.class, dynamoDBMapper, dynamoDBMapperConfig, client);

                },
                config.getDynamoDbConfig()
        );
    }

    private <T> Pair<String, String> getGsiName(Class<T> entityClass) {
        Field[] fields = entityClass.getDeclaredFields();
        if (fields != null) {
            DynamoDBIndexHashKey annotation = null;
            String fieldName = null;
            for (Field field : fields) {
                annotation = field.getAnnotation(DynamoDBIndexHashKey.class);
                fieldName = field.getName();
                if (annotation != null) {
                    break;
                }
            }
            return (annotation != null) ? Pair.of(annotation.globalSecondaryIndexName(), fieldName) : null;
        }
        return null;
    }

    /**
     * Method to enable the TTL properties for a given DynamoTable
     * @param entityClass DynamoTable class.
     * @param mapper DynamoDBMapper
     * @param dynamoDBMapperConfig DynamoDBMapperConfig
     * @param client AmazonDynamoDB
     * @param <T> DynamoTable Class
     */
    private <T> void updateTimeToLiveIfNotExists(Class<T> entityClass,
                                                 DynamoDBMapper mapper,
                                                 DynamoDBMapperConfig dynamoDBMapperConfig,
                                                 AmazonDynamoDB client) {
        final String tableName = dynamoDBMapperConfig.getTableNameResolver().getTableName(entityClass, dynamoDBMapperConfig);
        // Check if table has TTL
        if (!Arrays.asList(entityClass.getInterfaces()).contains(DynamoTTL.class)) {
            return;
        }

        // Check if TTL is already enabled on the table.
        if (isTTLEnabled(tableName, client)) {
            log.info(String.format("TTL already enabled on the table : %s", tableName));
            return;
        }

        // UpdateTimeToLive Request.
        UpdateTimeToLiveRequest req = new UpdateTimeToLiveRequest();
        req.setTableName(tableName);
        TimeToLiveSpecification ttlSpec = new TimeToLiveSpecification();
        ttlSpec.setAttributeName(DynamoTTL.TTL_ON_ATTRIBUTE_NAME);
        ttlSpec.setEnabled(true);
        req.withTimeToLiveSpecification(ttlSpec);
        client.updateTimeToLive(req);
        log.info(String.format("TTL enabled on the table : %s", tableName));
    }

    private <T> void addGsiIfNotExists(Class<T> entityClass, DynamoDBMapper mapper,
                                       DynamoDBMapperConfig dynamoDBMapperConfig, AmazonDynamoDB client) {

        DynamoDBMapperTableModel<T> tableModel = mapper.getTableModel(entityClass);
        Collection<GlobalSecondaryIndex> gsis = tableModel.globalSecondaryIndexes();

        final String tableName = dynamoDBMapperConfig.getTableNameResolver().getTableName(entityClass, dynamoDBMapperConfig);

        if (gsis == null || gsis.isEmpty()) {
            return; //no gsis
        }

        gsis.forEach(
                gsi -> {
                    if (getGsiIndex(gsi.getIndexName(), client, tableName).isPresent()) {
                        log.info(tableName + "." + gsi.getIndexName() + " already exists.");
                    } else {
                        DescribeTableResult describeTableResult = client.describeTable(tableName);

                        if (describeTableResult.getTable().getGlobalSecondaryIndexes() != null) {
                            Optional<?> actualGsi =describeTableResult.getTable().getGlobalSecondaryIndexes().stream().filter(index -> gsi.getIndexName().equals(index.getIndexName())).findFirst();
                            if (actualGsi.isPresent()) {
                                return; //gsi exists already
                            }
                        }

                        Projection projection = new Projection().withProjectionType(ProjectionType.KEYS_ONLY);

                        CreateGlobalSecondaryIndexAction createRequest = new CreateGlobalSecondaryIndexAction()
                                .withIndexName(gsi.getIndexName())
                                .withProjection(projection)
                                .withKeySchema(gsi.getKeySchema())
                                .withProvisionedThroughput(new ProvisionedThroughput(10L, 5L));

                        List<AttributeDefinition> attributes = gsi.getKeySchema().stream()
                                .map(key -> new AttributeDefinition()
                                        .withAttributeName(key.getAttributeName())
                                        .withAttributeType(describeTableResult.getTable()
                                                .getAttributeDefinitions().stream()
                                                .filter(a -> a.getAttributeName().equals(key.getAttributeName()))
                                                .map(a -> a.getAttributeType())
                                                .findFirst()
                                                .orElse(ScalarAttributeType.S.toString())
                                        ))
                                .collect(Collectors.toList());

                        UpdateTableRequest updateTableRequest = new UpdateTableRequest()
                                .withTableName(tableName)
                                .withAttributeDefinitions(attributes)
                                .withGlobalSecondaryIndexUpdates(new GlobalSecondaryIndexUpdate().withCreate(createRequest));

                        boolean indexActive = updateTable(client, updateTableRequest);
                        log.info("Index is active: " + indexActive);
                    }
                }
        );
    }

    private static <T> boolean updateTable(AmazonDynamoDB client, UpdateTableRequest updateTableRequest) {
        try {
            UpdateTableResult updateTableResult = client.updateTable(updateTableRequest);

            TableDescription tableDescription = updateTableResult.getTableDescription();
            log.info("Index request sent: " + tableDescription.getGlobalSecondaryIndexes());

            return awaitIndexActive(client, updateTableResult);
        } catch (Exception e) {
            log.error("Error updating table: ", e);
        }
        return false;
    }

    private static boolean awaitIndexActive(AmazonDynamoDB client, UpdateTableResult result) {

        Set<String> gsiNames = result.getTableDescription().getGlobalSecondaryIndexes()
                .stream().map(gsi -> gsi.getIndexName()).collect(Collectors.toSet());

        for (int i = 0; i < 40; i++) { //try for 40*30sec = 20min max
            DescribeTableResult describeTableResult = client.describeTable(result.getTableDescription().getTableName());
            if (gsiNames.isEmpty()) {
                return true;
            }
            if (describeTableResult.getTable().getGlobalSecondaryIndexes() != null) {
                describeTableResult.getTable().getGlobalSecondaryIndexes().forEach(
                        gsiDesc -> {
                            if (Boolean.TRUE.equals(gsiDesc.isBackfilling()) || !"ACTIVE".equals(gsiDesc.getIndexStatus())) {
                                log.info("Index status: " + gsiDesc.getIndexStatus() + ". Waiting 30 sec to refresh status.");
                                Uninterruptibles.sleepUninterruptibly(30, TimeUnit.SECONDS);
                            } else {
                                log.info("Index is active: " + gsiDesc.getIndexName());
                                gsiNames.remove(gsiDesc.getIndexName());
                                if (gsiNames.isEmpty()) {
                                    return;
                                }
                            }
                        }
                );
            } else {
                log.info("Waiting 30 sec to see index creating.");
                Uninterruptibles.sleepUninterruptibly(30, TimeUnit.SECONDS);
            }
        }
        return false;
    }


    private static Optional<GlobalSecondaryIndexDescription> getGsiIndex(String gsiName, AmazonDynamoDB client, String tableName) {
        DescribeTableResult describeTableResult = client.describeTable(tableName);

        if (describeTableResult.getTable().getGlobalSecondaryIndexes() != null) {
            return describeTableResult.getTable().getGlobalSecondaryIndexes().stream().filter(index -> gsiName.equals(index.getIndexName())).findFirst();
        }
        return Optional.empty();
    }

    private static boolean isTTLEnabled(String tableName, AmazonDynamoDB client) {
        DescribeTimeToLiveRequest request = new DescribeTimeToLiveRequest();
        request.setTableName(tableName);
        DescribeTimeToLiveResult result = client.describeTimeToLive(request);
        return result.getTimeToLiveDescription().getTimeToLiveStatus().equalsIgnoreCase("ENABLED");
    }
}

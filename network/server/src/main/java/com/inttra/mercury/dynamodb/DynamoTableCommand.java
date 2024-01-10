package com.inttra.mercury.dynamodb;

import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIndexHashKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperTableModel;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTableMapper;
import com.amazonaws.services.dynamodbv2.model.AttributeDefinition;
import com.amazonaws.services.dynamodbv2.model.CreateGlobalSecondaryIndexAction;
import com.amazonaws.services.dynamodbv2.model.DeleteGlobalSecondaryIndexAction;
import com.amazonaws.services.dynamodbv2.model.DescribeTableResult;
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
import com.inttra.mercury.NetworkServicesConfig;
import com.inttra.mercury.connections.persistence.model.mercury.ConnectionsAuditTrail;
import com.inttra.mercury.dynamo.respository.command.AbstractDynamoCommand;
import com.inttra.mercury.emailservice.model.BlacklistEmail;
import com.inttra.mercury.messageRegister.model.MessageRegister;
import com.inttra.mercury.messageRegister.support.Expires;
import com.inttra.mercury.optionalvalidations.model.OptionalValidation;
import com.inttra.mercury.subscriptions.model.Subscription;
import io.dropwizard.core.setup.Bootstrap;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import net.sourceforge.argparse4j.inf.Namespace;
import org.apache.commons.lang3.tuple.Pair;

import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Slf4j
public class DynamoTableCommand extends AbstractDynamoCommand<NetworkServicesConfig> {

    public DynamoTableCommand() {
        super();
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

    private static List<String> getGsiIndexNames(AmazonDynamoDB client, String tableName) {
        DescribeTableResult describeTableResult = client.describeTable(tableName);

        if (describeTableResult.getTable().getGlobalSecondaryIndexes() != null) {
            return describeTableResult.getTable().getGlobalSecondaryIndexes().stream()
                                        .map(GlobalSecondaryIndexDescription::getIndexName)
                                        .collect(Collectors.toList());
        }
        return Collections.emptyList();
    }

    @Override
    public void run(
            Bootstrap<NetworkServicesConfig> bootstrap,
            Namespace namespace, NetworkServicesConfig config)
            throws InterruptedException {

        this.execute((client, dynamoDBMapper, dynamoDBMapperConfig) -> {
                    // TODO : Add more command below such as index, tables etc.
                    createTableAndWaitUntilActive(client, dynamoDBMapper, Subscription.class);
                    removeGsiIfNotExistsInEntityClass(Subscription.class, dynamoDBMapper, dynamoDBMapperConfig, client);
                    addGsiIfNotExists(Subscription.class, dynamoDBMapper, dynamoDBMapperConfig, client);

                    createTableAndWaitUntilActive(client, dynamoDBMapper, OptionalValidation.class, 25L, 10L);
                    addGsiIfNotExists(OptionalValidation.class, dynamoDBMapper, dynamoDBMapperConfig, client);

                    createTableAndWaitUntilActive(client, dynamoDBMapper, BlacklistEmail.class);
                    addGsiIfNotExists(Subscription.class, dynamoDBMapper, dynamoDBMapperConfig, client);

                    createTableAndWaitUntilActive(client, dynamoDBMapper, MessageRegister.class);
                    updateTimeToLive(client, dynamoDBMapper, MessageRegister.class);

                    createTableAndWaitUntilActive(client, dynamoDBMapper, ConnectionsAuditTrail.class, 50L, 25L);
                    addGsiIfNotExists(ConnectionsAuditTrail.class, dynamoDBMapper, dynamoDBMapperConfig, client);
                },
                config.getDynamoDbConfig()
        );
    }

    private void updateTimeToLive(AmazonDynamoDB client,
                                  DynamoDBMapper dynamoDBMapper,
                                  Class clazz) {
        try {
            if (Expires.class.isAssignableFrom(clazz)) {
                DynamoDBTableMapper<?, ?, ?> tableMapper = dynamoDBMapper.newTableMapper(clazz);
                String tableName = tableMapper.describeTable().getTableName();
                UpdateTimeToLiveRequest updateTimeToLiveRequest = new UpdateTimeToLiveRequest();
                updateTimeToLiveRequest.setTableName(tableName);
                TimeToLiveSpecification timeToLiveSpecification = new TimeToLiveSpecification();
                timeToLiveSpecification.setAttributeName(Expires.EXPIRES_ON_ATTRIBUTE_NAME);
                timeToLiveSpecification.setEnabled(true);
                updateTimeToLiveRequest.setTimeToLiveSpecification(timeToLiveSpecification);
                client.updateTimeToLive(updateTimeToLiveRequest);
                log.info(String.format("Set TTL on table %s", tableName));
            }
        } catch (Throwable e) {
            log.error(String.format("Unable to set TTL on class %s", clazz));
        }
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
                            Optional<?> actualGsi = describeTableResult.getTable().getGlobalSecondaryIndexes().stream().filter(index -> gsi.getIndexName().equals(index.getIndexName())).findFirst();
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


    private <T> void removeGsiIfNotExistsInEntityClass(Class<T> entityClass, DynamoDBMapper mapper,
                                       DynamoDBMapperConfig dynamoDBMapperConfig, AmazonDynamoDB client) {
        // Get Entity class GSI index.
        DynamoDBMapperTableModel<T> tableModel = mapper.getTableModel(entityClass);
        Collection<GlobalSecondaryIndex> gsis = tableModel.globalSecondaryIndexes();

        if (gsis == null || gsis.isEmpty()) {
            return; //no gsis
        }

        // get Dynamo DB table GSI index names
        final String tableName = dynamoDBMapperConfig.getTableNameResolver().getTableName(entityClass, dynamoDBMapperConfig);
        List<String> existingGSIIndexNameList = getGsiIndexNames(client, tableName);

        /**
         * Remove Dynamo DB table GSI index if index not exist in Entity Class.
         *
         * 1. for each  existingGSIIndexName of existingGSIIndexNameList
         * 2. check index exist in Entity class's GSI index gsis
         * 3. if index is not exist,
         * 4. remove index using DeleteGlobalSecondaryIndexAction and update table using UpdateTableRequest.
         */
        existingGSIIndexNameList.forEach(indexName -> {
            boolean isIndexNotExist = gsis.stream().filter(gsi -> gsi.getIndexName().equals(indexName))
                                        .collect(Collectors.toList()).size() == 0;

            if (isIndexNotExist) {
                DeleteGlobalSecondaryIndexAction deleteGSIAction = new DeleteGlobalSecondaryIndexAction().withIndexName(indexName);

                UpdateTableRequest updateTableRequest = new UpdateTableRequest()
                                                                .withTableName(tableName)
                                                                .withGlobalSecondaryIndexUpdates(new GlobalSecondaryIndexUpdate()
                                                                .withDelete(deleteGSIAction));
                client.updateTable(updateTableRequest);
            }
        });
    }
}
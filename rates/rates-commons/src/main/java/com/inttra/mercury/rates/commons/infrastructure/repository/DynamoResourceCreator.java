package com.inttra.mercury.rates.commons.infrastructure.repository;

import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.amazonaws.services.dynamodbv2.model.CreateTableRequest;
import com.amazonaws.services.dynamodbv2.model.GlobalSecondaryIndex;
import com.amazonaws.services.dynamodbv2.model.ProvisionedThroughput;
import com.amazonaws.services.dynamodbv2.util.TableUtils;
import com.google.inject.Guice;
import com.google.inject.Injector;
import com.google.inject.Module;
import com.inttra.mercury.rates.commons.domain.model.CanonicalAddon;
import com.inttra.mercury.rates.commons.domain.model.CanonicalRate;
import com.inttra.mercury.rates.commons.infrastructure.utils.DynamoDbUtilities;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.tuple.ImmutablePair;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static java.util.stream.Collectors.toMap;

@Slf4j
public class DynamoResourceCreator {
    public Injector createResources(
            Module... modules) {
        Injector injector = Guice.createInjector(modules);
        DynamoDBMapper dynamoDBMapper = injector.getInstance(DynamoDBMapper.class);
        AmazonDynamoDB dynamoDB = injector.getInstance(AmazonDynamoDB.class);

        ProvisionedThroughput throughput = new ProvisionedThroughput(5L, 5L);

        List<CreateTableRequest> creationRequests = new ArrayList<>();
        creationRequests.add(createTableRequest(dynamoDBMapper, throughput, CanonicalRate.class, false));
        creationRequests.add(createTableRequest(dynamoDBMapper, throughput, CanonicalAddon.class, false));

        Map<String, Boolean> tableNameToCreated = creationRequests.parallelStream()
                .map(createTableRequest -> {
                    boolean created = TableUtils.createTableIfNotExists(dynamoDB, createTableRequest);
                    String tableName = createTableRequest.getTableName();

                    if (created) {
                        if (DynamoDbUtilities.waitTableReady(dynamoDB, tableName)) {
                            log.info(tableName + " created.");
                        }
                    }
                    return new ImmutablePair<>(tableName, created);
                })
                .collect(toMap(ImmutablePair::getLeft, ImmutablePair::getRight));

        log.info("Create table results: " + tableNameToCreated);

        DynamoDBMapperConfig dynamoDBMapperConfig = injector.getInstance(DynamoDBMapperConfig.class);
        DynamoDbUtilities.addGsiIfNotExists(CanonicalRate.class, "evergreen-search-index", dynamoDB, dynamoDBMapper, dynamoDBMapperConfig);
        DynamoDbUtilities.addGsiIfNotExists(CanonicalAddon.class, "search-addon-index", dynamoDB, dynamoDBMapper, dynamoDBMapperConfig);
        DynamoDbUtilities.addGsiIfNotExists(CanonicalAddon.class, "search-port-index",  dynamoDB, dynamoDBMapper, dynamoDBMapperConfig);

        return injector;
    }

    private CreateTableRequest createTableRequest(
            DynamoDBMapper dynamoDBMapper,
            ProvisionedThroughput throughput,
            Class model,
            boolean streamed) {
        CreateTableRequest createTableRequest = dynamoDBMapper.generateCreateTableRequest(model);
        createTableRequest.setProvisionedThroughput(throughput);

        if (createTableRequest.getGlobalSecondaryIndexes() != null) {
            for (final GlobalSecondaryIndex gsi : createTableRequest.getGlobalSecondaryIndexes()) {
                gsi.setProvisionedThroughput(throughput);
            }
        }

        return createTableRequest;
    }
}

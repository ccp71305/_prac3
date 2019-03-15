package com.inttra.mercury.kibisis.api;

import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.amazonaws.services.dynamodbv2.model.CreateTableRequest;
import com.amazonaws.services.dynamodbv2.model.ProvisionedThroughput;
import com.amazonaws.services.dynamodbv2.util.TableUtils;
import com.inttra.atlantida.persistence.DynamoDbUtilities;
import com.inttra.mercury.kibisis.api.model.Thing;
import com.inttra.mercury.kibisis.api.model.ThingData;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.tuple.ImmutablePair;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig.TableNameOverride.withTableNamePrefix;
import static java.util.stream.Collectors.toMap;

@Slf4j
public class DynamoResourceCreator {
    public void createResources(AmazonDynamoDB dynamoDB, String tablePrefix) {
        DynamoDBMapperConfig dynamoDBMapperConfig = DynamoDBMapperConfig.builder()
                .withTableNameOverride(withTableNamePrefix(tablePrefix))
                .build();
        DynamoDBMapper dynamoDBMapper = new DynamoDBMapper(dynamoDB, dynamoDBMapperConfig);

        ProvisionedThroughput throughput = new ProvisionedThroughput(5L, 5L);

        List<CreateTableRequest> creationRequests = new ArrayList<>();
        creationRequests.add(DynamoDbUtilities.createTableRequest(dynamoDBMapper, throughput, Thing.class));
        creationRequests.add(DynamoDbUtilities.createTableRequest(dynamoDBMapper, throughput, ThingData.class));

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
    }

}

package com.inttra.mercury.sefeed.outprocessor.dao;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.inttra.mercury.dynamo.respository.DynamoDBCrudRepository;
import com.inttra.mercury.dynamo.respository.DynamoRepositoryConfig;
import com.inttra.mercury.dynamo.respository.id.DynamoHashAndSortKey;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEvent;
import lombok.extern.slf4j.Slf4j;

import jakarta.inject.Inject;

@Slf4j
public class ContainerEventDao extends DynamoDBCrudRepository<ContainerEvent, DynamoHashAndSortKey<String, String>> {
    @Inject
    public ContainerEventDao(DynamoDBMapper dynamoDBMapper, DynamoDBMapperConfig dynamoDBMapperConfig) {
        super(dynamoDBMapper,
                dynamoDBMapperConfig,
                DynamoRepositoryConfig
                        .builder()
                        .domainType(ContainerEvent.class)
                        .build()
        );
    }

    public ContainerEvent load(String id) {
        return dynamoDBMapper.load(ContainerEvent.class, id);
    }
}

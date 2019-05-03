package com.inttra.mercury.sefeed.outprocessor.dao;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.inttra.mercury.dynamo.respository.DynamoDBCrudRepository;
import com.inttra.mercury.dynamo.respository.DynamoRepositoryConfig;
import com.inttra.mercury.dynamo.respository.id.DynamoHashAndSortKey;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;

@Slf4j
public class CSEDao extends DynamoDBCrudRepository<CContainerEvent, DynamoHashAndSortKey<String, String>> {
    @Inject
    public CSEDao(DynamoDBMapper dynamoDBMapper, DynamoDBMapperConfig dynamoDBMapperConfig) {
        super(dynamoDBMapper,
                dynamoDBMapperConfig,
                DynamoRepositoryConfig
                        .builder()
                        .domainType(CContainerEvent.class)
                        .build()
        );
    }

    public CContainerEvent load(String id) {
        return dynamoDBMapper.load(CContainerEvent.class, id);
    }
}

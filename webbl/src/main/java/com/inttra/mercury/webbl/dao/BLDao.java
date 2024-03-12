package com.inttra.mercury.webbl.dao;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.google.inject.Inject;
import com.inttra.mercury.dynamo.respository.DynamoDBCrudRepository;
import com.inttra.mercury.dynamo.respository.DynamoRepositoryConfig;
import com.inttra.mercury.dynamo.respository.id.DynamoHashAndSortKey;
import com.inttra.mercury.webbl.model.BLVersion;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Slf4j
public class BLDao extends DynamoDBCrudRepository<BLVersion, DynamoHashAndSortKey<String, String>> {

    @Inject
    public BLDao(DynamoDBMapper dynamoDBMapper, DynamoDBMapperConfig dynamoDBMapperConfig) {
        super(dynamoDBMapper,
                dynamoDBMapperConfig,
                DynamoRepositoryConfig
                        .builder()
                        .domainType(BLVersion.class)
                        .build()
        );
    }

    public List<BLVersion> load(String id) {
        return query(id, "id = :hashKeyValue");
    }
}
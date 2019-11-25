package com.inttra.mercury.rates.spot.util;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBScanExpression;
import com.inttra.mercury.dynamo.respository.DynamoDBCrudRepository;
import com.inttra.mercury.dynamo.respository.DynamoRepositoryConfig;
import com.inttra.mercury.dynamo.respository.id.DynamoHashKey;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.util.List;

@Slf4j
@Singleton
public class UniqueIdDao extends DynamoDBCrudRepository<UniqueId, DynamoHashKey<Long>> {

    @Inject
    public UniqueIdDao(DynamoDBMapper dynamoDBMapper, DynamoDBMapperConfig dynamoDBMapperConfig) {
        super(dynamoDBMapper,
                dynamoDBMapperConfig,
                DynamoRepositoryConfig
                        .builder()
                        .isFindAllUnpaginatedScanEnabled(true)
                        .domainType(UniqueId.class)
                        .build()
        );
    }

    public List<UniqueId> findAllWithReadConsistency() {
        DynamoDBMapperConfig dynamoDBMapperConfig =
                DynamoDBMapperConfig
                        .builder()
                        .withConsistentReads(DynamoDBMapperConfig.ConsistentReads.CONSISTENT)
                        .build();
        DynamoDBScanExpression dynamoDBScanExpression = new DynamoDBScanExpression();
        return dynamoDBMapper.scan(UniqueId.class, dynamoDBScanExpression, dynamoDBMapperConfig);
    }

}

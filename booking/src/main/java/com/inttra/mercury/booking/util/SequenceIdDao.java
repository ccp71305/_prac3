package com.inttra.mercury.booking.util;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBScanExpression;
import com.inttra.mercury.dynamo.respository.DynamoDBCrudRepository;
import com.inttra.mercury.dynamo.respository.DynamoRepositoryConfig;
import com.inttra.mercury.dynamo.respository.id.DynamoHashKey;
import lombok.extern.slf4j.Slf4j;

import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import java.util.List;

@Slf4j
@Singleton
public class SequenceIdDao extends DynamoDBCrudRepository<SequenceId, DynamoHashKey<Long>> {

    @Inject
    public SequenceIdDao(DynamoDBMapper dynamoDBMapper, DynamoDBMapperConfig dynamoDBMapperConfig) {
        super(dynamoDBMapper,
                dynamoDBMapperConfig,
                DynamoRepositoryConfig
                        .builder()
                        .isFindAllUnpaginatedScanEnabled(true)
                        .domainType(SequenceId.class)
                        .build()
        );
    }

    public List<SequenceId> findAllWithReadConsistency() {
        DynamoDBMapperConfig dynamoDBMapperConfig =
                DynamoDBMapperConfig
                        .builder()
                        .withConsistentReads(DynamoDBMapperConfig.ConsistentReads.CONSISTENT)
                        .build();
        DynamoDBScanExpression dynamoDBScanExpression = new DynamoDBScanExpression();
        return dynamoDBMapper.scan(SequenceId.class, dynamoDBScanExpression, dynamoDBMapperConfig);
    }

}

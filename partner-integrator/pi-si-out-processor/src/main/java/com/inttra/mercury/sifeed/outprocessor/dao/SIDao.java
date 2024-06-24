package com.inttra.mercury.sifeed.outprocessor.dao;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.inttra.mercury.common.vo.ContainerEvent;
import com.inttra.mercury.dynamo.respository.DynamoDBCrudRepository;
import com.inttra.mercury.dynamo.respository.DynamoRepositoryConfig;
import com.inttra.mercury.dynamo.respository.id.DynamoHashAndSortKey;
import com.inttra.mercury.shippinginstruction.model.SIVersion;
import lombok.extern.slf4j.Slf4j;

import jakarta.inject.Inject;

@Slf4j
public class SIDao extends DynamoDBCrudRepository<ContainerEvent, DynamoHashAndSortKey<String, String>> {
    @Inject
    public SIDao(DynamoDBMapper dynamoDBMapper, DynamoDBMapperConfig dynamoDBMapperConfig) {
        super(dynamoDBMapper,
                dynamoDBMapperConfig,
                DynamoRepositoryConfig
                        .builder()
                        .domainType(ContainerEvent.class)
                        .build()
        );
    }

    public SIVersion load(String id, String rangeKey) {
        return dynamoDBMapper.load(SIVersion.class, id, rangeKey);
    }
}

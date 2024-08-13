package com.inttra.mercury.booking.bridge.dao;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.inttra.mercury.booking.bridge.model.XlogDetail;
import com.inttra.mercury.dynamo.respository.DYNAMO_READ_BEHAVIOUR;
import com.inttra.mercury.dynamo.respository.DynamoDBCrudRepository;
import com.inttra.mercury.dynamo.respository.DynamoRepositoryConfig;
import com.inttra.mercury.dynamo.respository.id.DynamoHashKey;
import jakarta.inject.Inject;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Slf4j
public class XlogDetailDao extends DynamoDBCrudRepository<XlogDetail, DynamoHashKey<String>> {

    @Inject
    public XlogDetailDao(DynamoDBMapper dynamoDBMapper, DynamoDBMapperConfig dynamoDBMapperConfig) {
        super(dynamoDBMapper,
                dynamoDBMapperConfig,
                DynamoRepositoryConfig
                        .builder()
                        .domainType(XlogDetail.class)
                        .build()
        );
    }

    public List<XlogDetail> findByXlogId(String xlogId) {
        return query(xlogId, "xlogId = :hashKeyValue", DYNAMO_READ_BEHAVIOUR.CONSISTENT);
    }
}
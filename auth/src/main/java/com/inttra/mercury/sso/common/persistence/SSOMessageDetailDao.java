package com.inttra.mercury.sso.common.persistence;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.google.inject.Inject;
import com.inttra.mercury.dynamo.respository.DynamoDBCrudRepository;
import com.inttra.mercury.dynamo.respository.DynamoRepositoryConfig;
import com.inttra.mercury.dynamo.respository.id.DynamoHashAndSortKey;
import com.inttra.mercury.sso.common.model.SSOMessageDetail;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class SSOMessageDetailDao extends DynamoDBCrudRepository<SSOMessageDetail, DynamoHashAndSortKey<String, String>> {

    @Inject
    public SSOMessageDetailDao(DynamoDBMapper dynamoDBMapper, DynamoDBMapperConfig dynamoDBMapperConfig) {
        super(dynamoDBMapper, dynamoDBMapperConfig, DynamoRepositoryConfig
                .builder()
                .domainType(SSOMessageDetail.class)
                .build());
    }
}

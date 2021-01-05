package com.inttra.mercury.registration.persistence;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.google.inject.Inject;
import com.inttra.mercury.dynamo.respository.DynamoDBCrudRepository;
import com.inttra.mercury.dynamo.respository.DynamoRepositoryConfig;
import com.inttra.mercury.dynamo.respository.id.DynamoHashKey;
import com.inttra.mercury.registration.model.RegistrationDetail;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class RegistrationDao extends DynamoDBCrudRepository<RegistrationDetail, DynamoHashKey<String>> {

    @Inject
    public RegistrationDao(DynamoDBMapper dynamoDBMapper, DynamoDBMapperConfig dynamoDBMapperConfig) {
        super(dynamoDBMapper, dynamoDBMapperConfig, DynamoRepositoryConfig
                .builder()
                .domainType(RegistrationDetail.class)
                .build());
    }
}

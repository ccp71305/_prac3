package com.inttra.mercury.messageRegister.dao;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.google.inject.Inject;
import com.inttra.mercury.dynamo.respository.DYNAMO_READ_BEHAVIOUR;
import com.inttra.mercury.dynamo.respository.DynamoDBCrudRepository;
import com.inttra.mercury.dynamo.respository.DynamoRepositoryConfig;
import com.inttra.mercury.dynamo.respository.id.DynamoHashKey;
import com.inttra.mercury.messageRegister.model.MessageRegister;
import lombok.extern.slf4j.Slf4j;

import jakarta.inject.Singleton;
import java.util.List;

@Slf4j
@Singleton
public class MessageRegisterDao extends DynamoDBCrudRepository<MessageRegister, DynamoHashKey<String>> {
    @Inject
    public MessageRegisterDao(DynamoDBMapper dynamoDBMapper, DynamoDBMapperConfig dynamoDBMapperConfig) {
        super(dynamoDBMapper,
                dynamoDBMapperConfig,
                DynamoRepositoryConfig
                        .builder()
                        .isFindAllUnpaginatedScanEnabled(true)
                        .domainType(MessageRegister.class)
                        .build()
        );
    }

    public List<MessageRegister> findMessageRegister(String id){
        return query(id, "id = :hashKeyValue", DYNAMO_READ_BEHAVIOUR.CONSISTENT);
    }
}

package com.inttra.mercury.booking.util;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBScanExpression;
import com.amazonaws.services.dynamodbv2.datamodeling.KeyPair;
import com.inttra.mercury.dynamo.respository.DynamoDBCrudRepository;
import com.inttra.mercury.dynamo.respository.DynamoRepositoryConfig;
import com.inttra.mercury.dynamo.respository.id.DynamoHashKey;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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
//        Map<Class<?>, List<KeyPair>> keyPairsMap = new HashMap<>();
//        List<KeyPair> keyPairs = new ArrayList<>();
//        for (DynamoHashKey id : ids) {
//                DynamoHashKey hashKeyId = (DynamoHashKey) id;
//                keyPairs.add(new KeyPair().withHashKey(hashKeyId.getHashKey()));
//        }
//
//        if (keyPairs.isEmpty()) {
//            return Collections.EMPTY_LIST;
//        } else {
//            keyPairsMap.put(domainType, keyPairs);
//            return (List<UniqueId>) dynamoDBMapper.scan()batchLoad(keyPairsMap).get(getOverriddenTableName()).;
//        }
        DynamoDBScanExpression dynamoDBScanExpression = new DynamoDBScanExpression();
        return dynamoDBMapper.scan(UniqueId.class, dynamoDBScanExpression, dynamoDBMapperConfig);
    }

}

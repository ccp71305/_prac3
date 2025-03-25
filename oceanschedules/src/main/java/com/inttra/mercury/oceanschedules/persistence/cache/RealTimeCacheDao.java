package com.inttra.mercury.oceanschedules.persistence.cache;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBSaveExpression;
import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.amazonaws.services.dynamodbv2.model.ComparisonOperator;
import com.amazonaws.services.dynamodbv2.model.ConditionalCheckFailedException;
import com.amazonaws.services.dynamodbv2.model.ConditionalOperator;
import com.amazonaws.services.dynamodbv2.model.ExpectedAttributeValue;
import com.google.common.collect.ImmutableMap;
import com.google.inject.Inject;
import com.inttra.mercury.dynamo.respository.DYNAMO_READ_BEHAVIOUR;
import com.inttra.mercury.dynamo.respository.DynamoDBCrudRepository;
import com.inttra.mercury.dynamo.respository.DynamoRepositoryConfig;
import com.inttra.mercury.dynamo.respository.id.DynamoHashKey;
import com.inttra.mercury.oceanschedules.dynamodb.RealTimeCache;
import com.inttra.mercury.oceanschedules.util.SharedConstants;
import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;


/**
 *
 */
@Slf4j
public class RealTimeCacheDao extends DynamoDBCrudRepository<RealTimeCache, DynamoHashKey<String>> {

    @Inject
    public RealTimeCacheDao(DynamoDBMapper dynamoDBMapper, DynamoDBMapperConfig dynamoDBMapperConfig) {
        super(dynamoDBMapper,
                dynamoDBMapperConfig,
                DynamoRepositoryConfig
                        .builder()
                        .domainType(RealTimeCache.class)
                        .build()
        );
    }

    public void addCache(RealTimeCache realTimeCache) {
        save(realTimeCache);
    }


    public boolean acquireLock (RealTimeCache realTimeCache) {
        boolean lockAcquired = false;
        DynamoDBSaveExpression saveExpression = new DynamoDBSaveExpression();
        Map<String, ExpectedAttributeValue> expectedAttributes =
                ImmutableMap.<String, ExpectedAttributeValue>builder()
                        .put(SharedConstants.LOCKED, new ExpectedAttributeValue(new AttributeValue(SharedConstants.LOCKED)).withComparisonOperator(ComparisonOperator.NE))
                        .build();
        saveExpression.setExpected(expectedAttributes);
        try {
            dynamoDBMapper.save(realTimeCache, saveExpression);
            lockAcquired = true;
        } catch (ConditionalCheckFailedException e) {
            lockAcquired = false;
            log.error("ConditionalCheckFailedException on acquiring lock for cacheKey {} ", realTimeCache.getHashKey());

        }
        return lockAcquired;
    }

    public RealTimeCache findCacheByCacheKey(String cacheKey) {
        RealTimeCache realTimeCache = null;
        try {
            List<RealTimeCache> cacheList = query(cacheKey, "cacheKey = :hashKeyValue", DYNAMO_READ_BEHAVIOUR.CONSISTENT);
            if (cacheList != null && cacheList.size() > 0) {
                realTimeCache = cacheList.stream().filter(cache -> cache.getExpiresOn().getTime() > System.currentTimeMillis()).findFirst().orElse(null);
            }
        } catch (Exception e) {
            log.error("Exception in getting cache value for cacheKey {}, ", cacheKey, e);
            realTimeCache = new RealTimeCache();
            realTimeCache.setReadWriteError(true);
        }
        return realTimeCache;
    }

}

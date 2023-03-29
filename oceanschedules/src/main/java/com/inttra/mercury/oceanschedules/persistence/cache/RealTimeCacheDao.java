package com.inttra.mercury.oceanschedules.persistence.cache;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.google.inject.Inject;
import com.inttra.mercury.dynamo.respository.DYNAMO_READ_BEHAVIOUR;
import com.inttra.mercury.dynamo.respository.DynamoDBCrudRepository;
import com.inttra.mercury.dynamo.respository.DynamoRepositoryConfig;
import com.inttra.mercury.dynamo.respository.id.DynamoHashKey;
import com.inttra.mercury.oceanschedules.dynamodb.RealTimeCache;

import java.util.List;
import java.util.stream.Collectors;


/**
 *
 */
public class RealTimeCacheDao<T> extends DynamoDBCrudRepository<RealTimeCache, DynamoHashKey<String>> {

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



    public String findByCacheKey(String cacheKey) {
        List<RealTimeCache> cacheList =  query(cacheKey, "cacheKey = :hashKeyValue", DYNAMO_READ_BEHAVIOUR.CONSISTENT);
        if(cacheList!=null && cacheList.size()==1){
            RealTimeCache cache = cacheList.get(0);
            return cache.getInttraSchedules();
        }
        return null;

    }


}

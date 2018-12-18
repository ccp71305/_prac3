package com.inttra.mercury.rates.commons.infrastructure.repository;


import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBQueryExpression;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTableMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.PaginatedQueryList;
import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.amazonaws.services.dynamodbv2.model.ConditionalCheckFailedException;
import com.inttra.mercury.rates.commons.domain.model.CanonicalRate;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;


@Slf4j
@Singleton
class RateDao {
    private final DynamoDBMapper dynamoDBMapper;
    private final DynamoDBTableMapper<CanonicalRate, String, ?> tableMapper;

    @Inject
    RateDao(DynamoDBMapper dynamoDBMapper, DynamoDBTableMapper<CanonicalRate, String, ?> tableMapper) {
        this.dynamoDBMapper = dynamoDBMapper;
        this.tableMapper = tableMapper;
    }

    CanonicalRate save(CanonicalRate rate) {
        try {
            dynamoDBMapper.save(rate);
        } catch (ConditionalCheckFailedException e) {
            throw new StaleDataException(e);
        }
        return rate;
    }

    List<CanonicalRate> saveAll(List<CanonicalRate> rates) {
        List<DynamoDBMapper.FailedBatch> failedBatches = dynamoDBMapper.batchSave(rates);

        if (!failedBatches.isEmpty()) {
            for (DynamoDBMapper.FailedBatch batch : failedBatches) {
                log.error("Failed to save rates: " + batch.getException());
                log.error("Unable to save " + batch.getUnprocessedItems());
            }
            throw new RuntimeException(failedBatches.toString());
        }
        return rates;
    }

    Optional<CanonicalRate> findOne(String hashKey) {
        CanonicalRate rate = dynamoDBMapper.load(CanonicalRate.class, hashKey);
        return Optional.ofNullable(rate);
    }

    List<CanonicalRate> findUpperRange(String hashKey, RangeKeyEffectiveUntil startingRangeKey) {
        final Map<String, AttributeValue> eav = new HashMap<>();
        eav.put(":hashKey", new AttributeValue().withS(hashKey));
        eav.put(":rangeKey", new AttributeValue().withS(startingRangeKey.getRangeKey()));

        DynamoDBQueryExpression<CanonicalRate> queryExpression = new DynamoDBQueryExpression<CanonicalRate>()
                .withIndexName("search-index")
                .withConsistentRead(false)
                .withKeyConditionExpression("searchHashKey = :hashKey and searchRangeKey >= :rangeKey")
                .withExpressionAttributeValues(eav);
        return findRates(queryExpression);
    }

    List<CanonicalRate> findEvergreenUpperRange(String hashKey, RangeKeyEffectiveUntil startingRangeKey) {
        final Map<String, AttributeValue> eav = new HashMap<>();
        eav.put(":hashKey", new AttributeValue().withS(hashKey));
        eav.put(":rangeKey", new AttributeValue().withS(startingRangeKey.getRangeKey()));

        DynamoDBQueryExpression<CanonicalRate> queryExpression = new DynamoDBQueryExpression<CanonicalRate>()
                .withIndexName("evergreen-search-index")
                .withConsistentRead(false)
                .withKeyConditionExpression("evergreenSearchHashKey = :hashKey and evergreenSearchRangeKey >= :rangeKey")
                .withExpressionAttributeValues(eav);

        return findRates(queryExpression);
    }

    private List<CanonicalRate> findRates(DynamoDBQueryExpression<CanonicalRate> queryExpression) {
        PaginatedQueryList<CanonicalRate> queryList = dynamoDBMapper.query(CanonicalRate.class, queryExpression);
        queryList.loadAllResults();
        return tableMapper.batchLoad(new ArrayList<>(queryList));
    }
}

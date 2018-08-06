package com.inttra.mercury.rates.infrastructure.repository;


import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBQueryExpression;
import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.amazonaws.services.dynamodbv2.model.ConditionalCheckFailedException;
import com.inttra.mercury.rates.domain.model.CanonicalRate;
import com.inttra.mercury.rates.infrastructure.RateRepository;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;


@Slf4j
@Singleton
class RateDao implements RateRepository {
    private final DynamoDBMapper dynamoDBMapper;

    @Inject
    RateDao(DynamoDBMapper dynamoDBMapper) {
        this.dynamoDBMapper = dynamoDBMapper;
    }

    @Override
    public CanonicalRate save(CanonicalRate rate) {
        try {
            dynamoDBMapper.save(rate);
        } catch (ConditionalCheckFailedException e) {
            throw new StaleDataException(e);
        }
        return rate;
    }

    @Override
    public List<CanonicalRate> saveAll(List<CanonicalRate> rates) {
        rates.forEach(rate -> {
            rate.setVersion(1);
        });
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

    @Override
    public Optional<CanonicalRate> findOne(String hashKey, String rangeKey) {
        CanonicalRate rate = dynamoDBMapper.load(CanonicalRate.class, hashKey, rangeKey);
        return Optional.ofNullable(rate);
    }

    @Override
    public List<CanonicalRate> findUpperRange(String hashKey, RangeKeyStartFrom startingRangeKey) {
        final Map<String, AttributeValue> eav = new HashMap<>();
        eav.put(":hashKey", new AttributeValue().withS(hashKey));
        eav.put(":rangeKey", new AttributeValue().withS(startingRangeKey.getRangeKeyPrefix()));

        DynamoDBQueryExpression<CanonicalRate> scanExpression = new DynamoDBQueryExpression<CanonicalRate>()
                .withKeyConditionExpression("hashKey = :hashKey and rangeKey >= :rangeKey")
                .withExpressionAttributeValues(eav);

        return dynamoDBMapper.query(CanonicalRate.class, scanExpression);
    }
}

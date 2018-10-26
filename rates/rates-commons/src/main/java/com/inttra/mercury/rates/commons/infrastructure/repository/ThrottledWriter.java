package com.inttra.mercury.rates.commons.infrastructure.repository;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.model.ConditionalCheckFailedException;
import com.google.inject.Inject;
import com.inttra.mercury.rates.commons.domain.model.HasKey;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class ThrottledWriter<T extends HasKey> {
    private final DynamoDBMapper dynamoDBMapper;
    private final DynamoRateLimiter rateLimiter;

    private final CapacityEstimator capacityEstimator = new CapacityEstimator();

    @Inject
    ThrottledWriter(DynamoDBMapper dynamoDBMapper, DynamoRateLimiter rateLimiter) {
        this.dynamoDBMapper = dynamoDBMapper;
        this.rateLimiter = rateLimiter;
    }

    public void write(T item) {
        int estimatedWriteCapacity = capacityEstimator.writeCapacity(item);
        log.debug("Estimated write capacity " + estimatedWriteCapacity + " for rate with key " + item.getHashKey());

        double timeWaitedInSeconds = rateLimiter.acquire(estimatedWriteCapacity);
        log.debug("Waited for " + timeWaitedInSeconds + " seconds to not surpass the write capacity of the rates table");

        writeToDynamoDB(item);
    }

    private void writeToDynamoDB(T item) {
        try {
            dynamoDBMapper.save(item);
        } catch (ConditionalCheckFailedException ex) {
            throw new StaleDataException(ex);
        }
    }
}
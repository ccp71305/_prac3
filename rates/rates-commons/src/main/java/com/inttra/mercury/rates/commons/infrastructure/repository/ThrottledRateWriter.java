package com.inttra.mercury.rates.commons.infrastructure.repository;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.model.ConditionalCheckFailedException;
import com.google.common.util.concurrent.RateLimiter;
import com.inttra.mercury.rates.commons.domain.model.CanonicalRate;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class ThrottledRateWriter {
    private final DynamoDBMapper dynamoDBMapper;
    private final RateLimiter rateLimiter;
    private final CapacityEstimator capacityEstimator;

    ThrottledRateWriter(
            DynamoDBMapper dynamoDBMapper,
            RateLimiter rateLimiter) {
        this.dynamoDBMapper = dynamoDBMapper;
        this.rateLimiter = rateLimiter;
        this.capacityEstimator = new CapacityEstimator();
    }

    public void write(CanonicalRate canonicalRate) {
        int estimatedWriteCapacity = capacityEstimator.writeCapacity(canonicalRate);
        log.debug("Estimated write capacity " + estimatedWriteCapacity + " for rate with key " + canonicalRate.getHashKey());

        double timeWaitedInSeconds = rateLimiter.acquire(estimatedWriteCapacity);
        log.debug("Waited for " + timeWaitedInSeconds + " seconds to not surpass the write capacity of the rates table");

        writeToDynamoDB(canonicalRate);
    }

    private void writeToDynamoDB(CanonicalRate canonicalRate) {
        try {
            dynamoDBMapper.save(canonicalRate);
        } catch (ConditionalCheckFailedException ex) {
            throw new StaleDataException(ex);
        }
    }
}

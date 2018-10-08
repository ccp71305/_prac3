package com.inttra.mercury.rates.commons.infrastructure.repository;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.model.ConditionalCheckFailedException;
import com.google.inject.Inject;
import com.inttra.mercury.rates.commons.domain.model.CanonicalAddon;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class ThrottledAddonWriter {
    private final DynamoDBMapper dynamoDBMapper;
    private final DynamoRateLimiter rateLimiter;
    private final CapacityEstimator capacityEstimator;

    @Inject
    ThrottledAddonWriter(DynamoDBMapper dynamoDBMapper, DynamoRateLimiter rateLimiter) {
        this.dynamoDBMapper = dynamoDBMapper;
        this.rateLimiter = rateLimiter;
        this.capacityEstimator = new CapacityEstimator();
    }

    public void write(CanonicalAddon canonicalAddon) {
        int estimatedWriteCapacity = capacityEstimator.writeCapacity(canonicalAddon);
        log.debug("Estimated write capacity " + estimatedWriteCapacity + " for addon with key " + canonicalAddon.getHashKey());

        double timeWaitedInSeconds = rateLimiter.acquire(estimatedWriteCapacity);
        log.debug("Waited for " + timeWaitedInSeconds + " seconds to not surpass the write capacity of the addons table");

        writeToDynamoDB(canonicalAddon);
    }

    private void writeToDynamoDB(CanonicalAddon canonicalAddon) {
        try {
            dynamoDBMapper.save(canonicalAddon);
        } catch (ConditionalCheckFailedException ex) {
            throw new StaleDataException(ex);
        }
    }
}

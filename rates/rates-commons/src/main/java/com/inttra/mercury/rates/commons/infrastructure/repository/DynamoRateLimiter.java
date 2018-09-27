package com.inttra.mercury.rates.commons.infrastructure.repository;

import com.google.common.util.concurrent.RateLimiter;
import com.google.inject.Inject;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class DynamoRateLimiter {
    private final ProvisionedWriteCapacityPeriodicReader provisionedWriteCapacityPeriodicReader;
    private final RateLimiter rateLimiter;
    private final PermitsCalculator permitsCalculator;

    @Inject
    DynamoRateLimiter(
            ProvisionedWriteCapacityPeriodicReader provisionedWriteCapacityPeriodicReader,
            RateLimiterFactory rateLimiterFactory,
            PermitsCalculator permitsCalculator) {
        this.provisionedWriteCapacityPeriodicReader = provisionedWriteCapacityPeriodicReader;
        this.rateLimiter = rateLimiterFactory.createWithMinimalRate();
        this.permitsCalculator = permitsCalculator;
    }

    double acquire(int permitsToAcquire) {
        if (provisionedWriteCapacityPeriodicReader.hasChanged()) {
            int provisionedWriteCapacity = provisionedWriteCapacityPeriodicReader.provisionedWriteCapacity();
            double permits = permitsCalculator.fromProvisionedWriteCapacity(provisionedWriteCapacity);

            rateLimiter.setRate(permits);
            log.info("Provisioned write capacity: " + provisionedWriteCapacity + " | Permits: " + permits);
        }
        return rateLimiter.acquire(permitsToAcquire);
    }
}
package com.inttra.mercury.rates.commons.infrastructure.repository;

import com.google.common.util.concurrent.RateLimiter;
import com.google.inject.Singleton;

@Singleton
public class RateLimiterFactory {
    RateLimiter create(double permitsPerSecond) {
        return RateLimiter.create(permitsPerSecond);
    }

    RateLimiter createWithMinimalRate() {
        return RateLimiter.create(1);
    }
}

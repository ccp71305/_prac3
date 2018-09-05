package com.inttra.mercury.cfast.dashboards.core;

import com.google.common.util.concurrent.RateLimiter;

public class RateLimiterFactory implements IRateLimiterFactory {
    @Override
    public RateLimiter createRateLimiter(double permitsPerSecond) {
        return RateLimiter.create(permitsPerSecond);
    }
}

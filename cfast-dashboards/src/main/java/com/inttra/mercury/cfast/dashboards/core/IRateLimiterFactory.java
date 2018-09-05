package com.inttra.mercury.cfast.dashboards.core;

import com.google.common.util.concurrent.RateLimiter;

@FunctionalInterface
public interface IRateLimiterFactory {
    RateLimiter createRateLimiter(double permitsPerSecond);
}

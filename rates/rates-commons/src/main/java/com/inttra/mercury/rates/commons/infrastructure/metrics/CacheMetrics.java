package com.inttra.mercury.rates.commons.infrastructure.metrics;

import com.codahale.metrics.Gauge;
import com.codahale.metrics.MetricRegistry;
import com.google.common.cache.Cache;
import com.google.common.cache.CacheStats;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.commons.infrastructure.dropwizard.CachingConfig;
import com.inttra.mercury.rates.commons.infrastructure.dropwizard.CachingConfigsProvider;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

@Singleton
public class CacheMetrics {
    private static final CacheStats NULL_STATS = new CacheStats(0, 0, 0, 0, 0, 0);
    private final Map<String, Cache<?, ?>> registeredCaches = new HashMap<>();

    @Inject
    public CacheMetrics(CachingConfigsProvider cachingConfigsProvider, MetricRegistry registry) {
        for (CachingConfig cachingConfig : cachingConfigsProvider.getCachingConfigs()) {
            registry.gauge(MetricRegistry.name(cachingConfig.getName(), "requestCount"),
                    new RequestCountStats<>(cachingConfig.getName(), CacheStats::requestCount));
            registry.gauge(MetricRegistry.name(cachingConfig.getName(), "hitCount"),
                    new RequestCountStats<>(cachingConfig.getName(), CacheStats::requestCount));
            registry.gauge(MetricRegistry.name(cachingConfig.getName(), "evictionCount"),
                    new RequestCountStats<>(cachingConfig.getName(), CacheStats::evictionCount));

        }

    }

    private class RequestCountStats<T> implements MetricRegistry.MetricSupplier<Gauge> {
        private final String name;
        private final Function<CacheStats, T> statProvider;

        RequestCountStats(String name, Function<CacheStats, T> statProvider) {
            this.name = name;
            this.statProvider = statProvider;
        }

        @Override
        public Gauge<T> newMetric() {
            return () -> {
                if (registeredCaches.get(name) != null) {
                    return statProvider.apply(registeredCaches.get(name).stats());
                }
                return statProvider.apply(NULL_STATS);
            };
        }
    }

    public void meter(String name, Cache<?, ?> cache) {
        registeredCaches.put(name, cache);
    }
}

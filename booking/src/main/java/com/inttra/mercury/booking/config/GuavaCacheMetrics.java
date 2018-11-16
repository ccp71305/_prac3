package com.inttra.mercury.booking.config;

import com.codahale.metrics.Gauge;
import com.codahale.metrics.Metric;
import com.codahale.metrics.MetricSet;
import com.google.inject.Provider;
import com.inttra.mercury.booking.networkservices.ServiceCache;

import java.util.HashMap;
import java.util.Map;

import static com.codahale.metrics.MetricRegistry.name;

public class GuavaCacheMetrics extends HashMap<String, Metric> implements MetricSet {

    public static MetricSet metricsFor(String cacheName, final Provider<ServiceCache> cacheProvider) {

        GuavaCacheMetrics metrics = new GuavaCacheMetrics();
        metrics.put(name(cacheName, "hitRate"), new Gauge<Double>() {
            @Override
            public Double getValue() {
                return cacheProvider.get().getCache().stats().hitRate();
            }
        });

        metrics.put(name(cacheName, "hitCount"), new Gauge<Long>() {
            @Override
            public Long getValue() {
                return cacheProvider.get().getCache().stats().hitCount();
            }
        });

        metrics.put(name(cacheName, "missCount"), new Gauge<Long>() {
            @Override
            public Long getValue() {
                return cacheProvider.get().getCache().stats().missCount();
            }
        });

        metrics.put(name(cacheName, "loadExceptionCount"), new Gauge<Long>() {
            @Override
            public Long getValue() {
                return cacheProvider.get().getCache().stats().loadExceptionCount();
            }
        });

        metrics.put(name(cacheName, "evictionCount"), new Gauge<Long>() {
            @Override
            public Long getValue() {
                return cacheProvider.get().getCache().stats().evictionCount();
            }
        });

        return metrics;
    }

    @Override
    public Map<String, Metric> getMetrics() {
        return this;
    }
}

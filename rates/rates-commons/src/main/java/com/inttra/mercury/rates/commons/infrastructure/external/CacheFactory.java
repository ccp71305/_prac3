package com.inttra.mercury.rates.commons.infrastructure.external;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.google.common.cache.RemovalListener;
import com.google.common.cache.RemovalNotification;
import com.inttra.mercury.rates.commons.infrastructure.dropwizard.CachingConfig;
import com.inttra.mercury.rates.commons.infrastructure.metrics.CacheMetrics;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.Nonnull;
import java.util.Optional;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;

@Slf4j
public class CacheFactory {
    public static <K, V> LoadingCache<K, V> create(CacheMetrics metrics,
                                                   CachingConfig cachingConfig,
                                                   CacheLoader<K, V> cacheLoader) {
        LoadingCache<K, V> cache = CacheBuilder.newBuilder()
                .maximumSize(cachingConfig.getCacheMaxSize())
                .expireAfterWrite(cachingConfig.getInvalidationTimeInSeconds(), TimeUnit.SECONDS)
                .removalListener(new Listener<K, V>(cachingConfig))
                .recordStats()
                .build(cacheLoader);
        metrics.meter(cachingConfig.getName(), cache);
        return cache;
    }

    private static final class Listener<K, V> implements RemovalListener<K, V> {
        private final CachingConfig cachingConfig;

        Listener(CachingConfig cachingConfig) {
            this.cachingConfig = cachingConfig;
        }

        @Override
        public void onRemoval(RemovalNotification<K, V> notification) {
            log.debug("Cache " + cachingConfig.getName() + " expired: "
                    + notification.getCause() + " " + notification.getKey());
        }
    }

    public static <K, V> LoadingCache<K, Optional<V>> create(CacheMetrics metrics,
                                                             CachingConfig cachingConfig,
                                                             Function<K, Optional<V>> loader) {
        LoadingCache<K, Optional<V>> cache = CacheBuilder.newBuilder()
                .maximumSize(cachingConfig.getCacheMaxSize())
                .expireAfterWrite(cachingConfig.getInvalidationTimeInSeconds(), TimeUnit.SECONDS)
                .removalListener(new OptionalRemovalListener<K, V>(cachingConfig))
                .recordStats()
                .build(new OptionalCacheLoader<>(loader));
        metrics.meter(cachingConfig.getName(), cache);
        return cache;
    }

    private static final class OptionalCacheLoader<K, V> extends CacheLoader<K, Optional<V>> {
        private final Function<K, Optional<V>> loader;

        OptionalCacheLoader(Function<K, Optional<V>> loader) {
            this.loader = loader;
        }

        public Optional<V> load(@Nonnull K key) {
            return loader.apply(key);
        }

    }

    private static final class OptionalRemovalListener<K, V> implements RemovalListener<K, Optional<V>> {
        private final CachingConfig cachingConfig;

        OptionalRemovalListener(CachingConfig cachingConfig) {
            this.cachingConfig = cachingConfig;
        }

        @Override
        public void onRemoval(RemovalNotification<K, Optional<V>> notification) {
            log.debug("Cache " + cachingConfig.getName() + " expired: "
                    + notification.getCause() + " " + notification.getKey());
        }
    }
}

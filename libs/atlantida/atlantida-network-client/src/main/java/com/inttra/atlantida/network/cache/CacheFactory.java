package com.inttra.atlantida.network.cache;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.google.common.cache.RemovalListener;
import com.google.common.cache.RemovalNotification;
import com.google.inject.Singleton;
import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.TimeUnit;

@Slf4j
@Singleton
public class CacheFactory {
    public <K, V> LoadingCache<K, V> create(CachingConfig cachingConfig,
                                            String cacheName,
                                            CacheLoader<K, V> cacheLoader) {
        return CacheBuilder.newBuilder()
                .maximumSize(cachingConfig.getCacheMaxSize())
                .expireAfterWrite(cachingConfig.getInvalidationTimeInSeconds(), TimeUnit.SECONDS)
                .removalListener(new Listener<K, V>(cachingConfig, cacheName))
                .recordStats()
                .build(cacheLoader);
    }

    private static final class Listener<K, V> implements RemovalListener<K, V> {
        private final CachingConfig cachingConfig;
        private final String cacheName;

        Listener(CachingConfig cachingConfig, String cacheName) {
            this.cachingConfig = cachingConfig;
            this.cacheName = cacheName;
        }

        @Override
        public void onRemoval(RemovalNotification<K, V> notification) {
            log.debug("Cache " + cacheName + " expired: "
                    + notification.getCause() + " " + notification.getKey());
        }
    }
}

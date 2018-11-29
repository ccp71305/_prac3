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
                                                   CacheLoader<K, V> cacheLoader) {
        return CacheBuilder.newBuilder()
                .maximumSize(cachingConfig.getCacheMaxSize())
                .expireAfterWrite(cachingConfig.getInvalidationTimeInSeconds(), TimeUnit.SECONDS)
                .removalListener(new Listener<K, V>(cachingConfig))
                .recordStats()
                .build(cacheLoader);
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
}

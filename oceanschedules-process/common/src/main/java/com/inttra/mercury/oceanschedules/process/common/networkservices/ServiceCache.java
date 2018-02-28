package com.inttra.mercury.oceanschedules.process.common.networkservices;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.extern.slf4j.Slf4j;

import java.util.Optional;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;

@Singleton
@Slf4j
public class ServiceCache<K, V> {
    private static final int EXPIRATION_TIME = 10; // minutes
    private final LoadingCache<K, Optional<V>> cache;

    @Inject
    public ServiceCache(final CacheLoader<K, Optional<V>> cacheLoader) {
        this.cache = CacheBuilder.newBuilder()
            .expireAfterAccess(EXPIRATION_TIME, TimeUnit.MINUTES)
            .build(cacheLoader);
    }

    public Optional<V> getValue(final K key) {
        try {
            return cache.get(key);
        } catch (ExecutionException e) {
            log.warn("Cannot get value.", e);
            throw new RuntimeException("Cannot get value.", e);
        }
    }

}

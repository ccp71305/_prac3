package com.inttra.mercury.rates.common;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import lombok.extern.slf4j.Slf4j;

import java.util.Set;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;

@Slf4j
public class ServiceCache<K, V> {
    private static final int EXPIRATION_TIME = 1440; // minutes
    private final LoadingCache<K, V> cache;

    public ServiceCache(final CacheLoader<K, V> cacheLoader) {
        this.cache = CacheBuilder.newBuilder()
                .expireAfterAccess(EXPIRATION_TIME, TimeUnit.MINUTES)
                .build(cacheLoader);
    }

    public V getValue(final K key) {
        try {
            return cache.get(key);
        } catch (ExecutionException e) {
            log.warn("Cannot get value.", e);
            throw new RuntimeException("Cannot get value.", e);
        }
    }

    public Set<K> getKeySet() {
        return cache.asMap().keySet();
    }
}

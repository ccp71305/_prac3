package com.inttra.mercury.booking.networkservices;

import com.google.common.cache.LoadingCache;
import com.google.inject.Singleton;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

import java.util.Optional;
import java.util.concurrent.ExecutionException;

@Singleton
@Slf4j
public class ServiceCache<K, V> {

    @Getter
    private final LoadingCache<K, Optional<V>> cache;
    private final String CACHE_NAME;

    public ServiceCache(LoadingCache<K, Optional<V>> cache, String cacheName) {
        this.cache = cache;
        this.CACHE_NAME = cacheName;
    }

    public Optional<V> getValue(final K key) {
        try {
            log.info("Getting value from {} by key {}", CACHE_NAME, key);
            return cache.get(key);
        } catch (ExecutionException e) {
            log.warn("Cannot get value.", e);
            throw new RuntimeException("Cannot get value.", e);
        }
    }

}

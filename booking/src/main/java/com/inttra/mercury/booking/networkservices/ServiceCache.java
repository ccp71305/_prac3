package com.inttra.mercury.booking.networkservices;

import com.google.common.cache.LoadingCache;
import com.google.inject.Singleton;
import lombok.extern.slf4j.Slf4j;

import java.util.Optional;
import java.util.concurrent.ExecutionException;

@Singleton
@Slf4j
public class ServiceCache<K, V> {

    private final LoadingCache<K, Optional<V>> cache;

    public ServiceCache(LoadingCache<K, Optional<V>> cache) {
        this.cache = cache;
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

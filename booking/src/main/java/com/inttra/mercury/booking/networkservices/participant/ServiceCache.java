package com.inttra.mercury.booking.networkservices.participant;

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
public class ServiceCache<T> {
    private static final int EXPIRATION_TIME = 10; // minutes
    private final LoadingCache<String, Optional<T>> cache;

    @Inject
    public ServiceCache(final CacheLoader<String, Optional<T>> cacheLoader) {
        this.cache = CacheBuilder.newBuilder()
            .expireAfterAccess(EXPIRATION_TIME, TimeUnit.MINUTES)
            .build(cacheLoader);
    }

    public Optional<T> getValue(final String key) {
        try {
            return cache.get(key);
        } catch (ExecutionException e) {
            log.warn("Cannot get value.", e);
            throw new RuntimeException("Cannot get value.", e);
        }
    }

}

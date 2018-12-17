package com.inttra.atlantida.network.geography;

import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.atlantida.network.cache.CacheFactory;
import com.inttra.atlantida.network.cache.CachingConfig;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.Nonnull;

import static com.inttra.atlantida.helper.Predicates.isBlank;

@Slf4j
@Singleton
public class CachedGeographyClient implements GeographyClient {
    private final LoadingCache<String, Geography> cachedGeography;

    @Inject
    public CachedGeographyClient(GeographyClient client, CacheFactory cacheFactory, CachingConfig config) {
        cachedGeography = cacheFactory.create(config, "geography", new CacheLoader<String, Geography>() {
            @Override
            public Geography load(@Nonnull String key) throws GeographyNotFoundException {
                return client.getByUnloCode(key);
            }
        });
    }

    @Override
    public Geography getByUnloCode(String unloCode) throws GeographyNotFoundException {
        if (isBlank(unloCode)) {
            throw new GeographyNotFoundException("UnloCode cannot be blank");
        }
        try {
            return cachedGeography.get(unloCode);
        } catch (Exception e) {
            log.error("Failed to get geography from cache", e);
            throw new GeographyNotFoundException(e.getMessage());
        }
    }
}

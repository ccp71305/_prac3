package com.inttra.mercury.rates.commons.infrastructure.external.geography;

import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.commons.infrastructure.GeographyClient;
import com.inttra.mercury.rates.commons.infrastructure.dropwizard.CachingConfig;
import com.inttra.mercury.rates.commons.infrastructure.external.CacheFactory;
import com.inttra.mercury.rates.commons.infrastructure.metrics.CacheMetrics;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.Nonnull;

import static org.apache.commons.lang3.StringUtils.isBlank;

@Slf4j
@Singleton
public class CachedGeographyClient implements GeographyClient {
    private final LoadingCache<String, Geography> cachedGeography;

    @Inject
    public CachedGeographyClient(CacheMetrics metrics, GeographyClient client, CachingConfig config) {
        cachedGeography = CacheFactory.create(metrics, config, new CacheLoader<String, Geography>() {
            @Override
            public Geography load(@Nonnull String key) throws GeographyNotFoundException {
                return client.getByUnlocCode(key);
            }
        });
    }

    @Override
    public Geography getByUnlocCode(String unlocCode) throws GeographyNotFoundException {
        if (isBlank(unlocCode)) {
            throw new GeographyNotFoundException("UnloCode cannot be blank");
        }
        try {
            return cachedGeography.get(unlocCode);
        } catch (Exception e) {
            log.error("Failed to get geography from cache", e);
            throw new GeographyNotFoundException(e.getMessage());
        }
    }
}

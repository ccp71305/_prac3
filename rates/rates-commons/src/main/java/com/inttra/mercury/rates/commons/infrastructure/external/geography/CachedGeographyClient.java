package com.inttra.mercury.rates.commons.infrastructure.external.geography;

import com.google.common.cache.LoadingCache;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.commons.infrastructure.GeographyClient;
import com.inttra.mercury.rates.commons.infrastructure.dropwizard.CachingConfig;
import com.inttra.mercury.rates.commons.infrastructure.external.CacheFactory;
import com.inttra.mercury.rates.commons.infrastructure.metrics.CacheMetrics;
import lombok.extern.slf4j.Slf4j;

import java.util.Optional;
import java.util.concurrent.ExecutionException;

import static org.apache.commons.lang3.StringUtils.isBlank;

@Slf4j
@Singleton
public class CachedGeographyClient implements GeographyClient {
    private final LoadingCache<String, Optional<Geography>> cachedGeography;

    @Inject
    public CachedGeographyClient(CacheMetrics metrics, GeographyClient client, CachingConfig config) {
        cachedGeography = CacheFactory.create(metrics, config, client::getByUnlocCode);
    }

    @Override
    public Optional<Geography> getByUnlocCode(String unlocCode) {
        if (isBlank(unlocCode)) {
            return Optional.empty();
        }
        try {
            return cachedGeography.get(unlocCode);
        } catch (ExecutionException e) {
            log.error("Failed to get geography from cache", e);
            throw new RuntimeException(e);
        }
    }
}

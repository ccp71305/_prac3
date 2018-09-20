package com.inttra.mercury.rates.commons.infrastructure.external.country;

import com.google.common.cache.LoadingCache;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.commons.infrastructure.CountryClient;
import com.inttra.mercury.rates.commons.infrastructure.dropwizard.CachingConfig;
import com.inttra.mercury.rates.commons.infrastructure.external.CacheFactory;
import com.inttra.mercury.rates.commons.infrastructure.metrics.CacheMetrics;
import lombok.extern.slf4j.Slf4j;

import java.util.Optional;
import java.util.concurrent.ExecutionException;

@Slf4j
@Singleton
public class CachedCountryClient implements CountryClient {
    private final LoadingCache<Integer, Optional<Country>> cachedCountry;

    @Inject
    public CachedCountryClient(CacheMetrics metrics, CountryClient client, CachingConfig config) {
        cachedCountry = CacheFactory.create(metrics, config, client::getByCountryId);
    }

    @Override
    public Optional<Country> getByCountryId(Integer countryId) {
        if (countryId == null) {
            return Optional.empty();
        }
        try {
            return cachedCountry.get(countryId);
        } catch (ExecutionException e) {
            log.error("Failed to get country from cache", e);
            throw new RuntimeException(e);
        }
    }
}

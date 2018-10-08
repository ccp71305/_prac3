package com.inttra.mercury.rates.commons.infrastructure.external.country;

import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.commons.infrastructure.CountryClient;
import com.inttra.mercury.rates.commons.infrastructure.dropwizard.CachingConfig;
import com.inttra.mercury.rates.commons.infrastructure.external.CacheFactory;
import com.inttra.mercury.rates.commons.infrastructure.metrics.CacheMetrics;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Singleton
public class CachedCountryClient implements CountryClient {
    private final LoadingCache<Integer, Country> cachedCountry;

    @Inject
    public CachedCountryClient(CacheMetrics metrics, CountryClient client, CachingConfig config) {
        cachedCountry = CacheFactory.create(metrics, config, new CacheLoader<Integer, Country>() {
            @Override
            public Country load(Integer key) throws CountryNotFoundException {
                return client.getByCountryId(key);
            }
        });
    }

    @Override
    public Country getByCountryId(Integer countryId) throws CountryNotFoundException {
        if (countryId == null) {
            throw new CountryNotFoundException("Country id cannot be empty");
        }
        try {
            return cachedCountry.get(countryId);
        } catch (Exception e) {
            log.error("Failed to get country from cache", e);
            throw new CountryNotFoundException(e.getMessage());
        }
    }
}

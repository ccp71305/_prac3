package com.inttra.atlantida.network.country;

import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.atlantida.network.Bindings;
import com.inttra.atlantida.network.cache.CacheFactory;
import com.inttra.atlantida.network.cache.CachingConfig;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Singleton
public class CachedCountryClient implements CountryClient {
    private final LoadingCache<Integer, Country> cachedCountry;

    @Inject
    public CachedCountryClient(@Bindings.Retryer CountryClient client, CacheFactory cacheFactory, CachingConfig config) {
        cachedCountry = cacheFactory.create(config, "country", new CacheLoader<Integer, Country>() {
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

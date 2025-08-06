package com.inttra.mercury.webbl.networkservices.geography;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.google.common.util.concurrent.UncheckedExecutionException;
import com.google.inject.Inject;
import com.inttra.mercury.webbl.externalwrapper.exception.RecoverableException;
import com.inttra.mercury.webbl.model.geography.Geography;
import com.inttra.mercury.webbl.networkservices.NetworkServicesException;

import java.util.Optional;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;

public class CacheGeographyService {

    private static final int CACHE_EXPIRY_IN_MINUTES = 120;
    private static final int CACHE_MAX_SIZE = 1000;

    private final LoadingCache<String, Optional<Geography>> geographyLocationCodeCache;

    @Inject
    public CacheGeographyService(GeographyService geographyService) {
        this.geographyLocationCodeCache = CacheBuilder.newBuilder()
                .expireAfterWrite(CACHE_EXPIRY_IN_MINUTES, TimeUnit.MINUTES)
                .maximumSize(CACHE_MAX_SIZE).build(new CacheLoader<String, Optional<Geography>>() {
                    public Optional<Geography> load(String locationCode) {
                        return geographyService.getByLocationCode(locationCode);
                    }
                });
    }

    public Optional<Geography> getByLocationCode(String locationCode) {
        try {
            return geographyLocationCodeCache.get(locationCode);
        } catch (ExecutionException | UncheckedExecutionException e) {
            if (e.getCause() instanceof RecoverableException) throw new RecoverableException(e.getMessage(), e);
            throw new NetworkServicesException(e);
        }
    }
}

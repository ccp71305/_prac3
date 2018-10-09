package com.inttra.mercury.rates.api.infrastructure.fxrates;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.inttra.mercury.rates.api.infrastructure.FxRatesProvider;
import lombok.extern.slf4j.Slf4j;

import java.util.Optional;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;

@Slf4j
class FxRatesCacheDecorator implements FxRatesProvider {
    private static final String UNABLE_TO_LOAD_MESSAGE = "Unable to load fx rates into the cache because the provider has none.";

    private static final int EXPIRATION_TIME_IN_MINUTES = 60;
    private static final Object DUMMY_KEY = new Object();

    private final LoadingCache<Object, FxRatesConfig> cachedFxRatesConfig;

    FxRatesCacheDecorator(FxRatesProvider fxRatesProvider) {
        this.cachedFxRatesConfig = CacheBuilder.newBuilder()
                .expireAfterWrite(EXPIRATION_TIME_IN_MINUTES, TimeUnit.MINUTES)
                .build(CacheLoader.from(() ->
                        fxRatesProvider.getFxRatesConfig()
                                .orElseThrow(() ->
                                        new RuntimeException(UNABLE_TO_LOAD_MESSAGE))));
    }

    @Override
    public Optional<FxRatesConfig> getFxRatesConfig() {
        try {
            return Optional.of(cachedFxRatesConfig.get(DUMMY_KEY));
        } catch (ExecutionException ex) {
            log.warn("Could not load fx rates from the local cache.", ex);
            return Optional.empty();
        }
    }
}

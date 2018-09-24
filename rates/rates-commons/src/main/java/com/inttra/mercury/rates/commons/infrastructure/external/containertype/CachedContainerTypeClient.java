package com.inttra.mercury.rates.commons.infrastructure.external.containertype;

import com.google.common.cache.LoadingCache;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.commons.infrastructure.ContainerTypeClient;
import com.inttra.mercury.rates.commons.infrastructure.dropwizard.CachingConfig;
import com.inttra.mercury.rates.commons.infrastructure.external.CacheFactory;
import com.inttra.mercury.rates.commons.infrastructure.metrics.CacheMetrics;
import lombok.extern.slf4j.Slf4j;

import java.util.Optional;
import java.util.concurrent.ExecutionException;

import static org.apache.commons.lang3.StringUtils.isBlank;

@Slf4j
@Singleton
public class CachedContainerTypeClient implements ContainerTypeClient {
    private final LoadingCache<String, Optional<ContainerType>> cachedContainerCode;

    @Inject
    public CachedContainerTypeClient(CacheMetrics metrics, ContainerTypeClient client, CachingConfig config) {
        cachedContainerCode = CacheFactory.create(metrics, config, client::getContainerType);
    }

    @Override
    public Optional<ContainerType> getContainerType(String code) {
        if (isBlank(code)) {
            return Optional.empty();
        }
        try {
            return cachedContainerCode.get(code);
        } catch (ExecutionException e) {
            log.error("Failed to get containerType from cache", e);
            throw new RuntimeException(e);
        }
    }
}

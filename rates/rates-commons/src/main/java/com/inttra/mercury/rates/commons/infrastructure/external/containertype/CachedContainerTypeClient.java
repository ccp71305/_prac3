package com.inttra.mercury.rates.commons.infrastructure.external.containertype;

import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.commons.infrastructure.ContainerTypeClient;
import com.inttra.mercury.rates.commons.infrastructure.dropwizard.CachingConfig;
import com.inttra.mercury.rates.commons.infrastructure.external.CacheFactory;
import com.inttra.mercury.rates.commons.infrastructure.metrics.CacheMetrics;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.Nonnull;

import static org.apache.commons.lang3.StringUtils.isBlank;

@Slf4j
@Singleton
public class CachedContainerTypeClient implements ContainerTypeClient {
    private final LoadingCache<String, ContainerType> cachedContainerCode;

    @Inject
    public CachedContainerTypeClient(CacheMetrics metrics, ContainerTypeClient client, CachingConfig config) {
        cachedContainerCode = CacheFactory.create(metrics, config, new CacheLoader<String, ContainerType>() {
            @Override
            public ContainerType load(@Nonnull String key) throws ContainerTypeNotFoundException {
                return client.getContainerType(key);
            }
        });
    }

    @Override
    public ContainerType getContainerType(String code) throws ContainerTypeNotFoundException {
        if (isBlank(code)) {
            throw new ContainerTypeNotFoundException("Container type cannot be blank");
        }
        try {
            return cachedContainerCode.get(code);
        } catch (Exception e) {
            log.error("Failed to get containerType from cache", e);
            throw new ContainerTypeNotFoundException(e.getMessage());
        }
    }
}

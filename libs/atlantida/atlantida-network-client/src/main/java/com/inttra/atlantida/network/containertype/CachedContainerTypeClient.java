package com.inttra.atlantida.network.containertype;

import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.atlantida.network.Bindings;
import com.inttra.atlantida.network.cache.CacheFactory;
import com.inttra.atlantida.network.cache.CachingConfig;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.Nonnull;

import static com.inttra.atlantida.helper.Predicates.isBlank;

@Slf4j
@Singleton
public class CachedContainerTypeClient implements ContainerTypeClient {
    private final LoadingCache<String, ContainerType> cachedContainerCode;

    @Inject
    public CachedContainerTypeClient(@Bindings.Retryer ContainerTypeClient client,
                                     CacheFactory cacheFactory,
                                     CachingConfig config) {
        cachedContainerCode = cacheFactory.create(config, "containerType", new CacheLoader<String, ContainerType>() {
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

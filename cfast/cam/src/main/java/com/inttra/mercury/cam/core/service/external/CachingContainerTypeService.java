package com.inttra.mercury.cam.core.service.external;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.cam.core.model.ContainerType;

import java.util.Optional;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;

@Singleton
public class CachingContainerTypeService {
    private final LoadingCache<String, Optional<ContainerType>> containerTypeLoadingCache;

    @Inject
    public CachingContainerTypeService(ContainerTypeServiceClient containerTypeServiceClient) {
        this.containerTypeLoadingCache = CacheBuilder.newBuilder()
                .expireAfterAccess(1, TimeUnit.DAYS)
                .build(new CacheLoader<String, Optional<ContainerType>>() {
                    public Optional<ContainerType> load(String containerCode) {
                        return containerTypeServiceClient.getContainerType(containerCode);
                    }
                });
    }

    public Optional<ContainerType> getContainerType(String containerCode) {
        if (containerCode == null) {
            return Optional.empty();
        }
        try {
            return containerTypeLoadingCache.get(containerCode);
        } catch (ExecutionException e) {
            throw new RuntimeException(e);
        }
    }
}

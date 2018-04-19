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
    private final LoadingCache<String, ContainerType> containerTypeLoadingCache;

    @Inject
    public CachingContainerTypeService(ContainerTypeServiceClient containerTypeServiceClient) {
        this.containerTypeLoadingCache = CacheBuilder.newBuilder()
                .expireAfterAccess(1, TimeUnit.DAYS)
                .build(new CacheLoader<String, ContainerType>() {
                    public ContainerType load(String containerCode) {
                        Optional<ContainerType> containerTypeOptional = containerTypeServiceClient.getContainerType(containerCode);
                        return containerTypeOptional.orElse(null);
                    }
                });
    }

    public Optional<ContainerType> getContainerType(String containerCode) {
        try {
            return Optional.ofNullable(containerTypeLoadingCache.get(containerCode));
        } catch (ExecutionException e) {
            throw new RuntimeException(e);
        }
    }
}

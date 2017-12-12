package com.inttra.mercury.cam.core.service.external;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.cam.core.model.ContainerType;
import com.inttra.mercury.cam.core.service.ContainerTypeService;

import java.util.Optional;
import java.util.concurrent.TimeUnit;

@Singleton
public class CachingContainerTypeService {
    private final LoadingCache<String, ContainerType> containerTypeLoadingCache;

    @Inject
    public CachingContainerTypeService(ContainerTypeService containerTypeService) {
        this.containerTypeLoadingCache = CacheBuilder.newBuilder()
                .expireAfterAccess(1, TimeUnit.DAYS)
                .build(new CacheLoader<String, ContainerType>() {
                    public ContainerType load(String containerCode) {
                        Optional<ContainerType> containerTypeOptional = containerTypeService.getContainerType(containerCode);
                        return containerTypeOptional.orElse(null);
                    }
                });
    }

    public Optional<ContainerType> getContainerType(String containerCode){
        try {
            return Optional.ofNullable(containerTypeLoadingCache.get(containerCode));
        } catch (Exception e) {
            return Optional.empty();
        }
    }
}

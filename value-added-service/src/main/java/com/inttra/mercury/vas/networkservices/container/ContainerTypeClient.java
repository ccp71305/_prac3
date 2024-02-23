package com.inttra.mercury.vas.networkservices.container;

import com.google.common.base.Strings;
import com.google.common.cache.CacheLoader;
import com.google.inject.Inject;
import com.google.inject.name.Named;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.vas.common.ServiceCache;
import com.inttra.mercury.vas.networkservices.NetworkClient;
import com.inttra.mercury.vas.networkservices.container.model.ContainerType;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.ParametersAreNonnullByDefault;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MultivaluedHashMap;
import java.util.List;
import java.util.Optional;

/**
 * handles retrieving geography (location data) from network services
 */
@Slf4j
public class ContainerTypeClient {
    private static final String CONTAINER_TYPE_SERVICE_NAME = "containertype";
    private static final GenericType<List<ContainerType>> CONTAINER_LIST_TYPE_LIST_TYPE = new GenericType<List<ContainerType>>() {
    };

    private final ServiceDefinition containerTypeServiceDefinition;
    private final NetworkClient networkClient;
    private final ServiceCache<String, Optional<ContainerType>> cacheByContainerType;

    @Inject
    public ContainerTypeClient(@Named(CONTAINER_TYPE_SERVICE_NAME) final ServiceDefinition containerTypeServiceDefinition,
                               final NetworkClient networkClient) {
        this.containerTypeServiceDefinition = containerTypeServiceDefinition;
        this.networkClient = networkClient;
        this.cacheByContainerType = new ServiceCache<>(createCacheByContainerType());
    }

    /**
     * Get container type by type code
     *
     * @param typeCode Container type code
     * @return ContainerType INTTRA Container Type if found, null if not found
     */
    public ContainerType getContainerType(String typeCode) {
        if (Strings.isNullOrEmpty(typeCode)) {
            return null;
        }
        return cacheByContainerType.getValue(typeCode).orElse(null);
    }

    /**
     * Cache Container Type by Type
     */
    private CacheLoader<String, Optional<ContainerType>> createCacheByContainerType() {
        return new CacheLoader<String, Optional<ContainerType>>() {
            @Override
            @ParametersAreNonnullByDefault
            public Optional<ContainerType> load(final String containerType) throws Exception {
                final MultivaluedHashMap<String, String> params = new MultivaluedHashMap<>();
                params.add("typeCode", containerType);
                List<ContainerType> containerTypeList = networkClient.get(
                        containerTypeServiceDefinition.getUri(),
                        params,
                        CONTAINER_LIST_TYPE_LIST_TYPE);
                return containerTypeList == null || containerTypeList.isEmpty() || containerTypeList.get(0) == null ?
                        Optional.empty() : Optional.of(containerTypeList.get(0));
            }
        };
    }
}

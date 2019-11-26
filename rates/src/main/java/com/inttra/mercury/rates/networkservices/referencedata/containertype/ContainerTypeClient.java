package com.inttra.mercury.rates.networkservices.referencedata.containertype;

import com.google.common.base.Strings;
import com.google.common.cache.CacheLoader;
import com.google.inject.Inject;
import com.google.inject.name.Named;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.rates.common.ServiceCache;
import com.inttra.mercury.rates.networkservices.NetworkClient;
import com.inttra.mercury.rates.networkservices.referencedata.containertype.model.ContainerType;
import com.inttra.mercury.rates.networkservices.referencedata.containertype.model.ContainerTypeCategoryCacheKey;
import javax.annotation.ParametersAreNonnullByDefault;
import javax.ws.rs.core.GenericType;
import javax.ws.rs.core.MultivaluedHashMap;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

public class ContainerTypeClient {
    private static final String CONTAINER_TYPE_SERVICE_NAME = "containertype";
    private static final GenericType<List<ContainerType>> CONTAINER_LIST_TYPE_LIST_TYPE = new GenericType<List<ContainerType>>() {};

    private final ServiceDefinition containerTypeServiceDefinition;
    private final NetworkClient networkClient;
    private final ServiceCache<ContainerTypeCategoryCacheKey, List<ContainerType>> cacheByContainerTypeCategory;
    private final ServiceCache<String, Optional<ContainerType>> cacheByContainerType;

    @Inject
    public ContainerTypeClient(@Named(CONTAINER_TYPE_SERVICE_NAME) final ServiceDefinition containerTypeServiceDefinition,
                               final NetworkClient networkClient) {
        this.containerTypeServiceDefinition = containerTypeServiceDefinition;
        this.networkClient = networkClient;
        this.cacheByContainerTypeCategory = new ServiceCache<>(createCacheByContainerTypeCategory());
        this.cacheByContainerType = new ServiceCache<>(createCacheByContainerType());
    }

    /**
     * Find list of container types matching given set of categories
     * @param typeCategories Set of categories
     * @return List of container types matching categories
     */
    public List<ContainerType> getContainersByTypeCategory(Set<String> typeCategories) {
        ContainerTypeCategoryCacheKey key = new ContainerTypeCategoryCacheKey(typeCategories);
        return cacheByContainerTypeCategory.getValue(key);
    }

    /**
     * Get container type by type code
     * @param typeCode Container type code
     * @return Optional<ContainerType> Container Type if found, empty if not
     */
    public Optional<ContainerType> getContainerGroupType(String typeCode){
        if (Strings.isNullOrEmpty(typeCode)) {
            return  Optional.empty();
        }
        return cacheByContainerType.getValue(typeCode);
    }

    /**
     * Cache Container Type by Category
     */
    private CacheLoader<ContainerTypeCategoryCacheKey, List<ContainerType>> createCacheByContainerTypeCategory() {
        return new CacheLoader<ContainerTypeCategoryCacheKey,  List<ContainerType>>() {
            @Override
            @ParametersAreNonnullByDefault
            public List<ContainerType> load(final ContainerTypeCategoryCacheKey containerTypeCategoryCacheKey) throws Exception {
                Set<String> typeCategories = containerTypeCategoryCacheKey.getTypeCategories();
                if (typeCategories == null || typeCategories.isEmpty()) {
                    return Collections.emptyList();
                }
                final MultivaluedHashMap<String, String> params = new MultivaluedHashMap<>();
                List<ContainerType> results = networkClient.get(
                        containerTypeServiceDefinition.getUri(),
                        params,
                        CONTAINER_LIST_TYPE_LIST_TYPE);
                if (results == null || results.size() == 0) {
                    return Collections.emptyList();
                }
                return results.stream().filter(y -> typeCategories.contains(y.getTypeCategory())).collect(Collectors.toList());
            }
        };
    }

    /**
     * Cache Container Type by Type
     */
    private CacheLoader<String, Optional<ContainerType>> createCacheByContainerType() {
        return new CacheLoader<String,  Optional<ContainerType>>() {
            @Override
            @ParametersAreNonnullByDefault
            public Optional<ContainerType> load(final String containerType) throws Exception {
                final MultivaluedHashMap<String, String> params = new MultivaluedHashMap<>();
                params.add("typeCode",containerType);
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

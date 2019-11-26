package com.inttra.mercury.rates.networkservices.referencedata.packagetype;

import com.google.common.base.Strings;
import com.google.common.cache.CacheLoader;
import com.google.inject.Inject;
import com.google.inject.name.Named;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.rates.common.ServiceCache;
import com.inttra.mercury.rates.networkservices.NetworkClient;
import com.inttra.mercury.rates.networkservices.referencedata.packagetype.model.PackageType;
import com.inttra.mercury.rates.networkservices.referencedata.packagetype.model.PackageTypeCacheKey;
import com.inttra.mercury.rates.networkservices.referencedata.packagetype.model.PackageTypeCodeType;

import javax.annotation.ParametersAreNonnullByDefault;
import javax.ws.rs.core.GenericType;
import javax.ws.rs.core.MultivaluedHashMap;
import java.util.List;
import java.util.Optional;

public class PackageTypeClient {
    private static final String PACKAGE_TYPE_SERVICE_NAME = "packagetype";
    private static final GenericType<List<PackageType>> PACKAGE_TYPE_LIST_TYPE = new GenericType<List<PackageType>>() {};

    private final ServiceDefinition packageTypeServiceDefinition;
    private final NetworkClient networkClient;
    private final ServiceCache<PackageTypeCacheKey, Optional<PackageType>> cacheByPackageType;

    @Inject
    public PackageTypeClient(@Named(PACKAGE_TYPE_SERVICE_NAME) final ServiceDefinition packageTypeServiceDefinition,
                                    final NetworkClient networkClient) {
        this.packageTypeServiceDefinition = packageTypeServiceDefinition;
        this.networkClient = networkClient;
        this.cacheByPackageType = new ServiceCache<>(createCacheByPackageTypeCodeAndValue());
    }

    /**
     * Find PackageType By PackacgeType Code and Value
     * @param packageTypeCodeType Package Type Code (Value from PackageTypeCodeType ENUM)
     * @param packageTypeCodeValue Package Type Value (String value)
     * @return Optional PackageType - Will be empty if not found
     */
    public Optional<PackageType> getPackageType(PackageTypeCodeType packageTypeCodeType,
                                         String packageTypeCodeValue) {
        PackageTypeCacheKey key = new PackageTypeCacheKey(packageTypeCodeType, packageTypeCodeValue);
        return cacheByPackageType.getValue(key);
    }


    /**
     * Cache Package Type by PackageType Code and Value
     */
    private CacheLoader<PackageTypeCacheKey, Optional<PackageType>> createCacheByPackageTypeCodeAndValue() {
        return new CacheLoader<PackageTypeCacheKey,  Optional<PackageType>>() {
            @Override
            @ParametersAreNonnullByDefault
            public Optional<PackageType> load(final PackageTypeCacheKey packageTypeCacheKey) throws Exception {
                if(packageTypeCacheKey.getPackageTypeCodeType() == null ||
                        Strings.isNullOrEmpty(packageTypeCacheKey.getPackageTypeCodeValue())) {
                    return Optional.empty();
                }
                PackageTypeQuery packageTypeQuery = PackageTypeQuery.builder()
                        .packageTypeCodetype(packageTypeCacheKey.getPackageTypeCodeType())
                        .packageTypeCodeValue(packageTypeCacheKey.getPackageTypeCodeValue())
                        .build();

                final MultivaluedHashMap<String, String> params = new MultivaluedHashMap<>(packageTypeQuery.toMap());
                List<PackageType> packageTypeList = networkClient.get(packageTypeServiceDefinition.getUri(), params, PACKAGE_TYPE_LIST_TYPE);
                return packageTypeList == null || packageTypeList.size() == 0 || packageTypeList.get(0) == null ? Optional.empty() : Optional.of(packageTypeList.get(0));
            }
        };
    }

}

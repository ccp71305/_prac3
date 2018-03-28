package com.inttra.mercury.booking.networkservices.referencedata;

import com.google.common.cache.CacheLoader;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.booking.externalwrapper.guice.annotation.ExternalCall;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PackageTypeCodeType;
import com.inttra.mercury.booking.networkservices.NetworkServiceClient;
import com.inttra.mercury.booking.networkservices.ServiceCache;
import com.inttra.mercury.booking.networkservices.referencedata.model.PackageType;
import com.inttra.mercury.booking.networkservices.referencedata.model.PackageTypeParam;
import com.inttra.mercury.config.ServiceDefinition;
import java.util.Optional;
import javax.ws.rs.core.MultivaluedHashMap;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Singleton
public class ReferenceDataService {

    private final String REFERENCE_DATA_SERVICE_KEY = "reference-data";
    private final NetworkServiceClient client;
    private final ServiceDefinition serviceDefinition;
    private final ServiceCache<PackageTypeParam, PackageType> packageTypeServiceCache;

    @Inject
    public ReferenceDataService(@Named(REFERENCE_DATA_SERVICE_KEY) final ServiceDefinition serviceDefinition,
        final NetworkServiceClient client) {
        this.client = client;
        this.serviceDefinition = serviceDefinition;
        this.packageTypeServiceCache =
            new ServiceCache<>(createCacheLoaderForPackageTypeCodeValueToNetworkPackageType());
    }

    @ExternalCall
    public Optional<PackageType> getPackageType(PackageTypeCodeType packageTypeCodeType,
                                                String packageTypeCodeValue) {
        PackageTypeParam packageTypeParam = PackageTypeParam.builder()
            .packageTypeCodeType(packageTypeCodeType)
            .packageTypeCodeValue(packageTypeCodeValue)
            .build();
        return packageTypeServiceCache.getValue(packageTypeParam);
    }

    private CacheLoader<PackageTypeParam, Optional<PackageType>>createCacheLoaderForPackageTypeCodeValueToNetworkPackageType() {
        final ReferenceDataService referenceDataService = this;
        return new CacheLoader<PackageTypeParam, Optional<PackageType>>() {
            @Override
            public Optional<PackageType> load(PackageTypeParam packageTypeParam) throws Exception {
                PackageTypeQuery packageTypeQuery = PackageTypeQuery.builder()
                        .packageTypeCodetype(packageTypeParam.getPackageTypeCodeType())
                        .packageTypeCodeValue(packageTypeParam.getPackageTypeCodeValue())
                        .build();
                return referenceDataService.getPackageType(packageTypeQuery);
            }
        };
    }

    @ExternalCall
    private Optional<PackageType> getPackageType(PackageTypeQuery packageTypeQuery) {
        final MultivaluedHashMap<String, String> params =
            new MultivaluedHashMap<>(packageTypeQuery.toMap());
        return Optional.ofNullable(client.get(serviceDefinition.getUri(), params, PackageType.class));
    }
}

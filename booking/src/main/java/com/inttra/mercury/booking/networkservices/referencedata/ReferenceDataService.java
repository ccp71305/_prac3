package com.inttra.mercury.booking.networkservices.referencedata;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.booking.externalwrapper.guice.annotation.ExternalCall;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PackageTypeCodeType;
import com.inttra.mercury.booking.networkservices.NetworkServiceClient;
import com.inttra.mercury.booking.networkservices.referencedata.model.PackageType;
import com.inttra.mercury.config.ServiceDefinition;
import java.util.Optional;
import javax.ws.rs.core.MultivaluedHashMap;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Singleton
public class ReferenceDataService {

    private final String REFERENCE_DATA_SERVICE_KEY = "reference-data";
    private final String PACKAGE_TYPPE = "packagetype";
    private final NetworkServiceClient client;
    private final ServiceDefinition serviceDefinition;

    @Inject
    public ReferenceDataService(@Named(REFERENCE_DATA_SERVICE_KEY) final ServiceDefinition serviceDefinition,
        final NetworkServiceClient client) {
        this.client = client;
        this.serviceDefinition = serviceDefinition;
    }

    @ExternalCall
    public Optional<PackageType> getPackageType(PackageTypeCodeType packageTypeCodeType,
                                                String packageTypeCodeValue) {
        PackageTypeQuery packageTypeQuery = PackageTypeQuery.builder()
            .packageTypeCodetype(packageTypeCodeType)
            .packageTypeCodeValue(packageTypeCodeValue)
            .build();
        final MultivaluedHashMap<String, String> params = new MultivaluedHashMap<>(packageTypeQuery.toMap());
        String serviceUrl = serviceDefinition.getUri() + "/" + PACKAGE_TYPPE;
        return Optional.ofNullable(client.get(serviceUrl, params, PackageType.class));
    }

}

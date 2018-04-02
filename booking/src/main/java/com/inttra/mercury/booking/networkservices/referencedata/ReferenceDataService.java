package com.inttra.mercury.booking.networkservices.referencedata;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.booking.externalwrapper.guice.annotation.ExternalCall;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PackageTypeCodeType;
import com.inttra.mercury.booking.networkservices.NetworkServiceClient;
import com.inttra.mercury.booking.networkservices.referencedata.model.ContainerType;
import com.inttra.mercury.booking.networkservices.referencedata.model.PackageType;
import com.inttra.mercury.config.ServiceDefinition;
import java.util.List;
import java.util.Optional;
import javax.ws.rs.core.GenericType;
import javax.ws.rs.core.MultivaluedHashMap;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Singleton
public class ReferenceDataService {

    private final String PACKAGETYPE_SERVICE_KEY = "reference-data-packagetype";
    private final String CONTAINERTYPE_SERVICE_KEY = "reference-data-containertype";
    private final NetworkServiceClient client;
    private final ServiceDefinition packageTypeDefinition;
    private final ServiceDefinition containerTypeDefinition;

    @Inject
    public ReferenceDataService(@Named(PACKAGETYPE_SERVICE_KEY) final ServiceDefinition packageTypeDefinition,
                                @Named(CONTAINERTYPE_SERVICE_KEY) final ServiceDefinition containerTypeDefinition,
                                final NetworkServiceClient client) {
        this.client = client;
        this.packageTypeDefinition = packageTypeDefinition;
        this.containerTypeDefinition = containerTypeDefinition;
    }

    @ExternalCall
    public Optional<PackageType> getPackageType(PackageTypeCodeType packageTypeCodeType,
                                                String packageTypeCodeValue) {
        PackageTypeQuery packageTypeQuery = PackageTypeQuery.builder()
            .packageTypeCodetype(packageTypeCodeType)
            .packageTypeCodeValue(packageTypeCodeValue)
            .build();
        final MultivaluedHashMap<String, String> params = new MultivaluedHashMap<>(packageTypeQuery.toMap());
        List<PackageType> packageTypeList = client.get(packageTypeDefinition.getUri(), params, new GenericType<List<PackageType>>(){});
        return packageTypeList.stream().findFirst();
    }

    @ExternalCall
    public Optional<ContainerType> getContainerGroupType(String typeCode){
        final MultivaluedHashMap<String, String> params = new MultivaluedHashMap<>();
        params.add("typeCode",typeCode);
        List<ContainerType> containerTypeList = client.get(containerTypeDefinition.getUri(),params,new GenericType<List<ContainerType>>(){});
        return containerTypeList.stream().findFirst();
    }

}

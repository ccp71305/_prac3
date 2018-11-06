package com.inttra.mercury.booking.networkservices.referencedata;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.booking.externalwrapper.guice.annotation.ExternalCall;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PackageTypeCodeType;
import com.inttra.mercury.booking.networkservices.NetworkServiceClient;
import com.inttra.mercury.booking.networkservices.referencedata.model.ContainerType;
import com.inttra.mercury.booking.networkservices.referencedata.model.PackageType;
import com.inttra.mercury.config.ServiceDefinition;

import java.util.ArrayList;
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
        Optional<List<PackageType>> packageTypeList = client.get(packageTypeDefinition.getUri(), params, new GenericType<List<PackageType>>(){});
        
        return packageTypeList.flatMap(ptl -> (ptl.isEmpty() || ptl.get(0) == null) ? Optional.empty() : Optional.of(ptl.get(0)));
    }

    @ExternalCall
    public Optional<ContainerType> getContainerGroupType(String typeCode){
        if(Strings.isNullOrEmpty(typeCode)) {
            return Optional.empty();
        }
        final MultivaluedHashMap<String, String> params = new MultivaluedHashMap<>();
        params.add("typeCode",typeCode);
        Optional<List<ContainerType>> containerTypeList = client.get(containerTypeDefinition.getUri(),params,new GenericType<List<ContainerType>>(){});
        return containerTypeList.flatMap(ctl -> (ctl.isEmpty() || ctl.get(0) == null) ? Optional.empty() : Optional.of(ctl.get(0)));
    }
    
    @ExternalCall
    public List<ContainerType> getContainersByTypeCategory(String... typeCategories) {
    	List<ContainerType> containerTypes = new ArrayList<ContainerType>();
    	for (String typeCategory : typeCategories) {
            final MultivaluedHashMap<String, String> params = new MultivaluedHashMap<>();
            params.add("typeCategory", typeCategory);
            Optional<List<ContainerType>> results = client.get(
            		containerTypeDefinition.getUri(), 
            		params, 
            		new GenericType<List<ContainerType>>(){});
            results.ifPresent(x -> containerTypes.addAll(x));
    	}
    	return containerTypes;
    }

}

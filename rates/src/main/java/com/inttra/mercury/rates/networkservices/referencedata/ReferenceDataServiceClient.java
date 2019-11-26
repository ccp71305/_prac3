package com.inttra.mercury.rates.networkservices.referencedata;

import com.google.inject.Inject;
import com.inttra.mercury.rates.networkservices.referencedata.containertype.ContainerTypeClient;
import com.inttra.mercury.rates.networkservices.referencedata.containertype.model.ContainerType;
import com.inttra.mercury.rates.networkservices.referencedata.packagetype.PackageTypeClient;
import com.inttra.mercury.rates.networkservices.referencedata.packagetype.model.PackageType;
import com.inttra.mercury.rates.networkservices.referencedata.packagetype.model.PackageTypeCodeType;

import java.util.List;
import java.util.Optional;
import java.util.Set;

public class ReferenceDataServiceClient implements ReferenceDataService {
    private final PackageTypeClient packageTypeClient;
    private final ContainerTypeClient containerTypeClient;

    @Inject
    public ReferenceDataServiceClient(ContainerTypeClient containerTypeClient,
                                      PackageTypeClient packageTypeClient) {
        this.packageTypeClient = packageTypeClient;
        this.containerTypeClient = containerTypeClient;
    }

    @Override
    public Optional<PackageType> getPackageType(PackageTypeCodeType packageTypeCodeType, String packageTypeCodeValue) {
        return packageTypeClient.getPackageType(packageTypeCodeType, packageTypeCodeValue);
    }

    @Override
    public Optional<ContainerType> getContainerGroupType(String typeCode) {
        return containerTypeClient.getContainerGroupType(typeCode);
    }

    @Override
    public List<ContainerType> getContainersByTypeCategory(Set<String> typeCategories) {
        return containerTypeClient.getContainersByTypeCategory(typeCategories);
    }

}


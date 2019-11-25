package com.inttra.mercury.rates.networkservices.referencedata;

import com.inttra.mercury.rates.networkservices.referencedata.model.ContainerType;
import com.inttra.mercury.rates.networkservices.referencedata.model.PackageType;
import com.inttra.mercury.rates.networkservices.referencedata.model.PackageTypeCodeType;

import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface ReferenceDataService {

    Optional<PackageType> getPackageType(PackageTypeCodeType packageTypeCodeType,
                                         String packageTypeCodeValue);

    Optional<ContainerType> getContainerGroupType(String typeCode);

    List<ContainerType> getContainersByTypeCategory(Set<String> typeCategories);

}
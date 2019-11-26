package com.inttra.mercury.rates.networkservices.referencedata;

import com.inttra.mercury.rates.networkservices.referencedata.containertype.model.ContainerType;
import com.inttra.mercury.rates.networkservices.referencedata.packagetype.model.PackageType;
import com.inttra.mercury.rates.networkservices.referencedata.packagetype.model.PackageTypeCodeType;

import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface ReferenceDataService {

    Optional<PackageType> getPackageType(PackageTypeCodeType packageTypeCodeType,
                                         String packageTypeCodeValue);

    Optional<ContainerType> getContainerGroupType(String typeCode);

    List<ContainerType> getContainersByTypeCategory(Set<String> typeCategories);

}
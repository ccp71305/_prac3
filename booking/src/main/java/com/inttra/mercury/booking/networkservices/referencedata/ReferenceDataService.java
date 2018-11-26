package com.inttra.mercury.booking.networkservices.referencedata;

import com.inttra.mercury.booking.model.INTTRACommon.Types.PackageTypeCodeType;
import com.inttra.mercury.booking.networkservices.referencedata.model.ContainerType;
import com.inttra.mercury.booking.networkservices.referencedata.model.PackageType;

import java.util.List;
import java.util.Optional;

public interface ReferenceDataService {

	Optional<PackageType> getPackageType(PackageTypeCodeType packageTypeCodeType,
                                                String packageTypeCodeValue);
    
    Optional<ContainerType> getContainerGroupType(String typeCode);
    
    List<ContainerType> getContainersByTypeCategory(String... typeCategories);
    
}

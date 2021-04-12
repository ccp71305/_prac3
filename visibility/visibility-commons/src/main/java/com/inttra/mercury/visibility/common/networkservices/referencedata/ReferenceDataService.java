package com.inttra.mercury.visibility.common.networkservices.referencedata;

import com.inttra.mercury.visibility.common.networkservices.referencedata.model.ContainerType;

import java.util.Optional;

public interface ReferenceDataService {

    Optional<ContainerType> getContainerGroupType(String typeCode);
    
}

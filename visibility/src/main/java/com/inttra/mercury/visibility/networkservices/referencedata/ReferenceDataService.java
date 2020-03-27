package com.inttra.mercury.visibility.networkservices.referencedata;

import com.inttra.mercury.visibility.networkservices.referencedata.model.ContainerType;

import java.util.Optional;

public interface ReferenceDataService {

    Optional<ContainerType> getContainerGroupType(String typeCode);
    
}

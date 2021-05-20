package com.inttra.mercury.visibility.common.networkservices.referencedata;

import com.google.inject.ImplementedBy;
import com.inttra.mercury.visibility.common.networkservices.referencedata.model.ContainerType;

import java.util.Optional;

@ImplementedBy(ContainerTypeServiceImpl.class)
public interface ContainerTypeService {
    Optional<ContainerType> getContainerGroupType(String typeCode);
}

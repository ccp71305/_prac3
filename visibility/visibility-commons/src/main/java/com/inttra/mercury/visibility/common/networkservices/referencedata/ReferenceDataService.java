package com.inttra.mercury.visibility.common.networkservices.referencedata;

import com.google.inject.ImplementedBy;
import com.inttra.mercury.visibility.common.networkservices.referencedata.model.ContainerType;

import java.util.Optional;

@ImplementedBy(ReferenceDataServiceImpl.class)
public interface ReferenceDataService {
    Optional<ContainerType> getContainerGroupType(String typeCode);
}

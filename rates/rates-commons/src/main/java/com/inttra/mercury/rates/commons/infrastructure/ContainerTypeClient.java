package com.inttra.mercury.rates.commons.infrastructure;

import com.inttra.mercury.rates.commons.infrastructure.external.containertype.ContainerType;

import java.util.Optional;

public interface ContainerTypeClient {

    Optional<ContainerType> getContainerType(String code);
}

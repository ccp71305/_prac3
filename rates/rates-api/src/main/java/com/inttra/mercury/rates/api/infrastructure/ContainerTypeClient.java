package com.inttra.mercury.rates.api.infrastructure;

import com.inttra.mercury.rates.api.infrastructure.external.ContainerType;

import java.util.Optional;

public interface ContainerTypeClient {

    Optional<ContainerType> getContainerType(String code);
}

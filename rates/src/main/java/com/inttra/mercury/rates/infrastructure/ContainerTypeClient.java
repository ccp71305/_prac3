package com.inttra.mercury.rates.infrastructure;

import com.inttra.mercury.rates.infrastructure.external.ContainerType;
import com.inttra.mercury.rates.infrastructure.external.NetworkParticipant;

import java.util.Optional;

public interface ContainerTypeClient {

    Optional<ContainerType> getContainerType(String code);
}

package com.inttra.mercury.rates.commons.infrastructure;

import com.inttra.mercury.rates.commons.infrastructure.external.containertype.ContainerType;
import com.inttra.mercury.rates.commons.infrastructure.external.containertype.ContainerTypeNotFoundException;

public interface ContainerTypeClient {

    ContainerType getContainerType(String code) throws ContainerTypeNotFoundException;
}

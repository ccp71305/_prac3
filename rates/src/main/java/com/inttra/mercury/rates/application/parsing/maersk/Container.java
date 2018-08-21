package com.inttra.mercury.rates.application.parsing.maersk;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
class Container {
    private final String containerType;
    private final String cost;
}

package com.inttra.mercury.rates.application.parsing.maersk;

import lombok.Builder;
import lombok.Value;

import java.util.List;

@Value
@Builder
class UnresolvedRate {
    private final UnresolvedRateKey key;
    private final String containerType;
    private final List<Charge> charges;
}

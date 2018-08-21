package com.inttra.mercury.rates.application.parsing.maersk;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
class Charge {
    private final String chargeCode;
    private final String rateBasis;
    private final String cost;
}

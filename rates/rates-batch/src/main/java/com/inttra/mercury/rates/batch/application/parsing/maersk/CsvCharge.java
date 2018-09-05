package com.inttra.mercury.rates.batch.application.parsing.maersk;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
class CsvCharge {
    private final String chargeCode;
    private final String rateBasis;
    private final CsvCost cost;
}

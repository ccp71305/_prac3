package com.inttra.mercury.rates.batch.application.parsing.maersk;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class CsvCost {
    private final String amount;
    private final String currency;
}

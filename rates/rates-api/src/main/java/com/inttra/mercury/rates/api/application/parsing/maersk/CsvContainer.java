package com.inttra.mercury.rates.api.application.parsing.maersk;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
class CsvContainer {
    private final String containerType;
    private final CsvCost cost;
    private final boolean isNonOperatingReefer;
}

package com.inttra.mercury.rates.batch.application.parsing.maersk;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
class CsvContainer {
    private final String containerType;
    private final String costAmount;
    private final boolean isNonOperatingReefer;
}

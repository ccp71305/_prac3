package com.inttra.mercury.rates.batch.application.parsing.maersk;

import lombok.Builder;
import lombok.Value;

import java.util.List;

@Value
@Builder
public class UnresolvedRate {
    private final UnresolvedRateKey key;
    private final String containerType;
    private final boolean isNonOperatingReefer;
    private final List<CsvCharge> charges;
}

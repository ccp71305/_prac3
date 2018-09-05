package com.inttra.mercury.rates.api.infrastructure.fxrates;

import lombok.Builder;
import lombok.Data;
import org.apache.commons.csv.CSVRecord;

@Data
@Builder
class FxRate {
    static final String CURRENCY_CODE = "Currency Code";
    static final String CURRENCY_NAME = "Currency Name";
    static final String UNITS_PER_USD = "Units per USD";
    static final String USD_PER_UNIT = "USD per Unit";

    private String currencyCode;
    private String currencyName;
    private double usdPerUnit;
    private double unitsPerUsd;

    static FxRate from(CSVRecord record) {
        return FxRate.builder()
                .currencyCode(record.get(CURRENCY_CODE))
                .currencyName(record.get(CURRENCY_NAME))
                .unitsPerUsd(Double.parseDouble(record.get(UNITS_PER_USD)))
                .usdPerUnit(Double.parseDouble(record.get(USD_PER_UNIT)))
                .build();
    }
}

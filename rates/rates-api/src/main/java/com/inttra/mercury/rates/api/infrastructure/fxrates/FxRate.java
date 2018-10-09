package com.inttra.mercury.rates.api.infrastructure.fxrates;

import com.fasterxml.jackson.annotation.JsonGetter;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.inttra.mercury.rates.commons.domain.model.Currency;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class FxRate {
    @JsonProperty("currencyCode")
    private final Currency currency;

    @JsonGetter("currencyName")
    public String currencyName() {
        return currency.getDescription();
    }

    private final double usdPerUnit;

    private final double unitsPerUsd;
}

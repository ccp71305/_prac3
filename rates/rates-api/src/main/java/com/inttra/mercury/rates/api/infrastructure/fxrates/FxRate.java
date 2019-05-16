package com.inttra.mercury.rates.api.infrastructure.fxrates;

import com.fasterxml.jackson.annotation.JsonGetter;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.inttra.mercury.rates.commons.domain.model.Currency;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class FxRate {
    @JsonProperty("currencyCode")
    private Currency currency;

    @JsonGetter("currencyName")
    public String currencyName() {
        return currency.getDescription();
    }

    private double usdPerUnit;

    private double unitsPerUsd;
}

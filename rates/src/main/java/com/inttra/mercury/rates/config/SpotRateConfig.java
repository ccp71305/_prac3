package com.inttra.mercury.rates.config;

import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.util.List;

@Data
public class SpotRateConfig {

    @Valid
    @NotNull
    private String spotRatesEnabled;

    @Valid
    @NotNull
    List<ExternalServiceDefinition> services;

    public boolean isSpotRatesEnabled(){
        return Boolean.parseBoolean(this.spotRatesEnabled);
    }
}

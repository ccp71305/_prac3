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
        try {
            return Boolean.parseBoolean(this.spotRatesEnabled);
        } catch (Exception ex){
            return  false;
        }
    }
}

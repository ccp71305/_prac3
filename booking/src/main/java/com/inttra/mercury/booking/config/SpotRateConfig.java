package com.inttra.mercury.booking.config;

import lombok.Data;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.Map;

@Data
public class SpotRateConfig {

    @Valid
    @NotNull
    private String spotRatesEnabled;

    @Valid
    @NotNull
    private Map<String, String> carrierScacWithIntegration;

    @Valid
    @NotNull
    private int connectTimeout;

    @Valid
    @NotNull
    private int readTimeout;

    @Valid
    @NotNull
    private Map<String, SpotRateCarrierConfig> integrationConfig;
    
    public boolean isSpotRatesEnabled(){
        try{
            return Boolean.valueOf(this.spotRatesEnabled);
        }catch (Exception ex){
            return  false;
        }
    }
}

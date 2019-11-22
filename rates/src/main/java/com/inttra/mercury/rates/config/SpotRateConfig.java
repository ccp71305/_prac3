package com.inttra.mercury.rates.contract.config;

import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.util.List;
import java.util.Map;

@Data
public class SpotRateConfig {

    @Valid
    @NotNull
    private String spotRatesEnabled;

    @Valid
    @NotNull
    private List<String> carrierCompanyIds;

    @Valid
    @NotNull
    private int connectTimeout;

    @Valid
    @NotNull
    private int readTimeout;

    @Valid
    @NotNull
    private Map<Integer, Map<String, String>> carrierConfig;

    public boolean isSpotRatesEnabled(){
        try{
            return Boolean.valueOf(this.spotRatesEnabled);
        }catch (Exception ex){
            return  false;
        }
    }
}

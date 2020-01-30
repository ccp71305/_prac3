package com.inttra.mercury.booking.config;

import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;

/**
 *
 */
@Data
public class SpotRateCarrierConfig {
    
    @Valid
    @NotNull
    private String spotRatesURL;
    
    @Valid
    @NotNull    
    private String containerTypesURL;
    
    @Valid
    @NotNull    
    private String authToken;
    
    @Valid
    @NotNull    
    private String termsAndConditionsUrl;
    
    @Valid
    @NotNull
    private String integration;
}

package com.inttra.mercury.booking.config;

import lombok.Data;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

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
}

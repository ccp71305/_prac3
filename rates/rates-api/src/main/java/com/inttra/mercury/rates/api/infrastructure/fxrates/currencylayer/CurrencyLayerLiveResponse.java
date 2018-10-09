package com.inttra.mercury.rates.api.infrastructure.fxrates.currencylayer;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Builder;
import lombok.Data;

import java.util.Map;

@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class CurrencyLayerLiveResponse {
    private Boolean success;
    private CurrencyLayerError error;

    private Long timestamp;
    private String source;
    private Map<String, Double> quotes;
}

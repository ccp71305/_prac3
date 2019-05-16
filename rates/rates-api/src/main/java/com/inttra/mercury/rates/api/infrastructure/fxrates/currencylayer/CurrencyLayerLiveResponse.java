package com.inttra.mercury.rates.api.infrastructure.fxrates.currencylayer;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class CurrencyLayerLiveResponse {
    private Boolean success;
    private CurrencyLayerError error;

    private Long timestamp;
    private String source;
    private Map<String, Double> quotes;
}

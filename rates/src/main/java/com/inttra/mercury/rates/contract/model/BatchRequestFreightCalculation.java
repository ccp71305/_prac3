package com.inttra.mercury.rates.contract.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class BatchRequestFreightCalculation {
    @JsonProperty("RequestFreightCalculation")
    private RequestFreightCalculation requestFreightCalculation;
}


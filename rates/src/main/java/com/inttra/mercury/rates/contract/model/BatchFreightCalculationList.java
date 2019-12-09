package com.inttra.mercury.rates.contract.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class BatchFreightCalculationList {
    @JsonProperty("FreightCalculationList")
    private FreightCalculationList freightCalculationList;
}

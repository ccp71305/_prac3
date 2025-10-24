package com.inttra.mercury.oceanschedules.process.common.model.external.wisetech;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

/**
 * Voyage information including vessel, operator and service details
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@Data
public class Voyage {
    @JsonProperty("Code")
    private String code;
    
    @JsonProperty("Vessel")
    private Vessel vessel;
    
    @JsonProperty("TradeLane")
    private TradeLane tradeLane;
    
    @JsonProperty("Operator")
    private Operator operator;
}

package com.inttra.mercury.oceanschedules.process.common.model.external.wisetech;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

/**
 * Trade lane information containing code and name
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@Data
public class TradeLane {
    @JsonProperty("Code")
    private String code;
    
    @JsonProperty("Name")
    private String name;
}

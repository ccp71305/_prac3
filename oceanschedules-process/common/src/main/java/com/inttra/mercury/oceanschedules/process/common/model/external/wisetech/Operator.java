package com.inttra.mercury.oceanschedules.process.common.model.external.wisetech;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

/**
 * Operator information containing code and name
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@Data
public class Operator {
    @JsonProperty("Code")
    private String code;
    
    @JsonProperty("Name")
    private String name;
}

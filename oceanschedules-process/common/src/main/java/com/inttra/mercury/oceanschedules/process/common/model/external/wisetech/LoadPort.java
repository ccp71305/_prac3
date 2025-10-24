package com.inttra.mercury.oceanschedules.process.common.model.external.wisetech;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

/**
 * Load port information with UN/LOCODE and port name
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@Data
public class LoadPort {
    @JsonProperty("Unloco")
    private String unloco;
    
    @JsonProperty("Name")
    private String name;
}

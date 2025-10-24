package com.inttra.mercury.oceanschedules.process.common.model.external.wisetech;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

/**
 * Vessel information including IMO number, call sign and vessel name
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@Data
public class Vessel {
    @JsonProperty("ImoNumber")
    private String imoNumber;
    
    @JsonProperty("CallSign")
    private String callSign;
    
    @JsonProperty("VesselName")
    private String vesselName;
}

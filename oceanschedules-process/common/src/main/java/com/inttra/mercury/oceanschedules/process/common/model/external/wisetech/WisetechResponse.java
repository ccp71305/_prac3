package com.inttra.mercury.oceanschedules.process.common.model.external.wisetech;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

/**
 * Wisetech Schedule Response containing carrier schedules with legs and cutoff information
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@Data
public class WisetechResponse {
    @JsonProperty("Carrier")
    private Carrier carrier;
    
    @JsonProperty("Legs")
    private List<Leg> legs;
    
    @JsonProperty("TransitTime")
    private Integer transitTime;
    
    @JsonProperty("CtoCutOff")
    private String ctoCutOff;
    
    @JsonProperty("DocCutOff")
    private String docCutOff;
    
    @JsonProperty("VgmCutOff")
    private String vgmCutOff;
    
    @JsonProperty("CfsCutOff")
    private String cfsCutOff;
    
    @JsonProperty("HazCutOff")
    private String hazCutOff;
    
    @JsonProperty("ReeferCutOff")
    private String reeferCutOff;
    
    @JsonProperty("CtoAvailable")
    private String ctoAvailable;
}

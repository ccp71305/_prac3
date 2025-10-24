package com.inttra.mercury.oceanschedules.process.common.model.external.wisetech;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

/**
 * Leg information representing a voyage segment from load port to discharge port
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@Data
public class Leg {
    @JsonProperty("Voyage")
    private Voyage voyage;
    
    @JsonProperty("LoadPort")
    private LoadPort loadPort;
    
    @JsonProperty("Etd")
    private String etd;
    
    @JsonProperty("DischargePort")
    private DischargePort dischargePort;
    
    @JsonProperty("Eta")
    private String eta;
    
    @JsonProperty("LegType")
    private String legType;
    
    @JsonProperty("DepartureReference")
    private String departureReference;
    
    @JsonProperty("DepartureReferenceProvider")
    private String departureReferenceProvider;
    
    @JsonProperty("Co2eKgPerTeu")
    private String co2eKgPerTeu;
    
    @JsonProperty("Co2eKgPerTonne")
    private String co2eKgPerTonne;
}

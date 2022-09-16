package com.inttra.mercury.oceanschedules.collector.client.external.maersk.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class Vessel {
    @JsonProperty("vesselIMONumber")
    private String vesselImoNumber;
    private String carrierVesselCode;
    private String vesselName;
}

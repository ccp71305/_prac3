package com.inttra.mercury.oceanschedules.client.external.evergreen.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
public class Transport {
    @JsonProperty("modeOfTransport")
    private String modeOfTransport;
    @JsonProperty("servicePartners")
    private ServicePartners servicePartners;
    @JsonProperty("vessel")
    private Vessel vessel;
}

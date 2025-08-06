package com.inttra.mercury.oceanschedules.process.common.model.external.evergreen;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
public class Transport {
    @JsonProperty("modeOfTransport")
    private String modeOfTransport;
    @JsonProperty("servicePartners")
    private List<ServicePartners> servicePartners;
    @JsonProperty("vessel")
    private Vessel vessel;
}

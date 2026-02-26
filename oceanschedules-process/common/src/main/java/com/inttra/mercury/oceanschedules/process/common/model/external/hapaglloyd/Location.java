package com.inttra.mercury.oceanschedules.process.common.model.external.hapaglloyd;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class Location {
    private String locationName;
    @JsonProperty("UNLocationCode")
    private String UNLocationCode;
    private Facility facility;
    private Address address;
}

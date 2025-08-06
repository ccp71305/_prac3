package com.inttra.mercury.oceanschedules.process.common.model.external.evergreen;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
public class Departure {
    @JsonProperty("facilityTypeCode")
    private String facilityTypeCode;
    @JsonProperty("location")
    private Location location;
    @JsonProperty("dateTime")
    private String dateTime;
}

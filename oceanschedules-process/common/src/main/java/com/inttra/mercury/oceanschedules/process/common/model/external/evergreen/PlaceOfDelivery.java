package com.inttra.mercury.oceanschedules.process.common.model.external.evergreen;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
public class PlaceOfDelivery {
    @JsonProperty("facilityTypeCode")
    private String facilityTypeCode;
    @JsonProperty("location")
    private HeaderLocation location;
    @JsonProperty("dateTime")
    private String dateTime;
}

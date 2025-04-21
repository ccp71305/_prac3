package com.inttra.mercury.oceanschedules.client.external.evergreen.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
public class PlaceOfDelivery {
    @JsonProperty("placeofdeliveryDate")
    private String placeofdeliveryDate;
    @JsonProperty("placeofdeliveryLoc")
    private String placeofdeliveryLoc;
    @JsonProperty("placeofdeliveryType")
    private String placeofdeliveryType;
}

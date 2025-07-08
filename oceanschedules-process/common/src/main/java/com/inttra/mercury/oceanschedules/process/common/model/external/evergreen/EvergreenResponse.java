package com.inttra.mercury.oceanschedules.process.common.model.external.evergreen;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
public class EvergreenResponse {
    @JsonProperty("placeOfReceipt")
    private PlaceOfReceipt placeOfReceipt;
    @JsonProperty("placeOfDelivery")
    private PlaceOfDelivery placeOfDelivery;
    @JsonProperty("cutOffTimes")
    private List<CutOffTime> cutOffTimes;
    @JsonProperty("transitTime")
    private String transitTime;
    @JsonProperty("legs")
    private List<Leg> legs;
}

package com.inttra.mercury.oceanschedules.client.external.hapagLloyd.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class HapagLloydResponse {
    private PlaceOfReceipt placeOfReceipt;
    private PlaceOfDelivery placeOfDelivery;
    private Integer transitTime;
    private List<CutOffTime> CutOffTimes;
    private List<Leg> legs;
}
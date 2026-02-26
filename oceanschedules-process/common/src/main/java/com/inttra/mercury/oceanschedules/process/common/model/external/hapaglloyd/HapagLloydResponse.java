package com.inttra.mercury.oceanschedules.process.common.model.external.hapaglloyd;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class HapagLloydResponse {
    private PlaceOfReceipt placeOfReceipt;
    private PlaceOfDelivery placeOfDelivery;
    private Integer transitTime;
    private List<CutOffTime> cutOffTimes;
    private List<Leg> legs;
    private String receiptTypeAtOrigin;
    private String deliveryTypeAtDestination;
    private Integer solutionNumber;
}
package com.inttra.mercury.oceanschedules.collector.client.external.maersk.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class Transport {
    private Vessel vessel;
    private String transportMode;
    private String carrierTradeLaneName;
    private String carrierDepartureVoyageNumber;
    private String inducementLinkFlag;
    private String carrierServiceCode;
    private String carrierServiceName;
    private String linkDirection;
    private String carrierCode;
    private String routingType;
}

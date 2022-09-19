package com.inttra.mercury.oceanschedules.collector.client.external.maersk.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class OceanProduct {
    private String vesselOperatorCarrierCode;
    private String carrierProductId;
    private String carrierProductSequenceId;
    private String productValidFromDate;
    private String productValidToDate;
    private String numberOfProductLinks;
    private List<TransportSchedule> transportSchedules;
}

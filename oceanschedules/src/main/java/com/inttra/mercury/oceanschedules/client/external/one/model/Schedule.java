package com.inttra.mercury.oceanschedules.client.external.one.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class Schedule {
    private String scac;
    private String carrierName;
    private String serviceCode;
    private String serviceName;
    private String terminalCutoff;
    private String terminalCutoffDay;
    private String docCutoff;
    private String docCutoffDay;
    private String vgmCutoff;
    private String vgmCutoffDay;
    private String vesselName;
    private String voyageNumber;
    private String imoNumber;
    private String originUnloc;
    private List<String> originGeo;
    private String originTerminal;
    private String originDepartureDateEstimated;
    private String originDepartureDateActual;
    private String destinationUnloc;
    private List<String> destinationGeo;
    private String destinationTerminal;
    private String destinationArrivalDateEstimated;
    private String destinationArrivalDateActual;
    private Integer transitDurationHrsUtc;
    private List<Leg> legs;

}

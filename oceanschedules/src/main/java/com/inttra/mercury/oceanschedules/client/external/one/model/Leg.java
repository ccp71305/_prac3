package com.inttra.mercury.oceanschedules.client.external.one.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class Leg {
    private int sequence;
    private String serviceCode;
    private String serviceName;
    private String transportType;
    private String transportName;
    private String conveyanceNumber;
    private String transportID;
    private String departureUnloc;
    private List<String> departureGeo;
    private String departureTerminal;
    private String departureDateEstimated;
    private String departureDateActual;
    private String arrivalUnloc;
    private List<String> arrivalGeo;
    private String arrivalTerminal;
    private String arrivalDateEstimated;
    private String arrivalDateActual;
    private Integer transitDurationHrsUtc;
    private Boolean transshipmentIndicator;
}

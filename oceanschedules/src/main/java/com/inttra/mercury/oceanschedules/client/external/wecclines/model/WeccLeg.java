package com.inttra.mercury.oceanschedules.client.external.wecclines.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class WeccLeg {
    private Integer sequence;           // sequence counter starting from 1
    private String serviceName;         // Service name
    private String transportType;       // Vessel, truck, rail, etc.
    private String transportName;       // Vessel name
    private String conveyanceNumber;    // Voyage Number
    private String transportID;         // Lloyds number (aka IMO code)
    private String departureUnloc;
    private String departureTerminal;
    private String departureDate;
    private String arrivalUnloc;
    private String arrivalTerminal;
    private String arrivalDate;
    private Integer transitDuration;    // in days
    private Boolean transshipmentIndicator;
}

package com.inttra.mercury.oceanschedules.process.common.model.external.marfret;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class MarfretLeg {
    private Integer sequence;           // sequence counter starting from 1
    private String serviceName;         // Service name
    private String transportType;       // Vessel, truck, rail, etc.
    private String transportName;       // Vessel name
    private String conveyanceNumber;    // Voyage Number
    private String transportID;         // Lloyds number (aka IMO code)
    private String departureUnloc;
    private String departureCityName;
    private String departureSubdivision;
    private String departureCountry;
    private String departureTerminal;
    private String departureDate;
    private String arrivalUnloc;
    private String arrivalCityName;
    private String arrivalSubdivision;
    private String arrivalCountry;
    private String arrivalTerminal;
    private String arrivalDate;
    private String transitDuration;
    private Boolean transshipmentIndicator;
}

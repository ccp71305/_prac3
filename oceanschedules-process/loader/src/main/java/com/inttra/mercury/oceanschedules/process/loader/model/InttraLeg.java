package com.inttra.mercury.oceanschedules.process.loader.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * INTTRA's Representation of a Leg - indirect movement of a container within an Inttra Schedule
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InttraLeg implements Serializable {
    private Integer sequence;           // sequence counter starting from 1
    private String transportID;         // Lloyds number (aka IMO code)
    private String serviceName;         // Service name
    private String transportType;       // Vessel, truck, rail, etc.
    private String transportName;       // Vessel name
    private String conveyanceNumber;    // Voyage Number
    private String departureUnloc;
    private Integer departureLocationId;
    private String departurePortType;
    private String departureCityName;
    private String departureCountry;
    private String departureSubdivision;
    private String departureTerminal;
    private String departureDepartureDate;
    private Boolean departureDepartureDateActual;
    private String departureArrivalDate;
    private Boolean departureArrivalDateActual;
    private String arrivalUnloc;
    private Integer arrivalLocationId;
    private String arrivalPortType;
    private String arrivalCityName;
    private String arrivalCountry;
    private String arrivalSubdivision;
    private String arrivalTerminal;
    private String arrivalArrivalDate;
    private Boolean arrivalArrivalDateActual;
    private String arrivalDepartureDate;
    private Boolean arrivalDepartureDateActual;
    private Boolean transshipmentIndicator;
    private Integer transitDuration;    // in days
}

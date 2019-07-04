package com.inttra.mercury.oceanschedules.rto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.ZonedDateTime;

/**
 * rest contract object supporting legs of a carrier schedule
 *
 */
@Data
@EqualsAndHashCode
public class TransportLeg {

    private Integer sequence;           // sequence counter starting from 1
    private String transportID;         // Lloyds number (aka IMO code)
    private String serviceName;         // Service name
    private String transportType;       // Vessel, truck, rail, etc.
    private String transportName;       // Vessel name
    private String conveyanceNumber;    // Voyage Number
    private String departureUnloc;
    private String departureCityName;
    private String departureCountry;
    private String departureSubdivision;
    private String departureTerminal;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private ZonedDateTime departureDate;
    private String arrivalUnloc;
    private String arrivalCityName;
    private String arrivalCountry;
    private String arrivalSubdivision;
    private String arrivalTerminal;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private ZonedDateTime arrivalDate;
    private Boolean transshipmentIndicator;
    private Integer transitDuration; //in days

}

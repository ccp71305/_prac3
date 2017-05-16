package com.inttra.mercury.oceanschedules.rto;

import lombok.Data;

import java.time.ZonedDateTime;

/**
 * rest contract object supporting legs of a carrier schedule
 *
 */
@Data
public class TransportLeg {

    private int sequence;
    private String transportId;
    private String serviceName;
    private String transportType;
    private String transportName;
    private String conveyanceNumber;
    private String departureUnloc;
    private String departureCityname;
    private String departureCountry;
    private String departureSubdivision;
    private String departureTerminal;
    private ZonedDateTime departureDate;
    private String arrivalUnloc;
    private String arrivalCityname;
    private String arrivalCountry;
    private String arrivalSubdivision;
    private String arrivalTerminal;
    private ZonedDateTime arrivalDate;
    private String transshipmentIndicator;
    private int transitDuration; //in days

}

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
    private String serviceName;
    private String transportType;
    private String transportName;
    private String conveyanceNumber;
    private String departureUnloc;
    private String departureCityname;
    private String departureCountry;
    private String departureTerminal;
    private ZonedDateTime departureDate;
    private String arrivalUnloc;
    private String arrivalCityname;
    private String arrivalCountry;
    private String arrivalTerminal;
    private ZonedDateTime arrivalDate;
    private int transitDuration; //in days

}

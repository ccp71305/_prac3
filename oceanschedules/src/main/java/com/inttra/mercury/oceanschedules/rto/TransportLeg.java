package com.inttra.mercury.oceanschedules.rto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.ZonedDateTime;
import lombok.EqualsAndHashCode;

/**
 * rest contract object supporting legs of a carrier schedule
 *
 */
@Data
@EqualsAndHashCode
public class TransportLeg {

    private Integer sequence;
    private String transportID;
    private String serviceName;
    private String transportType;
    private String transportName;
    private String conveyanceNumber;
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

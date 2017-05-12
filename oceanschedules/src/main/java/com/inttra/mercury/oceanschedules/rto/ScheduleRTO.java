package com.inttra.mercury.oceanschedules.rto;

import lombok.Data;

import java.time.ZonedDateTime;
import java.util.List;

/**
 * rest contract object supporting the schedule resource
 *
 */
@Data
public class ScheduleRTO {

    private String scac;
    private String carrierName;
    private String serviceName;
    private String vesselName;
    private String voyageNumber;
    private String imoNumber;
    private String originUnloc;
    private String originCountry;
    private String originCityname;
    private String originSubdivision;
    private String originTerminal;
    private String destinationUnloc;
    private String destinationCountry;
    private String destinationSubdivision;
    private String destinationCityname;
    private String destinationTerminal;
    private ZonedDateTime originDepartureDate;
    private ZonedDateTime destinationArrivalDate;
    private ZonedDateTime terminalCutoff;
    private ZonedDateTime bkCutoff;
    private ZonedDateTime siCutoff;
    private ZonedDateTime hazBkCutoff;
    private ZonedDateTime vgmCutoff;
    private ZonedDateTime reeferCutoff;
    private int totalDuration; //in days
    private List<TransportLeg> legs;

}

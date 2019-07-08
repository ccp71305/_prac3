package com.inttra.mercury.oceanschedules.rto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.ZonedDateTime;
import java.util.List;

/**
 * rest contract object supporting the schedule resource
 * TODO: Remove this class or update with LocalDateTime (and all associated mappings)
 */
@Data
public class Schedule {
    private String scac;
    private String carrierName;
    private String serviceName;
    private String vesselName;
    private String voyageNumber;
    private String imoNumber;
    private String originUnloc;
    private String originCountry;
    private String originCityName;
    private String originSubdivision;
    private String originTerminal;
    private String destinationUnloc;
    private String destinationCountry;
    private String destinationSubdivision;
    private String destinationCityName;
    private String destinationTerminal;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private ZonedDateTime originDepartureDate;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private ZonedDateTime destinationArrivalDate;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private ZonedDateTime estimatedTerminalCutoff;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private ZonedDateTime terminalCutoff;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private ZonedDateTime bkCutoff;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private ZonedDateTime siCutoff;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private ZonedDateTime hazBkCutoff;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private ZonedDateTime vgmCutoff;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private ZonedDateTime reeferCutoff;
    private Integer totalDuration; //in days
    private String scheduleType;
    private List<TransportLeg> legs;
}

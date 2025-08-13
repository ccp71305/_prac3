package com.inttra.mercury.oceanschedules.process.loader.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * INTTRA's representation for a Ocean Schedule
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class InttraSchedule implements Serializable {
    private String scac;
    private Integer carrierId;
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
    private String originDepartureDate;
    private String destinationArrivalDate;
    private String estimatedTerminalCutoff;
    private String terminalCutoff;
    private String bkCutoff;
    private String siCutoff;
    private String hazBkCutoff;
    private String vgmCutoff;
    private String reeferCutoff;
    private Integer totalDuration; //in days
    private String scheduleType;
    private Boolean allowsRORO;
    private Boolean allowsBreakbulk;

    private List<InttraLeg> legs;
    private String scheduleSource;
    private String createdDate;
    private String shortenedScheduleId;
    private String hashString;

    //Additional EDI fields

    private Integer networkParticipantId;
    private String actionType;
    private Integer originLocationId;
    private String originPortType;
    private Integer destinationLocationId;
    private String destinationPortType;
    private Boolean originDepartureDateActual;
    private String originArrivalDate;
    private Boolean originArrivalDateActual;
    private Boolean destinationArrivalDateActual;
    private String destinationDepartureDate;
    private Boolean destinationDepartureDateActual;
    private String vesselOwner;
    private String alternateVoyageNumber;
    private String interchangeTimestamp;
    private String conveyanceReferenceNumber;

}

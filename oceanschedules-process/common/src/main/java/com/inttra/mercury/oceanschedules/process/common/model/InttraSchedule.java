package com.inttra.mercury.oceanschedules.process.common.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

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
public class InttraSchedule {
    private String scac;
    private String carrierName;
    private Integer carrierId;
    private Integer networkParticipantId;
    private ActionType actionType;
    private String serviceName;
    private String vesselName;
    private String voyageNumber;
    private String imoNumber;
    private String originUnloc;
    private Integer originLocationId;
    private PortType originPortType;
    private PortType loadPortType;
    private String originCountry;
    private String originCityName;
    private String originSubdivision;
    private String originTerminal;
    private String destinationUnloc;
    private Integer destinationLocationId;
    private PortType destinationPortType;

    private String destinationCountry;
    private String destinationSubdivision;
    private String destinationCityName;
    private String destinationTerminal;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime originDepartureDate;
    private Boolean originDepartureDateActual;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime originArrivalDate;
    private Boolean originArrivalDateActual;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime destinationArrivalDate;
    private Boolean destinationArrivalDateActual;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime destinationDepartureDate;
    private Boolean destinationDepartureDateActual;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime estimatedTerminalCutoff;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime terminalCutoff;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime bkCutoff;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime siCutoff;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime hazBkCutoff;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime vgmCutoff;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime reeferCutoff;
    private Integer totalDuration; //in days
    private String scheduleType;
    private Boolean allowsRORO;
    private Boolean allowsBreakbulk;
    private List<InttraLeg> legs;
    private String scheduleSource;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdDate;
    private Long shortenedScheduleId;
    private String hashString;
    private String vesselOwner;
    private String alternateVoyageNumber;
    private String interchangeTimestamp;
    private String conveyanceReferenceNumber;



}

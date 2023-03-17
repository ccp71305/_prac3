package com.inttra.mercury.oceanschedules.process.loader.model;

import com.fasterxml.jackson.annotation.JsonFormat;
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
public class InttraSchedule implements Serializable {
    private String shortenedScheduleId;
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
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime originDepartureDate;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime destinationArrivalDate;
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
    private List<InttraLeg> legs;

}

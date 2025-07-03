package com.inttra.mercury.oceanschedules.process.common.model;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;


/**
 * Holds a modified version of Port Pair Schedule Object POJO
 * Uses strings instead of String objects
 */
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class SparkPortPairSchedule implements Serializable {
    private Long shortenedScheduleId;
    private String hashString;
    private String interchangeTimestamp;
    private String actionType;
    private String documentTimestamp;
    private String scacCode;
    private Integer networkParticipantId;
    private Integer carrierId;
    private String companyName;
    private String conveyanceReferenceNumber;
    private String vesselOwner;
    private String lloydsNumber;
    private String vesselName;
    private String voyageNumber;
    private String alternateVoyageNumber;
    private String serviceName;
    private String loadPortType;
    private String loadPortUnLocCode;
    private Integer loadPortLocationId;
    private String loadPortName;
    private String loadPortDepartureDate;
    private Boolean loadPortActualDepartureIndicator;
    private String loadPortArrivalDate;
    private Boolean loadPortActualArrivalIndicator;
    private String destinationPortType;
    private String destinationPortUnLocCode;
    private Integer destinationPortLocationId;
    private String destinationPortName;
    private String destinationPortDepartureDate;
    private Boolean destinationPortActualDepartureIndicator;
    private String destinationPortArrivalDate;
    private Boolean destinationPortActualArrivalIndicator;
    private Boolean validLloydsNumber;
    private Boolean allowsRORO;
    private Boolean allowsBreakbulk;
    private String createdDate;
}


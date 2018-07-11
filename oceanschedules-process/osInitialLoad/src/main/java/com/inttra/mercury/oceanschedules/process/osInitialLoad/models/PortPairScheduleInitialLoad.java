package com.inttra.mercury.oceanschedules.process.osInitialLoad.models;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PortPairScheduleInitialLoad implements Serializable {
    private Long shortenedScheduleId;
    private String hashString;
    private String interchangeTimestamp;
    private String actionType;
    private String documentTimestamp;
    private String scacCode;
    private Integer networkParticipantId;
    private Integer carrierId;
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
}


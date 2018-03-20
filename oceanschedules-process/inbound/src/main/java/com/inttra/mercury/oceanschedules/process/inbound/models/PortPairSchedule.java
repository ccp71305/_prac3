package com.inttra.mercury.oceanschedules.process.inbound.models;

import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Holds a Port Pair Schedule Object POJO
 */
@Data
@NoArgsConstructor
public class PortPairSchedule implements Serializable {
    private Integer scheduleId;
    private Integer shortenedScheduleId;
    private LocalDateTime interchangeTimestamp;
    private String actionType;
    private LocalDateTime documentTimestamp;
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
    private LocalDateTime loadPortDepartureDate;
    private Boolean loadPortActualDepartureIndicator;
    private LocalDateTime loadPortArrivalDate;
    private Boolean loadPortActualArrivalIndicator;
    private String destinationPortType;
    private String destinationPortUnLocCode;
    private Integer destinationPortLocationId;
    private String destinationPortName;
    private LocalDateTime destinationPortDepartureDate;
    private Boolean destinationPortActualDepartureIndicator;
    private LocalDateTime destinationPortArrivalDate;
    private Boolean destinationPortActualArrivalIndicator;
}

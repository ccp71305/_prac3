package com.inttra.mercury.oceanschedules.process.staging.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateTimeSerializer;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Holds a Port Pair Schedule Object POJO
 */
@Setter
@Getter
@NoArgsConstructor
public class PortPairSchedule implements Serializable {
    private Integer scheduleId;
    private Integer shortenedScheduleId;
    @JsonSerialize(using = LocalDateTimeSerializer.class)
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime interchangeTimestamp;
    private String actionType;
    @JsonSerialize(using = LocalDateTimeSerializer.class)
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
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
    @JsonSerialize(using = LocalDateTimeSerializer.class)
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime loadPortDepartureDate;
    private Boolean loadPortActualDepartureIndicator;
    @JsonSerialize(using = LocalDateTimeSerializer.class)
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime loadPortArrivalDate;
    private Boolean loadPortActualArrivalIndicator;
    private String destinationPortType;
    private String destinationPortUnLocCode;
    private Integer destinationPortLocationId;
    private String destinationPortName;
    @JsonSerialize(using = LocalDateTimeSerializer.class)
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime destinationPortDepartureDate;
    private Boolean destinationPortActualDepartureIndicator;
    @JsonSerialize(using = LocalDateTimeSerializer.class)
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime destinationPortArrivalDate;
    private Boolean destinationPortActualArrivalIndicator;
}

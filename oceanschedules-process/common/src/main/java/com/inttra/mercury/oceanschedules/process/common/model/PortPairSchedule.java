package com.inttra.mercury.oceanschedules.process.common.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateTimeSerializer;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Holds a Port Pair Schedule Object POJO
 */
@Data
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class PortPairSchedule implements Serializable {
    private Long shortenedScheduleId;
    private String hashString;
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
    private Boolean validLloydsNumber;
    private Boolean allowsRORO;
    private Boolean allowsBreakbulk;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdDate;
    /**
     * @return String with a shortened list of fields identifying this por-pair
     */
    public String errorString() {
        StringBuilder sb = new StringBuilder();
        sb.append("[scacCode=");
        sb.append(getScacCode());
        sb.append(", conveyanceReferenceNumber=");
        sb.append(getConveyanceReferenceNumber());
        sb.append(", vesselName=");
        sb.append(getVesselName());
        sb.append(", voyageNumber=");
        sb.append(getVoyageNumber());
        sb.append(", loadPortUnLocCode=");
        sb.append(getLoadPortUnLocCode());
        sb.append(", loadPortDepartureDate=");
        sb.append(getLoadPortDepartureDate());
        sb.append(", destinationPortUnLocCode=");
        sb.append(getDestinationPortUnLocCode());
        sb.append(", destinationPortArrivalDate=");
        sb.append(getDestinationPortArrivalDate());
        sb.append("]");
        return sb.toString();
    }
}

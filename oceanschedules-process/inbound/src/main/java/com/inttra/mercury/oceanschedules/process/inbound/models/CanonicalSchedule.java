package com.inttra.mercury.oceanschedules.process.inbound.models;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Holds a Canonical Schedule Object POJO
 */
@Data
@NoArgsConstructor
public class CanonicalSchedule implements Serializable {
    @JsonFormat(pattern = "yyMMddHHmm")
    private LocalDateTime interchangeTimestamp;
    private String actionType;
    private DocumentDate documentDate;
    private LocalDateTime documentTimestamp;
    private String scacCode;
    private Integer networkParticipantId;
    private Integer carrierId;
    private String conveyanceReferenceNumber;
    private String vesselOwner;
    private String lloydsNumber;
    private String vesselName;
    private List<VoyageNumbers> voyageNumbers;
    private String voyageNumber;
    private String alternateVoyageNumber;
    private String serviceName;
    private List<Port> ports;
}



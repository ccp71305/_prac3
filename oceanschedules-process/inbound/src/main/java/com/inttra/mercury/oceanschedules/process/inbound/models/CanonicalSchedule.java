package com.inttra.mercury.oceanschedules.process.inbound.models;

import com.google.common.base.Strings;
import com.inttra.mercury.oceanschedules.process.inbound.util.DateResolver;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Holds a Canonical Schedule Object POJO
 */
@Getter
@Setter
@NoArgsConstructor
public class CanonicalSchedule implements Serializable {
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
    private List<Port> ports;

    public void setInterchangeTimestamp(String input) {
        if (!Strings.isNullOrEmpty(input)) {
            this.interchangeTimestamp = LocalDateTime.parse(input, DateTimeFormatter.ofPattern(DateResolver.INTERCHANGE_DATE_TIME_PATTERN.getAttribute()));
        } else {
            this.interchangeTimestamp = null;
        }
    }
}



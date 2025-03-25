package com.inttra.mercury.oceanschedules.process.inbound.models;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Holds a Canonical Schedule Object POJO
 */
@Getter
@Setter
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class CanonicalSchedule implements Serializable {

    private String interchangeId;
    private LocalDateTime interchangeTimestamp;
    private String actionType;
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
    private Boolean validLloydsNumber;
    private List<CanonicalPort> ports;
    private List<String> errors = new ArrayList<>();
    private Boolean allowsRORO;
    private Boolean allowsBreakbulk;

    public void addError(String error) {
        errors.add(error);
    }
}

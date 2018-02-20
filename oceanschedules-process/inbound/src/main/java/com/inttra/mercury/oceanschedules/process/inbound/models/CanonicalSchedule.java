package com.inttra.mercury.oceanschedules.process.inbound.models;


import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * Holds a Canonical Schedule Object POJO
 */
@Data
@NoArgsConstructor
public class CanonicalSchedule implements Serializable {
    private String interchangeTimestamp;
    private String actionType;
    private String scacCode;
    private String networkParticipantId;
    private String carrierId;
    private String conveyanceReferenceNumber;
    private String vesselOwner;
    private String lloydsNumber;
    private String vesselName;
    private String voyageNumber;
    private String serviceName;
    private List<Port> ports;
}



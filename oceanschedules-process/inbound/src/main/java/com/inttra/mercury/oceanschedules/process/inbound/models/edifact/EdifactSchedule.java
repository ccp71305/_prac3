package com.inttra.mercury.oceanschedules.process.inbound.models.edifact;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;
import java.util.List;

/*
 * This class represents an EDIFACT implmentation of a schedule (IFTSAI message)
 */
@Getter
@Setter
@NoArgsConstructor
public class EdifactSchedule implements Serializable {
    private String interchangeTimestamp;
    private String actionType;
    private EdifactDate documentDate;
    private String scacCode;
    private String conveyanceReferenceNumber;
    private String transportStageId;
    private String transportModeId;
    private String vesselOwner;
    private String lloydsNumber;
    private String vesselName;
    private String vesselCountryOfOrigin;
    private List<EdifactVoyage> voyageNumbers;
    private List<String> serviceName;
    private List<EdifactPort> ports;

}

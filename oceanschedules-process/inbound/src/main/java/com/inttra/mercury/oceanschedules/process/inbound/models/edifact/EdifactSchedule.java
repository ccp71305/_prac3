package com.inttra.mercury.oceanschedules.process.inbound.models.edifact;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/*
 * This class represents an EDIFACT implmentation of a schedule (IFTSAI message)
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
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
    private List<EdifactVoyageType> voyageNumbers;
    private List<String> serviceName;
    private List<EdifactPort> ports;

}

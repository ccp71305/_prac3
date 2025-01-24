package com.inttra.mercury.oceanschedules.process.inbound.models.edifact;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;
import java.util.List;

/*
 * This class represents an EDIFACT implmentation of a schedule (IFTSAI message)
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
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
    private String nadCodeQualifier;
    private String nadIdentificationCode;
    private String nadResponsibleAgencyCode;
    private String lloydsResponsibleAgencyCode;
    private Boolean allowsRORO;
    private Boolean allowsBreakbulk;

}

package com.inttra.mercury.oceanschedules.client.external.msc.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class ScheduleType {
    private int seqNo;
    private String carriageMode;
    private CodeDescriptionType modeOfTransport;
    private CodeDescriptionType transportationMode;
    private List<VoyageType> voyages;
    private String haulageType;
    private String transportationMeansCode;
    private String transportationMeansName;
    private String imoNumber;
    private String callSign;
    private String nationality;
    private CodeDescriptionType carrier;
    private CodeDescriptionType service;
    private List<CallType> calls;
    private ScheduleReferenceType scheduleReferences;
}

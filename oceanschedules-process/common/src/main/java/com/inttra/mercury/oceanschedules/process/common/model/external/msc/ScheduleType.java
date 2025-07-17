package com.inttra.mercury.oceanschedules.process.common.model.external.msc;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class ScheduleType {
    @JsonProperty("SeqNo")
    private int seqNo;

    private String carriageMode;

    private CodeDescriptionType modeOfTransport;

    private CodeDescriptionType transportationMode;

    @JsonProperty("Voyages")
    private List<VoyageType> voyages;

    private String haulageType;

    @JsonProperty("TransportationMeansCode")
    private String transportationMeansCode;

    @JsonProperty("TransportationMeansName")
    private String transportationMeansName;

    @JsonProperty("IMONumber")
    private String imoNumber;

    private String callSign;

    private String nationality;

    @JsonProperty("Carrier")
    private CodeDescriptionType carrier;

    @JsonProperty("Service")
    private CodeDescriptionType service;

    @JsonProperty("Calls")
    private List<CallType> calls;

    private ScheduleReferenceType scheduleReferences;

    @JsonProperty("SeqNoSpecified")
    private String seqNoSpecified;
}

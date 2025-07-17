package com.inttra.mercury.oceanschedules.process.common.model.external.msc;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class CallType {
    @JsonProperty("SeqNo")
    private int seqNo;

    @JsonProperty("Type")
    private String type;

    @JsonProperty("Code")
    private String code;

    @JsonProperty("Name")
    private String name;

    @JsonProperty("EHF")
    private CodeDescriptionType ehf;

    @JsonProperty("CallDates")
    private List<CallDateType> callDates;

    @JsonProperty("DepartureEHFSMDGCode")
    private String departureEHFSMDGCode;

    @JsonProperty("ArrivalEHFSMDGCode")
    private String arrivalEHFSMDGCode;

    @JsonProperty("SeqNoSpecified")
    private String seqNoSpecified;
}

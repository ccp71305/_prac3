package com.inttra.mercury.oceanschedules.client.external.msc.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class CallType {
    private int seqNo;
    private String typeName;
    private String code;
    private String name;
    private CodeDescriptionType ehf;
    private List<CallDateType> callDates;
}

package com.inttra.mercury.oceanschedules.client.external.msc.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class ScheduleReferenceType {
    private int seqNo;
    private String type;
    private String value;
}

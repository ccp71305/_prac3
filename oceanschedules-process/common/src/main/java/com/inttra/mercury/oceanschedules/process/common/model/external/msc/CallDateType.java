package com.inttra.mercury.oceanschedules.process.common.model.external.msc;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class CallDateType {
    @JsonProperty("SeqNo")
    private int seqNo;

    @JsonProperty("Type")
    private String type;

    @JsonProperty("CallDateTime")
    private String callDateTime;

    @JsonProperty("SeqNoSpecified")
    private String seqNoSpecified;
}

package com.inttra.mercury.oceanschedules.process.common.model.external.msc;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class TransactionType {
    @JsonProperty("SeqNo")
    private int seqNo;

    private TransactionHeaderType transactionHeader;

    @JsonProperty("Schedules")
    private List<ScheduleType> schedules;

    @JsonProperty("SeqNoSpecified")
    private String seqNoSpecified;
}

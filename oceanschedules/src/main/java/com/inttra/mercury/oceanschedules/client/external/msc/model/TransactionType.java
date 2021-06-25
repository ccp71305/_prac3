package com.inttra.mercury.oceanschedules.client.external.msc.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class TransactionType {
    private int seqNo;
    private TransactionHeaderType transactionHeader;
    private List<ScheduleType> schedules;
}

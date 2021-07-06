package com.inttra.mercury.oceanschedules.client.external.msc.model;

import com.fasterxml.jackson.annotation.*;
import lombok.Data;

import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class MSCScheduleType {
    private InterchangeType interchange;

    @JsonProperty("Transactions")
    private List<TransactionType> transactions;
}

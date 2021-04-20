package com.inttra.mercury.visibility.common.model.containerEvent;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OutboundThreshold {
    private Integer integrationProfileFormatId;
    private Integer transactionCount;
    private Long lastExecutionDatetime;
    private Long lastTransactionCreationDatetime;
    private Integer locked;
    private Integer transactionsPerFile;
    private Integer timeLimitInMinutes;
}

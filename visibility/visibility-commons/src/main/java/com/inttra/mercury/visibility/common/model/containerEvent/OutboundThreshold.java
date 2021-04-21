package com.inttra.mercury.visibility.common.model.containerEvent;

import com.fasterxml.jackson.annotation.JsonIgnore;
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

    @JsonIgnore
    public boolean isNotLocked() {
        return locked == null || locked == 0;
    }
}

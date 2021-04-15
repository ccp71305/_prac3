package com.inttra.mercury.visibility.outbound.processor.model;

import lombok.Builder;
import lombok.Data;

import java.util.Date;

@Data
@Builder
public class OutboundTransactionResults {
    private int processedTransactionCount;
    private Date lastTransactionCreateTimestamp;
}


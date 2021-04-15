package com.inttra.mercury.visibility.outbound.processor.model;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class OutboundTransactionResults {
    private int processedTransactionCount;
    private long lastTransactionCreateTimestamp;
}


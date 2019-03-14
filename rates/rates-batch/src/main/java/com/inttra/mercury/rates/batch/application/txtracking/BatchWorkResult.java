package com.inttra.mercury.rates.batch.application.txtracking;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class BatchWorkResult {
    private static final int UNKNOWN_BATCH_SIZE = -1;

    private final boolean isSuccessful;
    private final int batchSize;

    public static BatchWorkResult failure() {
        return BatchWorkResult.builder()
                .isSuccessful(false)
                .batchSize(BatchWorkResult.UNKNOWN_BATCH_SIZE)
                .build();
    }
}


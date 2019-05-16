package com.inttra.mercury.rates.batch.application.txtracking;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BatchWorkResult {
    private static final int UNKNOWN_BATCH_SIZE = -1;

    private boolean isSuccessful;
    private int batchSize;

    public static BatchWorkResult failure() {
        return BatchWorkResult.builder()
                .isSuccessful(false)
                .batchSize(BatchWorkResult.UNKNOWN_BATCH_SIZE)
                .build();
    }
}


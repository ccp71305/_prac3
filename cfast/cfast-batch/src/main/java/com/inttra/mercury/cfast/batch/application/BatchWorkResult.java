package com.inttra.mercury.cfast.batch.application;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class BatchWorkResult {
    private final boolean isSuccessful;
    private final int batchSize;
}

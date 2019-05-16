package com.inttra.mercury.cfast.batch.application;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BatchWorkResult {
    private boolean isSuccessful;
    private int batchSize;
}

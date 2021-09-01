package com.inttra.mercury.rewards.persistence.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UploadResponse {
    private int batchNumber;
    private boolean isSuccess;
    private int numberOfRecordsProcessed;
    private RewardType recordType;
    private String error;
}

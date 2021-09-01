package com.inttra.mercury.rewards.persistence.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UploadRequest {
    private int batchNumber;
    private RewardType rewardType;
    private List<String> rewards;
}

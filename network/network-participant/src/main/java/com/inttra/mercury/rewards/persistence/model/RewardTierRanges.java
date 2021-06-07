package com.inttra.mercury.rewards.persistence.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RewardTierRanges {
    private String level;
    private String tier;
    private Integer min;
    private Integer max;
    private String url;
}

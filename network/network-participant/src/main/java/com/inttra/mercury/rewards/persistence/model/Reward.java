package com.inttra.mercury.rewards.persistence.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Reward {
    private String companyId;
    private String companyName;
    private Integer earnedRewards;
    private Integer volumeGapForNextTier;
    private RewardTier currentTier;
    private String nextTier;
    private Integer nextTierMin;
    private Integer nextTierMax;
    private Integer currentTierMin;
    private Integer currentTierMax;
    private String segmentType;
    private String benifitsLink;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date lastCalculatedDate;
    private RewardType recordType;
    private int maxGTARegistrationCount;
}

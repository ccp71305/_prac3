package com.inttra.mercury.networkparticipant.model;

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

    private String globalCompanyName;
    private Integer earnedPoints;
    private Integer volumeGapForNextTier;
    private RewardTier currentTier;
    private RewardTier nextTier;
    private String segmentType;
    private String benifitsLink;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date lastCalculatedDate;

}

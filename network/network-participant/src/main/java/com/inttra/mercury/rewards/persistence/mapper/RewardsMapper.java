package com.inttra.mercury.rewards.persistence.mapper;

import com.inttra.mercury.rewards.persistence.model.Reward;
import com.inttra.mercury.rewards.persistence.model.RewardTierRanges;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface RewardsMapper {
    @Select("select r.companyId,r.companyName,r.segmentType,r.earnedRewards,r.currentTier,r.volumeGapForNextTier,r.nextTier,r.lastCalculatedDate,r.recordType from Rewards r, NetworkParticipant np where r.companyId = np.globalId and np.inttracompanyId = #{inttraCompanyId} " +
            "UNION ALL  " +
            "select r.companyId,r.companyName,r.segmentType,r.earnedRewards,r.currentTier,r.volumeGapForNextTier,r.nextTier,r.lastCalculatedDate,r.recordType from Rewards r, NetworkParticipant np where r.companyId = np.inttracompanyId and np.inttracompanyId = #{inttraCompanyId} " +
            "order by recordType asc limit 1")

    @Results(id="RewardResult", value = {
            @Result(column = "companyId", property = "companyId"),
            @Result(column = "companyName", property = "companyName"),
            @Result(column = "segmentType", property = "segmentType"),
            @Result(column = "earnedRewards", property = "earnedRewards"),
            @Result(column = "currentTier", property = "currentTier"),
            @Result(column = "volumeGapForNextTier", property = "volumeGapForNextTier"),
            @Result(column = "nextTier", property = "nextTier"),
            @Result(column = "lastCalculatedDate", property = "lastCalculatedDate"),
            @Result(column = "recordType", property = "recordType")
    })
    Reward getRewardsByCompany(@Param("inttraCompanyId") String inttraCompanyId);

    @Select("select level, Tier, min, max, url from RewardTierRanges")
    List<RewardTierRanges> getRewardTierRanges();
}

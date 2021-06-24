package com.inttra.mercury.rewards.persistence.mapper;

import com.inttra.mercury.rewards.persistence.model.EnrolledEmailAddress;
import com.inttra.mercury.rewards.persistence.model.Reward;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface RewardsReadOnlyMapper {
    @Select("SELECT r.companyId, r.companyName, r.volumeSegment, r.segmentType, r.currentTier, currTier.min as currentTierMin, " +
            "currTier.max as currentTierMax, currTier.url as benifitsLink, r.earnedRewards, r.volumeGapForNextTier, r.nextTier, " +
            "r.lastCalculatedDate, r.recordType, nxtTier.min as nextTierMin, nxtTier.max as nextTierMax , currTier.maxGTARegistrationCount as maxGTARegistrationCount " +
            "FROM Network.Rewards r inner join Network.RewardTierRanges currTier on r.segmentType = currTier.`level` and r.currentTier  = currTier.tier " +
            "left outer join Network.RewardTierRanges nxtTier on r.segmentType = nxtTier.`level` and r.nextTier = nxtTier.tier " +
            "inner join NetworkParticipant np on r.companyId = np.globalId where r.recordType = 'GlobalCompany' and np.inttracompanyId = #{inttraCompanyId} and r.markForDelete = 0 " +
            " limit 1")
    Reward getRewardsByGlobalCompany(@Param("inttraCompanyId") String inttraCompanyId);

    @Select("SELECT r.companyId, r.companyName, r.volumeSegment, r.segmentType, r.currentTier, currTier.min as currentTierMin, " +
            "currTier.max as currentTierMax, currTier.url as benifitsLink, r.earnedRewards, r.volumeGapForNextTier, r.nextTier, " +
            "r.lastCalculatedDate, r.recordType, nxtTier.min as nextTierMin, nxtTier.max as nextTierMax, currTier.maxGTARegistrationCount as maxGTARegistrationCount " +
            "FROM Network.Rewards r inner join Network.RewardTierRanges currTier on r.segmentType = currTier.`level` and r.currentTier  = currTier.tier " +
            "left outer join Network.RewardTierRanges nxtTier on r.segmentType = nxtTier.`level` and r.nextTier = nxtTier.tier " +
            "inner join NetworkParticipant np on r.companyId = np.inttracompanyId where r.recordType = 'InttraCompany' and np.inttracompanyId = #{inttraCompanyId} and r.markForDelete = 0 " +
            " limit 1")
    Reward getRewardsByInttraCompany(@Param("inttraCompanyId") String inttraCompanyId);

    @Select("SELECT companyId,enrollmentId,enrolledEmailAddress,createdDate,createdBy,lastModifiedDate,lastModifiedBy,recordType FROM RewardGTAEnrollment WHERE companyId = #{inttraCompanyId}")
    List<EnrolledEmailAddress> getGTAEnrollmentForCompany(@Param("inttraCompanyId") String inttraCompanyId);
}

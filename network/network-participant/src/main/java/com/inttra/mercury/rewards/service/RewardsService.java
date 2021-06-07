package com.inttra.mercury.rewards.service;

import com.inttra.mercury.cache.ServiceCache;
import com.inttra.mercury.rewards.persistence.RewardsDao;
import com.inttra.mercury.rewards.persistence.model.Reward;
import com.inttra.mercury.rewards.persistence.model.RewardTierRanges;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import java.util.HashMap;
import java.util.Map;

@Slf4j
public class RewardsService {

    private RewardsDao rewardsDao;

    @Inject
    public RewardsService(RewardsDao rewardsDao) {
        this.rewardsDao = rewardsDao;
    }

    public Reward getRewardsByCompany(String inttraCompanyId){
        Reward reward = rewardsDao.getRewardsByCompany(inttraCompanyId);
        Map<String, RewardTierRanges> rewardTierRangesMap = new HashMap<>();
        for(RewardTierRanges range:rewardsDao.getRewardTierRanges()){
            if(range != null) {
                rewardTierRangesMap.put(range.getLevel() + range.getTier(), range);
            }
        }

        if(reward != null && rewardTierRangesMap.get(reward.getSegmentType()+reward.getCurrentTier()) != null){
               RewardTierRanges curentRanges = rewardTierRangesMap.get(reward.getSegmentType()+reward.getCurrentTier());
               if(curentRanges != null) {
                   reward.setCurrentTierMin(curentRanges.getMin());
                   reward.setCurrentTierMax(curentRanges.getMax());
                   reward.setBenifitsLink(curentRanges.getUrl());
               }
        }
        if(reward != null && rewardTierRangesMap.get(reward.getSegmentType()+reward.getNextTier()) != null){
            RewardTierRanges nextRanges = rewardTierRangesMap.get(reward.getSegmentType()+reward.getNextTier());
                if(nextRanges != null) {
                    reward.setNextTierMin(nextRanges.getMin());
                    reward.setNextTierMax(nextRanges.getMax());
                }
        }
        return reward;
    }

}

package com.inttra.mercury.rewards.persistence;

import com.google.inject.Inject;
import com.inttra.mercury.rewards.persistence.mapper.RewardsMapper;
import com.inttra.mercury.rewards.persistence.model.Reward;

public class RewardsDao {

    private RewardsMapper mapper;

    @Inject
    public RewardsDao(RewardsMapper mapper) {
        this.mapper = mapper;
    }

    public Reward getRewardsForCompany(String inttraCompanyId) {
        Reward reward = mapper.getRewardsByGlobalCompany(inttraCompanyId);
        if(reward == null) {
            reward =  mapper.getRewardsByInttraCompany(inttraCompanyId);
        }
        return reward;
    }
}

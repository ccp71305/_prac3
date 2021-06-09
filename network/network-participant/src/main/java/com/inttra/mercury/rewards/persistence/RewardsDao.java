package com.inttra.mercury.rewards.persistence;

import com.google.inject.Inject;
import com.inttra.mercury.rewards.persistence.mapper.RewardsReadOnlyMapper;
import com.inttra.mercury.rewards.persistence.model.Reward;

public class RewardsDao {

    private RewardsReadOnlyMapper readOnlyMapper;

    @Inject
    public RewardsDao(RewardsReadOnlyMapper readOnlyMapper) {
        this.readOnlyMapper = readOnlyMapper;
    }

    public Reward getRewardsForCompany(String inttraCompanyId) {
        Reward reward = readOnlyMapper.getRewardsByGlobalCompany(inttraCompanyId);
        if(reward == null) {
            reward =  readOnlyMapper.getRewardsByInttraCompany(inttraCompanyId);
        }
        return reward;
    }
}

package com.inttra.mercury.rewards.persistence;

import com.google.inject.Inject;
import com.inttra.mercury.networkparticipant.model.Entitlement;
import com.inttra.mercury.networkparticipant.persistence.mapper.aurora.NetworkParticipantEntitlementsMapper;
import com.inttra.mercury.rewards.persistence.mapper.RewardsMapper;
import com.inttra.mercury.rewards.persistence.model.Reward;
import com.inttra.mercury.rewards.persistence.model.RewardTierRanges;

import java.util.List;

public class RewardsDao {

    @Inject
    private RewardsMapper mapper;

    public Reward getRewardsByCompany(String inttraCompanyId) {
        return mapper.getRewardsByCompany(inttraCompanyId);
    }

    public List<RewardTierRanges> getRewardTierRanges(){
        return mapper.getRewardTierRanges();
    }
}

package com.inttra.mercury.rewards.service;

import com.inttra.mercury.rewards.persistence.RewardsDao;
import com.inttra.mercury.rewards.persistence.model.Reward;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;

@Slf4j
public class RewardsService {

    private RewardsDao rewardsDao;
    @Inject
    public RewardsService(RewardsDao rewardsDao) {
        this.rewardsDao = rewardsDao;
    }

    public Reward getRewardsForCompany(String inttraCompanyId){
        return rewardsDao.getRewardsForCompany(inttraCompanyId);
    }

}

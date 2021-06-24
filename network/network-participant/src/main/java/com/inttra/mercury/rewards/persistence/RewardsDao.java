package com.inttra.mercury.rewards.persistence;

import com.google.inject.Inject;
import com.inttra.mercury.rewards.persistence.mapper.RewardsMapper;
import com.inttra.mercury.rewards.persistence.mapper.RewardsReadOnlyMapper;
import com.inttra.mercury.rewards.persistence.model.EnrolledEmailAddress;
import com.inttra.mercury.rewards.persistence.model.GTATrainingEnrollment;
import com.inttra.mercury.rewards.persistence.model.Reward;
import com.inttra.mercury.rewards.persistence.model.RewardEnrollment;
import org.mybatis.guice.transactional.Transactional;

import java.util.Date;
import java.util.List;

public class RewardsDao {

    private RewardsMapper mapper;
    private RewardsReadOnlyMapper readOnlyMapper;

    @Inject
    public RewardsDao(RewardsMapper mapper, RewardsReadOnlyMapper readOnlyMapper) {
        this.mapper = mapper;
        this.readOnlyMapper = readOnlyMapper;
    }

    public Reward getRewardsForCompany(String inttraCompanyId) {
        Reward reward = readOnlyMapper.getRewardsByGlobalCompany(inttraCompanyId);
        if(reward == null) {
            reward =  readOnlyMapper.getRewardsByInttraCompany(inttraCompanyId);
        }
        return reward;
    }

    public List<EnrolledEmailAddress> getGTAEnrollmentForCompany(String inttraCompanyId) {
        return readOnlyMapper.getGTAEnrollmentForCompany(inttraCompanyId);
    }

    public List<EnrolledEmailAddress> addGTAEnrollmentForCompany(String inttraCompanyId, String recordType, String enrolledEmailAddress, String user){
        mapper.addGTAEnrollmentForCompany(inttraCompanyId,recordType,enrolledEmailAddress,user,new Date());
        return mapper.getGTAEnrollmentForCompany(inttraCompanyId);
    }

    @Transactional
    public List<EnrolledEmailAddress> updateGTAEnrollmentForCompany(RewardEnrollment rewardEnrollment){
        GTATrainingEnrollment gtaTrainingEnrollment = rewardEnrollment.getGtaTrainingEnrollment();
        for(EnrolledEmailAddress enrolledEmailAddress : gtaTrainingEnrollment.getEnrolledEmailAddresses()) {
            mapper.updateGTAEnrollmentForCompany(rewardEnrollment.getCompanyId(), enrolledEmailAddress);
        }
        return mapper.getGTAEnrollmentForCompany(rewardEnrollment.getCompanyId());
    }
}

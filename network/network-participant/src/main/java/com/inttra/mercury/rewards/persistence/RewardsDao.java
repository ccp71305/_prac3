package com.inttra.mercury.rewards.persistence;

import com.google.inject.Inject;
import com.inttra.mercury.rewards.persistence.mapper.RewardsMapper;
import com.inttra.mercury.rewards.persistence.mapper.RewardsReadOnlyMapper;
import com.inttra.mercury.rewards.persistence.model.EnrolledEmailAddress;
import com.inttra.mercury.rewards.persistence.model.GTAEnrollmentExport;
import com.inttra.mercury.rewards.persistence.model.GTAEnrollmentRequest;
import com.inttra.mercury.rewards.persistence.model.Reward;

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
            reward = readOnlyMapper.getRewardsByInttraCompany(inttraCompanyId);
        }
        return reward;
    }

    public List<EnrolledEmailAddress> getGTAEnrollments(String companyId, String recordType) {
        return mapper.getGTAEnrollments(companyId, recordType);
    }

    public void addGTAEnrollment(String inttraCompanyId, String recordType, GTAEnrollmentRequest gtaEnrollmentRequest, String user){
        mapper.addGTAEnrollment(inttraCompanyId,recordType,gtaEnrollmentRequest,user);
    }

    public void updateGTAEnrollment(EnrolledEmailAddress enrolledEmailAddress, String loggedInUser){
        mapper.updateGTAEnrollment(enrolledEmailAddress.getEnrollmentId(), enrolledEmailAddress, loggedInUser);
    }

    public List<GTAEnrollmentExport> getGTAEnrollment(Integer offset, Integer pagesize) {
        return readOnlyMapper.getGTAEnrollment(offset, pagesize);
    }
}

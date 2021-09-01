package com.inttra.mercury.rewards.persistence;

import com.google.inject.Inject;
import com.inttra.mercury.rewards.persistence.mapper.RewardsMapper;
import com.inttra.mercury.rewards.persistence.mapper.RewardsReadOnlyMapper;
import com.inttra.mercury.rewards.persistence.model.EnrollmentDetail;
import com.inttra.mercury.rewards.persistence.model.GTAEnrollmentExport;
import com.inttra.mercury.rewards.persistence.model.GTAEnrollmentRequest;
import com.inttra.mercury.rewards.persistence.model.Reward;
import org.mybatis.guice.transactional.Transactional;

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

    public List<EnrollmentDetail> getGTAEnrollments(String companyId, String recordType) {
        return mapper.getGTAEnrollments(companyId, recordType);
    }

    public void addGTAEnrollment(String inttraCompanyId, String recordType, GTAEnrollmentRequest gtaEnrollmentRequest, String user){
        mapper.addGTAEnrollment(inttraCompanyId,recordType,gtaEnrollmentRequest,user);
    }

    public void updateGTAEnrollment(EnrollmentDetail enrollmentDetail, String loggedInUser){
        mapper.updateGTAEnrollment(enrollmentDetail.getEnrollmentId(), enrollmentDetail, loggedInUser);
    }

    public List<GTAEnrollmentExport> getGTAEnrollment(Integer offset, Integer pagesize) {
        return readOnlyMapper.getGTAEnrollment(offset, pagesize);
    }

    @Transactional
    public void loadRewards(String userName,List<Reward> rewards) {
        mapper.upsertRewards(userName,rewards);
    }
}

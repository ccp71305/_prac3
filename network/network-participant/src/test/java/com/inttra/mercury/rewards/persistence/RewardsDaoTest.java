package com.inttra.mercury.rewards.persistence;

import com.inttra.mercury.rewards.persistence.mapper.RewardsMapper;
import com.inttra.mercury.rewards.persistence.mapper.RewardsReadOnlyMapper;
import com.inttra.mercury.rewards.persistence.model.EnrolledEmailAddress;
import com.inttra.mercury.rewards.persistence.model.GTAEnrollmentRequest;
import com.inttra.mercury.rewards.persistence.model.Reward;
import com.inttra.mercury.rewards.persistence.model.RewardTier;
import com.inttra.mercury.rewards.persistence.model.RewardType;
import org.junit.BeforeClass;
import org.junit.Test;
import org.mockito.Mock;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Test for Network Participant Resource
 */
public class RewardsDaoTest {

    @Mock
    private static RewardsDao rewardsDao;
    private static RewardsMapper rewardsMapper = mock(RewardsMapper.class);
    private static RewardsReadOnlyMapper rewardsReadOnlyMapper = mock(RewardsReadOnlyMapper.class);

    @BeforeClass
    public static void before() {
        rewardsDao = new RewardsDao(rewardsMapper,rewardsReadOnlyMapper);
    }

    @Test
    public void getRewardsForCompany() throws Exception {
        Reward reward = Reward.builder().companyId("1234").companyName("test company").currentTier(RewardTier.Silver).earnedRewards(20).build();
        when(rewardsReadOnlyMapper.getRewardsByInttraCompany("1234")).thenReturn(reward);
        Reward rewardFromDao = rewardsDao.getRewardsForCompany("1234");
        assertEquals("test company",rewardFromDao.getCompanyName());
    }

    @Test
    public void addGTAEnrollment() throws Exception {
        GTAEnrollmentRequest request = GTAEnrollmentRequest.builder().emailAddress("test@test.com").build();
        rewardsDao.addGTAEnrollment("1234",RewardType.InttraCompany.name(),request,"usert");
    }

    @Test
    public void updateGTAEnrollment() throws Exception {
        EnrolledEmailAddress enrolledEmailAddress = EnrolledEmailAddress.builder().enrolledEmailAddress("test@test.com").enrollmentId(5).build();
        rewardsDao.updateGTAEnrollment(enrolledEmailAddress,"usert");
    }

    @Test
    public void getGTAEnrollments() throws Exception {
        List<EnrolledEmailAddress> enrolledEmailAddressList = new ArrayList<EnrolledEmailAddress>();
        EnrolledEmailAddress enrolledEmailAddress = EnrolledEmailAddress.builder().enrolledEmailAddress("test@test.com").enrollmentId(5).build();
        enrolledEmailAddressList.add(enrolledEmailAddress);
        when(rewardsDao.getGTAEnrollments("1234",RewardType.InttraCompany.name())).thenReturn(enrolledEmailAddressList);
        List<EnrolledEmailAddress> enrolledEmailAddresses = rewardsDao.getGTAEnrollments("1234",RewardType.InttraCompany.name());
        assertEquals("test@test.com",enrolledEmailAddresses.get(0).getEnrolledEmailAddress());
    }
}

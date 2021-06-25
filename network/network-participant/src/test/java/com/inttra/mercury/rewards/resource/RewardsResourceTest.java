package com.inttra.mercury.rewards.resource;

import com.inttra.mercury.rewards.persistence.RewardsDao;
import com.inttra.mercury.rewards.persistence.model.Reward;
import com.inttra.mercury.rewards.persistence.model.RewardTier;
import com.inttra.mercury.rewards.service.RewardsService;
import com.inttra.mercury.validator.EmailValidator;
import org.junit.BeforeClass;
import org.junit.Test;
import org.mockito.Mock;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Test for Network Participant Resource
 */
public class RewardsResourceTest {

    @Mock
    private static RewardsDao rewardsDao = mock(RewardsDao.class);
    private static RewardsResource resource;
    private static RewardsService rewardsService;
    private static EmailValidator emailValidator;

    @BeforeClass
    public static void before() {
        emailValidator = new EmailValidator();
        rewardsService = new RewardsService(rewardsDao, emailValidator);
        resource = new RewardsResource(rewardsService);
    }

    @Test
    public void getRewardsByCompany() throws Exception {
        Reward reward = Reward.builder().companyId("1234").companyName("test company").currentTier(RewardTier.Silver).earnedRewards(20).build();
        when(rewardsDao.getRewardsForCompany("1234")).thenReturn(reward);
        Reward actualRewardRecord = resource.getRewardsForCompany("1234");
        assertEquals("1234",actualRewardRecord.getCompanyId());
        assertEquals(reward.getEarnedRewards(),actualRewardRecord.getEarnedRewards());
    }
}

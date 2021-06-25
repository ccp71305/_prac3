package com.inttra.mercury.rewards.service;

import com.inttra.mercury.rewards.persistence.RewardsDao;
import com.inttra.mercury.rewards.persistence.model.Reward;
import com.inttra.mercury.rewards.persistence.model.RewardTier;
import com.inttra.mercury.validator.EmailValidator;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mock;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class RewardsServiceTest {

    @Mock
    private static RewardsDao rewardsDao = mock(RewardsDao.class);
    private static RewardsService rewardsService;
    private static EmailValidator emailValidator;

    @Before
    public void setUp() throws Exception {
        emailValidator = new EmailValidator();
        rewardsService = new RewardsService(rewardsDao, emailValidator);
    }

    @Test
    public void getRewardsByCompany() throws Exception {
        Reward reward = Reward.builder().companyId("1234").companyName("Test Company").currentTier(RewardTier.Silver).earnedRewards(20).build();
        when(rewardsDao.getRewardsForCompany("1234")).thenReturn(reward);
        Reward rewardRec = rewardsService.getRewardsForCompany("1234");
        assertNotEquals(null,rewardRec);
        assertEquals("Test Company",rewardRec.getCompanyName());
    }

    @Test
    public void getRewardsByCompanyNullScenario() throws Exception {
        Reward reward = Reward.builder().companyId("1234").companyName("Test Company").currentTier(RewardTier.Silver).earnedRewards(20).build();
        when(rewardsDao.getRewardsForCompany("1234")).thenReturn(reward);
        Reward rewardRec = rewardsService.getRewardsForCompany("5678");
        assertEquals(null,rewardRec);
    }
}

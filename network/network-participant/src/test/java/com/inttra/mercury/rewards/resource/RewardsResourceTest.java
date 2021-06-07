package com.inttra.mercury.rewards.resource;

import com.inttra.mercury.integrationprofile.model.IntegrationProfile;
import com.inttra.mercury.integrationprofile.model.IntegrationProfileAttribute;
import com.inttra.mercury.integrationprofile.model.IntegrationProfiles;
import com.inttra.mercury.integrationprofile.persistence.IntegrationProfileDao;
import com.inttra.mercury.integrationprofile.resources.IntegrationProfileResource;
import com.inttra.mercury.rewards.persistence.RewardsDao;
import com.inttra.mercury.rewards.persistence.model.Reward;
import com.inttra.mercury.rewards.persistence.model.RewardTier;
import com.inttra.mercury.rewards.service.RewardsService;
import org.junit.BeforeClass;
import org.junit.Test;
import org.mockito.Mock;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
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

    @BeforeClass
    public static void before() {
        rewardsService = new RewardsService(rewardsDao);
        resource = new RewardsResource(rewardsService);
    }

    @Test
    public void getRewardsByCompany() throws Exception {
        Reward reward = Reward.builder().companyId("1234").companyName("test company").currentTier(RewardTier.Silver).earnedRewards(20).build();
        when(rewardsDao.getRewardsByCompany("1234")).thenReturn(reward);
        Reward actualRewardRecord = resource.getRewardsByCompany("1234");
        assertEquals("1234",actualRewardRecord.getCompanyId());
        assertEquals(reward.getEarnedRewards(),actualRewardRecord.getEarnedRewards());
    }
}

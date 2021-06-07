package com.inttra.mercury.rewards.persistence;

import com.inttra.mercury.base.GuiceDatabaseRule;
import com.inttra.mercury.base.IntegrationTest;
import com.inttra.mercury.db.migration.ServiceName;
import com.inttra.mercury.networkparticipant.model.Entitlement;
import com.inttra.mercury.networkparticipant.model.ModuleType;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.persistence.EntitlementsDao;
import com.inttra.mercury.networkparticipant.persistence.NetworkParticipantDao;
import com.inttra.mercury.networkparticipant.persistence.NetworkParticipantDaoTest;
import com.inttra.mercury.networkparticipant.persistence.mapper.aurora.NetworkParticipantEntitlementsMapper;
import com.inttra.mercury.networkparticipant.persistence.mapper.aurora.NetworkParticipantMapper;
import com.inttra.mercury.rewards.persistence.mapper.RewardsMapper;
import com.inttra.mercury.rewards.persistence.model.Reward;
import com.inttra.mercury.rewards.persistence.model.RewardTier;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Test;
import org.junit.experimental.categories.Category;

import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class RewardsDaoTest {


    private static RewardsDao rewardsDao;
    private static Reward reward;
    private static RewardsMapper mapper = mock(RewardsMapper.class);

    @ClassRule
    public static GuiceDatabaseRule databaseRule = new GuiceDatabaseRule(
            Arrays.asList(RewardsMapper.class),
            Collections.emptyList(),
            ServiceName.NETWORK_PARTICIPANT
    );

    @BeforeClass
    public static void before() {
        rewardsDao = databaseRule.getInstance(RewardsDao.class);
    }

    @Test
    public void getRewardByCompany() throws Exception {
        reward = Reward.builder().companyId("1234").companyName("Test Company").currentTier(RewardTier.Silver).nextTier(RewardTier.Gold.name()).
                            earnedRewards(100).currentTierMax(10000).build();
        when(mapper.getRewardsByCompany("1234")).thenReturn(reward);
        Reward rewardRec = rewardsDao.getRewardsByCompany("1234");
        assertEquals(RewardTier.Gold,rewardRec.getNextTier());
    }

}

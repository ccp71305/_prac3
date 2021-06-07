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
import com.inttra.mercury.rewards.persistence.model.RewardTierRanges;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Test;
import org.junit.experimental.categories.Category;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class RewardsDaoTest {

   private static RewardsDao rewardsDao = mock(RewardsDao.class);

    @Test
    public void getRewardByCompany() throws Exception {
        Reward recardRecord = Reward.builder().companyId("1234").currentTier(RewardTier.Gold).build();
        RewardTierRanges ranges = RewardTierRanges.builder().level("Level 1").min(10).max(20).build();
        List<RewardTierRanges> rangesList = new ArrayList<>();
        rangesList.add(ranges);
        when(rewardsDao.getRewardsByCompany("1234")).thenReturn(recardRecord);
        when(rewardsDao.getRewardTierRanges()).thenReturn(rangesList);
        Reward reward = rewardsDao.getRewardsByCompany("1234");
        List<RewardTierRanges> rtr = rewardsDao.getRewardTierRanges();
        assertEquals(RewardTier.Gold,reward.getCurrentTier());
        assertEquals(1,rtr.size());
        assertEquals("Level 1",rtr.get(0).getLevel());
    }

}

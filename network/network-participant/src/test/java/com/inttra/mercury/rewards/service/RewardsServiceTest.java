package com.inttra.mercury.rewards.service;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import com.inttra.mercury.alias.model.Alias;
import com.inttra.mercury.alias.model.OwnerEntityType;
import com.inttra.mercury.alias.service.ParticipantAliasService;
import com.inttra.mercury.connections.exceptions.ClientNotFoundException;
import com.inttra.mercury.connections.model.Connection;
import com.inttra.mercury.connections.model.ConnectionDetails;
import com.inttra.mercury.connections.model.ConnectionType;
import com.inttra.mercury.connections.model.ConnectionsSearchCriteria;
import com.inttra.mercury.connections.persistence.ConnectionsDao;
import com.inttra.mercury.connections.service.ConnectionSearchService;
import com.inttra.mercury.networkparticipant.model.ModuleType;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantService;
import com.inttra.mercury.rewards.persistence.RewardsDao;
import com.inttra.mercury.rewards.persistence.model.Reward;
import com.inttra.mercury.rewards.persistence.model.RewardTier;
import com.inttra.mercury.rewards.resource.RewardsResource;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static java.util.stream.Collectors.toList;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyZeroInteractions;
import static org.mockito.Mockito.when;

public class RewardsServiceTest {

    @Mock
    private static RewardsDao rewardsDao = mock(RewardsDao.class);
    private static RewardsService rewardsService;

    @Before
    public void setUp() throws Exception {
        rewardsService = new RewardsService(rewardsDao);
    }

    @Test
    public void getRewardsByCompany() throws Exception {
        Reward reward = Reward.builder().companyId("1234").companyName("Test Company").currentTier(RewardTier.Silver).earnedRewards(20).build();
        when(rewardsDao.getRewardsByCompany("1234")).thenReturn(reward);
        Reward rewardRec = rewardsService.getRewardsByCompany("1234");
        assertNotEquals(null,rewardRec);
        assertEquals("Test Company",rewardRec.getCompanyName());
    }

    @Test
    public void getRewardsByCompanyNullScenario() throws Exception {
        Reward reward = Reward.builder().companyId("1234").companyName("Test Company").currentTier(RewardTier.Silver).earnedRewards(20).build();
        when(rewardsDao.getRewardsByCompany("1234")).thenReturn(reward);
        Reward rewardRec = rewardsService.getRewardsByCompany("5678");
        assertEquals(null,rewardRec);
    }
}

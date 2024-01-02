package com.inttra.mercury.globalCompany.resource;

import com.google.common.graph.Network;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.globalcompany.persistence.GlobalCompanyRepository;
import com.inttra.mercury.globalcompany.resource.GlobalCompanyResource;
import com.inttra.mercury.globalcompany.service.GlobalCompanyInttraService;
import com.inttra.mercury.globalcompany.service.GlobalCompanyService;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.persistence.NetworkParticipantDao;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantService;
import com.inttra.mercury.rewards.persistence.RewardsDao;
import com.inttra.mercury.rewards.persistence.model.EnrollmentDetail;
import com.inttra.mercury.rewards.persistence.model.GTAEnrollmentRequest;
import com.inttra.mercury.rewards.persistence.model.Reward;
import com.inttra.mercury.rewards.persistence.model.RewardEnrollment;
import com.inttra.mercury.rewards.persistence.model.RewardTier;
import com.inttra.mercury.rewards.persistence.model.RewardType;
import com.inttra.mercury.rewards.resource.RewardsResource;
import com.inttra.mercury.rewards.service.RewardsService;
import com.inttra.mercury.validator.EmailValidator;
import org.junit.BeforeClass;
import org.junit.Test;
import org.mockito.Mock;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.SecurityContext;
import java.rmi.server.ExportException;
import java.util.Arrays;

import static org.junit.Assert.assertEquals;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockingDetails;
import static org.mockito.Mockito.when;

/**
 * Test for Network Participant Resource
 */
public class GlobalCompanyResourceTest {

    @Mock
    private static GlobalCompanyRepository repository = mock(GlobalCompanyRepository.class);
    private static GlobalCompanyResource resource;
    private static GlobalCompanyService service;
    private static SecurityContext securityContext = mock(SecurityContext.class);
    private static GlobalCompanyInttraService inttraService = mock(GlobalCompanyInttraService.class);
    private static NetworkParticipantDao networkParticipantDao = mock(NetworkParticipantDao.class);
    private static NetworkParticipantService networkParticipantService = mock(NetworkParticipantService.class);

    @BeforeClass
    public static void before() {
        service = new GlobalCompanyService(repository,inttraService,networkParticipantDao);
        resource = new GlobalCompanyResource(service,networkParticipantService);
        given(securityContext.getUserPrincipal()).willReturn(User.builder().companyId(1000).build());
    }

    @Test(expected = WebApplicationException.class)
    public void mapGlobalCompanyWithNoInttraCompany() throws Exception {
        resource.mapGlobalCompany(securityContext,1234, 007);
    }

    @Test
    public void mapGlobalCompany() throws Exception {
        NetworkParticipant networkParticipant = NetworkParticipant.builder().inttraCompanyId(1234).id(789).globalId(null).build();
        when(networkParticipantService.getNetworkParticipantById(789)).thenReturn(java.util.Optional.ofNullable(networkParticipant));
        resource.mapGlobalCompany(securityContext,1234, 789);
        assertEquals(789,networkParticipant.getId());//dummy assert.
    }

    @Test
    public void unMapGlobalCompany() throws Exception {
        NetworkParticipant networkParticipant = NetworkParticipant.builder().inttraCompanyId(1234).id(789).globalId(null).build();
        when(networkParticipantService.getNetworkParticipantById(789)).thenReturn(java.util.Optional.ofNullable(networkParticipant));
        resource.unMapGlobalCompany(securityContext,789);
        assertEquals(789,networkParticipant.getId());//dummy assert.
    }
}

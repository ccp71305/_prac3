package com.inttra.mercury.providers.common.service;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.base.GuiceDatabaseRule;
import com.inttra.mercury.base.IntegrationTest;
import com.inttra.mercury.db.migration.ServiceName;
import com.inttra.mercury.networkparticipant.persistence.mapper.aurora.NetworkParticipantReadOnlyMapper;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantReadService;
import com.inttra.mercury.providers.common.model.ProviderIdentifierType;
import com.inttra.mercury.providers.common.model.ProviderInvocation;
import com.inttra.mercury.providers.common.model.ProviderRequest;
import com.inttra.mercury.providers.common.model.ProviderType;
import com.inttra.mercury.providers.common.model.RequestType;
import com.inttra.mercury.providers.common.persistance.ProviderConfigurationMapper;
import com.inttra.mercury.providers.common.persistance.ProviderInvocationDao;
import com.inttra.mercury.providers.common.persistance.ProviderInvocationMapper;
import com.inttra.mercury.providers.ebl.testProvider.model.TestProviderRequest;
import com.inttra.mercury.providers.ebl.testProvider.model.TestProviderResponse;
import com.inttra.mercury.providers.ebl.testProvider.model.TestProviderStatus;
import com.inttra.mercury.providers.ebl.testProvider.service.TestProviderInvocationService;
import org.junit.Assert;
import org.junit.Before;
import org.junit.ClassRule;
import org.junit.Test;
import org.junit.experimental.categories.Category;

import jakarta.ws.rs.core.SecurityContext;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;

import static com.inttra.mercury.providers.ebl.testProvider.service.TestProviderInvocationService.TEST_INV_REFERENCE;
import static com.inttra.mercury.providers.ebl.testProvider.service.TestProviderInvocationService.TEST_INV_STATUS;
import static com.inttra.mercury.providers.ebl.testProvider.service.TestProviderInvocationService.TEST_REQUEST_ID;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@Category(IntegrationTest.class)
public class ProviderInvocationServiceTest {

    private static TestProviderInvocationService testProviderInvocationService;
    private SecurityContext securityContext;

    @ClassRule
    public static GuiceDatabaseRule databaseRule = new GuiceDatabaseRule(
            Arrays.asList(ProviderInvocationMapper.class, ProviderConfigurationMapper.class, NetworkParticipantReadOnlyMapper.class),
            Collections.emptyList(),
            ServiceName.NETWORK_PARTICIPANT
    );

    @Before
    public void setUp() throws Exception {
        ProviderInvocationDao dao = databaseRule.getInstance(ProviderInvocationDao.class);
        ProviderConfigurationService configurationService = mock(ProviderConfigurationService.class);
        NetworkParticipantReadService networkParticipantReadService = mock(NetworkParticipantReadService.class);
        testProviderInvocationService = new TestProviderInvocationService(dao, configurationService, networkParticipantReadService);
        securityContext = mock(SecurityContext.class);
        when(securityContext.getUserPrincipal()).thenReturn(User.builder().userId(123).companyId(1000).companyName("Inttra")
                .firstName("Test").surName("User")
                .entitlements(new HashSet<>(Arrays.asList("ContainerAllocationManagement", "Network", "Booking")))
                .roles(new HashSet<>(Arrays.asList("NETWORK_ADMIN")))
                .build());
    }

    @Test
    public void process() {
        ProviderRequest providerRequest = TestProviderRequest.builder().firstName("John").lastName("Smith").country("USA").build();
        providerRequest.setMessageIdentifier("EBillOfLadingProvider|TestProvider|Register|Request");
        providerRequest.setProviderNetworkParticipantId(128);

        ProviderInvocation invocation = ProviderInvocation.builder()
                .providerType(ProviderType.EBillOfLadingProvider)
                .providerId(ProviderIdentifierType.TestProvider)
                .providerNetworkParticipantId(128)
                .requestorNetworkParticipantId(129)
                .requestType(RequestType.Register)
                .request(providerRequest)
                .active(true)
                .createdBy("Admin")
                .lastModifiedBy("Admin")
                .status(TestProviderStatus.NONE.name())
                .build();

        ProviderInvocation result =  testProviderInvocationService.process((InttraPrincipal) securityContext.getUserPrincipal(), invocation);
        Assert.assertNotNull(result);
        Assert.assertTrue(result.getId() > 0);
        Assert.assertEquals(TEST_REQUEST_ID, result.getRequestId());
        Assert.assertNotNull(result.getResponse());
        Assert.assertTrue(result.getResponse() instanceof TestProviderResponse);
        Assert.assertEquals(TEST_INV_REFERENCE, result.getResponseId());
        Assert.assertEquals(TEST_INV_STATUS, ((TestProviderResponse) result.getResponse()).getStatus());
    }
}
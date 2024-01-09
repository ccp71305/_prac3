package com.inttra.mercury.providers.ebl.wavebl.common.service;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantReadService;
import com.inttra.mercury.providers.common.model.ProviderConfiguration;
import com.inttra.mercury.providers.common.model.ProviderInvocation;
import com.inttra.mercury.providers.common.model.ProviderType;
import com.inttra.mercury.providers.common.model.RequestType;
import com.inttra.mercury.providers.common.persistance.ProviderInvocationDao;
import com.inttra.mercury.providers.common.service.ProviderConfigurationService;
import com.inttra.mercury.providers.ebl.wavebl.common.model.IntegratedBusinessUnitDto;
import com.inttra.mercury.providers.ebl.wavebl.common.model.IntegrationResponse;
import com.inttra.mercury.providers.ebl.wavebl.common.model.WaveBLInvocationStatus;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.SecurityContext;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static com.inttra.mercury.providers.ebl.wavebl.common.Constants.WAVE_BL_ATTRIBUTE_NAME_PROVIDER_ID;
import static com.inttra.mercury.providers.ebl.wavebl.common.Constants.WAVE_BL_ATTRIBUTE_VALUE_PROVIDER_ID;
import static com.inttra.mercury.util.CommonConstants.EBL_REG_UPDATES;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class WaveBLServiceTest {

    @InjectMocks
    private WaveBLService waveBLService;

    private SecurityContext securityContext;

    @Mock
    private ProviderInvocationDao providerInvocationDao;
    @Mock
    private NetworkParticipantReadService networkParticipantReadService;
    @Mock
    private ProviderConfigurationService configurationService;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        securityContext = mock(SecurityContext.class);
        when(securityContext.getUserPrincipal()).thenReturn(User.builder().userId(123).companyId(1000).companyName("Inttra")
                .firstName("Test").surName("User")
                .entitlements(new HashSet<>(Arrays.asList("ContainerAllocationManagement", "Network", "Booking")))
                .roles(new HashSet<>(Arrays.asList(EBL_REG_UPDATES)))
                .build());
    }

    @Test
    public void processWaveBLResponse() throws NoSuchMethodException, ClassNotFoundException {
        IntegrationResponse integrationResponse = IntegrationResponse.builder()
                .registration(IntegratedBusinessUnitDto.builder()
                        .businessUnitId("9999")
                        .thirdPartyId("802441")
                        .requestToken(UUID.randomUUID().toString())
                        .build())
                .errorCode(0)
                .build();
        ArgumentCaptor<ProviderInvocation> providerInvocationArgumentCaptor = ArgumentCaptor.forClass(ProviderInvocation.class);
        when(networkParticipantReadService.getNetworkParticipantByINTTRACompanyId(802441)).thenReturn(Optional.of(NetworkParticipant.builder().id(200).inttraCompanyId(802441).build()));

        ProviderInvocation invocation1 = ProviderInvocation.builder()
                .requestorNetworkParticipantId(200)
                .requestType(RequestType.Register)
                .status(WaveBLInvocationStatus.REGISTRATION_SUBMITTED.name())
                .build();
        when(providerInvocationDao.getProviderInvocationByRequestId(eq(ProviderType.EBillOfLadingProvider), eq(integrationResponse.getRegistration().getRequestToken())))
                .thenReturn(invocation1);
        when(providerInvocationDao.getProviderInvocationById(anyInt())).thenReturn(invocation1);
        waveBLService.processWaveBLResponse((InttraPrincipal) securityContext.getUserPrincipal(), integrationResponse);

        verify(networkParticipantReadService, times(1)).getNetworkParticipantByINTTRACompanyId(eq(802441));
        verify(providerInvocationDao, times(1)).getProviderInvocationByRequestId(eq(ProviderType.EBillOfLadingProvider), anyString());
        verify(providerInvocationDao, times(1)).updateProviderInvocationResponse(providerInvocationArgumentCaptor.capture());
        verify(providerInvocationDao, times(1)).getProviderInvocationById(anyInt());

        Assert.assertNotNull(providerInvocationArgumentCaptor.getValue());
        Assert.assertNotNull(providerInvocationArgumentCaptor.getValue().getResponse());
        Assert.assertEquals("9999", providerInvocationArgumentCaptor.getValue().getResponseId());
        Assert.assertEquals(WaveBLInvocationStatus.CONNECTED.name(), providerInvocationArgumentCaptor.getValue().getStatus());
        verifyNoMoreInteractions(networkParticipantReadService, providerInvocationDao);
    }

    @Test
    public void processWaveBLResponse_FailedResponse() {
        IntegrationResponse integrationResponse = IntegrationResponse.builder()
                .registration(IntegratedBusinessUnitDto.builder()
                        .businessUnitId("9999")
                        .thirdPartyId("802441")
                        .requestToken(UUID.randomUUID().toString())
                        .build())
                .errorCode(100)
                .errorMessage("Failed Message")
                .build();

        ArgumentCaptor<ProviderInvocation> providerInvocationArgumentCaptor = ArgumentCaptor.forClass(ProviderInvocation.class);

        when(networkParticipantReadService.getNetworkParticipantByINTTRACompanyId(802441))
                .thenReturn(Optional.of(NetworkParticipant.builder().id(200).inttraCompanyId(802441).build()));
        ProviderInvocation invocation1 = ProviderInvocation.builder()
                .requestorNetworkParticipantId(200)
                .requestType(RequestType.Connect)
                .status(WaveBLInvocationStatus.CONNECTION_REQUESTED.name())
                .build();
        when(providerInvocationDao.getProviderInvocationByRequestId(eq(ProviderType.EBillOfLadingProvider), eq(integrationResponse.getRegistration().getRequestToken())))
                .thenReturn(invocation1);
        when(providerInvocationDao.getProviderInvocationById(anyInt())).thenReturn(invocation1);
        waveBLService.processWaveBLResponse((InttraPrincipal) securityContext.getUserPrincipal(), integrationResponse);

        verify(networkParticipantReadService, times(1)).getNetworkParticipantByINTTRACompanyId(eq(802441));
        verify(providerInvocationDao, times(1)).getProviderInvocationByRequestId(eq(ProviderType.EBillOfLadingProvider), anyString());
        verify(providerInvocationDao, times(1)).updateProviderInvocationResponse(providerInvocationArgumentCaptor.capture());
        verify(providerInvocationDao, times(1)).getProviderInvocationById(anyInt());

        Assert.assertNotNull(providerInvocationArgumentCaptor.getValue());
        Assert.assertNotNull(providerInvocationArgumentCaptor.getValue().getResponse());
        Assert.assertEquals(WaveBLInvocationStatus.ERROR.name(), providerInvocationArgumentCaptor.getValue().getStatus());
        verifyNoMoreInteractions(networkParticipantReadService, providerInvocationDao);
    }

    @Test(expected = NotFoundException.class)
    public void processWaveBLResponseEx1() {
        IntegrationResponse integrationResponse = IntegrationResponse.builder()
                .registration(IntegratedBusinessUnitDto.builder()
                        .businessUnitId("9999")
                        .thirdPartyId("802441")
                        .requestToken(UUID.randomUUID().toString())
                        .build())
                .errorCode(0)
                .build();
        waveBLService.processWaveBLResponse((InttraPrincipal) securityContext.getUserPrincipal(), integrationResponse);
    }

    @Test(expected = IllegalArgumentException.class)
    public void processWaveBLResponseEx2() {
        IntegrationResponse integrationResponse = IntegrationResponse.builder()
                .registration(IntegratedBusinessUnitDto.builder()
                        .businessUnitId("9999")
                        .thirdPartyId("802441")
                        .requestToken(UUID.randomUUID().toString())
                        .build())
                .errorCode(0)
                .build();

        when(providerInvocationDao.getProviderInvocationByRequestId(eq(ProviderType.EBillOfLadingProvider), eq(integrationResponse.getRegistration().getRequestToken())))
                .thenReturn(ProviderInvocation.builder()
                        .requestorNetworkParticipantId(200)
                        .build());
        waveBLService.processWaveBLResponse((InttraPrincipal) securityContext.getUserPrincipal(), integrationResponse);
    }

    @Test(expected = IllegalArgumentException.class)
    public void processWaveBLResponseEx3() {
        IntegrationResponse integrationResponse = IntegrationResponse.builder()
                .registration(IntegratedBusinessUnitDto.builder()
                        .businessUnitId("9999")
                        .thirdPartyId("802441")
                        .requestToken(UUID.randomUUID().toString())
                        .build())
                .errorCode(0)
                .build();
        when(networkParticipantReadService.getNetworkParticipantByINTTRACompanyId(802441))
                .thenReturn(Optional.of(NetworkParticipant.builder().id(201).inttraCompanyId(802441).build()));
        when(providerInvocationDao.getProviderInvocationByRequestId(eq(ProviderType.EBillOfLadingProvider), eq(integrationResponse.getRegistration().getRequestToken())))
                .thenReturn(ProviderInvocation.builder()
                        .requestorNetworkParticipantId(200)
                        .build());
        waveBLService.processWaveBLResponse((InttraPrincipal) securityContext.getUserPrincipal(), integrationResponse);
    }

    @Test(expected = IllegalArgumentException.class)
    public void processWaveBLResponseEx4() {
        IntegrationResponse integrationResponse = IntegrationResponse.builder()
                .registration(IntegratedBusinessUnitDto.builder()
                        .thirdPartyId("802441")
                        .requestToken(UUID.randomUUID().toString())
                        .build())
                .errorCode(0)
                .build();
        when(networkParticipantReadService.getNetworkParticipantByINTTRACompanyId(802441))
                .thenReturn(Optional.of(NetworkParticipant.builder().id(200).inttraCompanyId(802441).build()));
        when(providerInvocationDao.getProviderInvocationByRequestId(eq(ProviderType.EBillOfLadingProvider), eq(integrationResponse.getRegistration().getRequestToken())))
                .thenReturn(ProviderInvocation.builder()
                        .requestorNetworkParticipantId(200)
                        .build());
        waveBLService.processWaveBLResponse((InttraPrincipal) securityContext.getUserPrincipal(), integrationResponse);
    }

    @Test
    public void testGetWaveBLConfiguration() {
        Map<Integer, List<ProviderConfiguration>> providerConfigMap = new HashMap<>();

        when(networkParticipantReadService.getNetworkParticipantById(eq(200))).thenReturn(Optional.of(NetworkParticipant.builder().build()));
        when(networkParticipantReadService.getNetworkParticipantById(eq(201))).thenReturn(Optional.of(NetworkParticipant.builder().build()));

        providerConfigMap.put(10835, Collections.singletonList(ProviderConfiguration.builder()
                .attributeName(WAVE_BL_ATTRIBUTE_NAME_PROVIDER_ID).attributeValue(WAVE_BL_ATTRIBUTE_VALUE_PROVIDER_ID)
                .build()));

        ProviderInvocation invocation1 = ProviderInvocation.builder()
                .requestorNetworkParticipantId(200)
                .requestType(RequestType.Register)
                .status(WaveBLInvocationStatus.CONNECTED.name())
                .build();
        when(configurationService.getGroupedProviderConfigurations(eq(ProviderType.EBillOfLadingProvider))).thenReturn(providerConfigMap);
        when(providerInvocationDao.getFirstProviderInvocationForOrganization(eq(ProviderType.EBillOfLadingProvider),
                eq(WaveBLInvocationStatus.CONNECTED.name()),
                eq(10835), eq(200))).thenReturn(Optional.of(invocation1));
        Map<String, Object> configuration = waveBLService.getWaveBLConfigurationsByCustomer(200);
        Assert.assertNotNull(configuration);
        Assert.assertEquals(1, configuration.size());
        Assert.assertEquals(RequestType.Connect.name(), configuration.get("integrationType"));

        when(providerInvocationDao.getFirstProviderInvocationForOrganization(eq(ProviderType.EBillOfLadingProvider),
                eq(WaveBLInvocationStatus.CONNECTED.name()),
                eq(10835), eq(201))).thenReturn(Optional.empty());
        configuration = waveBLService.getWaveBLConfigurationsByCustomer(201);
        Assert.assertNotNull(configuration);
        Assert.assertEquals(1, configuration.size());
        Assert.assertEquals(RequestType.Register.name(), configuration.get("integrationType"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetWaveBLConfigurationEx() {
        waveBLService.getWaveBLConfigurationsByCustomer(300);
    }
}
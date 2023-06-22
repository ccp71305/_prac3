package com.inttra.mercury.providers.ebl.wavebl.common.service;

import com.google.common.base.Strings;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantReadService;
import com.inttra.mercury.providers.common.model.ProviderInvocation;
import com.inttra.mercury.providers.common.model.ProviderType;
import com.inttra.mercury.providers.common.model.RequestType;
import com.inttra.mercury.providers.common.persistance.ProviderInvocationDao;
import com.inttra.mercury.providers.ebl.wavebl.common.model.IntegratedBusinessUnitDto;
import com.inttra.mercury.providers.ebl.wavebl.common.model.IntegrationResponse;
import com.inttra.mercury.providers.ebl.wavebl.common.model.WaveBLInvocationStatus;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import javax.ws.rs.NotFoundException;
import javax.ws.rs.core.SecurityContext;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Optional;
import java.util.UUID;

import static com.inttra.mercury.util.CommonConstants.EBL_REG_UPDATES;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

public class WaveBLResponseServiceTest {

    private NetworkParticipantReadService networkParticipantReadService;
    private ProviderInvocationDao providerInvocationDao;
    private WaveBLResponseService waveBLResponseService;
    private SecurityContext securityContext;

    @Before
    public void setUp() throws Exception {
        networkParticipantReadService = mock(NetworkParticipantReadService.class);
        providerInvocationDao = mock(ProviderInvocationDao.class);
        waveBLResponseService = new WaveBLResponseService(providerInvocationDao, networkParticipantReadService);
        securityContext = mock(SecurityContext.class);
        when(securityContext.getUserPrincipal()).thenReturn(User.builder().userId(123).companyId(1000).companyName("Inttra")
                .firstName("Test").surName("User")
                .entitlements(new HashSet<>(Arrays.asList("ContainerAllocationManagement", "Network", "Booking")))
                .roles(new HashSet<>(Arrays.asList(EBL_REG_UPDATES)))
                .build());
    }

    @Test
    public void processWaveBLResponse() {
        IntegrationResponse integrationResponse = IntegrationResponse.builder()
                .registration(IntegratedBusinessUnitDto.builder()
                        .businessUnitId("9999")
                        .thirdPartyId("802441")
                        .requestToken(UUID.randomUUID().toString())
                        .build())
                .errorCode(0)
                .build();

        ArgumentCaptor<ProviderInvocation> providerInvocationArgumentCaptor = ArgumentCaptor.forClass(ProviderInvocation.class);
        when(networkParticipantReadService.getNetworkParticipantByINTTRACompanyId(802441))
                .thenReturn(Optional.of(NetworkParticipant.builder().id(200).inttraCompanyId(802441).build()));
        when(providerInvocationDao.getProviderInvocationByRequestId(eq(ProviderType.EBillOfLadingProvider), eq(integrationResponse.getRegistration().getRequestToken())))
                .thenReturn(ProviderInvocation.builder()
                        .requestorNetworkParticipantId(200)
                        .requestType(RequestType.Register)
                        .status(WaveBLInvocationStatus.REGISTRATION_SUBMITTED.name())
                        .build());
        waveBLResponseService.processWaveBLResponse((InttraPrincipal) securityContext.getUserPrincipal(), integrationResponse);

        verify(networkParticipantReadService, times(1)).getNetworkParticipantByINTTRACompanyId(eq(802441));
        verify(providerInvocationDao, times(1)).getProviderInvocationByRequestId(eq(ProviderType.EBillOfLadingProvider), anyString());
        verify(providerInvocationDao, times(1)).updateProviderInvocationResponse(providerInvocationArgumentCaptor.capture());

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
        when(providerInvocationDao.getProviderInvocationByRequestId(eq(ProviderType.EBillOfLadingProvider), eq(integrationResponse.getRegistration().getRequestToken())))
                .thenReturn(ProviderInvocation.builder()
                        .requestorNetworkParticipantId(200)
                        .requestType(RequestType.Connect)
                        .status(WaveBLInvocationStatus.CONNECTION_REQUESTED.name())
                        .build());
        waveBLResponseService.processWaveBLResponse((InttraPrincipal) securityContext.getUserPrincipal(), integrationResponse);

        verify(networkParticipantReadService, times(1)).getNetworkParticipantByINTTRACompanyId(eq(802441));
        verify(providerInvocationDao, times(1)).getProviderInvocationByRequestId(eq(ProviderType.EBillOfLadingProvider), anyString());
        verify(providerInvocationDao, times(1)).updateProviderInvocationResponse(providerInvocationArgumentCaptor.capture());
        Assert.assertNotNull(providerInvocationArgumentCaptor.getValue());
        Assert.assertNotNull(providerInvocationArgumentCaptor.getValue().getResponse());
        Assert.assertTrue(Strings.isNullOrEmpty(providerInvocationArgumentCaptor.getValue().getResponseId()));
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
        waveBLResponseService.processWaveBLResponse((InttraPrincipal) securityContext.getUserPrincipal(), integrationResponse);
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
        waveBLResponseService.processWaveBLResponse((InttraPrincipal) securityContext.getUserPrincipal(), integrationResponse);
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
        waveBLResponseService.processWaveBLResponse((InttraPrincipal) securityContext.getUserPrincipal(), integrationResponse);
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
        waveBLResponseService.processWaveBLResponse((InttraPrincipal) securityContext.getUserPrincipal(), integrationResponse);
    }
}
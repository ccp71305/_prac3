package com.inttra.mercury.providers.common.service;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.providers.common.model.ProviderInvocation;
import com.inttra.mercury.providers.common.model.ProviderType;
import com.inttra.mercury.providers.common.model.RequestType;
import com.inttra.mercury.providers.ebl.testProvider.model.TestProviderRequest;
import org.junit.Before;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;

public class ProviderServiceTest {

    private ProviderService providerService;
    private ProviderInvocationService providerInvocationService = mock(TestProviderInvocationService.class);
    private ProviderInvocationGenericService providerInvocationGenericService = mock(ProviderInvocationGenericService.class);

    @Before
    public void setUp() throws Exception {
        Map<String, ProviderInvocationService> providerInvocationServiceHashMap = new HashMap<>();
        providerInvocationServiceHashMap.put(String.format("%s_%s", ProviderType.EBillOfLadingProvider.name(), "TestBL"), providerInvocationService);
        providerService = new ProviderService(providerInvocationServiceHashMap, providerInvocationGenericService);
    }

    @Test
    public void processProviderInvocation() {
        ProviderInvocation invocation = ProviderInvocation.builder()
                .providerType(ProviderType.EBillOfLadingProvider)
                .providerId("TestBL")
                .providerNetworkParticipantId(128)
                .requestorNetworkParticipantId(129)
                .requestType(RequestType.Register)
                .request(TestProviderRequest.builder().firstName("John").lastName("Smith").country("USA").build())
                .active(true)
                .build();
        providerService.processProviderInvocation(mock(InttraPrincipal.class), invocation);
        verify(providerInvocationService, times(1)).process(any(InttraPrincipal.class), any(ProviderInvocation.class));
        verifyNoMoreInteractions(providerInvocationService);
    }
}
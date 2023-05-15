package com.inttra.mercury.providers.common.service;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.providers.common.model.ProviderIdentifierType;
import com.inttra.mercury.providers.common.model.ProviderInvocation;
import com.inttra.mercury.providers.common.model.ProviderRequest;
import com.inttra.mercury.providers.common.model.ProviderType;
import com.inttra.mercury.providers.common.model.RequestType;
import com.inttra.mercury.providers.ebl.testProvider.model.TestProviderRequest;
import org.junit.Before;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static com.inttra.mercury.providers.common.utils.Constants.PROVIDER_IDENTIFIER_FORMAT;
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
        providerInvocationServiceHashMap.put(String.format(PROVIDER_IDENTIFIER_FORMAT, ProviderType.EBillOfLadingProvider.name(),
                ProviderIdentifierType.TestProvider.name(), RequestType.Register.name()), providerInvocationService);
        providerService = new ProviderService(providerInvocationServiceHashMap, providerInvocationGenericService);
    }

    @Test
    public void processProviderInvocation() {
        ProviderRequest request = TestProviderRequest.builder().firstName("John").lastName("Smith").country("USA").build();
        request.setMessageIdentifier("EBillOfLadingProvider|TestProvider|Register|Request");

        providerService.processProviderInvocation(mock(InttraPrincipal.class), request);
        verify(providerInvocationService, times(1)).process(any(InttraPrincipal.class), any(ProviderInvocation.class));
        verifyNoMoreInteractions(providerInvocationService);
    }
}
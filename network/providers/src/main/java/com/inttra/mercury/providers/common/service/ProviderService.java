package com.inttra.mercury.providers.common.service;

import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.providers.common.model.ProviderInvocation;
import com.inttra.mercury.providers.common.utils.Constants;
import lombok.extern.slf4j.Slf4j;

import javax.validation.constraints.NotNull;
import java.util.Map;

@Slf4j
public class ProviderService {

    private Map<String, ProviderInvocationService> providerTypeProviderInvocationServiceMap;

    @Inject
    public ProviderService(Map<String, ProviderInvocationService> providerTypeProviderInvocationServiceMap) {
        this.providerTypeProviderInvocationServiceMap = providerTypeProviderInvocationServiceMap;
    }

    public ProviderInvocation processProviderInvocation(InttraPrincipal inttraPrincipal, ProviderInvocation invocation) {
        return getProviderInvocationService(invocation).process(inttraPrincipal, invocation);
    }

    private ProviderInvocationService getProviderInvocationService(@NotNull ProviderInvocation providerInvocation) {
        String providerIdentifier = String.format(Constants.PROVIDER_IDENTIFIER_FORMAT, providerInvocation.getProviderType().name(), providerInvocation.getProviderId());
        ProviderInvocationService invocationService =  providerTypeProviderInvocationServiceMap.getOrDefault(providerIdentifier, null);
        if(invocationService == null) {
            throw new IllegalStateException("Invalid ProviderType and Provider Id. Missing implementation");
        }
        return invocationService;
    }
}

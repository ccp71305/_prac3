package com.inttra.mercury.bl.networkservices.providers;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.bl.networkservices.NetworkServiceClient;
import com.inttra.mercury.bl.networkservices.providers.model.ProviderInvocation;
import com.inttra.mercury.bl.networkservices.providers.model.ProviderType;
import com.inttra.mercury.config.ServiceDefinition;
import lombok.extern.slf4j.Slf4j;

import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MultivaluedHashMap;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Slf4j
@Singleton
public class ProvidersServiceImpl implements ProvidersService {

    private final NetworkServiceClient client;
    private final ServiceDefinition serviceDefinition;
    private final String NETWORK_SERVICE_KEY = "provides-get-latest-status";

    @Inject
    public ProvidersServiceImpl(@Named(NETWORK_SERVICE_KEY) ServiceDefinition serviceDefinition,
                                NetworkServiceClient client) {
        this.client = client;
        this.serviceDefinition = serviceDefinition;
    }

    public List<ProviderInvocation> getProviderInvocations(Integer inttraCompanyId) {
        String serviceUri = serviceDefinition.getUri();
        MultivaluedHashMap<String, String> params = new MultivaluedHashMap<>();
        params.put("providertype", List.of(ProviderType.EBillOfLadingProvider.name()));
        params.put("requestorInttraCompanyId", List.of(String.valueOf(inttraCompanyId)));

        Optional<List<ProviderInvocation>> providerInvocations = client.get(serviceUri, params, new GenericType<List<ProviderInvocation>>() {
        });
        return providerInvocations.orElse(Collections.emptyList());
    }
}

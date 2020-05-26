package com.inttra.mercury.vas.client.cma;

import com.google.inject.Inject;
import com.google.inject.name.Named;
import com.inttra.mercury.vas.client.ExternalClient;
import com.inttra.mercury.vas.common.SharedUtil;
import com.inttra.mercury.vas.config.ExternalValueAddedServiceDefinition;
import com.inttra.mercury.vas.model.cma.auth.AuthResponse;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.client.Entity;
import javax.ws.rs.core.MultivaluedMap;

@Slf4j
public class CmaAuthClient {
    private static final String SERVICE_KEY_NAME = "cmaAuth";
    private final ExternalClient client;
    private final ExternalValueAddedServiceDefinition serviceDefinition;
    private final MultivaluedMap<String, String> authRequestFormData;

    @Inject
    public CmaAuthClient(@Named(SERVICE_KEY_NAME) ExternalValueAddedServiceDefinition serviceDefinition,
                         ExternalClient client) {
        this.client = client;
        this.serviceDefinition = serviceDefinition;
        if (serviceDefinition.getQueryParams() == null || serviceDefinition.getQueryParams().isEmpty()) {
            throw new IllegalArgumentException("Missing authentication query parameters for CMA");
        }
        authRequestFormData = SharedUtil.convertMapToMultivaluedMap(serviceDefinition.getQueryParams());
    }

    public AuthResponse sendRequest() {
        return client.makeApiCall(serviceDefinition.getMethod(),
                serviceDefinition.getUri(),
                serviceDefinition.getRetries(),
                null,
                null,
                (request) -> request.post(Entity.form(authRequestFormData), AuthResponse.class));
    }
}

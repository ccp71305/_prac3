package com.inttra.mercury.vas.client.cma;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.inject.Inject;
import com.google.inject.name.Named;
import com.inttra.mercury.vas.client.ExternalClient;
import com.inttra.mercury.vas.config.ExternalValueAddedServiceDefinition;
import com.inttra.mercury.vas.model.cma.auth.AuthRequest;
import com.inttra.mercury.vas.model.cma.auth.AuthResponse;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.client.Entity;

import static javax.ws.rs.core.MediaType.APPLICATION_JSON;

@Slf4j
public class CmaAuthClient {
    private static final String SERVICE_KEY_NAME = "cmaAuth";
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();
    private final ExternalClient client;
    private final ExternalValueAddedServiceDefinition serviceDefinition;
    private final AuthRequest defaultAuthRequest;

    @Inject
    public CmaAuthClient(@Named(SERVICE_KEY_NAME) ExternalValueAddedServiceDefinition serviceDefinition,
                         ExternalClient client) {
        this.client = client;
        this.serviceDefinition = serviceDefinition;
        if (serviceDefinition.getQueryParams() == null || serviceDefinition.getQueryParams().isEmpty()) {
            throw new IllegalArgumentException("Missing authentication query parameters for CMA");
        }
        try {
            defaultAuthRequest = OBJECT_MAPPER.convertValue(serviceDefinition.getQueryParams(), AuthRequest.class);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid authentication query parameters for CMA", e);
        }
    }

    public AuthResponse sendRequest() {
         return sendRequest(defaultAuthRequest);
    }

    public AuthResponse sendRequest(AuthRequest authRequest) {
        return client.makeApiCall(serviceDefinition.getMethod(),
                serviceDefinition.getUri(),
                serviceDefinition.getRetries(),
                null,
                null,
                (request) -> request.post(Entity.entity(authRequest, APPLICATION_JSON), AuthResponse.class));
    }
}

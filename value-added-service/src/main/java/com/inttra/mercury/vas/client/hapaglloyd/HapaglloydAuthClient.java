package com.inttra.mercury.vas.client.hapaglloyd;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.vas.client.ExternalClient;
import com.inttra.mercury.vas.config.ExternalValueAddedServiceDefinition;
import com.inttra.mercury.vas.model.hapaglloyd.auth.AuthResponse;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.WebApplicationException;
import javax.ws.rs.client.Entity;
import javax.ws.rs.core.Response;
import java.time.LocalDateTime;
import java.util.Map;

@Slf4j
@Singleton
public class HapaglloydAuthClient {
    // 5 minute duration for a token, per CMA
    private static final int CMA_AUTH_TOKEN_TTL_IN_SECS = 300;
    private static final String SERVICE_KEY_NAME = "hapaglloydAuth";
    private final ExternalClient client;
    private final ExternalValueAddedServiceDefinition serviceDefinition;
    private final Map<String, Object> authRequestHeaders;
    private AuthResponse authResponse;
    @Inject
    public HapaglloydAuthClient(@Named(SERVICE_KEY_NAME) ExternalValueAddedServiceDefinition serviceDefinition,
                                ExternalClient client) {
        this.client = client;
        this.serviceDefinition = serviceDefinition;
        if (serviceDefinition.getQueryParams() == null || serviceDefinition.getQueryParams().isEmpty()) {
            throw new IllegalArgumentException("Missing authentication query parameters for HapagLloyd");
        }
        authRequestHeaders = serviceDefinition.getHeaders();
    }

    private synchronized AuthResponse sendRequest() {
        LocalDateTime timeBeforeRequest = LocalDateTime.now();
        AuthResponse response = client.makeApiCall(serviceDefinition.getMethod(),
                serviceDefinition.getUri(),
                serviceDefinition.getRetries(),
                authRequestHeaders,
                null,
                (request) -> request.post(Entity.form(authRequestFormData), AuthResponse.class));
        if (response == null || Strings.isNullOrEmpty(response.getToken())) {
            throw new WebApplicationException("Could not retrieve CMA Auth token", Response.Status.FORBIDDEN);
        }
        return response;
    }
}

package com.inttra.mercury.vas.client.cma;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.vas.client.ExternalClient;
import com.inttra.mercury.vas.common.SharedUtil;
import com.inttra.mercury.vas.config.ExternalValueAddedServiceDefinition;
import com.inttra.mercury.vas.model.cma.auth.AuthResponse;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.WebApplicationException;
import javax.ws.rs.client.Entity;
import javax.ws.rs.core.MultivaluedMap;
import javax.ws.rs.core.Response;
import java.time.Duration;
import java.time.LocalDateTime;

@Slf4j
@Singleton
public class CmaAuthClient {
    // 5 minute duration for a token, per CMA
    private static final int CMA_AUTH_TOKEN_TTL_IN_SECS = 300;
    private static final String SERVICE_KEY_NAME = "cmaAuth";
    private final ExternalClient client;
    private final ExternalValueAddedServiceDefinition serviceDefinition;
    private final MultivaluedMap<String, String> authRequestFormData;
    private AuthResponse authResponse;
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

    public String getToken() {
        if (authResponse == null || LocalDateTime.now().isAfter(authResponse.getExpireTimestamp()) ) {
            authResponse = sendRequest();
        }
        return authResponse.getAccess_token();
    }

    private synchronized AuthResponse sendRequest() {
        LocalDateTime timeBeforeRequest = LocalDateTime.now();
        AuthResponse response = client.makeApiCall(serviceDefinition.getMethod(),
                serviceDefinition.getUri(),
                serviceDefinition.getRetries(),
                null,
                null,
                (request) -> request.post(Entity.form(authRequestFormData), AuthResponse.class));
        if (response == null || Strings.isNullOrEmpty(response.getAccess_token())) {
            throw new WebApplicationException("Could not retrieve CMA Auth token", Response.Status.FORBIDDEN);
        }
        LocalDateTime timeAfterRequest = LocalDateTime.now();
        int elapsedTimeInSeconds = (int)Duration.between(timeBeforeRequest, timeAfterRequest).toSeconds();
        int expireInSeconds = (response.getExpires_in()==null ? CMA_AUTH_TOKEN_TTL_IN_SECS : response.getExpires_in()) - elapsedTimeInSeconds - 5;
        response.setExpireTimestamp(LocalDateTime.now().plusSeconds(expireInSeconds));
        return response;
    }
}

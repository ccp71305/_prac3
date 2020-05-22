package com.inttra.mercury.vas.client.cma;

import com.inttra.mercury.vas.client.ExternalClient;
import com.inttra.mercury.vas.config.ExternalValueAddedServiceDefinition;
import com.inttra.mercury.vas.model.cma.auth.AuthRequest;
import com.inttra.mercury.vas.model.cma.auth.AuthResponse;
import mockit.Expectations;
import mockit.Mocked;
import org.junit.Test;

import javax.ws.rs.WebApplicationException;
import java.util.Map;
import java.util.function.Function;

import static com.inttra.mercury.vas.TestUtil.createExternalVasDefinition;
import static org.junit.Assert.assertEquals;

public class CmaAuthClientTest {
    @Mocked
    private ExternalClient externalClient;

    @Test
    public void createCmaAuthClientWithoutAuthDetails() {
        try {
            CmaAuthClient cmaAuthClient = new CmaAuthClient(new ExternalValueAddedServiceDefinition(), externalClient);
        } catch (IllegalArgumentException e) {
            assertEquals("Missing authentication query parameters for CMA", e.getMessage());
        }
    }

    @Test
    public void createCmaAuthClientWithInvalidAuthDetails() {
        try {
            ExternalValueAddedServiceDefinition definition = createExternalVasDefinition();
            Map<String, String> queryParams = Map.of("happy", "v1");
            definition.setQueryParams(queryParams);
            CmaAuthClient cmaAuthClient = new CmaAuthClient(definition, externalClient);
        } catch (IllegalArgumentException e) {
            assertEquals("Invalid authentication query parameters for CMA", e.getMessage());
        }

    }

    @Test
    public void sendRequestWithDefaultServiceDefinition(@Mocked AuthRequest authRequest) {
        AuthResponse authResponse = new AuthResponse();
        ExternalValueAddedServiceDefinition definition = createExternalVasDefinition();
        Map<String, String> queryParams = Map.of("grant_type", "v1");
        definition.setQueryParams(queryParams);
        new Expectations() {{
            externalClient.makeApiCall(definition.getMethod(),
                    definition.getUri(),
                    definition.getRetries(),
                    null,
                    null,
                    (Function)any);
            result = authResponse;
        }};

        CmaAuthClient cmaAuthClient = new CmaAuthClient(definition, externalClient);
        assertEquals(authResponse, cmaAuthClient.sendRequest());
    }

    @Test
    public void sendRequestWithValidServiceDefinition() {
        AuthResponse authResponse = new AuthResponse();
        ExternalValueAddedServiceDefinition definition = createExternalVasDefinition();
        Map<String, String> queryParams = Map.of("grant_type", "v1");
        definition.setQueryParams(queryParams);

        AuthRequest authRequest = new AuthRequest();
        authRequest.setGrant_type("v1");
        new Expectations() {{
            externalClient.makeApiCall(definition.getMethod(),
                    definition.getUri(),
                    definition.getRetries(),
                    null,
                    null,
                    (Function)any);
            result = authResponse;
        }};

        CmaAuthClient cmaAuthClient = new CmaAuthClient(definition, externalClient);
        assertEquals(authResponse, cmaAuthClient.sendRequest(authRequest));
    }

    @Test
    public void sendRequestFailure() {
        String error = "mocked error";
        ExternalValueAddedServiceDefinition definition = createExternalVasDefinition();
        Map<String, String> queryParams = Map.of("grant_type", "v1");
        definition.setQueryParams(queryParams);
        new Expectations() {{
            externalClient.makeApiCall(definition.getMethod(),
                    definition.getUri(),
                    definition.getRetries(),
                    null,
                    null,
                    (Function)any);
            result = new WebApplicationException(error);
        }};

        try {
            CmaAuthClient cmaAuthClient = new CmaAuthClient(definition, externalClient);
            cmaAuthClient.sendRequest();
        } catch (WebApplicationException e) {
            assertEquals(error, e.getMessage());
        }
    }
}
package com.inttra.mercury.vas.client.cma;

import com.inttra.mercury.vas.client.ExternalClient;
import com.inttra.mercury.vas.config.ExternalServiceDefinition;
import com.inttra.mercury.vas.model.cma.auth.AuthRequest;
import com.inttra.mercury.vas.model.cma.auth.AuthResponse;
import jakarta.ws.rs.WebApplicationException;

import java.util.Map;

import static com.inttra.mercury.vas.TestUtil.createExternalVasDefinition;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class CmaAuthClientTest {
    private ExternalClient externalClient;

    private AuthRequest authRequest;

    @BeforeEach
    public void setUp() {
        authRequest = mock(AuthRequest.class);
        externalClient = mock(ExternalClient.class);
    }

    @Test
    public void createCmaAuthClientWithoutAuthDetails() {
        try {
            CmaAuthClient cmaAuthClient = new CmaAuthClient(new ExternalServiceDefinition(), externalClient);
        } catch (IllegalArgumentException e) {
            assertEquals("Missing authentication query parameters for CMA", e.getMessage());
        }
    }

    @Test
    public void createCmaAuthClientWithInvalidAuthDetails() {
        try {
            ExternalServiceDefinition definition = createExternalVasDefinition();
            Map<String, String> queryParams = Map.of("happy", "v1");
            definition.setQueryParams(queryParams);
            CmaAuthClient cmaAuthClient = new CmaAuthClient(definition, externalClient);
        } catch (IllegalArgumentException e) {
            assertEquals("Invalid authentication query parameters for CMA", e.getMessage());
        }

    }

    @Test
    public void sendRequestWithValidServiceDefinition() {
        AuthResponse authResponse = createAuthResponse();
        ExternalServiceDefinition definition = createExternalVasDefinition();
        Map<String, String> queryParams = Map.of("grant_type", "v1");
        definition.setQueryParams(queryParams);
        //  new Expectations() {{
        when(externalClient.makeApiCall(any(),
                any(),
                anyInt(),
                any(),
                any(),
                any())).thenReturn(authResponse);
        //result = authResponse;
        //}};

        CmaAuthClient cmaAuthClient = new CmaAuthClient(definition, externalClient);
        assertEquals(authResponse.getAccess_token(), cmaAuthClient.getToken());
    }

    @Test
    public void sendRequestFailure() {
        String error = "mocked error";
        ExternalServiceDefinition definition = createExternalVasDefinition();
        Map<String, String> queryParams = Map.of("grant_type", "v1");
        definition.setQueryParams(queryParams);
        //new Expectations() {{
        when(externalClient.makeApiCall(any(),
                any(),
                anyInt(),
                any(),
                any(),
                any())).thenThrow(new WebApplicationException(error));
        // result = new WebApplicationException(error);
        // }};

        try {
            CmaAuthClient cmaAuthClient = new CmaAuthClient(definition, externalClient);
            cmaAuthClient.getToken();
        } catch (WebApplicationException e) {
            assertEquals(error, e.getMessage());
        }
    }

    @Test
    public void sendRequestNullResponse() {
        String error = "Could not retrieve CMA Auth token";
        ExternalServiceDefinition definition = createExternalVasDefinition();
        Map<String, String> queryParams = Map.of("grant_type", "v1");
        definition.setQueryParams(queryParams);
        //new Expectations() {{
        when(externalClient.makeApiCall(any(),
                any(),
                anyInt(),
                any(),
                any(),
                any())).thenReturn(null);
        //result = null;
        //}};

        try {
            CmaAuthClient cmaAuthClient = new CmaAuthClient(definition, externalClient);
            cmaAuthClient.getToken();
        } catch (WebApplicationException e) {
            assertEquals(error, e.getMessage());
        }
    }

    @Test
    public void sendRequestNullToken() {
        AuthResponse authResponse = createAuthResponse();
        authResponse.setAccess_token(null);
        String error = "Could not retrieve CMA Auth token";
        ExternalServiceDefinition definition = createExternalVasDefinition();
        Map<String, String> queryParams = Map.of("grant_type", "v1");
        definition.setQueryParams(queryParams);
        //  new Expectations() {{
        when(externalClient.makeApiCall(any(),
                any(),
                anyInt(),
                any(),
                any(),
                any())).thenReturn(authResponse);
        //result = authResponse;
        //}};

        try {
            CmaAuthClient cmaAuthClient = new CmaAuthClient(definition, externalClient);
            cmaAuthClient.getToken();
        } catch (WebApplicationException e) {
            assertEquals(error, e.getMessage());
        }
    }

    private AuthResponse createAuthResponse() {
        AuthResponse authResponse = new AuthResponse();
        authResponse.setAccess_token("token");
        authResponse.setExpires_in(300);
        return authResponse;
    }
}
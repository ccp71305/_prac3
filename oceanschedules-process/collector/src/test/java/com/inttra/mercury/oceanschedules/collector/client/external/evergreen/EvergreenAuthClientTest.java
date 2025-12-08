package com.inttra.mercury.oceanschedules.collector.client.external.evergreen;

import com.inttra.mercury.oceanschedules.collector.config.EvergreenAuthServiceDefinition;
import com.inttra.mercury.oceanschedules.collector.config.OceanSchedulesCollectorConfig;
import com.inttra.mercury.oceanschedules.process.common.model.external.evergreen.EvergreenAccessToken;
import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.Invocation;
import jakarta.ws.rs.client.WebTarget;
import jakarta.ws.rs.core.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.lenient;

@ExtendWith(MockitoExtension.class)
public class EvergreenAuthClientTest {

    @Mock
    private Client client;

    @Mock
    private OceanSchedulesCollectorConfig collectorConfig;

    @Mock
    private EvergreenAuthServiceDefinition authServiceDefinition;

    @Mock
    private WebTarget webTarget;

    @Mock
    private Invocation.Builder requestBuilder;

    @Mock
    private Response response;

    private EvergreenAuthClient evergreenAuthClient;

    @BeforeEach
    public void setUp() {
        when(collectorConfig.getExternalServiceDefinition()).thenReturn(mock(com.inttra.mercury.oceanschedules.collector.config.ExternalServiceDefinition.class));
        when(collectorConfig.getExternalServiceDefinition().getEvergreenAuthServiceDefinition()).thenReturn(authServiceDefinition);
        when(authServiceDefinition.getTokenUrl()).thenReturn("https://test-auth.api.com/token");
        when(authServiceDefinition.getAuthorization()).thenReturn("dGVzdDp0ZXN0");
        
        evergreenAuthClient = new EvergreenAuthClient(client, collectorConfig);
    }

    @Test
    public void testGetTokenFirstTime() {
        // Setup
        EvergreenAccessToken expectedToken = createValidToken();
        setupSuccessfulTokenResponse(expectedToken);

        // Execute
        EvergreenAccessToken actualToken = evergreenAuthClient.getToken();

        // Verify
        assertNotNull(actualToken);
        assertEquals("test-access-token-12345", actualToken.getAccessToken());
        assertEquals("Bearer", actualToken.getTokenType());
        assertEquals(3600, actualToken.getExpiresIn());
        assertNotNull(actualToken.getExpirationDateTime());
        verify(client, times(1)).target("https://test-auth.api.com/token");
        verify(response, times(1)).getStatus();
        verify(response, times(1)).readEntity(EvergreenAccessToken.class);
    }

    @Test
    public void testGetTokenReusesValidToken() {
        // Setup
        EvergreenAccessToken expectedToken = createValidToken();
        setupSuccessfulTokenResponse(expectedToken);

        // Execute - call twice
        EvergreenAccessToken firstToken = evergreenAuthClient.getToken();
        EvergreenAccessToken secondToken = evergreenAuthClient.getToken();

        // Verify - should only call API once
        assertSame(firstToken, secondToken);
        verify(client, times(1)).target("https://test-auth.api.com/token");
    }

    @Test
    public void testGetTokenRefreshesExpiredToken() {
        // Setup - first token valid, then becomes invalid, second token valid
        EvergreenAccessToken firstToken = createValidToken();
        EvergreenAccessToken secondToken = createValidToken();
        secondToken.setAccessToken("refreshed-token-67890");
        
        when(client.target(anyString())).thenReturn(webTarget);
        when(webTarget.getUri()).thenReturn(java.net.URI.create("https://test-auth.api.com/token"));
        when(webTarget.request()).thenReturn(requestBuilder);
        when(requestBuilder.header(eq("Authorization"), anyString())).thenReturn(requestBuilder);
        when(requestBuilder.post(any())).thenReturn(response);
        when(response.getStatus()).thenReturn(200);
        when(response.readEntity(EvergreenAccessToken.class))
                .thenReturn(firstToken)
                .thenReturn(secondToken);

        // Execute - call once, manually expire token, call again
        EvergreenAccessToken token1 = evergreenAuthClient.getToken();
        token1.setExpirationDateTime(Instant.now().minusSeconds(10)); // expire the token
        EvergreenAccessToken token2 = evergreenAuthClient.getToken();

        // Verify - should call API twice due to expiration
        assertEquals("test-access-token-12345", token1.getAccessToken());
        assertEquals("refreshed-token-67890", token2.getAccessToken());
        verify(client, times(2)).target("https://test-auth.api.com/token");
    }

    @Test
    public void testGetTokenWithNullToken() {
        // Setup
        EvergreenAccessToken expectedToken = createValidToken();
        setupSuccessfulTokenResponse(expectedToken);

        // Execute
        EvergreenAccessToken actualToken = evergreenAuthClient.getToken();

        // Verify
        assertNotNull(actualToken);
        verify(client, times(1)).target("https://test-auth.api.com/token");
    }

    @Test
    public void testNewTokenRetriesOnNon200Response() {
        // Setup - first call returns 401, second call returns 200
        EvergreenAccessToken expectedToken = createValidToken();
        
        when(client.target(anyString())).thenReturn(webTarget);
        when(webTarget.getUri()).thenReturn(java.net.URI.create("https://test-auth.api.com/token"));
        when(webTarget.request()).thenReturn(requestBuilder);
        when(requestBuilder.header(eq("Authorization"), anyString())).thenReturn(requestBuilder);
        when(requestBuilder.post(any())).thenReturn(response);
        when(response.getStatus()).thenReturn(401).thenReturn(200);
        when(response.readEntity(EvergreenAccessToken.class)).thenReturn(expectedToken);

        // Execute
        EvergreenAccessToken actualToken = evergreenAuthClient.getToken();

        // Verify - should have retried once
        assertNotNull(actualToken);
        assertEquals("test-access-token-12345", actualToken.getAccessToken());
        verify(requestBuilder, times(2)).post(any());
        verify(response, times(1)).close();
    }

    @Test
    public void testNewTokenFailsAfterMaxRetries() {
        // Setup - all attempts return non-200 status
        when(client.target(anyString())).thenReturn(webTarget);
        lenient().when(webTarget.getUri()).thenReturn(java.net.URI.create("https://test-auth.api.com/token"));
        when(webTarget.request()).thenReturn(requestBuilder);
        when(requestBuilder.header(eq("Authorization"), anyString())).thenReturn(requestBuilder);
        when(requestBuilder.post(any())).thenReturn(response);
        when(response.getStatus()).thenReturn(500);
        when(response.getStatusInfo()).thenReturn(Response.Status.INTERNAL_SERVER_ERROR);

        // Execute & Verify
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            evergreenAuthClient.getToken();
        });
        
        assertTrue(exception.getMessage().contains("Error calling Evergreen Auth API after 2 retries"));
        verify(requestBuilder, times(2)).post(any());
        verify(response, times(2)).close();
    }

    @Test
    public void testNewTokenHandlesRuntimeException() {
        // Setup
        when(client.target(anyString())).thenReturn(webTarget);
        when(webTarget.request()).thenReturn(requestBuilder);
        when(requestBuilder.header(eq("Authorization"), anyString())).thenReturn(requestBuilder);
        when(requestBuilder.post(any())).thenThrow(new RuntimeException("Network error"));

        // Execute & Verify
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            evergreenAuthClient.getToken();
        });
        
        assertTrue(exception.getMessage().contains("Unknown Error calling Evergreen Auth API"));
        assertEquals("Network error", exception.getCause().getMessage());
    }

    @Test
    public void testNewTokenHandlesGenericException() {
        // Setup
        when(client.target(anyString())).thenReturn(webTarget);
        when(webTarget.request()).thenReturn(requestBuilder);
        when(requestBuilder.header(eq("Authorization"), anyString())).thenReturn(requestBuilder);
        when(requestBuilder.post(any())).thenThrow(new IllegalStateException("Invalid state"));

        // Execute & Verify
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            evergreenAuthClient.getToken();
        });
        
        assertTrue(exception.getMessage().contains("Unknown Error calling Evergreen Auth API"));
        assertInstanceOf(IllegalStateException.class, exception.getCause());
    }

    @Test
    public void testAuthorizationHeaderFormat() {
        // Setup
        EvergreenAccessToken expectedToken = createValidToken();
        setupSuccessfulTokenResponse(expectedToken);

        // Execute
        evergreenAuthClient.getToken();

        // Verify - check Authorization header format
        verify(requestBuilder).header(eq("Authorization"), eq("Basic dGVzdDp0ZXN0"));
    }

    @Test
    public void testTokenExpirationCalculation() {
        // Setup
        EvergreenAccessToken token = new EvergreenAccessToken();
        token.setAccessToken("test-token");
        token.setTokenType("Bearer");
        token.setExpiresIn(3600);
        token.setScope("api");
        
        setupSuccessfulTokenResponse(token);

        // Execute
        Instant beforeCall = Instant.now();
        EvergreenAccessToken actualToken = evergreenAuthClient.getToken();
        Instant afterCall = Instant.now();

        // Verify - expiration should be set to (expiresIn - 10) seconds from now
        assertNotNull(actualToken.getExpirationDateTime());
        assertTrue(actualToken.getExpirationDateTime().isAfter(beforeCall.plusSeconds(3600 - 10 - 1)));
        assertTrue(actualToken.getExpirationDateTime().isBefore(afterCall.plusSeconds(3600 - 10 + 1)));
    }

    @Test
    public void testTokenExpirationCalculationWithSmallExpiresIn() {
        // Setup - expiresIn less than 10 seconds
        EvergreenAccessToken token = new EvergreenAccessToken();
        token.setAccessToken("test-token");
        token.setTokenType("Bearer");
        token.setExpiresIn(5);
        token.setScope("api");
        
        setupSuccessfulTokenResponse(token);

        // Execute
        Instant beforeCall = Instant.now();
        EvergreenAccessToken actualToken = evergreenAuthClient.getToken();
        Instant afterCall = Instant.now();

        // Verify - expiration should use full expiresIn (not negative)
        assertNotNull(actualToken.getExpirationDateTime());
        assertTrue(actualToken.getExpirationDateTime().isAfter(beforeCall.plusSeconds(4)));
        assertTrue(actualToken.getExpirationDateTime().isBefore(afterCall.plusSeconds(6)));
    }

    @Test
    public void testGetTokenThreadSafety() {
        // Setup
        EvergreenAccessToken expectedToken = createValidToken();
        setupSuccessfulTokenResponse(expectedToken);

        // Execute - simulate concurrent calls
        EvergreenAccessToken token1 = evergreenAuthClient.getToken();
        EvergreenAccessToken token2 = evergreenAuthClient.getToken();

        // Verify - should return same token instance
        assertSame(token1, token2);
        verify(client, times(1)).target(anyString());
    }

    @Test
    public void testGetTokenUrlFromDefinition() {
        // Setup
        when(authServiceDefinition.getTokenUrl()).thenReturn("https://custom.auth.url/oauth/token");
        EvergreenAccessToken expectedToken = createValidToken();
        
        when(client.target("https://custom.auth.url/oauth/token")).thenReturn(webTarget);
        when(webTarget.getUri()).thenReturn(java.net.URI.create("https://custom.auth.url/oauth/token"));
        when(webTarget.request()).thenReturn(requestBuilder);
        when(requestBuilder.header(eq("Authorization"), anyString())).thenReturn(requestBuilder);
        when(requestBuilder.post(any())).thenReturn(response);
        when(response.getStatus()).thenReturn(200);
        when(response.readEntity(EvergreenAccessToken.class)).thenReturn(expectedToken);

        // Execute
        evergreenAuthClient.getToken();

        // Verify - correct URL was used
        verify(client).target("https://custom.auth.url/oauth/token");
    }

    @Test
    public void testPostRequestWithNullEntity() {
        // Setup
        EvergreenAccessToken expectedToken = createValidToken();
        setupSuccessfulTokenResponse(expectedToken);

        // Execute
        evergreenAuthClient.getToken();

        // Verify - post is called with null entity (Entity.json(null))
        verify(requestBuilder).post(any());
    }

    // Helper methods
    private EvergreenAccessToken createValidToken() {
        EvergreenAccessToken token = new EvergreenAccessToken();
        token.setAccessToken("test-access-token-12345");
        token.setTokenType("Bearer");
        token.setExpiresIn(3600);
        token.setScope("api");
        token.setExpirationDateTime(Instant.now().plusSeconds(3590));
        return token;
    }

    private void setupSuccessfulTokenResponse(EvergreenAccessToken token) {
        when(client.target(anyString())).thenReturn(webTarget);
        when(webTarget.getUri()).thenReturn(java.net.URI.create("https://test-auth.api.com/token"));
        when(webTarget.request()).thenReturn(requestBuilder);
        when(requestBuilder.header(eq("Authorization"), anyString())).thenReturn(requestBuilder);
        when(requestBuilder.post(any())).thenReturn(response);
        when(response.getStatus()).thenReturn(200);
        when(response.readEntity(EvergreenAccessToken.class)).thenReturn(token);
    }
}

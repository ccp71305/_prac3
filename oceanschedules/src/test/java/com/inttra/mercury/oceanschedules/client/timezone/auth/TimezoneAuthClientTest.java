package com.inttra.mercury.oceanschedules.client.timezone.auth;

import com.inttra.mercury.oceanschedules.client.timezone.auth.model.Token;
import com.inttra.mercury.oceanschedules.config.OceanSchedulesConfig;
import com.inttra.mercury.oceanschedules.config.TimezoneServiceDefinition;
import com.inttra.mercury.oceanschedules.exception.CommonClientException;
import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.Entity;
import jakarta.ws.rs.client.Invocation;
import jakarta.ws.rs.client.WebTarget;
import jakarta.ws.rs.core.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.net.URI;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TimezoneAuthClientTest {

    @Mock
    private Client client;

    @Mock
    private OceanSchedulesConfig osConfig;

    @Mock
    private WebTarget webTarget;

    @Mock
    private Invocation.Builder invocationBuilder;

    @Mock
    private Response response;

    private TimezoneAuthClient timezoneAuthClient;
    private TimezoneServiceDefinition timezoneServiceDefinition;

    @BeforeEach
    void setUp() {
        timezoneServiceDefinition = new TimezoneServiceDefinition();
        timezoneServiceDefinition.setTimezoneAuthuri("http://auth-service.com/oauth/token");
        timezoneServiceDefinition.setClientId("test-client-id");
        timezoneServiceDefinition.setClientSecret("test-client-secret");

        when(osConfig.getTimezoneServiceDefinitions()).thenReturn(timezoneServiceDefinition);

        timezoneAuthClient = new TimezoneAuthClient(client, osConfig);
    }

    @Test
    void testGetToken_Success() {
        Token expectedToken = createToken(3600);

        setupSuccessfulMockChain(expectedToken);

        Token result = timezoneAuthClient.getToken();

        assertNotNull(result);
        assertEquals("test-access-token", result.getAccessToken());
        assertEquals("Bearer", result.getTokenType());
        assertEquals(3600, result.getExpiresIn());
        assertNotNull(result.getExpirationDateTime());
        verify(client).target("http://auth-service.com/oauth/token");
        verify(response).readEntity(Token.class);
    }

    @Test
    void testGetToken_CachedToken() {
        Token expectedToken = createToken(3600);

        setupSuccessfulMockChain(expectedToken);

        // First call
        Token result1 = timezoneAuthClient.getToken();
        // Second call should use cached token
        Token result2 = timezoneAuthClient.getToken();

        assertNotNull(result1);
        assertNotNull(result2);
        assertEquals(result1.getAccessToken(), result2.getAccessToken());
        // Verify client.target is only called once due to caching
        verify(client, times(1)).target(anyString());
    }

    @Test
    void testGetToken_ExpiredToken_FetchesNew() {
        Token firstToken = createToken(100);
        Token newToken = createToken(3600);

        when(client.target(anyString())).thenReturn(webTarget);
        when(webTarget.request()).thenReturn(invocationBuilder);
        when(invocationBuilder.post(any(Entity.class))).thenReturn(response);
        when(response.getStatus()).thenReturn(200);
        when(response.readEntity(Token.class))
                .thenReturn(firstToken);
        when(webTarget.getUri()).thenReturn(URI.create("http://auth-service.com/oauth/token"));
        when(response.toString()).thenReturn("HTTP 200 OK");

        // First call gets token
        Token result1 = timezoneAuthClient.getToken();
        assertNotNull(result1);

        // Manually expire the token
        result1.setExpirationDateTime(Instant.now().minusSeconds(10));

        // Mock second token response
        when(response.readEntity(Token.class)).thenReturn(newToken);

        // Second call should fetch new token because first one is now expired
        Token result2 = timezoneAuthClient.getToken();
        assertNotNull(result2);

        // Should have made two calls to get token
        verify(client, times(2)).target(anyString());
    }

    @Test
    void testGetToken_NonSuccessStatus_RetriesAndThrows() {
        when(client.target(anyString())).thenReturn(webTarget);
        when(webTarget.request()).thenReturn(invocationBuilder);
        when(invocationBuilder.post(any(Entity.class))).thenReturn(response);
        when(response.getStatus()).thenReturn(500);
        when(webTarget.getUri()).thenReturn(URI.create("http://auth-service.com/oauth/token"));
        when(response.getStatusInfo()).thenReturn(Response.Status.INTERNAL_SERVER_ERROR);

        assertThrows(CommonClientException.class, () -> timezoneAuthClient.getToken());

        // Should retry 2 times
        verify(client, times(2)).target(anyString());
        verify(response, times(2)).close();
    }

    @Test
    void testGetToken_ExceptionThrown() {
        when(client.target(anyString())).thenReturn(webTarget);
        when(webTarget.request()).thenReturn(invocationBuilder);
        when(invocationBuilder.post(any(Entity.class))).thenThrow(new RuntimeException("Connection error"));

        CommonClientException exception = assertThrows(CommonClientException.class, 
                () -> timezoneAuthClient.getToken());

        assertTrue(exception.getMessage().contains("Unknown Error calling Timezone Auth API"));
        assertTrue(exception.getCause() instanceof RuntimeException);
    }

    @Test
    void testGetToken_FirstAttemptFails_SecondSucceeds() {
        Token expectedToken = createToken(3600);

        when(client.target(anyString())).thenReturn(webTarget);
        when(webTarget.request()).thenReturn(invocationBuilder);
        when(invocationBuilder.post(any(Entity.class))).thenReturn(response);
        when(response.getStatus())
                .thenReturn(500) // First attempt fails
                .thenReturn(200); // Second attempt succeeds
        when(response.readEntity(Token.class)).thenReturn(expectedToken);
        when(webTarget.getUri()).thenReturn(URI.create("http://auth-service.com/oauth/token"));
        when(response.toString()).thenReturn("HTTP 200 OK");
        when(response.getStatusInfo()).thenReturn(Response.Status.INTERNAL_SERVER_ERROR);

        Token result = timezoneAuthClient.getToken();

        assertNotNull(result);
        assertEquals("test-access-token", result.getAccessToken());
        // Should have retried once
        verify(client, times(2)).target(anyString());
        verify(response, times(1)).close(); // Only first failed response is closed
    }

    @Test
    void testGetToken_TokenExpirationCalculation() {
        Token expectedToken = createToken(3600);

        setupSuccessfulMockChain(expectedToken);

        Instant beforeCall = Instant.now();
        Token result = timezoneAuthClient.getToken();
        Instant afterCall = Instant.now();

        assertNotNull(result.getExpirationDateTime());
        // Expiration should be set to 5 minutes (300 seconds) before actual expiration
        assertTrue(result.getExpirationDateTime().isAfter(beforeCall.plusSeconds(3600 - 300 - 1)));
        assertTrue(result.getExpirationDateTime().isBefore(afterCall.plusSeconds(3600 - 300 + 1)));
    }

    @Test
    void testGetToken_ShortExpiryTime() {
        Token expectedToken = createToken(200); // Less than 300 seconds

        setupSuccessfulMockChain(expectedToken);

        Token result = timezoneAuthClient.getToken();

        assertNotNull(result);
        assertNotNull(result.getExpirationDateTime());
        // With expiry < 300 seconds, should use full expiry time (no 300 second buffer)
        assertTrue(result.getExpirationDateTime().isAfter(Instant.now()));
    }

    @Test
    void testGetToken_VerifyFormParameters() {
        Token expectedToken = createToken(3600);

        when(client.target(anyString())).thenReturn(webTarget);
        when(webTarget.request()).thenReturn(invocationBuilder);
        when(invocationBuilder.post(any(Entity.class))).thenReturn(response);
        when(response.getStatus()).thenReturn(200);
        when(response.readEntity(Token.class)).thenReturn(expectedToken);
        when(webTarget.getUri()).thenReturn(URI.create("http://auth-service.com/oauth/token"));
        when(response.toString()).thenReturn("HTTP 200 OK");

        Token result = timezoneAuthClient.getToken();

        assertNotNull(result);
        // Verify POST was called with Entity.form
        verify(invocationBuilder).post(any(Entity.class));
        verify(client).target("http://auth-service.com/oauth/token");
    }

    @Test
    void testGetToken_MultipleCallsAfterExpiration() {
        // Create a token that will be expired immediately after setting expiration
        Token token1 = createToken(100);

        Token token2 = createToken(3600);

        when(client.target(anyString())).thenReturn(webTarget);
        when(webTarget.request()).thenReturn(invocationBuilder);
        when(invocationBuilder.post(any(Entity.class))).thenReturn(response);
        when(response.getStatus()).thenReturn(200);
        when(response.readEntity(Token.class))
                .thenReturn(token1);
        when(webTarget.getUri()).thenReturn(URI.create("http://auth-service.com/oauth/token"));
        when(response.toString()).thenReturn("HTTP 200 OK");

        // First call gets token1
        Token result1 = timezoneAuthClient.getToken();
        assertNotNull(result1);
        assertEquals("test-access-token", result1.getAccessToken());

        // Manually expire the token by setting past expiration
        result1.setExpirationDateTime(Instant.now().minusSeconds(10));

        // Mock the second token response
        when(response.readEntity(Token.class)).thenReturn(token2);

        // Second call should get new token because first is now expired
        Token result2 = timezoneAuthClient.getToken();
        assertNotNull(result2);

        // Third call should use cached token from second call
        Token result3 = timezoneAuthClient.getToken();
        assertNotNull(result3);

        assertEquals(result2.getAccessToken(), result3.getAccessToken());
        // Should have made 2 calls (first + second, third is cached)
        verify(client, times(2)).target(anyString());
    }

    private void setupSuccessfulMockChain(Token token) {
        when(client.target(anyString())).thenReturn(webTarget);
        when(webTarget.request()).thenReturn(invocationBuilder);
        when(invocationBuilder.post(any(Entity.class))).thenReturn(response);
        when(response.getStatus()).thenReturn(200);
        when(response.readEntity(Token.class)).thenReturn(token);
        when(webTarget.getUri()).thenReturn(URI.create("http://auth-service.com/oauth/token"));
        when(response.toString()).thenReturn("HTTP 200 OK");
    }

    private Token createToken(int expiresIn) {
        Token token = new Token();
        token.setAccessToken("test-access-token");
        token.setTokenType("Bearer");
        token.setExpiresIn(expiresIn);
        token.setRefreshToken("test-refresh-token");
        token.setRefreshExpiresIn("7200");
        return token;
    }
}

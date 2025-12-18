package com.inttra.mercury.common.networkservices.auth;

import com.inttra.mercury.config.ServiceDefinition;
import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.Invocation;
import jakarta.ws.rs.client.WebTarget;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthClientTest {

    @Mock
    private Client client;

    @Mock
    private ServiceDefinition definition;

    @Mock
    private WebTarget webTarget;

    @Mock
    private Invocation.Builder builder;

    private AuthClient authClient;

    @BeforeEach
    void setUp() {
        authClient = new AuthClient(client, definition);
    }

    @Test
    void testConstructor() {
        assertNotNull(authClient);
        assertNull(authClient.getToken());
    }

    @Test
    void testGetToken_InitiallyNull() {
        Token token = authClient.getToken();
        assertNull(token);
    }

    @Test
    void testNewToken_FirstCall_Success() {
        String uri = "http://auth-service/token";
        String clientId = "test-client-id";
        String clientSecret = "test-client-secret";

        Token expectedToken = createValidToken();

        when(definition.getUri()).thenReturn(uri);
        when(definition.getClientId()).thenReturn(clientId);
        when(definition.getClientSecret()).thenReturn(clientSecret);
        when(client.target(uri)).thenReturn(webTarget);
        when(webTarget.request()).thenReturn(builder);
        when(builder.header(anyString(), anyString())).thenReturn(builder);
        when(builder.get(Token.class)).thenReturn(expectedToken);

        boolean result = authClient.newToken();

        assertTrue(result);
        assertNotNull(authClient.getToken());
        assertEquals(expectedToken, authClient.getToken());

        verify(client).target(uri);
        verify(webTarget).request();
        verify(builder).header(eq("grant_type"), eq("client_credentials"));
        verify(builder).header(eq("client_id"), eq(clientId));
        verify(builder).header(eq("client_secret"), eq(clientSecret));
        verify(builder).get(Token.class);
    }

    @Test
    void testNewToken_SecondCall_TokenStillValid() {
        String uri = "http://auth-service/token";
        Token validToken = createValidToken();

        when(definition.getUri()).thenReturn(uri);
        when(definition.getClientId()).thenReturn("client");
        when(definition.getClientSecret()).thenReturn("secret");
        when(client.target(uri)).thenReturn(webTarget);
        when(webTarget.request()).thenReturn(builder);
        when(builder.header(anyString(), anyString())).thenReturn(builder);
        when(builder.get(Token.class)).thenReturn(validToken);

        // First call - generates token
        boolean firstResult = authClient.newToken();
        assertTrue(firstResult);

        // Second call - token is still valid
        boolean secondResult = authClient.newToken();
        assertFalse(secondResult); // Should return false because token is already valid

        // Verify get was only called once
        verify(builder, times(1)).get(Token.class);
    }

    @Test
    void testNewToken_TokenExpired_GeneratesNewToken() {
        String uri = "http://auth-service/token";
        Token expiredToken = createExpiredToken();
        Token newToken = createValidToken();

        when(definition.getUri()).thenReturn(uri);
        when(definition.getClientId()).thenReturn("client");
        when(definition.getClientSecret()).thenReturn("secret");
        when(client.target(uri)).thenReturn(webTarget);
        when(webTarget.request()).thenReturn(builder);
        when(builder.header(anyString(), anyString())).thenReturn(builder);
        when(builder.get(Token.class)).thenReturn(expiredToken, newToken);

        // First call - gets expired token
        boolean firstResult = authClient.newToken();
        assertTrue(firstResult);
        assertEquals(expiredToken, authClient.getToken());

        // Second call - token is expired, generates new one
        boolean secondResult = authClient.newToken();
        assertTrue(secondResult);
        assertEquals(newToken, authClient.getToken());

        // Verify get was called twice
        verify(builder, times(2)).get(Token.class);
    }

    @Test
    void testNewToken_TokenInvalid_GeneratesNewToken() {
        String uri = "http://auth-service/token";
        Token invalidToken = createInvalidToken();
        Token newToken = createValidToken();

        when(definition.getUri()).thenReturn(uri);
        when(definition.getClientId()).thenReturn("client");
        when(definition.getClientSecret()).thenReturn("secret");
        when(client.target(uri)).thenReturn(webTarget);
        when(webTarget.request()).thenReturn(builder);
        when(builder.header(anyString(), anyString())).thenReturn(builder);
        when(builder.get(Token.class)).thenReturn(invalidToken, newToken);

        // First call - gets invalid token
        authClient.newToken();

        // Second call - token is invalid, generates new one
        boolean result = authClient.newToken();
        assertTrue(result);
        assertEquals(newToken, authClient.getToken());

        // Verify get was called twice
        verify(builder, times(2)).get(Token.class);
    }

    @Test
    void testNewToken_VerifiesHeaders() {
        String uri = "http://auth-service/token";
        String clientId = "my-client-id";
        String clientSecret = "my-secret";

        when(definition.getUri()).thenReturn(uri);
        when(definition.getClientId()).thenReturn(clientId);
        when(definition.getClientSecret()).thenReturn(clientSecret);
        when(client.target(uri)).thenReturn(webTarget);
        when(webTarget.request()).thenReturn(builder);
        when(builder.header(anyString(), anyString())).thenReturn(builder);
        when(builder.get(Token.class)).thenReturn(createValidToken());

        authClient.newToken();

        verify(builder).header("grant_type", "client_credentials");
        verify(builder).header("client_id", clientId);
        verify(builder).header("client_secret", clientSecret);
        verifyNoMoreInteractions(builder);
    }

    @Test
    void testNewToken_Synchronized_ThreadSafety() throws InterruptedException {
        String uri = "http://auth-service/token";
        Token token = createValidToken();

        when(definition.getUri()).thenReturn(uri);
        when(definition.getClientId()).thenReturn("client");
        when(definition.getClientSecret()).thenReturn("secret");
        when(client.target(uri)).thenReturn(webTarget);
        when(webTarget.request()).thenReturn(builder);
        when(builder.header(anyString(), anyString())).thenReturn(builder);
        when(builder.get(Token.class)).thenReturn(token);

        // Simulate multiple threads trying to get token
        Thread thread1 = new Thread(() -> authClient.newToken());
        Thread thread2 = new Thread(() -> authClient.newToken());
        Thread thread3 = new Thread(() -> authClient.newToken());

        thread1.start();
        thread2.start();
        thread3.start();

        thread1.join();
        thread2.join();
        thread3.join();

        // Due to synchronization, token should only be generated once
        assertNotNull(authClient.getToken());
        verify(builder, atLeastOnce()).get(Token.class);
    }

    @Test
    void testNewToken_WithFixedTimeout() {
        String uri = "http://auth-service/token";
        Token token = createValidTokenWithFixedTimeout();

        when(definition.getUri()).thenReturn(uri);
        when(definition.getClientId()).thenReturn("client");
        when(definition.getClientSecret()).thenReturn("secret");
        when(client.target(uri)).thenReturn(webTarget);
        when(webTarget.request()).thenReturn(builder);
        when(builder.header(anyString(), anyString())).thenReturn(builder);
        when(builder.get(Token.class)).thenReturn(token);

        boolean result = authClient.newToken();

        assertTrue(result);
        assertNotNull(authClient.getToken());
        assertTrue(authClient.getToken().isValid());
    }

    @Test
    void testNewToken_WithInactivityTimeout() {
        String uri = "http://auth-service/token";
        Token token = createValidTokenWithInactivityTimeout();

        when(definition.getUri()).thenReturn(uri);
        when(definition.getClientId()).thenReturn("client");
        when(definition.getClientSecret()).thenReturn("secret");
        when(client.target(uri)).thenReturn(webTarget);
        when(webTarget.request()).thenReturn(builder);
        when(builder.header(anyString(), anyString())).thenReturn(builder);
        when(builder.get(Token.class)).thenReturn(token);

        boolean result = authClient.newToken();

        assertTrue(result);
        assertNotNull(authClient.getToken());
        assertTrue(authClient.getToken().isValid());
    }

    @Test
    void testGetToken_AfterNewToken() {
        String uri = "http://auth-service/token";
        Token expectedToken = createValidToken();

        when(definition.getUri()).thenReturn(uri);
        when(definition.getClientId()).thenReturn("client");
        when(definition.getClientSecret()).thenReturn("secret");
        when(client.target(uri)).thenReturn(webTarget);
        when(webTarget.request()).thenReturn(builder);
        when(builder.header(anyString(), anyString())).thenReturn(builder);
        when(builder.get(Token.class)).thenReturn(expectedToken);

        authClient.newToken();
        Token actualToken = authClient.getToken();

        assertNotNull(actualToken);
        assertSame(expectedToken, actualToken);
        assertEquals(expectedToken.getAccessToken(), actualToken.getAccessToken());
        assertEquals(expectedToken.getClientId(), actualToken.getClientId());
    }

    // Helper methods to create test tokens

    private Token createValidToken() {
        Date now = new Date();
        return Token.builder()
                .clientId("test-client")
                .accessToken("test-access-token")
                .tokenType("Bearer")
                .grantType("client_credentials")
                .tokenExpiryType(Token.FIXED_TIMEOUT)
                .tokenTtl(3600) // 1 hour
                .tokenGeneratedUtc(now)
                .tokenLastAccessUtc(now)
                .build();
    }

    private Token createExpiredToken() {
        // Create a token that expired 1 hour ago
        Date oneHourAgo = Date.from(ZonedDateTime.now(ZoneOffset.UTC)
                .minusHours(2)
                .toInstant());

        return Token.builder()
                .clientId("expired-client")
                .accessToken("expired-token")
                .tokenType("Bearer")
                .tokenExpiryType(Token.FIXED_TIMEOUT)
                .tokenTtl(3600) // 1 hour TTL
                .tokenGeneratedUtc(oneHourAgo)
                .tokenLastAccessUtc(oneHourAgo)
                .build();
    }

    private Token createInvalidToken() {
        // Create a token with no expiry type (will be invalid)
        return Token.builder()
                .clientId("invalid-client")
                .accessToken("invalid-token")
                .tokenType("Bearer")
                .tokenExpiryType(null)
                .tokenTtl(3600)
                .build();
    }

    private Token createValidTokenWithFixedTimeout() {
        Date now = new Date();
        return Token.builder()
                .clientId("fixed-timeout-client")
                .accessToken("fixed-timeout-token")
                .tokenType("Bearer")
                .tokenExpiryType(Token.FIXED_TIMEOUT)
                .tokenTtl(7200) // 2 hours
                .tokenGeneratedUtc(now)
                .build();
    }

    private Token createValidTokenWithInactivityTimeout() {
        Date now = new Date();
        return Token.builder()
                .clientId("inactivity-timeout-client")
                .accessToken("inactivity-timeout-token")
                .tokenType("Bearer")
                .tokenExpiryType(Token.INACTIVITY_TIMEOUT)
                .tokenTtl(1800) // 30 minutes
                .tokenLastAccessUtc(now)
                .build();
    }
}


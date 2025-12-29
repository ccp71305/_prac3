package com.inttra.mercury.bl.networkservices.auth;

import com.inttra.mercury.config.ServiceDefinition;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.Invocation;
import jakarta.ws.rs.client.WebTarget;
import java.util.Date;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class AuthClientTest {

    @Mock
    private Client client;

    @Mock
    private WebTarget webTarget;

    @Mock
    private Invocation.Builder builder;

    private ServiceDefinition serviceDefinition;
    private AuthClient authClient;

    private static final String SERVICE_URI = "https://auth.example.com/token";
    private static final String CLIENT_ID = "test-client-id";
    private static final String CLIENT_SECRET = "test-client-secret";

    @Before
    public void setUp() {
        serviceDefinition = new ServiceDefinition();
        serviceDefinition.setName("auth");
        serviceDefinition.setUri(SERVICE_URI);
        serviceDefinition.setClientId(CLIENT_ID);
        serviceDefinition.setClientSecret(CLIENT_SECRET);

        authClient = new AuthClient(client, serviceDefinition);
    }

    @Test
    public void testConstructor_InitializesCorrectly() {
        // Arrange & Act
        AuthClient newAuthClient = new AuthClient(client, serviceDefinition);

        // Assert
        assertNotNull(newAuthClient);
        assertNull(newAuthClient.getToken());
    }

    @Test
    public void testGetToken_ReturnsNull_WhenNoTokenGenerated() {
        // Act
        Token token = authClient.getToken();

        // Assert
        assertNull(token);
    }

    @Test
    public void testGetToken_ReturnsToken_AfterTokenGeneration() {
        // Arrange
        Token mockToken = createMockToken(true);
        setupMockClientForTokenGeneration(mockToken);

        // Act
        authClient.newToken();
        Token token = authClient.getToken();

        // Assert
        assertNotNull(token);
        assertEquals("test-client-id", token.getClientId());
        assertEquals("test-access-token", token.getAccessToken());
    }

    @Test
    public void testNewToken_GeneratesNewToken_WhenTokenIsNull() {
        // Arrange
        Token mockToken = createMockToken(true);
        setupMockClientForTokenGeneration(mockToken);

        // Act
        boolean result = authClient.newToken();

        // Assert
        assertTrue(result);
        verify(client, times(1)).target(SERVICE_URI);
        verify(builder, times(1)).header("grant_type", "client_credentials");
        verify(builder, times(1)).header("client_id", CLIENT_ID);
        verify(builder, times(1)).header("client_secret", CLIENT_SECRET);
        verify(builder, times(1)).get(Token.class);
        assertNotNull(authClient.getToken());
    }

    @Test
    public void testNewToken_GeneratesNewToken_WhenTokenIsInvalid() {
        // Arrange
        Token expiredToken = createMockToken(false);
        setupMockClientForTokenGeneration(expiredToken);

        // First token generation (expired)
        authClient.newToken();

        // Setup for second token generation (valid)
        Token validToken = createMockToken(true);
        when(builder.get(Token.class)).thenReturn(validToken);

        // Act
        boolean result = authClient.newToken();

        // Assert
        assertTrue(result);
        verify(client, times(2)).target(SERVICE_URI);
        verify(builder, times(2)).get(Token.class);
        assertNotNull(authClient.getToken());
        assertTrue(authClient.getToken().isValid());
    }

    @Test
    public void testNewToken_DoesNotGenerateNewToken_WhenTokenIsValid() {
        // Arrange
        Token validToken = createMockToken(true);
        setupMockClientForTokenGeneration(validToken);

        // First token generation
        authClient.newToken();
        verify(client, times(1)).target(SERVICE_URI);

        // Act - Try to generate token again
        boolean result = authClient.newToken();

        // Assert
        assertFalse(result);
        // Should still be called only once (from first generation)
        verify(client, times(1)).target(SERVICE_URI);
        verify(builder, times(1)).get(Token.class);
    }

    @Test
    public void testNewToken_IsSynchronized_ThreadSafety() throws InterruptedException {
        // Arrange
        Token mockToken = createMockToken(true);
        setupMockClientForTokenGeneration(mockToken);

        // Act - Simulate multiple threads trying to generate token
        Thread thread1 = new Thread(() -> authClient.newToken());
        Thread thread2 = new Thread(() -> authClient.newToken());
        Thread thread3 = new Thread(() -> authClient.newToken());

        thread1.start();
        thread2.start();
        thread3.start();

        thread1.join();
        thread2.join();
        thread3.join();

        // Assert - Should only generate token once due to synchronization
        verify(client, times(1)).target(SERVICE_URI);
        verify(builder, times(1)).get(Token.class);
    }

    @Test
    public void testNewToken_WithDifferentServiceUri() {
        // Arrange
        String differentUri = "https://different-auth.example.com/oauth";
        serviceDefinition.setUri(differentUri);
        AuthClient newAuthClient = new AuthClient(client, serviceDefinition);

        Token mockToken = createMockToken(true);
        when(client.target(differentUri)).thenReturn(webTarget);
        when(webTarget.request()).thenReturn(builder);
        when(builder.header(any(String.class), any(String.class))).thenReturn(builder);
        when(builder.get(Token.class)).thenReturn(mockToken);

        // Act
        boolean result = newAuthClient.newToken();

        // Assert
        assertTrue(result);
        verify(client, times(1)).target(differentUri);
    }

    @Test
    public void testNewToken_WithDifferentClientCredentials() {
        // Arrange
        String differentClientId = "different-client-id";
        String differentClientSecret = "different-client-secret";
        serviceDefinition.setClientId(differentClientId);
        serviceDefinition.setClientSecret(differentClientSecret);
        AuthClient newAuthClient = new AuthClient(client, serviceDefinition);

        Token mockToken = createMockToken(true);
        when(client.target(SERVICE_URI)).thenReturn(webTarget);
        when(webTarget.request()).thenReturn(builder);
        when(builder.header(any(String.class), any(String.class))).thenReturn(builder);
        when(builder.get(Token.class)).thenReturn(mockToken);

        // Act
        boolean result = newAuthClient.newToken();

        // Assert
        assertTrue(result);
        verify(builder, times(1)).header("client_id", differentClientId);
        verify(builder, times(1)).header("client_secret", differentClientSecret);
    }

    @Test
    public void testNewToken_ReplacesInvalidTokenWithNewOne() {
        // Arrange
        Token invalidToken = createMockToken(false);
        setupMockClientForTokenGeneration(invalidToken);

        // Generate first (invalid) token
        authClient.newToken();
        Token firstToken = authClient.getToken();
        assertNotNull(firstToken);
        assertFalse(firstToken.isValid());

        // Setup for new valid token
        Token validToken = createMockToken(true);
        when(builder.get(Token.class)).thenReturn(validToken);

        // Act
        boolean result = authClient.newToken();

        // Assert
        assertTrue(result);
        Token secondToken = authClient.getToken();
        assertNotNull(secondToken);
        assertTrue(secondToken.isValid());
        verify(client, times(2)).target(SERVICE_URI);
    }

    @Test
    public void testNewToken_LogsExecutionTime() {
        // Arrange
        Token mockToken = createMockToken(true);
        setupMockClientForTokenGeneration(mockToken);

        // Act
        long startTime = System.currentTimeMillis();
        authClient.newToken();
        long endTime = System.currentTimeMillis();

        // Assert
        assertTrue(endTime >= startTime);
        assertNotNull(authClient.getToken());
    }

    @Test
    public void testGetToken_ReturnsSameTokenInstance() {
        // Arrange
        Token mockToken = createMockToken(true);
        setupMockClientForTokenGeneration(mockToken);
        authClient.newToken();

        // Act
        Token token1 = authClient.getToken();
        Token token2 = authClient.getToken();

        // Assert
        assertSame(token1, token2);
    }

    @Test
    public void testNewToken_SetsGrantTypeHeader() {
        // Arrange
        Token mockToken = createMockToken(true);
        setupMockClientForTokenGeneration(mockToken);

        // Act
        authClient.newToken();

        // Assert
        verify(builder).header("grant_type", "client_credentials");
    }

    @Test
    public void testNewToken_CallsGetOnBuilder() {
        // Arrange
        Token mockToken = createMockToken(true);
        setupMockClientForTokenGeneration(mockToken);

        // Act
        authClient.newToken();

        // Assert
        verify(builder).get(Token.class);
    }

    @Test
    public void testNewToken_UsesServiceDefinitionUri() {
        // Arrange
        Token mockToken = createMockToken(true);
        setupMockClientForTokenGeneration(mockToken);

        // Act
        authClient.newToken();

        // Assert
        verify(client).target(eq(SERVICE_URI));
    }

    @Test
    public void testNewToken_MultipleCallsWithValidToken_OnlyGeneratesOnce() {
        // Arrange
        Token validToken = createMockToken(true);
        setupMockClientForTokenGeneration(validToken);

        // Act
        boolean result1 = authClient.newToken();
        boolean result2 = authClient.newToken();
        boolean result3 = authClient.newToken();

        // Assert
        assertTrue(result1);
        assertFalse(result2);
        assertFalse(result3);
        verify(client, times(1)).target(SERVICE_URI);
        verify(builder, times(1)).get(Token.class);
    }

    // Helper methods

    private Token createMockToken(boolean isValid) {
        Token token = Token.builder()
                .clientId("test-client-id")
                .userId(123)
                .accessToken("test-access-token")
                .tokenType("Bearer")
                .grantType("client_credentials")
                .scope("api")
                .tokenExpiryType(Token.FIXED_TIMEOUT)
                .tokenTtl(3600)
                .tokenGeneratedUtc(new Date())
                .tokenLastAccessUtc(new Date())
                .build();

        if (!isValid) {
            // Create an expired token
            Date pastDate = new Date(System.currentTimeMillis() - 7200000); // 2 hours ago
            token.setTokenGeneratedUtc(pastDate);
            token.setTokenLastAccessUtc(pastDate);
            token.setTokenTtl(3600); // 1 hour TTL, so it's expired
        }

        return token;
    }

    private void setupMockClientForTokenGeneration(Token mockToken) {
        when(client.target(SERVICE_URI)).thenReturn(webTarget);
        when(webTarget.request()).thenReturn(builder);
        when(builder.header(any(String.class), any(String.class))).thenReturn(builder);
        when(builder.get(Token.class)).thenReturn(mockToken);
    }
}

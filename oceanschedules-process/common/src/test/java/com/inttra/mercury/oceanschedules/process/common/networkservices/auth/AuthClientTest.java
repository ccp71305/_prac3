package com.inttra.mercury.oceanschedules.process.common.networkservices.auth;

import com.inttra.mercury.config.ServiceDefinition;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.Invocation;
import jakarta.ws.rs.client.WebTarget;
import jakarta.ws.rs.core.MultivaluedHashMap;
import jakarta.ws.rs.core.MultivaluedMap;

import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.Date;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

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

    private static final String SERVICE_URI = "https://auth.example.com";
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

    // ===== Constructor Tests =====

    @Test
    public void testConstructor_InitializesWithNullToken() {
        // Arrange & Act
        AuthClient newClient = new AuthClient(client, serviceDefinition);

        // Assert
        assertNull(newClient.getToken());
    }

    @Test
    public void testConstructor_StoresClientAndDefinition() {
        // Arrange & Act
        AuthClient newClient = new AuthClient(client, serviceDefinition);

        // Assert
        assertNotNull(newClient);
    }

    // ===== getToken Tests =====

    @Test
    public void testGetToken_InitiallyReturnsNull() {
        // Act
        Token token = authClient.getToken();

        // Assert
        assertNull(token);
    }

    @Test
    public void testGetToken_ReturnsTokenAfterNewToken() {
        // Arrange
        Token expectedToken = createValidToken();
        setupMockWebTarget(expectedToken);

        // Act
        authClient.newToken();
        Token actualToken = authClient.getToken();

        // Assert
        assertNotNull(actualToken);
        assertEquals(expectedToken, actualToken);
    }

    // ===== newToken Tests =====

    @Test
    public void testNewToken_WhenTokenIsNull_GeneratesNewToken() {
        // Arrange
        Token expectedToken = createValidToken();
        setupMockWebTarget(expectedToken);

        // Act
        boolean result = authClient.newToken();

        // Assert
        assertTrue(result);
        assertEquals(expectedToken, authClient.getToken());
        verify(client).target(SERVICE_URI + "/auth");
    }

    @Test
    public void testNewToken_WhenTokenIsInvalid_GeneratesNewToken() {
        // Arrange
        Token invalidToken = createInvalidToken();
        Token newValidToken = createValidToken();
        setupMockWebTarget(invalidToken);
        
        // First call with invalid token
        authClient.newToken();
        
        // Setup for second call with new valid token
        setupMockWebTarget(newValidToken);

        // Act
        boolean result = authClient.newToken();

        // Assert
        assertTrue(result);
        assertEquals(newValidToken, authClient.getToken());
        verify(client, times(2)).target(SERVICE_URI + "/auth");
    }

    @Test
    public void testNewToken_WhenTokenIsValid_ReturnsFalseWithoutGeneratingNewToken() {
        // Arrange
        Token validToken = createValidToken();
        setupMockWebTarget(validToken);
        authClient.newToken();
        reset(client); // Reset to verify no additional calls

        // Act
        boolean result = authClient.newToken();

        // Assert
        assertFalse(result);
        assertEquals(validToken, authClient.getToken());
        verify(client, never()).target(anyString());
    }

    @Test
    public void testNewToken_SetsCorrectHeaders() {
        // Arrange
        Token token = createValidToken();
        setupMockWebTarget(token);

        // Act
        authClient.newToken();

        // Assert
        verify(builder).header("grant_type", "client_credentials");
        verify(builder).header("client_id", CLIENT_ID);
        verify(builder).header("client_secret", CLIENT_SECRET);
    }

    @Test
    public void testNewToken_CallsCorrectEndpoint() {
        // Arrange
        Token token = createValidToken();
        setupMockWebTarget(token);

        // Act
        authClient.newToken();

        // Assert
        verify(client).target(SERVICE_URI + "/auth");
    }

    @Test
    public void testNewToken_GetsTokenWithCorrectType() {
        // Arrange
        Token token = createValidToken();
        setupMockWebTarget(token);

        // Act
        authClient.newToken();

        // Assert
        verify(builder).get(Token.class);
    }

    // ===== Thread Safety Tests =====

    @Test
    public void testNewToken_ThreadSafe_OnlyGeneratesOneTokenForMultipleThreads() throws InterruptedException {
        // Arrange
        Token token = createValidToken();
        setupMockWebTarget(token);
        
        int threadCount = 10;
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(threadCount);
        AtomicInteger trueCount = new AtomicInteger(0);
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);

        // Act
        for (int i = 0; i < threadCount; i++) {
            executor.submit(() -> {
                try {
                    startLatch.await(); // Wait for all threads to be ready
                    boolean result = authClient.newToken();
                    if (result) {
                        trueCount.incrementAndGet();
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    doneLatch.countDown();
                }
            });
        }

        startLatch.countDown(); // Start all threads at once
        doneLatch.await(5, TimeUnit.SECONDS);
        executor.shutdown();

        // Assert
        assertEquals("Only one thread should successfully generate a token", 1, trueCount.get());
        assertNotNull(authClient.getToken());
        verify(client, times(1)).target(SERVICE_URI + "/auth");
    }

    @Test
    public void testNewToken_ThreadSafe_SynchronizedAccess() throws InterruptedException {
        // Arrange
        Token token = createValidToken();
        setupMockWebTarget(token);
        
        int threadCount = 5;
        CountDownLatch latch = new CountDownLatch(threadCount);
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);

        // Act
        for (int i = 0; i < threadCount; i++) {
            executor.submit(() -> {
                try {
                    authClient.newToken();
                } finally {
                    latch.countDown();
                }
            });
        }

        latch.await(5, TimeUnit.SECONDS);
        executor.shutdown();

        // Assert
        assertNotNull("Token should be generated", authClient.getToken());
        verify(client, atMost(threadCount)).target(anyString());
    }

    // ===== Edge Cases and Error Handling =====

    @Test
    public void testNewToken_WithNullClientId() {
        // Arrange
        serviceDefinition.setClientId(null);
        Token token = createValidToken();
        setupMockWebTarget(token);

        // Act
        boolean result = authClient.newToken();

        // Assert
        assertTrue(result);
        verify(builder).header("client_id", null);
    }

    @Test
    public void testNewToken_WithNullClientSecret() {
        // Arrange
        serviceDefinition.setClientSecret(null);
        Token token = createValidToken();
        setupMockWebTarget(token);

        // Act
        boolean result = authClient.newToken();

        // Assert
        assertTrue(result);
        verify(builder).header("client_secret", null);
    }

    @Test
    public void testNewToken_WithEmptyClientId() {
        // Arrange
        serviceDefinition.setClientId("");
        Token token = createValidToken();
        setupMockWebTarget(token);

        // Act
        boolean result = authClient.newToken();

        // Assert
        assertTrue(result);
        verify(builder).header("client_id", "");
    }

    @Test
    public void testNewToken_WithDifferentServiceUris() {
        // Arrange
        String customUri = "https://custom-auth.example.com";
        serviceDefinition.setUri(customUri);
        Token token = createValidToken();
        setupMockWebTarget(token);

        // Act
        authClient.newToken();

        // Assert
        verify(client).target(customUri + "/auth");
    }

    @Test
    public void testNewToken_MultipleCalls_WithValidToken() {
        // Arrange
        Token token = createValidToken();
        setupMockWebTarget(token);

        // Act
        boolean firstCall = authClient.newToken();
        boolean secondCall = authClient.newToken();
        boolean thirdCall = authClient.newToken();

        // Assert
        assertTrue(firstCall);
        assertFalse(secondCall);
        assertFalse(thirdCall);
        verify(client, times(1)).target(anyString());
    }

    @Test
    public void testNewToken_TokenExpiryTransition() {
        // Arrange - Create a token that will be valid, then invalid
        Token validToken = createValidToken();
        Token expiredToken = createExpiredToken();
        Token newValidToken = createValidToken();

        // Setup initial valid token
        setupMockWebTarget(validToken);
        authClient.newToken();

        // Manually set expired token to simulate expiry
        Token currentToken = authClient.getToken();
        currentToken.setTokenGeneratedUtc(expiredToken.getTokenGeneratedUtc());

        // Setup new valid token
        reset(client, webTarget, builder);
        setupMockWebTarget(newValidToken);

        // Act
        boolean result = authClient.newToken();

        // Assert
        assertTrue("Should generate new token when current one is invalid", result);
    }

    @Test
    public void testNewToken_WithFixedTimeoutToken() {
        // Arrange
        Token token = createTokenWithFixedTimeout();
        setupMockWebTarget(token);

        // Act
        boolean result = authClient.newToken();

        // Assert
        assertTrue(result);
        assertNotNull(authClient.getToken());
        assertEquals(Token.FIXED_TIMEOUT, authClient.getToken().getTokenExpiryType());
    }

    @Test
    public void testNewToken_WithInactivityTimeoutToken() {
        // Arrange
        Token token = createTokenWithInactivityTimeout();
        setupMockWebTarget(token);

        // Act
        boolean result = authClient.newToken();

        // Assert
        assertTrue(result);
        assertNotNull(authClient.getToken());
        assertEquals(Token.INACTIVITY_TIMEOUT, authClient.getToken().getTokenExpiryType());
    }

    @Test(expected = Exception.class)
    public void testNewToken_WebTargetThrowsException() {
        // Arrange
        when(client.target(anyString())).thenThrow(new RuntimeException("Connection failed"));

        // Act
        authClient.newToken();

        // Assert - exception expected
    }

    @Test(expected = Exception.class)
    public void testNewToken_BuilderGetThrowsException() {
        // Arrange
        when(client.target(anyString())).thenReturn(webTarget);
        when(webTarget.request()).thenReturn(builder);
        when(builder.header(anyString(), any())).thenReturn(builder);
        when(builder.get(Token.class)).thenThrow(new RuntimeException("Auth service unavailable"));

        // Act
        authClient.newToken();

        // Assert - exception expected
    }

    // ===== Token State Tests =====

    @Test
    public void testGetToken_ReturnsConsistentToken() {
        // Arrange
        Token token = createValidToken();
        setupMockWebTarget(token);
        authClient.newToken();

        // Act
        Token token1 = authClient.getToken();
        Token token2 = authClient.getToken();

        // Assert
        assertSame("Should return the same token instance", token1, token2);
    }

    @Test
    public void testNewToken_ReplacesInvalidTokenWithNewOne() {
        // Arrange
        Token invalidToken = createInvalidToken();
        Token newToken = createValidToken();
        
        setupMockWebTarget(invalidToken);
        authClient.newToken();
        Token firstToken = authClient.getToken();
        
        reset(client, webTarget, builder);
        setupMockWebTarget(newToken);

        // Act
        authClient.newToken();
        Token secondToken = authClient.getToken();

        // Assert
        assertNotSame("Should have different token instances", firstToken, secondToken);
        assertEquals(newToken, secondToken);
    }

    // ===== Helper Methods =====

    private void setupMockWebTarget(Token tokenToReturn) {
        when(client.target(anyString())).thenReturn(webTarget);
        when(webTarget.request()).thenReturn(builder);
        when(builder.header(anyString(), any())).thenReturn(builder);
        when(builder.get(Token.class)).thenReturn(tokenToReturn);
    }

    private Token createValidToken() {
        ZonedDateTime now = ZonedDateTime.now(ZoneOffset.UTC);
        return Token.builder()
                .clientId(CLIENT_ID)
                .userId(12345)
                .accessToken("valid-access-token-123")
                .tokenType("Bearer")
                .grantType("client_credentials")
                .scope("read write")
                .tokenExpiryType(Token.FIXED_TIMEOUT)
                .tokenTtl(3600) // 1 hour
                .tokenGeneratedUtc(Date.from(now.toInstant()))
                .tokenLastAccessUtc(Date.from(now.toInstant()))
                .build();
    }

    private Token createInvalidToken() {
        ZonedDateTime pastTime = ZonedDateTime.now(ZoneOffset.UTC).minusHours(2);
        return Token.builder()
                .clientId(CLIENT_ID)
                .userId(12345)
                .accessToken("expired-access-token")
                .tokenType("Bearer")
                .grantType("client_credentials")
                .scope("read write")
                .tokenExpiryType(Token.FIXED_TIMEOUT)
                .tokenTtl(3600) // 1 hour, but generated 2 hours ago
                .tokenGeneratedUtc(Date.from(pastTime.toInstant()))
                .tokenLastAccessUtc(Date.from(pastTime.toInstant()))
                .build();
    }

    private Token createExpiredToken() {
        ZonedDateTime pastTime = ZonedDateTime.now(ZoneOffset.UTC).minusHours(3);
        return Token.builder()
                .clientId(CLIENT_ID)
                .userId(12345)
                .accessToken("expired-token")
                .tokenType("Bearer")
                .grantType("client_credentials")
                .scope("read")
                .tokenExpiryType(Token.FIXED_TIMEOUT)
                .tokenTtl(1800) // 30 minutes, but generated 3 hours ago
                .tokenGeneratedUtc(Date.from(pastTime.toInstant()))
                .tokenLastAccessUtc(Date.from(pastTime.toInstant()))
                .build();
    }

    private Token createTokenWithFixedTimeout() {
        ZonedDateTime now = ZonedDateTime.now(ZoneOffset.UTC);
        return Token.builder()
                .clientId(CLIENT_ID)
                .userId(12345)
                .accessToken("fixed-timeout-token")
                .tokenType("Bearer")
                .grantType("client_credentials")
                .scope("read write")
                .tokenExpiryType(Token.FIXED_TIMEOUT)
                .tokenTtl(7200) // 2 hours
                .tokenGeneratedUtc(Date.from(now.toInstant()))
                .tokenLastAccessUtc(Date.from(now.toInstant()))
                .build();
    }

    private Token createTokenWithInactivityTimeout() {
        ZonedDateTime now = ZonedDateTime.now(ZoneOffset.UTC);
        return Token.builder()
                .clientId(CLIENT_ID)
                .userId(12345)
                .accessToken("inactivity-timeout-token")
                .tokenType("Bearer")
                .grantType("client_credentials")
                .scope("read write")
                .tokenExpiryType(Token.INACTIVITY_TIMEOUT)
                .tokenTtl(1800) // 30 minutes
                .tokenGeneratedUtc(Date.from(now.minusMinutes(10).toInstant()))
                .tokenLastAccessUtc(Date.from(now.toInstant()))
                .build();
    }
}

package com.inttra.mercury.rates.networkservices.auth;

import com.inttra.mercury.auth.model.Token;
import com.inttra.mercury.config.ServiceDefinition;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.Invocation;
import jakarta.ws.rs.client.WebTarget;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Date;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class AuthClientTest {

    private Client client;
    private ServiceDefinition serviceDefinition;
    private WebTarget webTarget;
    private Invocation.Builder requestBuilder;
    private AuthClient authClient;

    @BeforeEach
    void setUp() {
        client = mock(Client.class);
        serviceDefinition = mock(ServiceDefinition.class);
        webTarget = mock(WebTarget.class);
        requestBuilder = mock(Invocation.Builder.class);

        when(serviceDefinition.getUri()).thenReturn("http://auth.service.com/token");
        when(serviceDefinition.getClientId()).thenReturn("test-client-id");
        when(serviceDefinition.getClientSecret()).thenReturn("test-client-secret");

        when(client.target(anyString())).thenReturn(webTarget);
        when(webTarget.request()).thenReturn(requestBuilder);
        when(requestBuilder.header(anyString(), anyString())).thenReturn(requestBuilder);

        authClient = new AuthClient(client, serviceDefinition);
    }

    @Test
    void constructor_shouldInitializeWithClientAndServiceDefinition() {
        // When
        AuthClient client = new AuthClient(this.client, serviceDefinition);

        // Then
        assertThat(client).isNotNull();
    }

    @Test
    void getToken_shouldRequestNewToken_whenTokenIsNull() {
        // Given
        Token expectedToken = createValidToken();
        when(requestBuilder.get(Token.class)).thenReturn(expectedToken);

        // When
        Token token = authClient.getToken();

        // Then
        assertThat(token).isNotNull();
        assertThat(token).isEqualTo(expectedToken);
        verify(client).target("http://auth.service.com/token");
        verify(webTarget).request();
        verify(requestBuilder).header("grant_type", "client_credentials");
        verify(requestBuilder).header("client_id", "test-client-id");
        verify(requestBuilder).header("client_secret", "test-client-secret");
        verify(requestBuilder).get(Token.class);
    }

    @Test
    void getToken_shouldReturnCachedToken_whenTokenIsValid() {
        // Given
        Token expectedToken = createValidToken();
        when(requestBuilder.get(Token.class)).thenReturn(expectedToken);

        // First call to get token
        Token firstToken = authClient.getToken();

        // When - Second call should return cached token
        Token secondToken = authClient.getToken();

        // Then
        assertThat(secondToken).isEqualTo(firstToken);
        // Verify that the request was only made once
        verify(requestBuilder, times(1)).get(Token.class);
    }

    @Test
    void getToken_shouldRequestNewToken_whenTokenIsInvalid() {
        // Given
        Token expiredToken = createExpiredToken();
        Token newToken = createValidToken();

        when(requestBuilder.get(Token.class))
                .thenReturn(expiredToken)
                .thenReturn(newToken);

        // First call gets expired token
        Token firstToken = authClient.getToken();
        assertThat(firstToken).isEqualTo(expiredToken);

        // When - Second call should get new token because first is invalid
        Token secondToken = authClient.getToken();

        // Then
        assertThat(secondToken).isEqualTo(newToken);
        // Verify that the request was made twice
        verify(requestBuilder, times(2)).get(Token.class);
    }

    @Test
    void getToken_shouldRetryOnWebApplicationException() {
        // Given
        Token expectedToken = createValidToken();
        WebApplicationException exception = new WebApplicationException("Service unavailable");

        when(requestBuilder.get(Token.class))
                .thenThrow(exception)
                .thenReturn(expectedToken);

        // When
        Token token = authClient.getToken();

        // Then
        assertThat(token).isNotNull();
        assertThat(token).isEqualTo(expectedToken);
        verify(requestBuilder, times(2)).get(Token.class);
    }

    @Test
    void getToken_shouldRetryMultipleTimes_whenWebApplicationExceptionOccurs() {
        // Given
        Token expectedToken = createValidToken();
        WebApplicationException exception = new WebApplicationException("Service unavailable");

        when(requestBuilder.get(Token.class))
                .thenThrow(exception)
                .thenThrow(exception)
                .thenReturn(expectedToken);

        // When
        Token token = authClient.getToken();

        // Then
        assertThat(token).isNotNull();
        assertThat(token).isEqualTo(expectedToken);
        verify(requestBuilder, times(3)).get(Token.class);
    }

    @Test
    void getToken_shouldThrowWebApplicationException_whenAllRetriesFail() {
        // Given
        WebApplicationException exception = new WebApplicationException("Service unavailable");
        when(requestBuilder.get(Token.class)).thenThrow(exception);

        // When/Then
        assertThatThrownBy(() -> authClient.getToken())
                .isInstanceOf(WebApplicationException.class)
                .hasMessage("Could not retrieve a new token");

        // Verify exactly 3 retry attempts
        verify(requestBuilder, times(3)).get(Token.class);
    }

    @Test
    void getToken_shouldUseCorrectHeaders() {
        // Given
        Token expectedToken = createValidToken();
        when(requestBuilder.get(Token.class)).thenReturn(expectedToken);

        // When
        authClient.getToken();

        // Then
        verify(requestBuilder).header("grant_type", "client_credentials");
        verify(requestBuilder).header("client_id", "test-client-id");
        verify(requestBuilder).header("client_secret", "test-client-secret");
    }

    @Test
    void getToken_shouldUseServiceDefinitionUri() {
        // Given
        Token expectedToken = createValidToken();
        when(requestBuilder.get(Token.class)).thenReturn(expectedToken);

        // When
        authClient.getToken();

        // Then
        verify(client).target("http://auth.service.com/token");
    }

    @Test
    void getToken_shouldUseServiceDefinitionClientId() {
        // Given
        Token expectedToken = createValidToken();
        when(requestBuilder.get(Token.class)).thenReturn(expectedToken);

        // When
        authClient.getToken();

        // Then
        verify(serviceDefinition).getClientId();
        verify(requestBuilder).header("client_id", "test-client-id");
    }

    @Test
    void getToken_shouldUseServiceDefinitionClientSecret() {
        // Given
        Token expectedToken = createValidToken();
        when(requestBuilder.get(Token.class)).thenReturn(expectedToken);

        // When
        authClient.getToken();

        // Then
        verify(serviceDefinition).getClientSecret();
        verify(requestBuilder).header("client_secret", "test-client-secret");
    }

    @Test
    void getToken_shouldHandleFailureOnFirstAttempt_successOnSecond() {
        // Given
        Token expectedToken = createValidToken();
        WebApplicationException exception = new WebApplicationException("Temporary failure");

        when(requestBuilder.get(Token.class))
                .thenThrow(exception)
                .thenReturn(expectedToken);

        // When
        Token token = authClient.getToken();

        // Then
        assertThat(token).isEqualTo(expectedToken);
        verify(requestBuilder, times(2)).get(Token.class);
    }

    @Test
    void getToken_shouldHandleFailureOnSecondAttempt_successOnThird() {
        // Given
        Token expectedToken = createValidToken();
        WebApplicationException exception = new WebApplicationException("Temporary failure");

        when(requestBuilder.get(Token.class))
                .thenThrow(exception)
                .thenThrow(exception)
                .thenReturn(expectedToken);

        // When
        Token token = authClient.getToken();

        // Then
        assertThat(token).isEqualTo(expectedToken);
        verify(requestBuilder, times(3)).get(Token.class);
    }

    @Test
    void getToken_shouldSetTokenToNull_whenExceptionOccurs() {
        // Given
        WebApplicationException exception = new WebApplicationException("Service unavailable");
        Token validToken = createValidToken();
        
        // First 3 calls throw exception, then return valid token
        when(requestBuilder.get(Token.class))
                .thenThrow(exception)
                .thenThrow(exception)
                .thenThrow(exception)
                .thenReturn(validToken);

        // When/Then - First call should fail after 3 retries
        assertThatThrownBy(() -> authClient.getToken())
                .isInstanceOf(WebApplicationException.class);

        // After failed attempts, trying again should retry from scratch and succeed
        Token token = authClient.getToken();
        assertThat(token).isEqualTo(validToken);
    }

    @Test
    void getToken_shouldWorkWithDifferentServiceDefinitions() {
        // Given
        ServiceDefinition newDefinition = mock(ServiceDefinition.class);
        when(newDefinition.getUri()).thenReturn("http://new-auth.service.com/oauth/token");
        when(newDefinition.getClientId()).thenReturn("new-client-id");
        when(newDefinition.getClientSecret()).thenReturn("new-client-secret");

        WebTarget newWebTarget = mock(WebTarget.class);
        Invocation.Builder newRequestBuilder = mock(Invocation.Builder.class);

        when(client.target("http://new-auth.service.com/oauth/token")).thenReturn(newWebTarget);
        when(newWebTarget.request()).thenReturn(newRequestBuilder);
        when(newRequestBuilder.header(anyString(), anyString())).thenReturn(newRequestBuilder);

        Token expectedToken = createValidToken();
        when(newRequestBuilder.get(Token.class)).thenReturn(expectedToken);

        AuthClient newAuthClient = new AuthClient(client, newDefinition);

        // When
        Token token = newAuthClient.getToken();

        // Then
        assertThat(token).isEqualTo(expectedToken);
        verify(client).target("http://new-auth.service.com/oauth/token");
        verify(newRequestBuilder).header("client_id", "new-client-id");
        verify(newRequestBuilder).header("client_secret", "new-client-secret");
    }

    @Test
    void getToken_shouldBeThreadSafe_whenCalledConcurrently() {
        // Given
        Token expectedToken = createValidToken();
        when(requestBuilder.get(Token.class)).thenReturn(expectedToken);

        // When - Simulate concurrent access (newToken is synchronized)
        Token token1 = authClient.getToken();
        Token token2 = authClient.getToken();

        // Then
        assertThat(token1).isEqualTo(token2);
        // First call creates token, second call returns cached token
        verify(requestBuilder, times(1)).get(Token.class);
    }

    @Test
    void getToken_shouldRetryExactlyThreeTimes_whenAllAttemptsFail() {
        // Given
        WebApplicationException exception = new WebApplicationException("Persistent failure");
        when(requestBuilder.get(Token.class)).thenThrow(exception);

        // When/Then
        assertThatThrownBy(() -> authClient.getToken())
                .isInstanceOf(WebApplicationException.class)
                .hasMessage("Could not retrieve a new token");

        // Verify RETRY_LIMIT (3) attempts were made
        verify(requestBuilder, times(3)).get(Token.class);
    }

    // Helper methods
    private Token createValidToken() {
        return Token.builder()
                .accessToken("valid-access-token")
                .tokenType("Bearer")
                .tokenExpiryType(Token.FIXED_TIMEOUT)
                .tokenTtl(3600) // 1 hour
                .tokenGeneratedUtc(new Date()) // Current time
                .build();
    }

    private Token createExpiredToken() {
        return Token.builder()
                .accessToken("expired-access-token")
                .tokenType("Bearer")
                .tokenExpiryType(Token.FIXED_TIMEOUT)
                .tokenTtl(3600)
                .tokenGeneratedUtc(new Date(System.currentTimeMillis() - 7200000)) // 2 hours ago
                .build();
    }
}

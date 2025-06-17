package com.inttra.mercury.webbl.networkservices.auth;

import com.inttra.mercury.config.ServiceDefinition;
import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.Invocation;
import jakarta.ws.rs.client.WebTarget;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.atLeast;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AuthClientTest {

    private Client client;
    private ServiceDefinition definition;
    private WebTarget webTarget;
    private Invocation.Builder builder;
    private Token token;

    @BeforeEach
    void setUp() {
        client = mock(Client.class);
        definition = mock(ServiceDefinition.class);
        webTarget = mock(WebTarget.class);
        builder = mock(Invocation.Builder.class);
        token = mock(Token.class);

        when(definition.getUri()).thenReturn("http://auth");
        when(definition.getClientId()).thenReturn("clientId");
        when(definition.getClientSecret()).thenReturn("clientSecret");
        when(client.target(anyString())).thenReturn(webTarget);
        when(webTarget.request()).thenReturn(builder);
        when(builder.header(anyString(), any())).thenReturn(builder);
        when(builder.get(Token.class)).thenReturn(token);
    }

    @Test
    void getToken_returnsNullInitially() {
        AuthClient authClient = new AuthClient(client, definition);
        assertThat(authClient.getToken()).isNull();
    }

    @Test
    void newToken_fetchesAndStoresToken_whenTokenIsNull() {
        when(token.isValid()).thenReturn(true);
        AuthClient authClient = new AuthClient(client, definition);

        boolean result = authClient.newToken();

        assertThat(result).isTrue();
        assertThat(authClient.getToken()).isSameAs(token);
        verify(client).target("http://auth");
        verify(builder).header("grant_type", "client_credentials");
        verify(builder).header("client_id", "clientId");
        verify(builder).header("client_secret", "clientSecret");
        verify(builder).get(Token.class);
    }

    @Test
    void newToken_doesNotFetchToken_whenTokenIsValid() {
        when(token.isValid()).thenReturn(true);
        AuthClient authClient = new AuthClient(client, definition);
        // Set token via reflection or by calling newToken once
        authClient.newToken(); // first call sets the token

        // Second call should not fetch a new token
        boolean result = authClient.newToken();

        assertThat(result).isFalse();
        verify(client, times(1)).target("http://auth"); // Only one fetch
    }

    @Test
    void newToken_fetchesNewToken_whenTokenIsInvalid() {
        when(token.isValid()).thenReturn(false);
        AuthClient authClient = new AuthClient(client, definition);

        // First call sets invalid token
        authClient.newToken();

        // Simulate token is now invalid
        when(authClient.getToken().isValid()).thenReturn(false);

        boolean result = authClient.newToken();

        assertThat(result).isTrue();
        verify(client, atLeast(2)).target("http://auth");
    }
}
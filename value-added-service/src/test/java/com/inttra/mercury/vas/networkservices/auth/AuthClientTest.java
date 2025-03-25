package com.inttra.mercury.vas.networkservices.auth;

import com.inttra.mercury.auth.model.Token;
import com.inttra.mercury.config.ServiceDefinition;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.Invocation;
import jakarta.ws.rs.client.WebTarget;
import jakarta.ws.rs.core.GenericType;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentMatchers;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.Spy;

import static jakarta.ws.rs.core.MediaType.APPLICATION_JSON;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class AuthClientTest {
    private static final String ID = "id";
    private static final String SECRET = "secret";
    private static final String NAME = "name";
    private static final String AUTH_URL = "url";
    private static final String ACCESS_TOKEN = "token";
    @Mock
    private Client client;

    private AuthClient authClient;

    @Mock
    WebTarget webTarget;

    @Spy
    Invocation.Builder builder;

    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);
        when(client.target(Mockito.anyString())).thenReturn(webTarget);
        when(webTarget.request()).thenReturn(builder);
       // when(builder.accept(eq(APPLICATION_JSON))).thenReturn(builder);
        when(builder.header(anyString(),any())).thenReturn(builder);
        ServiceDefinition serviceDefinition = new ServiceDefinition();
        serviceDefinition.setClientId(ID);
        serviceDefinition.setClientSecret(SECRET);
        serviceDefinition.setName(NAME);
        serviceDefinition.setUri(AUTH_URL);
        authClient = new AuthClient(client, serviceDefinition);
    }

    @Test
    public void newInstanceWithoutClientId() {
        try {
            AuthClient authClient = new AuthClient(client, new ServiceDefinition());
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("Auth Client ID"));
        }
    }

    @Test
    public void newInstanceWithoutClientSecret() {
        try {
            client = Mockito.mock(Client.class);
            ServiceDefinition serviceDefinition = new ServiceDefinition();
            serviceDefinition.setClientId(ID);
            AuthClient authClient = new AuthClient(client, serviceDefinition);
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("Auth Client Secret"));
        }
    }

    @Test
    public void getTokenFirstAttempt() {
        Token token = new Token();
        token.setClientId(ID);
        token.setAccessToken(ACCESS_TOKEN);
      Mockito.when(
            builder.get(eq(Token.class))).thenReturn(token);
        Token actualToken = authClient.getToken();
        assertEquals(token.getClientId(), actualToken.getClientId());
        assertEquals(token.getAccessToken(), actualToken.getAccessToken());
    }

    @Test
    public void getTokenAfterTwoAttempts() {
        Token token = new Token();
        token.setClientId(ID);
        token.setAccessToken(ACCESS_TOKEN);
       Mockito.when(builder.get(eq(Token.class))).thenThrow(new WebApplicationException("mocked error"))
               .thenThrow(new WebApplicationException("mocked error")).thenReturn(token);
        Token actualToken = authClient.getToken();
        assertEquals(token.getClientId(), actualToken.getClientId());
        assertEquals(token.getAccessToken(), actualToken.getAccessToken());
    }

    @Test
    public void getTokenFailure() {
        Mockito.when(
            builder.get(Mockito.any(GenericType.class))).thenThrow(new WebApplicationException("mocked error"));
        try {
            Token actualToken = authClient.getToken();
        } catch (WebApplicationException e) {
            assertEquals("Could not retrieve a new token", e.getMessage());
        }
    }
}

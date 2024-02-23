package com.inttra.mercury.vas.networkservices.auth;

import com.inttra.mercury.auth.model.Token;
import com.inttra.mercury.config.ServiceDefinition;
import mockit.Expectations;
import mockit.Mocked;
import org.junit.Before;
import org.junit.Test;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.Invocation;
import jakarta.ws.rs.client.WebTarget;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class AuthClientTest {
    private static final String ID = "id";
    private static final String SECRET = "secret";
    private static final String NAME = "name";
    private static final String AUTH_URL = "url";
    private static final String ACCESS_TOKEN = "token";
    @Mocked
    private Client client;

    private AuthClient authClient;

    @Before
    public void setup() {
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
    public void newInstanceWithoutClientSecret(@Mocked Client client) {
        try {
            ServiceDefinition serviceDefinition = new ServiceDefinition();
            serviceDefinition.setClientId(ID);
            AuthClient authClient = new AuthClient(client, serviceDefinition);
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("Auth Client Secret"));
        }
    }

    @Test
    public void getTokenFirstAttempt(@Mocked WebTarget webTarget,
                                     @Mocked Invocation.Builder builder) {
        Token token = new Token();
        token.setClientId(ID);
        token.setAccessToken(ACCESS_TOKEN);
        new Expectations() {{
            builder.get(Token.class);
            result = token;
        }};
        Token actualToken = authClient.getToken();
        assertEquals(token.getClientId(), actualToken.getClientId());
        assertEquals(token.getAccessToken(), actualToken.getAccessToken());
    }

    @Test
    public void getTokenAfterTwoAttempts(@Mocked WebTarget webTarget,
                                         @Mocked Invocation.Builder builder) {
        Token token = new Token();
        token.setClientId(ID);
        token.setAccessToken(ACCESS_TOKEN);
        new Expectations() {{
            builder.get(Token.class);
            result = new WebApplicationException("mocked error");
            builder.get(Token.class);
            result = new WebApplicationException("mocked error");
            builder.get(Token.class);
            result = token;
        }};
        Token actualToken = authClient.getToken();
        assertEquals(token.getClientId(), actualToken.getClientId());
        assertEquals(token.getAccessToken(), actualToken.getAccessToken());
    }

    @Test
    public void getTokenFailure(@Mocked WebTarget webTarget,
                                @Mocked Invocation.Builder builder) {
        new Expectations() {{
            builder.get(Token.class);
            result = new WebApplicationException("mocked error");
        }};
        try {
            Token actualToken = authClient.getToken();
        } catch (WebApplicationException e) {
            assertEquals("Could not retrieve a new token", e.getMessage());
        }
    }
}

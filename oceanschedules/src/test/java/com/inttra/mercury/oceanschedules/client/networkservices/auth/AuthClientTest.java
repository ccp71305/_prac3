package com.inttra.mercury.oceanschedules.client.networkservices.auth;

import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.oceanschedules.client.networkservices.auth.model.Token;
import mockit.Expectations;
import mockit.Mocked;
import org.junit.Before;
import org.junit.Test;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.Invocation;
import jakarta.ws.rs.client.WebTarget;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class AuthClientTest {

    @Mocked
    Client client;

    @Mocked
    WebTarget webTarget;

    @Mocked
    Invocation.Builder builder;

    @Mocked
    Token token;

    ServiceDefinition authServiceDefinition;
    AuthClient authclient;

    @Before
    public void setUp() throws Exception {
        authServiceDefinition = new ServiceDefinition();
        authServiceDefinition.setClientId("id");
        authServiceDefinition.setClientSecret("secret");
        authServiceDefinition.setName("auth");
        authServiceDefinition.setUri("http://inttra.com/auth");
        authclient = new AuthClient(client, authServiceDefinition);
    }

    @Test
    public void newTokenWhenTokenIsNull() {
        new Expectations() {{
            client.target(anyString); result = webTarget;
            webTarget.request(); result = builder;
            builder.header(anyString, any); result = builder;
            builder.get(Token.class); result = token;
        }};

        assertNull(authclient.getToken());
        assertTrue(authclient.newToken());
        assertEquals(token, authclient.getToken());
    }

    @Test
    public void newTokenWhenTokenIsInvalid() throws Exception {
        new Expectations() {{
            client.target(anyString); result = webTarget;
            webTarget.request(); result = builder;
            builder.header(anyString, any); result = builder;
            builder.get(Token.class); result = token;
        }};
        authclient.newToken();
        assertNotNull(authclient.getToken());

        new Expectations() {{
            token.isValid(); result = false;
            client.target(anyString); result = webTarget;
            webTarget.request(); result = builder;
            builder.header(anyString, any); result = builder;
            builder.get(Token.class); result = token;
        }};

        assertTrue(authclient.newToken());
        assertEquals(token, authclient.getToken());
    }

    @Test
    public void noNewToken() throws Exception {
        new Expectations() {{
            client.target(anyString); result = webTarget;
            webTarget.request(); result = builder;
            builder.header(anyString, any); result = builder;
            builder.get(Token.class); result = token;
        }};
        authclient.newToken();
        assertNotNull(authclient.getToken());

        new Expectations() {{
            token.isValid(); result = true;
        }};

        assertFalse(authclient.newToken());
        assertEquals(token, authclient.getToken());
    }

    @Test(expected = WebApplicationException.class)
    public void newTokenWithFailure() {
        String error = "Mocked error";
        new Expectations() {{
            client.target(anyString); result = webTarget;
            webTarget.request(); result = builder;
            builder.header(anyString, any); result = builder;
            builder.get(Token.class); result = new WebApplicationException(error, 500);
        }};

        authclient.newToken();
    }
}
package com.inttra.mercury.oceanschedules.client.auth;

import com.inttra.mercury.config.ServiceDefinition;
import mockit.Expectations;
import mockit.Mocked;
import mockit.integration.junit4.JMockit;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.internal.util.reflection.FieldSetter;

import javax.ws.rs.WebApplicationException;
import javax.ws.rs.client.Client;
import javax.ws.rs.client.Invocation;
import javax.ws.rs.client.WebTarget;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

@RunWith(JMockit.class)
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
        boolean result = authclient.newToken();
        assertTrue(result);
        assertEquals(token, authclient.getToken());
    }

    @Test
    public void newTokenWhenTokenIsInvalid() throws Exception {
        FieldSetter.setField(authclient, authclient.getClass().getDeclaredField("token"), token );
        assertNotNull(authclient.getToken());

        new Expectations() {{
            token.isValid(); result = false;
            client.target(anyString); result = webTarget;
            webTarget.request(); result = builder;
            builder.header(anyString, any); result = builder;
            builder.get(Token.class); result = token;
        }};

        boolean result = authclient.newToken();
        assertTrue(result);
        assertEquals(token, authclient.getToken());
    }

    @Test
    public void noNewToken() throws Exception {
        FieldSetter.setField(authclient, authclient.getClass().getDeclaredField("token"), token );
        assertNotNull(authclient.getToken());

        new Expectations() {{
            token.isValid(); result = true;
        }};

        boolean result = authclient.newToken();
        assertFalse(result);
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
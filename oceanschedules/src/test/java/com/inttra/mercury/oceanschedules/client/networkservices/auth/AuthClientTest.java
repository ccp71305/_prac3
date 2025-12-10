package com.inttra.mercury.oceanschedules.client.networkservices.auth;

import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.oceanschedules.client.networkservices.auth.model.Token;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.Invocation;
import jakarta.ws.rs.client.WebTarget;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class AuthClientTest {

    @Mock
    Client client;

    @Mock
    WebTarget webTarget;

    @Mock
    Invocation.Builder builder;

    @Mock
    Token token;

    ServiceDefinition authServiceDefinition;
    AuthClient authclient;

    @BeforeEach
    public void setUp() {
        authServiceDefinition = new ServiceDefinition();
        authServiceDefinition.setClientId("id");
        authServiceDefinition.setClientSecret("secret");
        authServiceDefinition.setName("auth");
        authServiceDefinition.setUri("http://inttra.com/auth");
        authclient = new AuthClient(client, authServiceDefinition);
    }

    @Test
    public void newTokenWhenTokenIsNull() {
        when(client.target(anyString())).thenReturn(webTarget);
        when(webTarget.request()).thenReturn(builder);
        when(builder.header(anyString(), any())).thenReturn(builder);
        when(builder.get(Token.class)).thenReturn(token);

        assertNull(authclient.getToken());
        assertTrue(authclient.newToken());
        assertEquals(token, authclient.getToken());
    }

    @Test
    public void newTokenWhenTokenIsInvalid() {
        when(client.target(anyString())).thenReturn(webTarget);
        when(webTarget.request()).thenReturn(builder);
        when(builder.header(anyString(), any())).thenReturn(builder);
        when(builder.get(Token.class)).thenReturn(token);
        authclient.newToken();
        assertNotNull(authclient.getToken());

        when(token.isValid()).thenReturn(false);
        when(client.target(anyString())).thenReturn(webTarget);
        when(webTarget.request()).thenReturn(builder);
        when(builder.header(anyString(), any())).thenReturn(builder);
        when(builder.get(Token.class)).thenReturn(token);

        assertTrue(authclient.newToken());
        assertEquals(token, authclient.getToken());
    }

    @Test
    public void noNewToken() {
        when(client.target(anyString())).thenReturn(webTarget);
        when(webTarget.request()).thenReturn(builder);
        when(builder.header(anyString(), any())).thenReturn(builder);
        when(builder.get(Token.class)).thenReturn(token);
        authclient.newToken();
        assertNotNull(authclient.getToken());

        when(token.isValid()).thenReturn(true);

        assertFalse(authclient.newToken());
        assertEquals(token, authclient.getToken());
    }

    @Test
    public void newTokenWithFailure() {
        String error = "Mocked error";
        when(client.target(anyString())).thenReturn(webTarget);
        when(webTarget.request()).thenReturn(builder);
        when(builder.header(anyString(), any())).thenReturn(builder);
        when(builder.get(Token.class)).thenThrow(new WebApplicationException(error, 500));

        assertThrows(WebApplicationException.class, () -> {
            authclient.newToken();
        });
    }
}
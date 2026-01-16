package com.inttra.mercury.cargo.visibility.networkservices.auth;

import com.inttra.mercury.config.ServiceDefinition;
import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.Invocation;
import jakarta.ws.rs.client.WebTarget;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.slf4j.Logger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AuthClientTest {
    @Mock
    private Client client;
    @Mock
    private ServiceDefinition definition;
    @Mock
    private WebTarget webTarget;
    @Mock
    private Invocation.Builder builder;
    @Mock
    private Logger log;

    private AuthClient authClient;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        when(definition.getUri()).thenReturn("http://localhost:8080/auth");
        when(definition.getClientId()).thenReturn("clientId");
        when(definition.getClientSecret()).thenReturn("clientSecret");
        authClient = new AuthClient(client, definition);
    }

    /**
     * Verifies that getToken returns null when no token is set initially.
     */
    @Test
    void getToken_returnsNullInitially() {
        assertNull(authClient.getToken());
    }

    /**
     * Ensures newToken fetches and sets a new token when none exists.
     */
    @Test
    void newToken_returnsTrue_andSetsToken_whenTokenIsNull() {
        when(client.target(anyString())).thenReturn(webTarget);
        when(webTarget.request()).thenReturn(builder);
        when(builder.header(eq("grant_type"), eq("client_credentials"))).thenReturn(builder);
        when(builder.header(eq("client_id"), eq("clientId"))).thenReturn(builder);
        when(builder.header(eq("client_secret"), eq("clientSecret"))).thenReturn(builder);
        Token dummyToken = Token.builder().tokenExpiryType(Token.FIXED_TIMEOUT).tokenTtl(60).tokenGeneratedUtc(new java.util.Date()).build();
        when(builder.get(Token.class)).thenReturn(dummyToken);

        boolean result = authClient.newToken();
        assertTrue(result);
        assertEquals(dummyToken, authClient.getToken());
    }

    /**
     * Checks that newToken does not fetch a new token if the current token is valid.
     */
    @Test
    void newToken_returnsFalse_whenTokenIsValid() throws Exception {
        Token validToken = spy(Token.builder().tokenExpiryType(Token.FIXED_TIMEOUT).tokenTtl(60).tokenGeneratedUtc(new java.util.Date(System.currentTimeMillis() - 1000)).build());
        AuthClient clientWithToken = new AuthClient(client, definition);
        // Set the token field directly using reflection
        java.lang.reflect.Field tokenField = AuthClient.class.getDeclaredField("token");
        tokenField.setAccessible(true);
        tokenField.set(clientWithToken, validToken);
        doReturn(true).when(validToken).isValid();
        boolean result = clientWithToken.newToken();
        assertFalse(result);
        assertEquals(validToken, clientWithToken.getToken());
        // Verify that no HTTP call is made
        verify(client, never()).target(anyString());
    }

    /**
     * Ensures newToken fetches and replaces the token if the current token is invalid.
     */
    @Test
    void newToken_returnsTrue_andReplacesToken_whenTokenIsInvalid() throws Exception {
        Token invalidToken = spy(Token.builder().tokenExpiryType(Token.FIXED_TIMEOUT).tokenTtl(1).tokenGeneratedUtc(new java.util.Date(System.currentTimeMillis() - 100000)).build());
        AuthClient clientWithToken = new AuthClient(client, definition);
        // Set the token field directly using reflection
        java.lang.reflect.Field tokenField = AuthClient.class.getDeclaredField("token");
        tokenField.setAccessible(true);
        tokenField.set(clientWithToken, invalidToken);
        doReturn(false).when(invalidToken).isValid();
        when(client.target(anyString())).thenReturn(webTarget);
        when(webTarget.request()).thenReturn(builder);
        when(builder.header(eq("grant_type"), eq("client_credentials"))).thenReturn(builder);
        when(builder.header(eq("client_id"), eq("clientId"))).thenReturn(builder);
        when(builder.header(eq("client_secret"), eq("clientSecret"))).thenReturn(builder);
        Token dummyToken = Token.builder().tokenExpiryType(Token.FIXED_TIMEOUT).tokenTtl(60).tokenGeneratedUtc(new java.util.Date()).build();
        when(builder.get(Token.class)).thenReturn(dummyToken);
        boolean result = clientWithToken.newToken();
        assertTrue(result);
        // The token should now be the dummyToken
        assertEquals(dummyToken, clientWithToken.getToken());
    }
}

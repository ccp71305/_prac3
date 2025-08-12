package com.inttra.mercury.booking.bridge.networkservices;

import com.inttra.mercury.booking.bridge.networkservices.auth.AuthClient;
import com.inttra.mercury.booking.bridge.networkservices.auth.Token;
import com.inttra.mercury.config.ServiceDefinition;
import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.Invocation;
import jakarta.ws.rs.client.WebTarget;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Calendar;
import java.util.Date;
import java.util.TimeZone;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class AuthClientTest {

    ServiceDefinition definition;

    @Mock
    Client client;

    @Mock
    WebTarget target;

    @Mock
    Invocation.Builder builder;

    Token token;

    AuthClient authClient;

    @BeforeEach
    void setUp() {
        definition = new ServiceDefinition("test", "url");
        token = Token.builder().build();
        authClient = new AuthClient(client, definition);
    }

    @Test
    public void testInvalidToken() {
        doReturn(target).when(client).target(anyString());
        doReturn(builder).when(target).request();
        doReturn(builder).when(builder).header(any(), any());
        populateToken(false);
        doReturn(token).when(builder).get(Token.class);
        assertTrue(authClient.newToken());
        verify(client).target(anyString());
        verify(target).request();

        // Test Valid Token
        assertFalse(authClient.newToken());
        assertNotNull(authClient.getToken());
        token.setTokenTtl(-12);
        assertTrue(authClient.newToken());
    }

    @Test
    public void testTokenValuesWithExpiration() {
        doReturn(target).when(client).target(anyString());
        doReturn(builder).when(target).request();
        doReturn(builder).when(builder).header(any(), any());
        populateToken(true);
        token.setTokenExpiryType(Token.INACTIVITY_TIMEOUT);
        doReturn(token).when(builder).get(Token.class);
        assertTrue(authClient.newToken());
        verify(client).target(anyString());
        assertFalse(authClient.newToken());
        assertNotNull(token.getClientId());
        assertNotNull(token.getTokenGeneratedUtc());
        assertNotNull(token.getTokenExpiryType());
        assertNotNull(token.getClientId());
        assertNotNull(token.getScope());
        assertNotNull(token.getUserId());
        assertNotNull(token.getAccessToken());
        assertNotNull(token.getTokenType());
        assertNotNull(token.getGrantType());
        assertNotNull(token.getTokenGeneratedUtc());
        assertNotNull(token.getTokenLastAccessUtc());
    }

    private void populateToken(boolean builder) {
        if(builder) {
            Calendar calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
            token = Token.builder()
                    .tokenGeneratedUtc(calendar.getTime())
                    .tokenTtl(2)
                    .tokenExpiryType(Token.FIXED_TIMEOUT)
                    .clientId("123")
                    .scope("scope1")
                    .userId(456)
                    .accessToken("accessToken")
                    .tokenType("tokenType")
                    .grantType("grantType")
                    .tokenLastAccessUtc(new Date())
                    .tokenGeneratedUtc(new Date())
                    .build();
        } else {
            token = new Token();
            Calendar calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
            token.setTokenGeneratedUtc(calendar.getTime());
            token.setTokenTtl(2);
            token.setTokenExpiryType(Token.FIXED_TIMEOUT);
            token.setClientId("123");
            token.setScope("scope1");
            token.setUserId(456);
            token.setAccessToken("dummy");
            token.setTokenType("tokenType");
            token.setGrantType("grantType");
            token.setTokenGeneratedUtc(new Date());
            token.setTokenLastAccessUtc(new Date());
        }

    }
}
package com.inttra.mercury.rates.networkservices;

import com.inttra.mercury.auth.model.Token;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.rates.networkservices.auth.AuthClient;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.Invocation;
import jakarta.ws.rs.client.WebTarget;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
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
    private Token mockToken;

    @InjectMocks
    private AuthClient authClient;
    
    @Mock
    Invocation.Builder invocationBuilder;
    

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        when(definition.getUri()).thenReturn("http://mock-uri");
        when(definition.getClientId()).thenReturn("mock-client-id");
        when(definition.getClientSecret()).thenReturn("mock-client-secret");
        when(client.target("http://mock-uri")).thenReturn(webTarget);
        when(webTarget.request()).thenReturn(invocationBuilder);
        when(invocationBuilder.header(anyString(), anyString())).thenReturn(invocationBuilder);
        when(invocationBuilder.get(Token.class)).thenReturn(mockToken);
        when(mockToken.isValid()).thenReturn(true);
    }

    @Test
    void testGetToken_NewToken() {
        when(mockToken.isValid()).thenReturn(false);
        when(webTarget.request().header(anyString(), anyString()).get(Token.class)).thenReturn(mockToken);

        Token token = authClient.getToken();

        assertNotNull(token);
        verify(webTarget, times(2)).request();
    }

    
    @Test
    void testNewToken_Success() {
        when(webTarget.request().header(anyString(), anyString()).get(Token.class)).thenReturn(mockToken);

        Token token = authClient.getToken();

        assertNotNull(token);
        verify(webTarget, times(2)).request();
    }

    @Test
    void testNewToken_Failure() {
        when(webTarget.request().header(anyString(), anyString()).get(Token.class))
                .thenThrow(new WebApplicationException("Mock exception"));

        WebApplicationException exception = assertThrows(WebApplicationException.class, () -> authClient.getToken());

        assertEquals("Could not retrieve a new token", exception.getMessage());
        verify(webTarget, times(4)).request();
    }

    @Test
    void testNewToken_RetryLimitExceeded() {
        when(webTarget.request().header(anyString(), anyString()).get(Token.class))
                .thenThrow(new WebApplicationException("Mock exception"));

        assertThrows(WebApplicationException.class, () -> authClient.getToken());
        verify(webTarget, times(4)).request();
    }
}
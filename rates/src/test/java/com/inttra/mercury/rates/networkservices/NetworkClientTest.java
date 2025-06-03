package com.inttra.mercury.rates.networkservices;

import com.inttra.mercury.auth.model.Token;
import com.inttra.mercury.rates.networkservices.auth.AuthClient;
import jakarta.ws.rs.NotAuthorizedException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.Invocation;
import jakarta.ws.rs.client.WebTarget;
import jakarta.ws.rs.core.GenericType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class NetworkClientTest {

    @Mock
    private Client client;

    @Mock
    private AuthClient authClient;

    @Mock
    private WebTarget webTarget;

    @Mock
    private Invocation.Builder invocationBuilder;

    @Mock
    private Token token;

    @InjectMocks
    private NetworkClient networkClient;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        when(client.target(anyString())).thenReturn(webTarget);
        when(webTarget.queryParam(anyString(), any())).thenReturn(webTarget);
        when(webTarget.request()).thenReturn(invocationBuilder);
        when(invocationBuilder.header(anyString(), any())).thenReturn(invocationBuilder);
        when(invocationBuilder.accept(anyString())).thenReturn(invocationBuilder);
        when(authClient.getToken()).thenReturn(token);
        when(token.getTokenType()).thenReturn("Bearer");
        when(token.getAccessToken()).thenReturn("mockAccessToken");
        when(webTarget.getUri()).thenReturn(java.net.URI.create("http://mock-url"));
    }

    @Test
    void testGet_Success() {
        GenericType<String> responseType = new GenericType<>() {};
        when(invocationBuilder.get(responseType)).thenReturn("mockResponse");

        String result = networkClient.get("http://mock-url", null, responseType);

        assertEquals("mockResponse", result);
        verify(invocationBuilder, times(1)).get(responseType);
    }

    @Test
    void testGet_RetryableError() {
        GenericType<String> responseType = new GenericType<>() {};
        when(invocationBuilder.get(responseType)).thenThrow(new NotAuthorizedException("Mock error"));

        WebApplicationException exception = assertThrows(WebApplicationException.class, () ->
                networkClient.get("http://mock-url", null, responseType)
        );

        assertEquals("Error calling http://mock-url after 2 retries.", exception.getMessage());
        verify(invocationBuilder, times(2)).get(responseType);
    }

    @Test
    void testGet_NonRetryableError() {
        GenericType<String> responseType = new GenericType<>() {};
        when(invocationBuilder.get(responseType)).thenThrow(new WebApplicationException("Mock error"));

        String result = networkClient.get("http://mock-url", null, responseType);

        assertNull(result);
        verify(invocationBuilder, times(1)).get(responseType);
    }

 
}
package com.inttra.mercury.cargo.visibility.networkservices;

import com.inttra.mercury.cargo.visibility.networkservices.auth.AuthClient;
import com.inttra.mercury.cargo.visibility.networkservices.auth.Token;
import com.inttra.mercury.cargo.visibility.networkservices.exception.NetworkServicesException;
import jakarta.ws.rs.NotAuthorizedException;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.ProcessingException;
import jakarta.ws.rs.ServerErrorException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.Entity;
import jakarta.ws.rs.client.Invocation;
import jakarta.ws.rs.client.WebTarget;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MultivaluedMap;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.net.SocketTimeoutException;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class NetworkServiceClientTest {
    @Mock
    private AuthClient authClient;
    @Mock
    private Client client;
    @Mock
    private WebTarget webTarget;
    @Mock
    private Invocation.Builder builder;
    @Mock
    private Token token;

    private NetworkServiceClient serviceClient;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        serviceClient = new NetworkServiceClient(client, authClient);
    }

    @Test
    void post_withClass_returnsResponse() {
        when(client.target(anyString())).thenReturn(webTarget);
        when(webTarget.request()).thenReturn(builder);
        when(authClient.getToken()).thenReturn(token);
        when(token.isValid()).thenReturn(true);
        when(token.getTokenType()).thenReturn("Bearer");
        when(token.getAccessToken()).thenReturn("abc");
        when(builder.header(anyString(), any())).thenReturn(builder);
        when(builder.accept(anyString())).thenReturn(builder);
        when(builder.post(any(Entity.class), eq(String.class))).thenReturn("response");
        String result = serviceClient.post("url", "payload", String.class);
        assertEquals("response", result);
    }

    @Test
    void post_withGenericType_returnsResponse() {
        GenericType<String> genericType = new GenericType<String>() {
        };
        when(client.target(anyString())).thenReturn(webTarget);
        when(webTarget.request()).thenReturn(builder);
        when(authClient.getToken()).thenReturn(token);
        when(token.isValid()).thenReturn(true);
        when(token.getTokenType()).thenReturn("Bearer");
        when(token.getAccessToken()).thenReturn("abc");
        when(builder.header(anyString(), any())).thenReturn(builder);
        when(builder.accept(anyString())).thenReturn(builder);
        when(builder.post(any(Entity.class), eq(genericType))).thenReturn("response");
        String result = serviceClient.post("url", "payload", genericType);
        assertEquals("response", result);
    }

    @Test
    void get_withClass_returnsOptionalResponse() {
        MultivaluedMap<String, String> params = mock(MultivaluedMap.class);
        when(client.target(anyString())).thenReturn(webTarget);
        when(webTarget.request()).thenReturn(builder);
        when(authClient.getToken()).thenReturn(token);
        when(token.isValid()).thenReturn(true);
        when(token.getTokenType()).thenReturn("Bearer");
        when(token.getAccessToken()).thenReturn("abc");
        when(builder.header(anyString(), any())).thenReturn(builder);
        when(builder.accept(anyString())).thenReturn(builder);
        when(builder.get(String.class)).thenReturn("response");
        Optional<String> result = serviceClient.get("url", params, String.class);
        assertTrue(result.isPresent());
        assertEquals("response", result.get());
    }

    @Test
    void get_withGenericType_returnsOptionalResponse() {
        MultivaluedMap<String, String> params = mock(MultivaluedMap.class);
        GenericType<String> genericType = new GenericType<String>() {
        };
        when(client.target(anyString())).thenReturn(webTarget);
        when(webTarget.request()).thenReturn(builder);
        when(authClient.getToken()).thenReturn(token);
        when(token.isValid()).thenReturn(true);
        when(token.getTokenType()).thenReturn("Bearer");
        when(token.getAccessToken()).thenReturn("abc");
        when(builder.header(anyString(), any())).thenReturn(builder);
        when(builder.accept(anyString())).thenReturn(builder);
        when(builder.get(genericType)).thenReturn("response");
        Optional<String> result = serviceClient.get("url", params, genericType);
        assertTrue(result.isPresent());
        assertEquals("response", result.get());
    }

    @Test
    void postInternal_retriesOnProcessingException_thenSucceeds() {
        when(client.target(anyString())).thenReturn(webTarget);
        when(webTarget.request()).thenReturn(builder);
        when(authClient.getToken()).thenReturn(token);
        when(token.isValid()).thenReturn(true);
        when(token.getTokenType()).thenReturn("Bearer");
        when(token.getAccessToken()).thenReturn("abc");
        when(builder.header(anyString(), any())).thenReturn(builder);
        when(builder.accept(anyString())).thenReturn(builder);
        when(builder.post(any(Entity.class), eq(String.class)))
                .thenThrow(new ProcessingException(new SocketTimeoutException("timeout")))
                .thenReturn("response");
        String result = serviceClient.post("url", "payload", String.class);
        assertEquals("response", result);
    }

    @Test
    void postInternal_throwsAfterMaxRetries() {
        when(client.target(anyString())).thenReturn(webTarget);
        when(webTarget.request()).thenReturn(builder);
        when(authClient.getToken()).thenReturn(token);
        when(token.isValid()).thenReturn(true);
        when(token.getTokenType()).thenReturn("Bearer");
        when(token.getAccessToken()).thenReturn("abc");
        when(builder.header(anyString(), any())).thenReturn(builder);
        when(builder.accept(anyString())).thenReturn(builder);
        when(builder.post(any(Entity.class), eq(String.class)))
                .thenThrow(new ProcessingException(new SocketTimeoutException("timeout")))
                .thenThrow(new ProcessingException(new SocketTimeoutException("timeout")))
                .thenThrow(new ProcessingException(new SocketTimeoutException("timeout")));
        NetworkServicesException ex = assertThrows(NetworkServicesException.class, () ->
                serviceClient.post("url", "payload", String.class));
        assertTrue(ex.getMessage().contains("Could not connect/retrieve"));
    }

    @Test
    void postInternal_handlesNotAuthorizedException_andRetries() {
        when(client.target(anyString())).thenReturn(webTarget);
        when(webTarget.request()).thenReturn(builder);
        when(authClient.getToken()).thenReturn(token);
        when(token.isValid()).thenReturn(true);
        when(token.getTokenType()).thenReturn("Bearer");
        when(token.getAccessToken()).thenReturn("abc");
        when(builder.header(anyString(), any())).thenReturn(builder);
        when(builder.accept(anyString())).thenReturn(builder);
        when(builder.post(any(Entity.class), eq(String.class)))
                .thenThrow(new NotAuthorizedException("not authorized"))
                .thenReturn("response");
        when(authClient.newToken()).thenReturn(true);
        String result = serviceClient.post("url", "payload", String.class);
        assertEquals("response", result);
    }

    @Test
    void postInternal_handlesServerErrorException_andThrowsAfterRetries() {
        when(client.target(anyString())).thenReturn(webTarget);
        when(webTarget.request()).thenReturn(builder);
        when(authClient.getToken()).thenReturn(token);
        when(token.isValid()).thenReturn(true);
        when(token.getTokenType()).thenReturn("Bearer");
        when(token.getAccessToken()).thenReturn("abc");
        when(builder.header(anyString(), any())).thenReturn(builder);
        when(builder.accept(anyString())).thenReturn(builder);
        when(builder.post(any(Entity.class), eq(String.class)))
                .thenThrow(new ServerErrorException("server error", 500))
                .thenThrow(new ServerErrorException("server error", 500))
                .thenThrow(new ServerErrorException("server error", 500));
        NetworkServicesException ex = assertThrows(NetworkServicesException.class, () ->
                serviceClient.post("url", "payload", String.class));
        assertTrue(ex.getMessage().contains("Could not connect/retrieve"));
    }

    @Test
    void postInternal_handlesNotFoundException_andThrowsAfterRetries() {
        when(client.target(anyString())).thenReturn(webTarget);
        when(webTarget.request()).thenReturn(builder);
        when(authClient.getToken()).thenReturn(token);
        when(token.isValid()).thenReturn(true);
        when(token.getTokenType()).thenReturn("Bearer");
        when(token.getAccessToken()).thenReturn("abc");
        when(builder.header(anyString(), any())).thenReturn(builder);
        when(builder.accept(anyString())).thenReturn(builder);
        when(builder.post(any(Entity.class), eq(String.class)))
                .thenThrow(new NotFoundException("not found"))
                .thenThrow(new NotFoundException("not found"))
                .thenThrow(new NotFoundException("not found"));
        NetworkServicesException ex = assertThrows(NetworkServicesException.class, () ->
                serviceClient.post("url", "payload", String.class));
        assertTrue(ex.getMessage().contains("Could not connect/retrieve"));
    }

    @Test
    void postInternal_handlesWebApplicationException_andThrowsImmediately() {
        when(client.target(anyString())).thenReturn(webTarget);
        when(webTarget.request()).thenReturn(builder);
        when(authClient.getToken()).thenReturn(token);
        when(token.isValid()).thenReturn(true);
        when(token.getTokenType()).thenReturn("Bearer");
        when(token.getAccessToken()).thenReturn("abc");
        when(builder.header(anyString(), any())).thenReturn(builder);
        when(builder.accept(anyString())).thenReturn(builder);
        when(builder.post(any(Entity.class), eq(String.class)))
                .thenThrow(new WebApplicationException("web app error"));
        assertThrows(WebApplicationException.class, () ->
                serviceClient.post("url", "payload", String.class));
    }

    @Test
    void getInternal_retriesOnProcessingException_thenSucceeds() {
        MultivaluedMap<String, String> params = mock(MultivaluedMap.class);
        when(client.target(anyString())).thenReturn(webTarget);
        when(webTarget.request()).thenReturn(builder);
        when(authClient.getToken()).thenReturn(token);
        when(token.isValid()).thenReturn(true);
        when(token.getTokenType()).thenReturn("Bearer");
        when(token.getAccessToken()).thenReturn("abc");
        when(builder.header(anyString(), any())).thenReturn(builder);
        when(builder.accept(anyString())).thenReturn(builder);
        when(builder.get(String.class))
                .thenThrow(new ProcessingException(new SocketTimeoutException("timeout")))
                .thenReturn("response");
        Optional<String> result = serviceClient.get("url", params, String.class);
        assertTrue(result.isPresent());
        assertEquals("response", result.get());
    }

    @Test
    void getInternal_handlesNotFoundException_andReturnsEmpty() {
        MultivaluedMap<String, String> params = mock(MultivaluedMap.class);
        when(client.target(anyString())).thenReturn(webTarget);
        when(webTarget.request()).thenReturn(builder);
        when(authClient.getToken()).thenReturn(token);
        when(token.isValid()).thenReturn(true);
        when(token.getTokenType()).thenReturn("Bearer");
        when(token.getAccessToken()).thenReturn("abc");
        when(builder.header(anyString(), any())).thenReturn(builder);
        when(builder.accept(anyString())).thenReturn(builder);
        when(builder.get(String.class))
                .thenThrow(new NotFoundException("not found"));
        Optional<String> result = serviceClient.get("url", params, String.class);
        assertTrue(result.isEmpty());
    }

    @Test
    void prepareAuthenticatedRequest_fetchesNewTokenIfInvalid() {
        when(authClient.getToken()).thenReturn(token);
        when(token.isValid()).thenReturn(false).thenReturn(true);
        when(token.getTokenType()).thenReturn("Bearer");
        when(token.getAccessToken()).thenReturn("abc");
        when(authClient.newToken()).thenReturn(true);
        when(builder.header(anyString(), any())).thenReturn(builder);
        when(builder.accept(anyString())).thenReturn(builder);
        when(webTarget.request()).thenReturn(builder);
        Invocation.Builder result = serviceClient.prepareAuthenticatedRequest(webTarget);
        assertNotNull(result);
    }

    @Test
    void prepareWebTarget_handlesNullAndEmptyParams() {
        // Ensure client.target returns a non-null WebTarget
        when(client.target(anyString())).thenReturn(webTarget);
        WebTarget result = serviceClient.prepareWebTarget("url", null);
        assertNotNull(result);
        MultivaluedMap<String, String> params = mock(MultivaluedMap.class);
        when(params.entrySet()).thenReturn(Collections.emptySet());
        result = serviceClient.prepareWebTarget("url", params);
        assertNotNull(result);
    }

    @Test
    void prepareWebTarget_handlesNullKeyInParams() {
        when(client.target(anyString())).thenReturn(webTarget);
        MultivaluedMap<String, String> params = mock(MultivaluedMap.class);
        Map.Entry<String, List<String>> entry = mock(Map.Entry.class);
        when(entry.getKey()).thenReturn(null);
        when(entry.getValue()).thenReturn(List.of("value1"));
        when(params.entrySet()).thenReturn(Collections.singleton(entry));

        WebTarget result = serviceClient.prepareWebTarget("url", params);

        assertNotNull(result);
        verify(webTarget, never()).queryParam(anyString(), any());
    }

    @Test
    void prepareWebTarget_handlesNullValuesInParams() {
        when(client.target(anyString())).thenReturn(webTarget);
        MultivaluedMap<String, String> params = mock(MultivaluedMap.class);
        Map.Entry<String, List<String>> entry = mock(Map.Entry.class);
        when(entry.getKey()).thenReturn("key1");
        when(entry.getValue()).thenReturn(null);
        when(params.entrySet()).thenReturn(Collections.singleton(entry));

        WebTarget result = serviceClient.prepareWebTarget("url", params);

        assertNotNull(result);
        verify(webTarget, never()).queryParam(anyString(), any());
    }

    @Test
    void prepareWebTarget_handlesEmptyValuesInParams() {
        when(client.target(anyString())).thenReturn(webTarget);
        MultivaluedMap<String, String> params = mock(MultivaluedMap.class);
        Map.Entry<String, List<String>> entry = mock(Map.Entry.class);
        when(entry.getKey()).thenReturn("key1");
        when(entry.getValue()).thenReturn(Collections.emptyList());
        when(params.entrySet()).thenReturn(Collections.singleton(entry));

        WebTarget result = serviceClient.prepareWebTarget("url", params);

        assertNotNull(result);
        verify(webTarget, never()).queryParam(anyString(), any());
    }

    @Test
    void prepareWebTarget_handlesSingleValueInParams() {
        when(client.target(anyString())).thenReturn(webTarget);
        when(webTarget.queryParam(anyString(), any())).thenReturn(webTarget);
        MultivaluedMap<String, String> params = mock(MultivaluedMap.class);
        Map.Entry<String, List<String>> entry = mock(Map.Entry.class);
        when(entry.getKey()).thenReturn("key1");
        when(entry.getValue()).thenReturn(Collections.singletonList("value1"));
        when(params.entrySet()).thenReturn(Collections.singleton(entry));

        WebTarget result = serviceClient.prepareWebTarget("url", params);

        assertNotNull(result);
        verify(webTarget).queryParam("key1", "value1");
    }

    @Test
    void prepareWebTarget_handlesMultipleValuesInParams() {
        when(client.target(anyString())).thenReturn(webTarget);
        when(webTarget.queryParam(anyString(), any())).thenReturn(webTarget);
        MultivaluedMap<String, String> params = mock(MultivaluedMap.class);
        Map.Entry<String, List<String>> entry = mock(Map.Entry.class);
        when(entry.getKey()).thenReturn("key1");
        when(entry.getValue()).thenReturn(Arrays.asList("value1", "value2", "value3"));
        when(params.entrySet()).thenReturn(Collections.singleton(entry));

        WebTarget result = serviceClient.prepareWebTarget("url", params);

        assertNotNull(result);
        verify(webTarget).queryParam("key1", "value1");
        verify(webTarget).queryParam("key1", "value2");
        verify(webTarget).queryParam("key1", "value3");
    }

    @Test
    void postInternal_handlesProcessingExceptionWithNonSocketTimeoutCause() {
        when(client.target(anyString())).thenReturn(webTarget);
        when(webTarget.request()).thenReturn(builder);
        when(authClient.getToken()).thenReturn(token);
        when(token.isValid()).thenReturn(true);
        when(token.getTokenType()).thenReturn("Bearer");
        when(token.getAccessToken()).thenReturn("abc");
        when(builder.header(anyString(), any())).thenReturn(builder);
        when(builder.accept(anyString())).thenReturn(builder);
        when(builder.post(any(Entity.class), eq(String.class)))
                .thenThrow(new ProcessingException(new RuntimeException("other error")))
                .thenReturn("response");

        String result = serviceClient.post("url", "payload", String.class);

        assertEquals("response", result);
    }

    @Test
    void postInternal_handlesNotAuthorizedExceptionOnThirdRetry() {
        when(client.target(anyString())).thenReturn(webTarget);
        when(webTarget.request()).thenReturn(builder);
        when(authClient.getToken()).thenReturn(token);
        when(token.isValid()).thenReturn(true);
        when(token.getTokenType()).thenReturn("Bearer");
        when(token.getAccessToken()).thenReturn("abc");
        when(builder.header(anyString(), any())).thenReturn(builder);
        when(builder.accept(anyString())).thenReturn(builder);
        when(builder.post(any(Entity.class), eq(String.class)))
                .thenThrow(new NotAuthorizedException("not authorized"))
                .thenThrow(new NotAuthorizedException("not authorized"))
                .thenThrow(new NotAuthorizedException("not authorized"));
        when(authClient.newToken()).thenReturn(true);

        NetworkServicesException ex = assertThrows(NetworkServicesException.class, () ->
                serviceClient.post("url", "payload", String.class));

        assertTrue(ex.getMessage().contains("Could not connect/retrieve"));
        verify(authClient, times(3)).newToken();
    }

    @Test
    void getInternal_handlesProcessingExceptionWithNonSocketTimeoutCause() {
        MultivaluedMap<String, String> params = mock(MultivaluedMap.class);
        when(client.target(anyString())).thenReturn(webTarget);
        when(webTarget.request()).thenReturn(builder);
        when(authClient.getToken()).thenReturn(token);
        when(token.isValid()).thenReturn(true);
        when(token.getTokenType()).thenReturn("Bearer");
        when(token.getAccessToken()).thenReturn("abc");
        when(builder.header(anyString(), any())).thenReturn(builder);
        when(builder.accept(anyString())).thenReturn(builder);
        when(builder.get(String.class))
                .thenThrow(new ProcessingException(new RuntimeException("other error")))
                .thenReturn("response");

        Optional<String> result = serviceClient.get("url", params, String.class);

        assertTrue(result.isPresent());
        assertEquals("response", result.get());
    }

    @Test
    void getInternal_handlesNotAuthorizedExceptionOnThirdRetry() {
        MultivaluedMap<String, String> params = mock(MultivaluedMap.class);
        when(client.target(anyString())).thenReturn(webTarget);
        when(webTarget.request()).thenReturn(builder);
        when(authClient.getToken()).thenReturn(token);
        when(token.isValid()).thenReturn(true);
        when(token.getTokenType()).thenReturn("Bearer");
        when(token.getAccessToken()).thenReturn("abc");
        when(builder.header(anyString(), any())).thenReturn(builder);
        when(builder.accept(anyString())).thenReturn(builder);
        when(builder.get(String.class))
                .thenThrow(new NotAuthorizedException("not authorized"))
                .thenThrow(new NotAuthorizedException("not authorized"))
                .thenThrow(new NotAuthorizedException("not authorized"));
        when(authClient.newToken()).thenReturn(true);

        NetworkServicesException ex = assertThrows(NetworkServicesException.class, () ->
                serviceClient.get("url", params, String.class));

        assertTrue(ex.getMessage().contains("Could not connect/retrieve"));
        verify(authClient, times(3)).newToken();
    }

    @Test
    void getInternal_handlesServerErrorException_andThrowsAfterRetries() {
        MultivaluedMap<String, String> params = mock(MultivaluedMap.class);
        when(client.target(anyString())).thenReturn(webTarget);
        when(webTarget.request()).thenReturn(builder);
        when(authClient.getToken()).thenReturn(token);
        when(token.isValid()).thenReturn(true);
        when(token.getTokenType()).thenReturn("Bearer");
        when(token.getAccessToken()).thenReturn("abc");
        when(builder.header(anyString(), any())).thenReturn(builder);
        when(builder.accept(anyString())).thenReturn(builder);
        when(builder.get(String.class))
                .thenThrow(new ServerErrorException("server error", 500))
                .thenThrow(new ServerErrorException("server error", 500))
                .thenThrow(new ServerErrorException("server error", 500));

        NetworkServicesException ex = assertThrows(NetworkServicesException.class, () ->
                serviceClient.get("url", params, String.class));

        assertTrue(ex.getMessage().contains("Could not connect/retrieve"));
    }

    @Test
    void getInternal_handlesWebApplicationException_andThrowsImmediately() {
        MultivaluedMap<String, String> params = mock(MultivaluedMap.class);
        when(client.target(anyString())).thenReturn(webTarget);
        when(webTarget.request()).thenReturn(builder);
        when(authClient.getToken()).thenReturn(token);
        when(token.isValid()).thenReturn(true);
        when(token.getTokenType()).thenReturn("Bearer");
        when(token.getAccessToken()).thenReturn("abc");
        when(builder.header(anyString(), any())).thenReturn(builder);
        when(builder.accept(anyString())).thenReturn(builder);
        when(builder.get(String.class))
                .thenThrow(new WebApplicationException("web app error"));

        assertThrows(WebApplicationException.class, () ->
                serviceClient.get("url", params, String.class));
    }

    @Test
    void prepareAuthenticatedRequest_handlesNullToken() {
        when(authClient.getToken()).thenReturn(null).thenReturn(token);
        when(token.getTokenType()).thenReturn("Bearer");
        when(token.getAccessToken()).thenReturn("abc");
        when(authClient.newToken()).thenReturn(true);
        when(builder.header(anyString(), any())).thenReturn(builder);
        when(builder.accept(anyString())).thenReturn(builder);
        when(webTarget.request()).thenReturn(builder);

        Invocation.Builder result = serviceClient.prepareAuthenticatedRequest(webTarget);

        assertNotNull(result);
        verify(authClient).newToken();
    }

    @Test
    void getInternal_throwsNetworkServicesExceptionAfterMaxRetriesOnProcessingException() {
        MultivaluedMap<String, String> params = mock(MultivaluedMap.class);
        when(client.target(anyString())).thenReturn(webTarget);
        when(webTarget.request()).thenReturn(builder);
        when(authClient.getToken()).thenReturn(token);
        when(token.isValid()).thenReturn(true);
        when(token.getTokenType()).thenReturn("Bearer");
        when(token.getAccessToken()).thenReturn("abc");
        when(builder.header(anyString(), any())).thenReturn(builder);
        when(builder.accept(anyString())).thenReturn(builder);
        when(builder.get(String.class))
                .thenThrow(new ProcessingException(new SocketTimeoutException("timeout")))
                .thenThrow(new ProcessingException(new SocketTimeoutException("timeout")))
                .thenThrow(new ProcessingException(new SocketTimeoutException("timeout")));

        NetworkServicesException ex = assertThrows(NetworkServicesException.class, () ->
                serviceClient.get("url", params, String.class));

        assertTrue(ex.getMessage().contains("Could not connect/retrieve"));
    }
}

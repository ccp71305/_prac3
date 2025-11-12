package com.inttra.mercury.vas.networkservices;

import com.inttra.mercury.auth.model.Token;
import com.inttra.mercury.vas.networkservices.auth.AuthClient;
import jakarta.ws.rs.client.WebTarget;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.Invocation;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MultivaluedHashMap;
import jakarta.ws.rs.core.MultivaluedMap;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.Arrays;
import java.util.List;

import static jakarta.ws.rs.core.MediaType.APPLICATION_JSON;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

public class NetworkClientTest {
    @Mock
    private Client client;

    @Mock
    private AuthClient authClient;

    @Mock
    Invocation.Builder builder;

    @Mock
    WebTarget target;

    private NetworkClient networkClient;

    @BeforeEach
    public void setup() throws URISyntaxException {
        MockitoAnnotations.initMocks(this);
        when(client.target(Mockito.anyString())).thenReturn(target);
        when(target.getUri()).thenReturn(new URI("test"));
        when(target.request()).thenReturn(builder);
        when(builder.accept(eq(APPLICATION_JSON))).thenReturn(builder);
        when(builder.header(anyString(),any())).thenReturn(builder);
        when(authClient.getToken()).thenReturn(new Token());
        networkClient = new NetworkClient(client, authClient);
    }

    @Test
    public void getWithNullUrl() {
        final String url = null;
        final MultivaluedMap<String, String> params = new MultivaluedHashMap<>();
        final GenericType<String> responseType = new GenericType<>() {
        };
        assertThrows(IllegalArgumentException.class, () -> networkClient.get(url, params, responseType));
    }

    @Test
    public void getWithNullResponseType() {
        final String url = "some url";
        final MultivaluedMap<String, String> params = new MultivaluedHashMap<>();
        final GenericType<String> responseType = null;
        assertThrows(IllegalArgumentException.class, () -> networkClient.get(url, params, responseType));
    }

    @Test
    public void getWithNoErrors() {
        final String url = "some url";
        final MultivaluedMap<String, String> params = new MultivaluedHashMap<>();
        final GenericType<String> responseType = new GenericType<>() {
        };
        String expectedResult = "some result";
        Mockito.when(
            builder.get(Mockito.any(GenericType.class))).thenReturn(expectedResult);

        String actualResult = networkClient.get(url, params, responseType);
        assertEquals(expectedResult, actualResult);
    }

    @Test
    public void getWithWebApplicationException() {
        final String url = "some url";
        final MultivaluedMap<String, String> params = new MultivaluedHashMap<>();
        final GenericType<String> responseType = new GenericType<>() {
        };
        Mockito.when(
                builder.get(Mockito.any(GenericType.class))).thenThrow(new WebApplicationException("Mocked Error"));

        String actualResult = networkClient.get(url, params, responseType);
        assertNull(actualResult);
    }

    @Test
    public void getWithAnyException() {
        final String url = "some url";
        final MultivaluedMap<String, String> params = new MultivaluedHashMap<>();
        final GenericType<String> responseType = new GenericType<>() {
        };
        Mockito.when(
                builder.get(responseType)).thenThrow(new NullPointerException("Mocked Error"));

        assertThrows(NullPointerException.class, () -> networkClient.get(url, params, responseType));
    }

    @Test
    public void getWithRetryException() {
        final String url = "some url";
        final MultivaluedMap<String, String> params = new MultivaluedHashMap<>();
        final GenericType<String> responseType = new GenericType<>() {
        };
        String expectedResult = "some result";
        Mockito.when(
                builder.get(Mockito.any(GenericType.class))).thenThrow(new NotFoundException()).thenReturn(expectedResult);

        String actualResult = networkClient.get(url, params, responseType);
        assertEquals(expectedResult, actualResult);
    }

    @Test
    public void getWithExceedRetryException() {
        final String url = "some url";
        final MultivaluedMap<String, String> params = new MultivaluedHashMap<>();
        final GenericType<String> responseType = new GenericType<>() {
        };
        Mockito.when(
                builder.get(Mockito.any(GenericType.class))).thenThrow(new NotFoundException());
        assertThrows(WebApplicationException.class, () -> networkClient.get(url, params, responseType));
    }

    @Test
    public void getWithNullParameters() {
        final String url = "some url";
        final MultivaluedMap<String, String> params = new MultivaluedHashMap<>();
        List<String> values = Arrays.asList("a", null, "b");
        params.put("key", values);
        final GenericType<String> responseType = new GenericType<>() {
        };
        String expectedResult = "some result";
        Mockito.when(
                builder.get(Mockito.any(GenericType.class))).thenReturn(expectedResult );
        when(target.queryParam(Mockito.anyString(),Mockito.any())).thenReturn(target);
        String actualResult = networkClient.get(url, params, responseType);
        assertEquals(expectedResult, actualResult);
    }
}
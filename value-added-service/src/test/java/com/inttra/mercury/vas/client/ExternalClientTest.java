package com.inttra.mercury.vas.client;

import jakarta.ws.rs.ProcessingException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.ClientBuilder;
import jakarta.ws.rs.client.Invocation;
import jakarta.ws.rs.client.SyncInvoker;
import jakarta.ws.rs.client.WebTarget;
import jakarta.ws.rs.core.MultivaluedHashMap;
import jakarta.ws.rs.core.MultivaluedMap;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.BDDMockito;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.Spy;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.math.BigDecimal;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.function.Function;

import static jakarta.ws.rs.core.MediaType.APPLICATION_JSON;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class ExternalClientTest {

    @Mock
    WebTarget webTarget;

    @Mock
    Client mockedClient;

    @Spy
    Invocation.Builder builder;

    private final Client client = ClientBuilder.newClient();

    @BeforeEach
    public void setup(){
        MockitoAnnotations.initMocks(this);

        when(webTarget.request()).thenReturn(builder);
        when(builder.accept(eq(APPLICATION_JSON))).thenReturn(builder);
        when(builder.headers(any())).thenReturn(builder);
    }


    @Test
    public void makeApiCallWithNullFunction() {
        ExternalClient externalClient = new ExternalClient(client);
        org.junit.jupiter.api.Assertions.assertThrows(WebApplicationException.class, () -> {
            externalClient.makeApiCall(null, null, 1, null, null, null);
        });
    }

    @Test
    public void makeApiCallWithZeroRetires() {
        ExternalClient externalClient = new ExternalClient(client);
        org.junit.jupiter.api.Assertions.assertThrows(WebApplicationException.class, () -> {
            externalClient.makeApiCall(null, null, 0, null, null, SyncInvoker::get);
        });
    }

    @Test
    public void createWebTargetWithParameters() {
        MultivaluedMap<String, String> params = new MultivaluedHashMap<>();
        params.add("p1", "v1");
        String url = "url";
        ExternalClient externalClient = new ExternalClient(client);
        WebTarget actualTarget = externalClient.createWebTargetWithParameters(url, params);
        assertEquals("url?p1=v1", actualTarget.getUri().toASCIIString());
    }

    @Test
    public void createWebTargetWithoutParameters() {
        String url = "url";
        ExternalClient externalClient = new ExternalClient(client);
        WebTarget actualTarget = externalClient.createWebTargetWithParameters(url, null);
        assertEquals("url", actualTarget.getUri().toASCIIString());
    }

    @Test
    public void createWebTargetNullValue() {
        MultivaluedMap<String, String> params = new MultivaluedHashMap<>();
        params.add("p1", null);
        String url = "url";
        ExternalClient externalClient = new ExternalClient(client);
        WebTarget actualTarget = externalClient.createWebTargetWithParameters(url, params);
        assertEquals("url", actualTarget.getUri().toASCIIString());
    }

    @Test
    public void createWebTargetNullKey() {
        MultivaluedMap<String, String> params = new MultivaluedHashMap<>();
        params.add(null, "null");
        String url = "url";
        ExternalClient externalClient = new ExternalClient(client);
        WebTarget actualTarget = externalClient.createWebTargetWithParameters(url, params);
        assertEquals("url", actualTarget.getUri().toASCIIString());
    }

    @Test
    public void createRequestWithoutHeaders() {
        MultivaluedMap<String, Object> headers = new MultivaluedHashMap<>();
        headers.add("k1", "v1");
        ExternalClient externalClient = new ExternalClient(client);
        externalClient.createRequest(webTarget, null);
        verify(webTarget, times(1)).request();
        verify(builder, times(1)).accept(eq(APPLICATION_JSON));

    }

    @Test
    public void createRequestWittHeaders() {
        MultivaluedMap<String, Object> headers = new MultivaluedHashMap<>();
        headers.add("k1", "v1");
        ExternalClient externalClient = new ExternalClient(client);
        externalClient.createRequest(webTarget, headers);

        verify(webTarget, times(1)).request();
        verify(builder, times(1)).headers(any());
        verify(builder, times(1)).accept(eq(APPLICATION_JSON));

    }

    @Test
    public void convertFailedResponseToStringNullInputStream() {
        ExternalClient externalClient = new ExternalClient(client);
        InputStream inputStream = null;
        String result = externalClient.convertFailedResponseToString(inputStream);
        assertEquals(result, "<No Response>");
    }

    @Test
    public void convertFailedResponseToStringEmptyInputStream() {
        ExternalClient externalClient = new ExternalClient(client);
        byte[] buf = new byte[0];
        InputStream inputStream = new ByteArrayInputStream(buf);
        String result = externalClient.convertFailedResponseToString(inputStream);
        assertEquals(result, "");
    }

    @Test
    public void convertFailedResponseToStringInputString() {
        ExternalClient externalClient = new ExternalClient(client);
        String response = "test";
        InputStream inputStream = new ByteArrayInputStream(response.getBytes());
        String result = externalClient.convertFailedResponseToString(inputStream);
        assertEquals(result, response);
    }

    @Test
    public void convertFailedResponseToStringInputObject() {
        ExternalClient externalClient = new ExternalClient(client);
        String response = "100.001";
        Object input = new BigDecimal(response);
        String result = externalClient.convertFailedResponseToString(input);
        assertEquals(result, response);
    }

    @Test
    public void makeApiCallCriticalFailure() throws URISyntaxException {
        String error = "mocked error";
        String method = "Get";
        String externalUrl = "extUrl";
        int retries = 1;
        MultivaluedMap<String, Object> headers = null;
        MultivaluedMap<String, String> queryParams = null;
        Function<Invocation.Builder, String> function = builder1 -> builder1.get(String.class);
        // when( builder.get(eq(String.class))).thenThrow(new Exception(error));
        BDDMockito.willAnswer(invocation -> { throw new Exception(error); }).given(builder).get(eq(String.class));
        when(webTarget.getUri()).thenReturn(new URI("Dummy"));
        when(mockedClient.target(anyString())).thenReturn(webTarget);
        try {
            ExternalClient externalClient = new ExternalClient(mockedClient);
            externalClient.makeApiCall(method, externalUrl, retries, headers, queryParams, function);
        } catch (WebApplicationException e) {
            assertEquals(error, e.getCause().getMessage());
        }
    }

    @Test
    public void makeApiCallOneProcessingException() throws URISyntaxException {
        String error = "mocked error";
        String method = "Get";
        String externalUrl = "extUrl";
        int retries = 4;
        MultivaluedMap<String, Object> headers = null;
        MultivaluedMap<String, String> queryParams = null;
        Function<Invocation.Builder, String> function = builder1 -> builder1.get(String.class);
        String expectedResult = "passed";
        when( builder.get(eq(String.class))).thenThrow(new ProcessingException(error)).thenReturn(expectedResult);
        when(webTarget.getUri()).thenReturn(new URI(externalUrl));
        when(mockedClient.target(anyString())).thenReturn(webTarget);

        ExternalClient externalClient = new ExternalClient(mockedClient);
        String actualResult = externalClient.makeApiCall(method, externalUrl, retries, headers, queryParams, function);
        verify(builder, times(2)).get(eq(String.class));
        assertEquals(expectedResult, actualResult);

    }

    @Test
    public void makeApiCallOneWebApplicationException() throws URISyntaxException {
        String error = "mocked error";
        String method = "Get";
        String externalUrl = "extUrl";
        int retries = 4;
        MultivaluedMap<String, Object> headers = null;
        MultivaluedMap<String, String> queryParams = null;
        Function<Invocation.Builder, String> function = builder1 -> builder1.get(String.class);
        String expectedResult = "passed";
        when( builder.get(eq(String.class))).thenThrow(new WebApplicationException(error)).thenReturn(expectedResult);
        when(webTarget.getUri()).thenReturn(new URI("Dummy"));
        when(mockedClient.target(anyString())).thenReturn(webTarget);

        ExternalClient externalClient = new ExternalClient(mockedClient);
        String actualResult = externalClient.makeApiCall(method, externalUrl, retries, headers, queryParams, function);
        verify(builder, times(2)).get(eq(String.class));
        assertEquals(expectedResult, actualResult);
    }

    @Test
    public void makeApiCallExceedErrorLimit() throws URISyntaxException {
        String error = "mocked error";
        String method = "Get";
        String externalUrl = "extUrl";
        int retries = 1;
        MultivaluedMap<String, Object> headers = null;
        MultivaluedMap<String, String> queryParams = null;
        Function<Invocation.Builder, String> function = builder1 -> builder1.get(String.class);
        String expectedResult = "passed";
        when( builder.get(eq(String.class))).thenThrow(new WebApplicationException(error));
        when(webTarget.getUri()).thenReturn(new URI(externalUrl));
        when(mockedClient.target(anyString())).thenReturn(webTarget);

        ExternalClient externalClient = new ExternalClient(mockedClient);
        try {
            externalClient.makeApiCall(method, externalUrl, retries, headers, queryParams, function);
        } catch (WebApplicationException e) {
            assertEquals("Error calling " + externalUrl + " after " + retries + " retries.", e.getMessage());
        }
    }
}

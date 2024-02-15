package com.inttra.mercury.vas.client;

import mockit.Expectations;
import mockit.Mocked;
import mockit.Verifications;
import org.junit.Test;

import jakarta.ws.rs.ProcessingException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.ClientBuilder;
import jakarta.ws.rs.client.Invocation;
import jakarta.ws.rs.client.SyncInvoker;
import jakarta.ws.rs.client.WebTarget;
import jakarta.ws.rs.core.MultivaluedHashMap;
import jakarta.ws.rs.core.MultivaluedMap;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.math.BigDecimal;
import java.util.function.Function;

import static jakarta.ws.rs.core.MediaType.APPLICATION_JSON;
import static org.junit.Assert.assertEquals;

public class ExternalClientTest {
    private final Client client = ClientBuilder.newClient();

    @Test(expected = WebApplicationException.class)
    public void makeApiCallWithNullFunction() {
        ExternalClient externalClient = new ExternalClient(client);
        externalClient.makeApiCall(null, null, 1, null, null, null);
    }

    @Test(expected = WebApplicationException.class)
    public void makeApiCallWithZeroRetires() {
        ExternalClient externalClient = new ExternalClient(client);
        externalClient.makeApiCall(null, null, 0, null, null, SyncInvoker::get);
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
    public void createRequestWithoutHeaders(@Mocked WebTarget webTarget) {
        MultivaluedMap<String, Object> headers = new MultivaluedHashMap<>();
        headers.add("k1", "v1");
        ExternalClient externalClient = new ExternalClient(client);
        externalClient.createRequest(webTarget, null);
        new Verifications() {{
            webTarget.request()
                    .accept(APPLICATION_JSON);
        }};

    }

    @Test
    public void createRequestWittHeaders(@Mocked WebTarget webTarget) {
        MultivaluedMap<String, Object> headers = new MultivaluedHashMap<>();
        headers.add("k1", "v1");
        ExternalClient externalClient = new ExternalClient(client);
        externalClient.createRequest(webTarget, headers);
        new Verifications() {{
            webTarget.request()
                    .headers(headers)
                    .accept(APPLICATION_JSON);
        }};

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
    public void makeApiCallCriticalFailure(@Mocked Client client,
                                           @Mocked WebTarget webTarget,
                                           @Mocked Invocation.Builder builder) {
        String error = "mocked error";
        String method = "Get";
        String externalUrl = "extUrl";
        int retries = 1;
        MultivaluedMap<String, Object> headers = null;
        MultivaluedMap<String, String> queryParams = null;
        Function<Invocation.Builder, String> function = builder1 -> builder1.get(String.class);
        new Expectations() {{
            builder.get(String.class);
            result = new Exception(error);
        }};

        try {
            ExternalClient externalClient = new ExternalClient(client);
            externalClient.makeApiCall(method, externalUrl, retries, headers, queryParams, function);
        } catch (WebApplicationException e) {
            assertEquals(error, e.getCause().getMessage());
        }
    }

    @Test
    public void makeApiCallOneProcessingException(@Mocked Client client,
                                                  @Mocked WebTarget webTarget,
                                                  @Mocked Invocation.Builder builder) {
        String error = "mocked error";
        String method = "Get";
        String externalUrl = "extUrl";
        int retries = 4;
        MultivaluedMap<String, Object> headers = null;
        MultivaluedMap<String, String> queryParams = null;
        Function<Invocation.Builder, String> function = builder1 -> builder1.get(String.class);
        String expectedResult = "passed";
        new Expectations() {{
            builder.get(String.class);
            result = new ProcessingException(error);
            result = expectedResult;
        }};

        ExternalClient externalClient = new ExternalClient(client);
        String actualResult = externalClient.makeApiCall(method, externalUrl, retries, headers, queryParams, function);
        new Verifications() {{
            builder.get(String.class);
            times = 2;
        }};
        assertEquals(expectedResult, actualResult);

    }

    @Test
    public void makeApiCallOneWebApplicationException(@Mocked Client client,
                                                      @Mocked WebTarget webTarget,
                                                      @Mocked Invocation.Builder builder) {
        String error = "mocked error";
        String method = "Get";
        String externalUrl = "extUrl";
        int retries = 4;
        MultivaluedMap<String, Object> headers = null;
        MultivaluedMap<String, String> queryParams = null;
        Function<Invocation.Builder, String> function = builder1 -> builder1.get(String.class);
        String expectedResult = "passed";
        new Expectations() {{
            builder.get(String.class);
            result = new WebApplicationException(error);
            result = expectedResult;
        }};

        ExternalClient externalClient = new ExternalClient(client);
        String actualResult = externalClient.makeApiCall(method, externalUrl, retries, headers, queryParams, function);
        new Verifications() {{
            builder.get(String.class);
            times = 2;
        }};
        assertEquals(expectedResult, actualResult);
    }

    @Test
    public void makeApiCallExceedErrorLimit(@Mocked Client client,
                                            @Mocked WebTarget webTarget,
                                            @Mocked Invocation.Builder builder) {
        String error = "mocked error";
        String method = "Get";
        String externalUrl = "extUrl";
        int retries = 1;
        MultivaluedMap<String, Object> headers = null;
        MultivaluedMap<String, String> queryParams = null;
        Function<Invocation.Builder, String> function = builder1 -> builder1.get(String.class);
        String expectedResult = "passed";
        new Expectations() {{
            builder.get(String.class);
            result = new WebApplicationException(error);
            result = new WebApplicationException(error);
            webTarget.getUri().toASCIIString();
            result = externalUrl;
        }};

        ExternalClient externalClient = new ExternalClient(client);
        try {
            externalClient.makeApiCall(method, externalUrl, retries, headers, queryParams, function);
        } catch (WebApplicationException e) {
            assertEquals("Error calling " + externalUrl + " after " + retries + " retries.", e.getMessage());
        }
    }
}

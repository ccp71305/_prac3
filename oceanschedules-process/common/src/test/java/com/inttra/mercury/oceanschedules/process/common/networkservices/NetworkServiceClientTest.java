package com.inttra.mercury.oceanschedules.process.common.networkservices;

import com.inttra.mercury.oceanschedules.process.common.networkservices.auth.AuthClient;
import com.inttra.mercury.oceanschedules.process.common.networkservices.format.model.Format;
import lombok.extern.slf4j.Slf4j;
import mockit.Expectations;
import mockit.Mocked;
import org.junit.Test;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.Invocation;
import jakarta.ws.rs.client.WebTarget;
import java.io.IOException;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

@Slf4j
public class NetworkServiceClientTest {

    private static final String validUrl = "http://some.valid.url.com/network/message/format/58";

    private NetworkServiceClient networkServiceClient;

    @Mocked
    private Invocation.Builder builder;

    @Mocked
    private WebTarget webTarget;

    @Mocked
    private Client client;

    @Mocked
    private AuthClient authClient;

    /**
     * Valid call to url
     * Successful on first attempt
     */
    @Test
    public void testValidGetWithNoRetry() throws IOException {
        Format format = new Format();
        new Expectations() {{
            builder.get((Class)any); result = format;
        }};
        networkServiceClient = new NetworkServiceClient(client, authClient);
        Format result = networkServiceClient.get(validUrl, null, Format.class);
        assertEquals(format, result);
    }

    /**
     * Valid call to url
     * First call fails with 401
     * Successful on second attempt
     */
    @Test
    public void testValidGetWithOneRetry() {
        Format format = new Format();
        new Expectations() {{
            builder.get((Class)any);
            result = new WebApplicationException("Access denied", 401);
            result = format;
        }};
        networkServiceClient = new NetworkServiceClient(client, authClient);
        Format result = networkServiceClient.get(validUrl, null, Format.class);
        assertEquals(format, result);
    }

    /**
     * Failed call to url
     * First call fails with 401
     * Second call fails with 401
     * Request ends with an exception
     */
    @Test(expected = WebApplicationException.class)
    public void testFailedGetPastRetryMax() {
        Format format = new Format();
        new Expectations() {{
            builder.get((Class)any);
            result = new WebApplicationException("Access denied", 401);
            result = new WebApplicationException("Access denied", 401);
        }};
        networkServiceClient = new NetworkServiceClient(client, authClient);
        networkServiceClient.get(validUrl, null, Format.class);
    }

    /**
     * Failed call to url
     * First call fails with 403
     */
    @Test(expected = WebApplicationException.class)
    public void testFailedGetWith403() {
        Format format = new Format();
        new Expectations() {{
            builder.get((Class)any);
            result = new WebApplicationException("Forbidden", 403);
        }};
        networkServiceClient = new NetworkServiceClient(client, authClient);
        networkServiceClient.get(validUrl, null, Format.class);
    }

    /**
     * Failed call to url
     * First call fails with 404
     */
    @Test
    public void testFailedGetWith404() {
        Format format = new Format();
        new Expectations() {{
            builder.get((Class)any);
            result = new WebApplicationException("Missing", 404);
        }};
        networkServiceClient = new NetworkServiceClient(client, authClient);
        Format result = networkServiceClient.get(validUrl, null, Format.class);
        assertNull(result);
    }
}
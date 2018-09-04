package com.inttra.mercury.oceanschedules.client.inttraNetworkServices;

import com.inttra.mercury.oceanschedules.client.auth.InttraNetworkAuthClient;
import com.inttra.mercury.oceanschedules.client.auth.Token;
import com.inttra.mercury.oceanschedules.domain.inttraNetworkServices.IntegrationProfile;
import mockit.Mock;
import mockit.MockUp;
import mockit.Mocked;
import mockit.Verifications;
import mockit.integration.junit4.JMockit;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import javax.ws.rs.WebApplicationException;
import javax.ws.rs.client.Client;
import javax.ws.rs.client.Invocation;
import javax.ws.rs.client.WebTarget;
import java.net.URI;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

@RunWith(JMockit.class)
public class NetworkServiceClientTest {

    private static final String validUrl = "https://api-alpha.inttra.com/network/message/format/58";
    private URI validUri;

    @Mocked
    private Token token;

    @Mocked
    private WebTarget webTarget;

    @Mocked
    private Client client;

    @Mocked
    private InttraNetworkAuthClient authClient;

    @Mocked
    private Invocation.Builder builder;

    private NetworkServiceClient networkServiceClient;
    private IntegrationProfile integrationProfileObj = new IntegrationProfile();



    @Before
    public void setUp() throws Exception {
        validUri = new URI(validUrl);

        webTarget = new MockUp<WebTarget>() {
            @Mock
            Invocation.Builder request() {
                return builder;
            }
            @Mock
            URI getUri() {
                return validUri;
            }
        }.getMockInstance();

        client = new MockUp<Client>() {
            @Mock
            WebTarget target(String uri) {
                return webTarget;
            }
        }.getMockInstance();

        authClient = new MockUp<InttraNetworkAuthClient>() {
            @Mock
            public Token getToken() {
                return token;
            }
            @Mock
            public synchronized boolean newToken() {
                return true;
            }
        }.getMockInstance();
    }

    /**
     * Valid call to url
     * Successful on first attempt
     */
    @Test
    public void testValidGetWithNoRetry() {
        createMockedBuilder(0);
        networkServiceClient = new NetworkServiceClient(client, authClient);
        networkServiceClient.get(validUrl, null, IntegrationProfile.class);

        new Verifications() {{
            builder.get(integrationProfileObj.getClass());
        }};
    }

    /**
     * Valid call to url
     * First call fails with 401
     * Successful on second attempt
     */
    @Test
    public void testValidGetWithOneRetry() {
        createMockedBuilder(1);
        networkServiceClient = new NetworkServiceClient(client, authClient);
        networkServiceClient.get(validUrl, null, IntegrationProfile.class);

        new Verifications() {{
            builder.get(integrationProfileObj.getClass());
            builder.get(integrationProfileObj.getClass());
        }};
    }

    /**
     * Failed call to url
     * First call fails with 401
     * Second call fails with 401
     * Request ends with an exception
     */
    @Test(expected = WebApplicationException.class)
    public void testFailedGetPastRetryMax() {
        createMockedBuilder(4);
        networkServiceClient = new NetworkServiceClient(client, authClient);
        networkServiceClient.get(validUrl, null, IntegrationProfile.class);
    }

    /**
     * Failed call to url
     * First call fails with 403
     */
    @Test
    public void testFailedGetWith403() {
        builder = new MockUp<Invocation.Builder>() {
            @Mock
            Invocation.Builder header(String name, Object value) {
                return this.getMockInstance();
            }

            @Mock
            Invocation.Builder accept(String... mediaTypes) {
                return this.getMockInstance();
            }

            @Mock
            <T> T get(Class<T> responseType) {
                throw new WebApplicationException(403);
            }
        }.getMockInstance();

        networkServiceClient = new NetworkServiceClient(client, authClient);

        try {
            networkServiceClient.get(validUrl, null, IntegrationProfile.class);
        } catch (WebApplicationException e) {
            assertEquals(403, e.getResponse().getStatus());
        }
    }

    /**
     * Failed call to url
     * First call fails with 404
     */
    @Test
    public void testFailedGetWith404() {
        builder = new MockUp<Invocation.Builder>() {
            @Mock
            Invocation.Builder header(String name, Object value) {
                return this.getMockInstance();
            }

            @Mock
            Invocation.Builder accept(String... mediaTypes) {
                return this.getMockInstance();
            }

            @Mock
            <T> T get(Class<T> responseType) {
                throw new WebApplicationException(404);
            }
        }.getMockInstance();

        networkServiceClient = new NetworkServiceClient(client, authClient);

        IntegrationProfile actualValue = networkServiceClient.get(validUrl, null, IntegrationProfile.class);
        assertNull(actualValue);
    }

    private void createMockedBuilder(final Integer errorLimit) {
        final AtomicInteger count = new AtomicInteger();
        builder = new MockUp<Invocation.Builder>() {
            @Mock
            Invocation.Builder header(String name, Object value) {
                return this.getMockInstance();
            }

            @Mock
            Invocation.Builder accept(String... mediaTypes) {
                return this.getMockInstance();
            }

            @Mock
            <T> T get(Class<T> responseType) {
                if (count.incrementAndGet() < errorLimit) {
                    throw new WebApplicationException(401);
                } else {
                    return (T) integrationProfileObj;
                }
            }
        }.getMockInstance();

    }
}
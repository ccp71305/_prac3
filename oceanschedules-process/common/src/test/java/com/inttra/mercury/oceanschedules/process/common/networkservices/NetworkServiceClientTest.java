package com.inttra.mercury.oceanschedules.process.common.networkservices;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import com.inttra.mercury.oceanschedules.process.common.networkservices.auth.AuthClient;
import com.inttra.mercury.oceanschedules.process.common.networkservices.auth.Token;
import com.inttra.mercury.oceanschedules.process.common.networkservices.format.model.Format;
import lombok.extern.slf4j.Slf4j;
import mockit.Deencapsulation;
import mockit.Mock;
import mockit.MockUp;
import mockit.Mocked;
import mockit.Verifications;
import mockit.integration.junit4.JMockit;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.slf4j.LoggerFactory;

import javax.ws.rs.WebApplicationException;
import javax.ws.rs.client.Client;
import javax.ws.rs.client.Entity;
import javax.ws.rs.client.Invocation;
import javax.ws.rs.client.WebTarget;
import java.net.URI;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

@RunWith(JMockit.class)
@Slf4j
public class NetworkServiceClientTest {

    private static final String validUrl = "https://api-alpha.inttra.com/network/message/format/58";

    private NetworkServiceClient networkServiceClient;

    @Mocked
    private Invocation.Builder builder;

    @Mocked
    private WebTarget webTarget;

    @Mocked
    private Client client;

    @Mocked
    private AuthClient authClient;

    @Before
    public void setUp() {
        webTarget = new MockUp<WebTarget>() {
            @Mock
            Invocation.Builder request() {
                return builder;
            }
            @Mock
            URI getUri() {
                try {
                    return new URI(validUrl);
                } catch (Exception e) {
                    return null;
                }
            }
        }.getMockInstance();

        client = new MockUp<Client>() {
            @Mock
            WebTarget target(String uri) {
                return webTarget;
            }
        }.getMockInstance();

        authClient = new MockUp<AuthClient>() {
            @Mock
            public Token getToken() {
                return new Token();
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
        Logger root = (Logger)LoggerFactory.getLogger(Logger.ROOT_LOGGER_NAME);
        root.setLevel(Level.INFO);
        Format returnObject = new Format();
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
                return (T) returnObject;
            }
        }.getMockInstance();

        networkServiceClient = new NetworkServiceClient(client, authClient);
        networkServiceClient.get(validUrl, null, Format.class);

        new Verifications() {{
            builder.get(returnObject.getClass());
        }};
    }

    /**
     * Valid call to url
     * First call fails with 401
     * Successful on second attempt
     */
    @Test
    public void testValidGetWithOneRetry() {
        Logger root = (Logger)LoggerFactory.getLogger(Logger.ROOT_LOGGER_NAME);
        root.setLevel(Level.INFO);

        Format returnObject = new Format();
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
                if (count.incrementAndGet() < 1) {
                    throw new WebApplicationException(401);
                } else {
                    return (T) returnObject;
                }
            }
        }.getMockInstance();

        networkServiceClient = new NetworkServiceClient(client, authClient);
        networkServiceClient.get(validUrl, null, Format.class);

        new Verifications() {{
            builder.get(returnObject.getClass());
            builder.get(returnObject.getClass());
        }};
    }

    /**
     * Failed call to url
     * First call fails with 401
     * Second call fails with 401
     * Request ends with an exception
     */
    @Test
    public void testFailedGetPastRetryMax() {
        Logger root = (Logger)LoggerFactory.getLogger(Logger.ROOT_LOGGER_NAME);
        root.setLevel(Level.INFO);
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
                throw new WebApplicationException(401);
            }
        }.getMockInstance();

        networkServiceClient = new NetworkServiceClient(client, authClient);

        int maxAttempts = Deencapsulation.getField(networkServiceClient, "retryLimit");
        String expectedValue = String.format("Failed authorization after %d retries", maxAttempts);

        try {
            networkServiceClient.get(validUrl, null, Format.class);
        } catch (WebApplicationException e) {
            assertEquals(expectedValue, e.getMessage());
            assertEquals(401, e.getResponse().getStatus());
        }
    }

    /**
     * Failed call to url
     * First call fails with 403
     */
    @Test
    public void testFailedGetWith403() {
        Logger root = (Logger)LoggerFactory.getLogger(Logger.ROOT_LOGGER_NAME);
        root.setLevel(Level.OFF);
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
            networkServiceClient.get(validUrl, null, Format.class);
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
        Logger root = (Logger)LoggerFactory.getLogger(Logger.ROOT_LOGGER_NAME);
        root.setLevel(Level.INFO);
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

        Format actualValue = networkServiceClient.get(validUrl, null, Format.class);
        assertNull(actualValue);
    }



    /**
     * Valid call to url
     * Successful on first attempt
     */
    @Test
    public void testValidPostWithNoRetry() {
        Logger root = (Logger)LoggerFactory.getLogger(Logger.ROOT_LOGGER_NAME);
        root.setLevel(Level.INFO);
        Format returnObject = new Format();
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
            <T> T post(Entity<?> entity, Class<T> responseType) {
                return (T) returnObject;
            }

        }.getMockInstance();

        networkServiceClient = new NetworkServiceClient(client, authClient);
        networkServiceClient.post(validUrl, "{}", Format.class);

        new Verifications() {{
            builder.get(returnObject.getClass());
        }};
    }

    /**
     * Valid call to url
     * First call fails with 401
     * Successful on second attempt
     */
    @Test
    public void testValidPostWithOneRetry() {
        Logger root = (Logger)LoggerFactory.getLogger(Logger.ROOT_LOGGER_NAME);
        root.setLevel(Level.INFO);

        Format returnObject = new Format();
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
            <T> T post(Entity<?> entity, Class<T> responseType) {
                if (count.incrementAndGet() < 1) {
                    throw new WebApplicationException(401);
                } else {
                    return (T) returnObject;
                }
            }
        }.getMockInstance();

        networkServiceClient = new NetworkServiceClient(client, authClient);
        networkServiceClient.post(validUrl, "{}", Format.class);

        new Verifications() {{
            builder.get(returnObject.getClass());
            builder.get(returnObject.getClass());
        }};
    }

    /**
     * Failed call to url
     * First call fails with 401
     * Second call fails with 401
     * Request ends with an exception
     */
    @Test
    public void testFailedPostPastRetryMax() {
        Logger root = (Logger)LoggerFactory.getLogger(Logger.ROOT_LOGGER_NAME);
        root.setLevel(Level.INFO);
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
            <T> T post(Entity<?> entity, Class<T> responseType) {
                throw new WebApplicationException(401);
            }
        }.getMockInstance();

        networkServiceClient = new NetworkServiceClient(client, authClient);

        int maxAttempts = Deencapsulation.getField(networkServiceClient, "retryLimit");
        String expectedValue = String.format("Failed authorization after %d retries", maxAttempts);

        try {
            networkServiceClient.post(validUrl, "{}", Format.class);
        } catch (WebApplicationException e) {
            assertEquals(expectedValue, e.getMessage());
            assertEquals(401, e.getResponse().getStatus());
        }
    }

    /**
     * Failed call to url
     * First call fails with 403
     */
    @Test
    public void testFailedPostWith403() {
        Logger root = (Logger)LoggerFactory.getLogger(Logger.ROOT_LOGGER_NAME);
        root.setLevel(Level.OFF);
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
            <T> T post(Entity<?> entity, Class<T> responseType) {
                throw new WebApplicationException(403);
            }
        }.getMockInstance();

        networkServiceClient = new NetworkServiceClient(client, authClient);

        try {
            networkServiceClient.post(validUrl, "{}", Format.class);
        } catch (WebApplicationException e) {
            assertEquals(403, e.getResponse().getStatus());
        }
    }

    /**
     * Failed call to url
     * First call fails with 404
     */
    @Test
    public void testFailedWithPost404() {
        Logger root = (Logger)LoggerFactory.getLogger(Logger.ROOT_LOGGER_NAME);
        root.setLevel(Level.INFO);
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
            <T> T post(Entity<?> entity, Class<T> responseType) {
                throw new WebApplicationException(404);
            }
        }.getMockInstance();

        networkServiceClient = new NetworkServiceClient(client, authClient);

        Format actualValue = networkServiceClient.post(validUrl, "{}", Format.class);
        assertNull(actualValue);
    }

    /**
     * Valid call to url
     * Successful on first attempt
     */
    @Test
    public void testValidPutWithNoRetry() {
        Logger root = (Logger)LoggerFactory.getLogger(Logger.ROOT_LOGGER_NAME);
        root.setLevel(Level.INFO);
        Format returnObject = new Format();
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
            <T> T put(Entity<?> entity, Class<T> responseType) {
                return (T) returnObject;
            }

        }.getMockInstance();

        networkServiceClient = new NetworkServiceClient(client, authClient);
        networkServiceClient.put(validUrl, "{}", Format.class);

        new Verifications() {{
            builder.get(returnObject.getClass());
        }};
    }


}
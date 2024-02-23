package com.inttra.mercury.vas.networkservices;

import com.inttra.mercury.vas.networkservices.auth.AuthClient;
import mockit.Expectations;
import mockit.Mocked;
import org.junit.Before;
import org.junit.Test;

import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.Invocation;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MultivaluedHashMap;
import jakarta.ws.rs.core.MultivaluedMap;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

public class NetworkClientTest {
    @Mocked
    private Client client;

    @Mocked
    private AuthClient authClient;

    private NetworkClient networkClient;

    @Before
    public void setup() {
        networkClient = new NetworkClient(client, authClient);
    }

    @Test(expected = IllegalArgumentException.class)
    public void getWithNullUrl() {
        final String url = null;
        final MultivaluedMap<String, String> params = new MultivaluedHashMap<>();
        final GenericType<String> responseType = new GenericType<>() {
        };
        networkClient.get(url, params, responseType);
    }

    @Test(expected = IllegalArgumentException.class)
    public void getWithNullResponseType() {
        final String url = "some url";
        final MultivaluedMap<String, String> params = new MultivaluedHashMap<>();
        final GenericType<String> responseType = null;
        networkClient.get(url, params, responseType);
    }

    @Test
    public void getWithNoErrors(@Mocked Invocation.Builder builder) {
        final String url = "some url";
        final MultivaluedMap<String, String> params = new MultivaluedHashMap<>();
        final GenericType<String> responseType = new GenericType<>() {
        };
        String expectedResult = "some result";
        new Expectations() {{
            builder.get(responseType);
            result = expectedResult;
        }};

        String actualResult = networkClient.get(url, params, responseType);
        assertEquals(expectedResult, actualResult);
    }

    @Test
    public void getWithWebApplicationException(@Mocked Invocation.Builder builder) {
        final String url = "some url";
        final MultivaluedMap<String, String> params = new MultivaluedHashMap<>();
        final GenericType<String> responseType = new GenericType<>() {
        };
        new Expectations() {{
            builder.get(responseType);
            result = new WebApplicationException("Mocked Error");
        }};

        String actualResult = networkClient.get(url, params, responseType);
        assertNull(actualResult);
    }

    @Test(expected = NullPointerException.class)
    public void getWithAnyException(@Mocked Invocation.Builder builder) {
        final String url = "some url";
        final MultivaluedMap<String, String> params = new MultivaluedHashMap<>();
        final GenericType<String> responseType = new GenericType<>() {
        };
        new Expectations() {{
            builder.get(responseType);
            result = new NullPointerException("Mocked Error");
        }};

        networkClient.get(url, params, responseType);
    }

    @Test
    public void getWithRetryException(@Mocked Invocation.Builder builder) {
        final String url = "some url";
        final MultivaluedMap<String, String> params = new MultivaluedHashMap<>();
        final GenericType<String> responseType = new GenericType<>() {
        };
        String expectedResult = "some result";
        new Expectations() {{
            builder.get(responseType);
            result = new NotFoundException();
            builder.get(responseType);
            result = expectedResult;
        }};

        String actualResult = networkClient.get(url, params, responseType);
        assertEquals(expectedResult, actualResult);
    }

    @Test(expected = WebApplicationException.class)
    public void getWithExceedRetryException(@Mocked Invocation.Builder builder) {
        final String url = "some url";
        final MultivaluedMap<String, String> params = new MultivaluedHashMap<>();
        final GenericType<String> responseType = new GenericType<>() {
        };
        new Expectations() {{
            builder.get(responseType);
            result = new NotFoundException();
        }};
        networkClient.get(url, params, responseType);
    }

    @Test
    public void getWithNullParameters(@Mocked Invocation.Builder builder) {
        final String url = "some url";
        final MultivaluedMap<String, String> params = new MultivaluedHashMap<>();
        List<String> values = Arrays.asList("a", null, "b");
        params.put("key", values);
        final GenericType<String> responseType = new GenericType<>() {
        };
        String expectedResult = "some result";
        new Expectations() {{
            builder.get(responseType);
            result = expectedResult;
        }};
        String actualResult = networkClient.get(url, params, responseType);
        assertEquals(expectedResult, actualResult);
    }
}
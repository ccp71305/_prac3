package com.inttra.mercury.bl.networkservices;

import com.google.common.util.concurrent.UncheckedExecutionException;
import com.inttra.mercury.bl.config.BillOfLadingConfig;
import com.inttra.mercury.bl.networkservices.auth.AuthClient;
import com.inttra.mercury.bl.networkservices.auth.Token;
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
import jakarta.ws.rs.core.MultivaluedHashMap;
import jakarta.ws.rs.core.MultivaluedMap;
import jakarta.ws.rs.core.Response;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.net.SocketTimeoutException;
import java.net.URI;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static jakarta.ws.rs.core.MediaType.APPLICATION_JSON;
import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class NetworkServiceClientTest {

    @Mock
    private Client client;

    @Mock
    private AuthClient authClient;

    @Mock
    private BillOfLadingConfig config;

    @Mock
    private WebTarget webTarget;

    @Mock
    private Invocation.Builder builder;

    @Mock
    private Token token;

    private NetworkServiceClient networkServiceClient;

    private static final String TEST_URL = "https://test.example.com/api/resource";
    private static final String ACCESS_TOKEN = "test-access-token";
    private static final String TOKEN_TYPE = "Bearer";

    @Before
    public void setUp() {
        networkServiceClient = new NetworkServiceClient(client, authClient, config);
        setupDefaultMocks();
    }

    private void setupDefaultMocks() {
        doReturn(true).when(token).isValid();
        doReturn(ACCESS_TOKEN).when(token).getAccessToken();
        doReturn(TOKEN_TYPE).when(token).getTokenType();
        doReturn(token).when(authClient).getToken();
        doReturn(true).when(authClient).newToken();
        doReturn(webTarget).when(client).target(anyString());
        doReturn(URI.create(TEST_URL)).when(webTarget).getUri();
        doReturn(webTarget).when(webTarget).queryParam(anyString(), any());
        doReturn(builder).when(webTarget).request();
        doReturn(builder).when(builder).header(anyString(), any());
        doReturn(builder).when(builder).accept(anyString());
    }

    @Test
    public void testConstructor() {
        NetworkServiceClient service = new NetworkServiceClient(client, authClient, config);
        assertNotNull(service);
    }

    // =============== POST TESTS ===============

    @Test
    public void testPost_Success() {
        GenericType<String> genericType = new GenericType<String>() {
        };
        doReturn("Post Response").when(builder).post(any(Entity.class), eq(genericType));

        String result = networkServiceClient.post(TEST_URL, "payload", genericType);

        assertNotNull(result);
        assertEquals("Post Response", result);
    }

    @Test
    public void testPost_WithClassType_Success() {
        doReturn("Simple Response").when(builder).post(any(Entity.class), eq(String.class));

        String result = networkServiceClient.post(TEST_URL, "payload", String.class);

        assertNotNull(result);
        assertEquals("Simple Response", result);
    }

    @Test
    public void testPost_RetriesOnNotAuthorizedException() {
        GenericType<String> genericType = new GenericType<String>() {
        };
        doThrow(new NotAuthorizedException("Unauthorized"))
                .doReturn("Success").when(builder).post(any(Entity.class), eq(genericType));

        String result = networkServiceClient.post(TEST_URL, "payload", genericType);

        assertNotNull(result);
        verify(authClient, atLeast(1)).newToken();
    }

    @Test
    public void testPost_ExceptionHandling() {
        GenericType<String> genericType = new GenericType<String>() {
        };

        // WebApplicationException - should be thrown directly
        doThrow(new WebApplicationException("Bad request", Response.Status.BAD_REQUEST))
                .when(builder).post(any(Entity.class), eq(genericType));
        try {
            networkServiceClient.post(TEST_URL, "payload", genericType);
            fail("Should throw WebApplicationException");
        } catch (WebApplicationException e) {
            assertTrue(e.getMessage().contains("Bad request"));
        }

        // SocketTimeoutException - wrapped in ProcessingException
        doThrow(new ProcessingException(new SocketTimeoutException("Timeout")))
                .when(builder).post(any(Entity.class), eq(genericType));
        try {
            networkServiceClient.post(TEST_URL, "payload", genericType);
            fail("Should throw InternalException");
        } catch (InternalException e) {
            assertTrue(e.getMessage().contains("Could not connect"));
        }

        // ServerErrorException - should throw InternalException
        doThrow(new ServerErrorException(Response.Status.INTERNAL_SERVER_ERROR))
                .when(builder).post(any(Entity.class), eq(genericType));
        try {
            networkServiceClient.post(TEST_URL, "payload", genericType);
            fail("Should throw InternalException");
        } catch (InternalException e) {
            assertTrue(e.getMessage().contains("Could not connect"));
        }

        // NotFoundException - should throw InternalException
        doThrow(new NotFoundException("Not found"))
                .when(builder).post(any(Entity.class), eq(genericType));
        try {
            networkServiceClient.post(TEST_URL, "payload", genericType);
            fail("Should throw InternalException");
        } catch (InternalException e) {
            assertTrue(e.getMessage().contains("Could not connect"));
        }

        // ProcessingException (non-timeout) - should throw InternalException
        doThrow(new ProcessingException("Connection failed"))
                .when(builder).post(any(Entity.class), eq(genericType));
        try {
            networkServiceClient.post(TEST_URL, "payload", genericType);
            fail("Should throw InternalException");
        } catch (InternalException e) {
            assertTrue(e.getMessage().contains("Could not connect"));
        }
    }

    // =============== GET TESTS ===============

    @Test
    public void testGet_Success() {
        GenericType<String> genericType = new GenericType<String>() {
        };
        doReturn("Sample Response").when(builder).get(genericType);

        Optional<String> result = networkServiceClient.get(TEST_URL, null, genericType);

        assertTrue(result.isPresent());
        assertEquals("Sample Response", result.get());
    }

    @Test
    public void testGet_WithClassType_Success() {
        doReturn("Simple Response").when(builder).get(String.class);

        Optional<String> result = networkServiceClient.get(TEST_URL, null, String.class);

        assertTrue(result.isPresent());
        assertEquals("Simple Response", result.get());
    }

    @Test
    public void testGet_ReturnsNullAsEmpty() {
        GenericType<String> genericType = new GenericType<String>() {
        };
        doReturn(null).when(builder).get(genericType);

        Optional<String> result = networkServiceClient.get(TEST_URL, null, genericType);

        assertFalse(result.isPresent());
    }

    @Test
    public void testGet_RetriesOnNotAuthorizedException() {
        GenericType<String> genericType = new GenericType<String>() {
        };
        doThrow(new NotAuthorizedException("Unauthorized"))
                .doReturn("Success").when(builder).get(genericType);

        Optional<String> result = networkServiceClient.get(TEST_URL, null, genericType);

        assertTrue(result.isPresent());
        verify(authClient, atLeast(1)).newToken();
    }

    @Test
    public void testGet_ExceptionHandling() {
        GenericType<String> genericType = new GenericType<String>() {
        };

        // NotFoundException - should return empty
        doThrow(new NotFoundException("Not found")).when(builder).get(genericType);
        Optional<String> result = networkServiceClient.get(TEST_URL, null, genericType);
        assertFalse(result.isPresent());

        // WebApplicationException - should be thrown directly
        doThrow(new WebApplicationException("Bad request", Response.Status.BAD_REQUEST))
                .when(builder).get(genericType);
        try {
            networkServiceClient.get(TEST_URL, null, genericType);
            fail("Should throw WebApplicationException");
        } catch (WebApplicationException e) {
            assertTrue(e.getMessage().contains("Bad request"));
        }

        // SocketTimeoutException
        doThrow(new ProcessingException(new SocketTimeoutException("Timeout")))
                .when(builder).get(genericType);
        try {
            networkServiceClient.get(TEST_URL, null, genericType);
            fail("Should throw InternalException");
        } catch (InternalException e) {
            assertTrue(e.getMessage().contains("Could not connect"));
        }

        // ServerErrorException
        doThrow(new ServerErrorException(Response.Status.INTERNAL_SERVER_ERROR))
                .when(builder).get(genericType);
        try {
            networkServiceClient.get(TEST_URL, null, genericType);
            fail("Should throw InternalException");
        } catch (InternalException e) {
            assertTrue(e.getMessage().contains("Could not connect"));
        }

        // ProcessingException
        doThrow(new ProcessingException("Connection failed"))
                .when(builder).get(genericType);
        try {
            networkServiceClient.get(TEST_URL, null, genericType);
            fail("Should throw InternalException");
        } catch (InternalException e) {
            assertTrue(e.getMessage().contains("Could not connect"));
        }

        // UncheckedExecutionException with ServerError cause
        ServerErrorException serverError = new ServerErrorException(Response.Status.INTERNAL_SERVER_ERROR);
        doThrow(new UncheckedExecutionException(serverError)).when(builder).get(genericType);
        try {
            networkServiceClient.get(TEST_URL, null, genericType);
            fail("Should throw InternalException");
        } catch (InternalException e) {
            assertTrue(e.getMessage().contains("Could not connect"));
        }

        // UncheckedExecutionException with other cause
        doThrow(new UncheckedExecutionException(new RuntimeException("Other error")))
                .when(builder).get(genericType);
        try {
            networkServiceClient.get(TEST_URL, null, genericType);
            fail("Should throw InternalException");
        } catch (InternalException e) {
            assertTrue(e.getMessage().contains("Could not connect"));
        }
    }

    // =============== GET with Query Parameters ===============

    @Test
    public void testGet_WithQueryParameters() {
        GenericType<String> genericType = new GenericType<String>() {
        };
        doReturn("Response with params").when(builder).get(genericType);

        // Single parameter with single value
        MultivaluedMap<String, Object> params = new MultivaluedHashMap<>();
        params.putSingle("participantId", 123);
        Optional<String> result = networkServiceClient.get(TEST_URL, params, genericType);
        assertTrue(result.isPresent());
        verify(webTarget).queryParam("participantId", 123);

        // Multiple values for same parameter
        params.clear();
        params.put("ids", Arrays.asList(1, 2, 3));
        result = networkServiceClient.get(TEST_URL, params, genericType);
        assertTrue(result.isPresent());
        verify(webTarget).queryParam("ids", 1);
        verify(webTarget).queryParam("ids", 2);
        verify(webTarget).queryParam("ids", 3);

        // Null key should be skipped
        params.clear();
        params.put(null, Collections.singletonList("value"));
        params.put("validKey", Collections.singletonList("validValue"));
        result = networkServiceClient.get(TEST_URL, params, genericType);
        assertTrue(result.isPresent());
        verify(webTarget, never()).queryParam(isNull(), any());
        verify(webTarget, atLeastOnce()).queryParam("validKey", "validValue");

        // Null value should be skipped
        params.clear();
        params.put("nullValueKey", null);
        params.put("validKey2", Collections.singletonList("value2"));
        result = networkServiceClient.get(TEST_URL, params, genericType);
        assertTrue(result.isPresent());
        verify(webTarget, never()).queryParam(eq("nullValueKey"), any());

        // Empty list should be skipped
        params.clear();
        params.put("emptyKey", Collections.emptyList());
        params.put("validKey3", Collections.singletonList("value3"));
        result = networkServiceClient.get(TEST_URL, params, genericType);
        assertTrue(result.isPresent());
        verify(webTarget, never()).queryParam(eq("emptyKey"), any());
    }

    // =============== AUTHENTICATION TESTS ===============

    @Test
    public void testAuthentication_WithValidToken() {
        GenericType<String> genericType = new GenericType<String>() {
        };
        doReturn("Response").when(builder).get(genericType);

        networkServiceClient.get(TEST_URL, null, genericType);

        verify(builder).header("Authorization", TOKEN_TYPE + " " + ACCESS_TOKEN);
        verify(builder).accept(APPLICATION_JSON);
    }

    @Test
    public void testAuthentication_WithNullToken() {
        doReturn(null).doReturn(token).when(authClient).getToken();
        doReturn(true).when(authClient).newToken();
        GenericType<String> genericType = new GenericType<String>() {
        };
        doReturn("Response").when(builder).get(genericType);

        networkServiceClient.get(TEST_URL, null, genericType);

        verify(authClient, atLeast(1)).newToken();
        verify(builder).header("Authorization", TOKEN_TYPE + " " + ACCESS_TOKEN);
    }

    @Test
    public void testAuthentication_WithInvalidToken() {
        doReturn(false).doReturn(true).when(token).isValid();
        doReturn(true).when(authClient).newToken();
        GenericType<String> genericType = new GenericType<String>() {
        };
        doReturn("Response").when(builder).get(genericType);

        networkServiceClient.get(TEST_URL, null, genericType);

        verify(authClient, atLeast(1)).newToken();
        verify(builder).header("Authorization", TOKEN_TYPE + " " + ACCESS_TOKEN);
    }

    // =============== RETRY BEHAVIOR TESTS ===============

    @Test
    public void testRetryBehavior_SucceedsAfterRetries() {
        GenericType<String> genericType = new GenericType<String>() {
        };

        // GET succeeds on last attempt
        doThrow(new ServerErrorException(Response.Status.INTERNAL_SERVER_ERROR))
                .doThrow(new ServerErrorException(Response.Status.INTERNAL_SERVER_ERROR))
                .doThrow(new ServerErrorException(Response.Status.INTERNAL_SERVER_ERROR))
                .doThrow(new ServerErrorException(Response.Status.INTERNAL_SERVER_ERROR))
                .doReturn("Success on 5th attempt").when(builder).get(genericType);

        Optional<String> result = networkServiceClient.get(TEST_URL, null, genericType);
        assertTrue(result.isPresent());

        // POST succeeds on second attempt
        doThrow(new ProcessingException("Temporary failure"))
                .doReturn("Success on 2nd attempt").when(builder).post(any(Entity.class), eq(genericType));

        String postResult = networkServiceClient.post(TEST_URL, "payload", genericType);
        assertNotNull(postResult);
    }
}
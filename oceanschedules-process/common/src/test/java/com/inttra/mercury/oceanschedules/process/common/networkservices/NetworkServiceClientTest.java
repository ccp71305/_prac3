package com.inttra.mercury.oceanschedules.process.common.networkservices;

import com.inttra.mercury.oceanschedules.process.common.networkservices.auth.AuthClient;
import com.inttra.mercury.oceanschedules.process.common.networkservices.format.model.Format;
import lombok.extern.slf4j.Slf4j;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.Entity;
import jakarta.ws.rs.client.Invocation;
import jakarta.ws.rs.client.WebTarget;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MultivaluedHashMap;
import jakarta.ws.rs.core.MultivaluedMap;
import java.io.IOException;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static jakarta.ws.rs.core.MediaType.APPLICATION_JSON;

@Slf4j
@RunWith(MockitoJUnitRunner.class)
public class NetworkServiceClientTest {

    private static final String validUrl = "http://some.valid.url.com/network/message/format/58";
    private static final String BASE_URL = "http://api.example.com/resource";

    private NetworkServiceClient networkServiceClient;

    @Mock
    private Invocation.Builder builder;

    @Mock
    private WebTarget webTarget;

    @Mock
    private Client client;

    @Mock
    private AuthClient authClient;

    @Before
    public void setUp() {
        setupAuthMock();
        when(client.target(anyString())).thenReturn(webTarget);
        when(webTarget.request()).thenReturn(builder);
        when(builder.header(anyString(), anyString())).thenReturn(builder);
        when(builder.accept(anyString())).thenReturn(builder);
        when(webTarget.queryParam(anyString(), any())).thenReturn(webTarget);
        networkServiceClient = new NetworkServiceClient(client, authClient);
    }

    private void setupAuthMock() {
        com.inttra.mercury.oceanschedules.process.common.networkservices.auth.Token token = 
            com.inttra.mercury.oceanschedules.process.common.networkservices.auth.Token.builder()
                .tokenType("Bearer")
                .accessToken("test-token")
                .build();
        when(authClient.getToken()).thenReturn(token);
        try {
            when(webTarget.getUri()).thenReturn(new java.net.URI(validUrl));
        } catch (Exception e) {
            // Ignore
        }
    }

    // ===== Constructor Tests =====

    @Test
    public void testConstructor_InitializesCorrectly() {
        // Arrange & Act
        NetworkServiceClient service = new NetworkServiceClient(client, authClient);

        // Assert
        assertNotNull(service);
    }

    // ===== GET with Class Tests =====

    /**
     * Valid call to url
     * Successful on first attempt
     */
    @Test
    public void testValidGetWithNoRetry() throws IOException {
        // Arrange
        Format format = new Format();
        when(builder.get(any(Class.class))).thenReturn(format);

        // Act
        Format result = networkServiceClient.get(validUrl, null, Format.class);

        // Assert
        assertEquals(format, result);
        verify(builder, times(1)).get(Format.class);
    }

    @Test
    public void testGet_WithClass_WithParameters_Success() {
        // Arrange
        Format format = new Format();
        MultivaluedMap<String, String> params = new MultivaluedHashMap<>();
        params.add("key1", "value1");
        params.add("key2", "value2");
        
        when(builder.get(any(Class.class))).thenReturn(format);

        // Act
        Format result = networkServiceClient.get(BASE_URL, params, Format.class);

        // Assert
        assertNotNull(result);
        assertEquals(format, result);
        verify(webTarget, times(2)).queryParam(anyString(), any());
    }

    @Test
    public void testGet_WithClass_WithMultipleValuesForSameKey() {
        // Arrange
        Format format = new Format();
        MultivaluedMap<String, String> params = new MultivaluedHashMap<>();
        params.addAll("key", Arrays.asList("value1", "value2", "value3"));
        
        when(builder.get(any(Class.class))).thenReturn(format);

        // Act
        Format result = networkServiceClient.get(BASE_URL, params, Format.class);

        // Assert
        assertNotNull(result);
        verify(webTarget, times(3)).queryParam(eq("key"), any());
    }

    @Test
    public void testGet_WithClass_WithNullParams_Success() {
        // Arrange
        Format format = new Format();
        when(builder.get(any(Class.class))).thenReturn(format);

        // Act
        Format result = networkServiceClient.get(BASE_URL, null, Format.class);

        // Assert
        assertNotNull(result);
        assertEquals(format, result);
        verify(webTarget, never()).queryParam(anyString(), any());
    }

    @Test
    public void testGet_WithClass_WithEmptyParams_Success() {
        // Arrange
        Format format = new Format();
        MultivaluedMap<String, String> emptyParams = new MultivaluedHashMap<>();
        when(builder.get(any(Class.class))).thenReturn(format);

        // Act
        Format result = networkServiceClient.get(BASE_URL, emptyParams, Format.class);

        // Assert
        assertNotNull(result);
        verify(webTarget, never()).queryParam(anyString(), any());
    }

    /**
     * Valid call to url
     * First call fails with 401
     * Successful on second attempt
     */
    @Test
    public void testValidGetWithOneRetry() {
        // Arrange
        Format format = new Format();
        when(builder.get(any(Class.class)))
                .thenThrow(new WebApplicationException("Access denied", 401))
                .thenReturn(format);

        // Act
        Format result = networkServiceClient.get(validUrl, null, Format.class);

        // Assert
        assertEquals(format, result);
        verify(authClient, times(1)).newToken();
        verify(builder, times(2)).get(Format.class);
    }

    /**
     * Failed call to url
     * First call fails with 401
     * Second call fails with 401
     * Request ends with an exception
     */
    @Test(expected = WebApplicationException.class)
    public void testFailedGetPastRetryMax() {
        // Arrange
        when(builder.get(any(Class.class)))
                .thenThrow(new WebApplicationException("Access denied", 401))
                .thenThrow(new WebApplicationException("Access denied", 401));

        // Act
        networkServiceClient.get(validUrl, null, Format.class);

        // Assert - exception expected
    }

    /**
     * Failed call to url
     * First call fails with 403
     */
    @Test(expected = WebApplicationException.class)
    public void testFailedGetWith403() {
        // Arrange
        when(builder.get(any(Class.class)))
                .thenThrow(new WebApplicationException("Forbidden", 403));

        // Act
        networkServiceClient.get(validUrl, null, Format.class);

        // Assert - exception expected
    }

    /**
     * Failed call to url
     * First call fails with 404
     */
    @Test
    public void testFailedGetWith404() {
        // Arrange
        when(builder.get(any(Class.class)))
                .thenThrow(new WebApplicationException("Missing", 404));

        // Act
        Format result = networkServiceClient.get(validUrl, null, Format.class);

        // Assert
        assertNull(result);
    }

    @Test(expected = WebApplicationException.class)
    public void testGet_WithClass_500Error_ThrowsException() {
        // Arrange
        when(builder.get(any(Class.class)))
                .thenThrow(new WebApplicationException("Server error", 500));

        // Act
        networkServiceClient.get(BASE_URL, null, Format.class);

        // Assert - exception expected
    }

    // ===== GET with GenericType Tests =====

    @Test
    public void testGet_WithGenericType_Success() {
        // Arrange
        List<Format> formats = Arrays.asList(new Format(), new Format());
        when(builder.get(any(GenericType.class))).thenReturn(formats);

        // Act
        List<Format> result = networkServiceClient.get(BASE_URL, null, new GenericType<List<Format>>() {});

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
    }

    @Test
    public void testGet_WithGenericType_WithParameters_Success() {
        // Arrange
        List<Format> formats = Arrays.asList(new Format());
        MultivaluedMap<String, String> params = new MultivaluedHashMap<>();
        params.add("key", "value");
        
        when(builder.get(any(GenericType.class))).thenReturn(formats);

        // Act
        List<Format> result = networkServiceClient.get(BASE_URL, params, new GenericType<List<Format>>() {});

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    public void testGet_WithGenericType_404_ReturnsNull() {
        // Arrange
        when(builder.get(any(GenericType.class)))
                .thenThrow(new WebApplicationException("Not found", 404));

        // Act
        List<Format> result = networkServiceClient.get(BASE_URL, null, new GenericType<List<Format>>() {});

        // Assert
        assertNull(result);
    }

    @Test
    public void testGet_WithGenericType_401Retry_Success() {
        // Arrange
        List<Format> formats = Arrays.asList(new Format());
        when(builder.get(any(GenericType.class)))
                .thenThrow(new WebApplicationException("Unauthorized", 401))
                .thenReturn(formats);

        // Act
        List<Format> result = networkServiceClient.get(BASE_URL, null, new GenericType<List<Format>>() {});

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(authClient, times(1)).newToken();
    }

    @Test(expected = WebApplicationException.class)
    public void testGet_WithGenericType_401RetryExceeded_ThrowsException() {
        // Arrange
        when(builder.get(any(GenericType.class)))
                .thenThrow(new WebApplicationException("Unauthorized", 401))
                .thenThrow(new WebApplicationException("Unauthorized", 401));

        // Act
        networkServiceClient.get(BASE_URL, null, new GenericType<List<Format>>() {});

        // Assert - exception expected
    }

    // ===== POST with Class Tests =====

    @Test
    public void testPost_WithClass_Success() {
        // Arrange
        Format requestPayload = new Format();
        Format responseFormat = new Format();
        when(builder.post(any(Entity.class), any(Class.class))).thenReturn(responseFormat);

        // Act
        Format result = networkServiceClient.post(BASE_URL, requestPayload, Format.class);

        // Assert
        assertNotNull(result);
        assertEquals(responseFormat, result);
        verify(builder).post(any(Entity.class), eq(Format.class));
    }

    @Test
    public void testPost_WithClass_404_ReturnsNull() {
        // Arrange
        Format requestPayload = new Format();
        when(builder.post(any(Entity.class), any(Class.class)))
                .thenThrow(new WebApplicationException("Not found", 404));

        // Act
        Format result = networkServiceClient.post(BASE_URL, requestPayload, Format.class);

        // Assert
        assertNull(result);
    }

    @Test
    public void testPost_WithClass_401Retry_Success() {
        // Arrange
        Format requestPayload = new Format();
        Format responseFormat = new Format();
        when(builder.post(any(Entity.class), any(Class.class)))
                .thenThrow(new WebApplicationException("Unauthorized", 401))
                .thenReturn(responseFormat);

        // Act
        Format result = networkServiceClient.post(BASE_URL, requestPayload, Format.class);

        // Assert
        assertNotNull(result);
        assertEquals(responseFormat, result);
        verify(authClient, times(1)).newToken();
    }

    @Test(expected = WebApplicationException.class)
    public void testPost_WithClass_401RetryExceeded_ThrowsException() {
        // Arrange
        Format requestPayload = new Format();
        when(builder.post(any(Entity.class), any(Class.class)))
                .thenThrow(new WebApplicationException("Unauthorized", 401))
                .thenThrow(new WebApplicationException("Unauthorized", 401));

        // Act
        networkServiceClient.post(BASE_URL, requestPayload, Format.class);

        // Assert - exception expected
    }

    @Test(expected = WebApplicationException.class)
    public void testPost_WithClass_500Error_ThrowsException() {
        // Arrange
        Format requestPayload = new Format();
        when(builder.post(any(Entity.class), any(Class.class)))
                .thenThrow(new WebApplicationException("Server error", 500));

        // Act
        networkServiceClient.post(BASE_URL, requestPayload, Format.class);

        // Assert - exception expected
    }

    @Test
    public void testPost_WithClass_NullPayload_Success() {
        // Arrange
        Format responseFormat = new Format();
        when(builder.post(any(Entity.class), any(Class.class))).thenReturn(responseFormat);

        // Act
        Format result = networkServiceClient.post(BASE_URL, null, Format.class);

        // Assert
        assertNotNull(result);
    }

    // ===== POST with GenericType Tests =====

    @Test
    public void testPost_WithGenericType_Success() {
        // Arrange
        Map<String, String> requestPayload = new HashMap<>();
        requestPayload.put("key", "value");
        Map<String, String> responseMap = new HashMap<>();
        responseMap.put("result", "success");
        
        when(builder.post(any(Entity.class), any(GenericType.class))).thenReturn(responseMap);

        // Act
        Map<String, String> result = networkServiceClient.post(BASE_URL, requestPayload, 
            new GenericType<Map<String, String>>() {});

        // Assert
        assertNotNull(result);
        assertEquals("success", result.get("result"));
    }

    @Test
    public void testPost_WithGenericType_404_ReturnsNull() {
        // Arrange
        Map<String, String> requestPayload = new HashMap<>();
        when(builder.post(any(Entity.class), any(GenericType.class)))
                .thenThrow(new WebApplicationException("Not found", 404));

        // Act
        Map<String, String> result = networkServiceClient.post(BASE_URL, requestPayload, 
            new GenericType<Map<String, String>>() {});

        // Assert
        assertNull(result);
    }

    @Test
    public void testPost_WithGenericType_401Retry_Success() {
        // Arrange
        Map<String, String> requestPayload = new HashMap<>();
        Map<String, String> responseMap = new HashMap<>();
        
        when(builder.post(any(Entity.class), any(GenericType.class)))
                .thenThrow(new WebApplicationException("Unauthorized", 401))
                .thenReturn(responseMap);

        // Act
        Map<String, String> result = networkServiceClient.post(BASE_URL, requestPayload, 
            new GenericType<Map<String, String>>() {});

        // Assert
        assertNotNull(result);
        verify(authClient, times(1)).newToken();
    }

    @Test(expected = WebApplicationException.class)
    public void testPost_WithGenericType_401RetryExceeded_ThrowsException() {
        // Arrange
        Map<String, String> requestPayload = new HashMap<>();
        when(builder.post(any(Entity.class), any(GenericType.class)))
                .thenThrow(new WebApplicationException("Unauthorized", 401))
                .thenThrow(new WebApplicationException("Unauthorized", 401));

        // Act
        networkServiceClient.post(BASE_URL, requestPayload, new GenericType<Map<String, String>>() {});

        // Assert - exception expected
    }

    // ===== PUT with Class Tests =====

    @Test
    public void testPut_WithClass_Success() {
        // Arrange
        Format requestPayload = new Format();
        Format responseFormat = new Format();
        when(builder.put(any(Entity.class), any(Class.class))).thenReturn(responseFormat);

        // Act
        Format result = networkServiceClient.put(BASE_URL, requestPayload, Format.class);

        // Assert
        assertNotNull(result);
        assertEquals(responseFormat, result);
        verify(builder).put(any(Entity.class), eq(Format.class));
    }

    @Test
    public void testPut_WithClass_404_ReturnsNull() {
        // Arrange
        Format requestPayload = new Format();
        when(builder.put(any(Entity.class), any(Class.class)))
                .thenThrow(new WebApplicationException("Not found", 404));

        // Act
        Format result = networkServiceClient.put(BASE_URL, requestPayload, Format.class);

        // Assert
        assertNull(result);
    }

    @Test
    public void testPut_WithClass_401Retry_Success() {
        // Arrange
        Format requestPayload = new Format();
        Format responseFormat = new Format();
        when(builder.put(any(Entity.class), any(Class.class)))
                .thenThrow(new WebApplicationException("Unauthorized", 401))
                .thenReturn(responseFormat);

        // Act
        Format result = networkServiceClient.put(BASE_URL, requestPayload, Format.class);

        // Assert
        assertNotNull(result);
        assertEquals(responseFormat, result);
        verify(authClient, times(1)).newToken();
    }

    @Test(expected = WebApplicationException.class)
    public void testPut_WithClass_401RetryExceeded_ThrowsException() {
        // Arrange
        Format requestPayload = new Format();
        when(builder.put(any(Entity.class), any(Class.class)))
                .thenThrow(new WebApplicationException("Unauthorized", 401))
                .thenThrow(new WebApplicationException("Unauthorized", 401));

        // Act
        networkServiceClient.put(BASE_URL, requestPayload, Format.class);

        // Assert - exception expected
    }

    @Test(expected = WebApplicationException.class)
    public void testPut_WithClass_500Error_ThrowsException() {
        // Arrange
        Format requestPayload = new Format();
        when(builder.put(any(Entity.class), any(Class.class)))
                .thenThrow(new WebApplicationException("Server error", 500));

        // Act
        networkServiceClient.put(BASE_URL, requestPayload, Format.class);

        // Assert - exception expected
    }

    @Test
    public void testPut_WithClass_NullPayload_Success() {
        // Arrange
        Format responseFormat = new Format();
        when(builder.put(any(Entity.class), any(Class.class))).thenReturn(responseFormat);

        // Act
        Format result = networkServiceClient.put(BASE_URL, null, Format.class);

        // Assert
        assertNotNull(result);
    }

    // ===== PUT with GenericType Tests =====

    @Test
    public void testPut_WithGenericType_Success() {
        // Arrange
        Map<String, String> requestPayload = new HashMap<>();
        requestPayload.put("key", "value");
        Map<String, String> responseMap = new HashMap<>();
        responseMap.put("result", "updated");
        
        when(builder.put(any(Entity.class), any(GenericType.class))).thenReturn(responseMap);

        // Act
        Map<String, String> result = networkServiceClient.put(BASE_URL, requestPayload, 
            new GenericType<Map<String, String>>() {});

        // Assert
        assertNotNull(result);
        assertEquals("updated", result.get("result"));
    }

    @Test
    public void testPut_WithGenericType_404_ReturnsNull() {
        // Arrange
        Map<String, String> requestPayload = new HashMap<>();
        when(builder.put(any(Entity.class), any(GenericType.class)))
                .thenThrow(new WebApplicationException("Not found", 404));

        // Act
        Map<String, String> result = networkServiceClient.put(BASE_URL, requestPayload, 
            new GenericType<Map<String, String>>() {});

        // Assert
        assertNull(result);
    }

    @Test
    public void testPut_WithGenericType_401Retry_Success() {
        // Arrange
        Map<String, String> requestPayload = new HashMap<>();
        Map<String, String> responseMap = new HashMap<>();
        
        when(builder.put(any(Entity.class), any(GenericType.class)))
                .thenThrow(new WebApplicationException("Unauthorized", 401))
                .thenReturn(responseMap);

        // Act
        Map<String, String> result = networkServiceClient.put(BASE_URL, requestPayload, 
            new GenericType<Map<String, String>>() {});

        // Assert
        assertNotNull(result);
        verify(authClient, times(1)).newToken();
    }

    @Test(expected = WebApplicationException.class)
    public void testPut_WithGenericType_401RetryExceeded_ThrowsException() {
        // Arrange
        Map<String, String> requestPayload = new HashMap<>();
        when(builder.put(any(Entity.class), any(GenericType.class)))
                .thenThrow(new WebApplicationException("Unauthorized", 401))
                .thenThrow(new WebApplicationException("Unauthorized", 401));

        // Act
        networkServiceClient.put(BASE_URL, requestPayload, new GenericType<Map<String, String>>() {});

        // Assert - exception expected
    }

    // ===== Authentication Tests =====

    @Test
    public void testAuthentication_InitialNullToken_CreatesNewToken() {
        // Arrange
        when(authClient.getToken()).thenReturn(null).thenReturn(
            com.inttra.mercury.oceanschedules.process.common.networkservices.auth.Token.builder()
                .tokenType("Bearer")
                .accessToken("new-token")
                .build()
        );
        Format format = new Format();
        when(builder.get(any(Class.class))).thenReturn(format);

        // Act
        networkServiceClient.get(BASE_URL, null, Format.class);

        // Assert
        verify(authClient, times(1)).newToken();
    }

    @Test
    public void testAuthentication_HeaderSetCorrectly() {
        // Arrange
        Format format = new Format();
        when(builder.get(any(Class.class))).thenReturn(format);

        // Act
        networkServiceClient.get(BASE_URL, null, Format.class);

        // Assert
        verify(builder).header(eq("Authorization"), eq("Bearer test-token"));
    }

    // ===== Query Parameter Tests =====

    @Test
    public void testQueryParams_NullKey_SkipsParameter() {
        // Arrange
        Format format = new Format();
        MultivaluedMap<String, String> params = new MultivaluedHashMap<>();
        params.add(null, "value");
        params.add("validKey", "validValue");
        
        when(builder.get(any(Class.class))).thenReturn(format);

        // Act
        networkServiceClient.get(BASE_URL, params, Format.class);

        // Assert
        verify(webTarget, times(1)).queryParam(anyString(), any());
    }

    @Test
    public void testQueryParams_NullValue_SkipsParameter() {
        // Arrange
        Format format = new Format();
        MultivaluedMap<String, String> params = new MultivaluedHashMap<>();
        params.add("key", null);
        
        when(builder.get(any(Class.class))).thenReturn(format);

        // Act
        networkServiceClient.get(BASE_URL, params, Format.class);

        // Assert
        verify(webTarget, never()).queryParam(anyString(), any());
    }

    @Test
    public void testQueryParams_EmptyList_SkipsParameter() {
        // Arrange
        Format format = new Format();
        MultivaluedMap<String, String> params = new MultivaluedHashMap<>();
        params.put("key", Arrays.asList());
        
        when(builder.get(any(Class.class))).thenReturn(format);

        // Act
        networkServiceClient.get(BASE_URL, params, Format.class);

        // Assert
        verify(webTarget, never()).queryParam(anyString(), any());
    }
}
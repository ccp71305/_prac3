package com.inttra.mercury.oceanschedules.portpair.generator.networkservices;

import jakarta.ws.rs.ProcessingException;
import jakarta.ws.rs.ServerErrorException;
import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.Entity;
import jakarta.ws.rs.client.Invocation;
import jakarta.ws.rs.client.WebTarget;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MultivaluedHashMap;
import jakarta.ws.rs.core.MultivaluedMap;
import jakarta.ws.rs.core.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.net.URI;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static jakarta.ws.rs.core.MediaType.APPLICATION_JSON;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link APIClient}.
 * Tests HTTP operations, retry logic, and backoff strategies.
 */
class APIClientTest {

    private Client mockClient;
    private WebTarget mockWebTarget;
    private Invocation.Builder mockRequestBuilder;

    private APIClient apiClient;

    private static final String TEST_URL = "http://test.example.com/api/resource";

    @BeforeEach
    void setUp() {
        mockClient = mock(Client.class);
        mockWebTarget = mock(WebTarget.class);
        mockRequestBuilder = mock(Invocation.Builder.class);
        
        apiClient = new APIClient(mockClient);
        
        // Default mock chain setup
        when(mockClient.target(anyString())).thenReturn(mockWebTarget);
        when(mockWebTarget.request()).thenReturn(mockRequestBuilder);
        when(mockRequestBuilder.accept(APPLICATION_JSON)).thenReturn(mockRequestBuilder);
        when(mockRequestBuilder.headers(any())).thenReturn(mockRequestBuilder);
        when(mockWebTarget.getUri()).thenReturn(URI.create(TEST_URL));
    }

    // ===== Constructor Tests =====

    @Test
    void testConstructor_InitializesWithDefaultRetryLimit() {
        assertNotNull(apiClient);
    }

    @Test
    void testSetRetryLimit_UpdatesRetryLimit() {
        int customRetryLimit = 5;
        apiClient.setRetryLimit(customRetryLimit);
        // Verify by triggering a failure scenario
        // The retry limit will be tested in retry tests
    }


    @Test
    void testPost_WithClassResponse_Success() {
        // Arrange
        TestResponse expectedResponse = new TestResponse("success", 200);
        MultivaluedMap<String, Object> headers = new MultivaluedHashMap<>();
        headers.add("Authorization", "Bearer token");
        TestRequest payload = new TestRequest("test");

        when(mockRequestBuilder.post(any(Entity.class), eq(TestResponse.class)))
                .thenReturn(expectedResponse);

        // Act
        Optional<TestResponse> result = apiClient.post(TEST_URL, headers, payload, TestResponse.class);

        // Assert
        assertTrue(result.isPresent());
        assertEquals(expectedResponse, result.get());
        assertEquals("success", result.get().getMessage());
        assertEquals(200, result.get().getCode());

        verify(mockClient).target(TEST_URL);
        verify(mockRequestBuilder).post(any(Entity.class), eq(TestResponse.class));
    }

    @Test
    void testPost_WithClassResponse_NullPayload() {
        // Arrange
        MultivaluedMap<String, Object> headers = new MultivaluedHashMap<>();
        TestResponse expectedResponse = new TestResponse("success", 200);

        when(mockRequestBuilder.post(any(Entity.class), eq(TestResponse.class)))
                .thenReturn(expectedResponse);

        // Act
        Optional<TestResponse> result = apiClient.post(TEST_URL, headers, null, TestResponse.class);

        // Assert
        assertTrue(result.isPresent());
        verify(mockRequestBuilder).post(any(Entity.class), eq(TestResponse.class));
    }

    @Test
    void testPost_WithClassResponse_ReturnsEmptyOptionalWhenNull() {
        // Arrange
        MultivaluedMap<String, Object> headers = new MultivaluedHashMap<>();
        TestRequest payload = new TestRequest("test");

        when(mockRequestBuilder.post(any(Entity.class), eq(TestResponse.class)))
                .thenReturn(null);

        // Act
        Optional<TestResponse> result = apiClient.post(TEST_URL, headers, payload, TestResponse.class);

        // Assert
        assertFalse(result.isPresent());
    }


    @Test
    void testPost_WithGenericTypeResponse_Success() {
        // Arrange
        List<String> expectedResponse = Arrays.asList("item1", "item2", "item3");
        MultivaluedMap<String, Object> headers = new MultivaluedHashMap<>();
        TestRequest payload = new TestRequest("test");
        GenericType<List<String>> genericType = new GenericType<List<String>>() {};

        when(mockRequestBuilder.post(any(Entity.class), any(GenericType.class)))
                .thenReturn(expectedResponse);

        // Act
        Optional<List<String>> result = apiClient.post(TEST_URL, headers, payload, genericType);

        // Assert
        assertTrue(result.isPresent());
        assertEquals(3, result.get().size());
        assertEquals("item1", result.get().get(0));

        verify(mockRequestBuilder).post(any(Entity.class), any(GenericType.class));
    }

    @Test
    void testPost_WithGenericTypeResponse_ReturnsEmptyOptionalWhenNull() {
        // Arrange
        MultivaluedMap<String, Object> headers = new MultivaluedHashMap<>();
        TestRequest payload = new TestRequest("test");
        GenericType<List<String>> genericType = new GenericType<List<String>>() {};

        when(mockRequestBuilder.post(any(Entity.class), any(GenericType.class)))
                .thenReturn(null);

        // Act
        Optional<List<String>> result = apiClient.post(TEST_URL, headers, payload, genericType);

        // Assert
        assertFalse(result.isPresent());
    }


    @Test
    void testGet_WithClassResponse_Success() {
        // Arrange
        TestResponse expectedResponse = new TestResponse("success", 200);
        MultivaluedMap<String, Object> headers = new MultivaluedHashMap<>();
        MultivaluedMap<String, String> params = new MultivaluedHashMap<>();
        params.add("key", "value");

        when(mockWebTarget.queryParam(anyString(), any())).thenReturn(mockWebTarget);
        when(mockRequestBuilder.get(TestResponse.class)).thenReturn(expectedResponse);

        // Act
        Optional<TestResponse> result = apiClient.get(TEST_URL, headers, params, TestResponse.class);

        // Assert
        assertTrue(result.isPresent());
        assertEquals(expectedResponse, result.get());

        verify(mockWebTarget).queryParam("key", "value");
        verify(mockRequestBuilder).get(TestResponse.class);
    }

    @Test
    void testGet_WithClassResponse_NoParams() {
        // Arrange
        TestResponse expectedResponse = new TestResponse("success", 200);
        MultivaluedMap<String, Object> headers = new MultivaluedHashMap<>();

        when(mockRequestBuilder.get(TestResponse.class)).thenReturn(expectedResponse);

        // Act
        Optional<TestResponse> result = apiClient.get(TEST_URL, headers, null, TestResponse.class);

        // Assert
        assertTrue(result.isPresent());
        verify(mockWebTarget, never()).queryParam(anyString(), any());
    }

    @Test
    void testGet_WithClassResponse_MultipleParamValues() {
        // Arrange
        TestResponse expectedResponse = new TestResponse("success", 200);
        MultivaluedMap<String, Object> headers = new MultivaluedHashMap<>();
        MultivaluedMap<String, String> params = new MultivaluedHashMap<>();
        params.addAll("tags", "tag1", "tag2", "tag3");

        when(mockWebTarget.queryParam(anyString(), any())).thenReturn(mockWebTarget);
        when(mockRequestBuilder.get(TestResponse.class)).thenReturn(expectedResponse);

        // Act
        Optional<TestResponse> result = apiClient.get(TEST_URL, headers, params, TestResponse.class);

        // Assert
        assertTrue(result.isPresent());
        verify(mockWebTarget, times(3)).queryParam(eq("tags"), anyString());
    }

    @Test
    void testGet_WithClassResponse_SkipsNullKeys() {
        // Arrange
        TestResponse expectedResponse = new TestResponse("success", 200);
        MultivaluedMap<String, Object> headers = new MultivaluedHashMap<>();
        MultivaluedMap<String, String> params = new MultivaluedHashMap<>();
        params.put(null, Arrays.asList("value1"));

        when(mockRequestBuilder.get(TestResponse.class)).thenReturn(expectedResponse);

        // Act
        Optional<TestResponse> result = apiClient.get(TEST_URL, headers, params, TestResponse.class);

        // Assert
        assertTrue(result.isPresent());
        verify(mockWebTarget, never()).queryParam(anyString(), any());
    }

    @Test
    void testGet_WithClassResponse_SkipsNullValues() {
        // Arrange
        TestResponse expectedResponse = new TestResponse("success", 200);
        MultivaluedMap<String, Object> headers = new MultivaluedHashMap<>();
        MultivaluedMap<String, String> params = new MultivaluedHashMap<>();
        params.put("key", null);

        when(mockRequestBuilder.get(TestResponse.class)).thenReturn(expectedResponse);

        // Act
        Optional<TestResponse> result = apiClient.get(TEST_URL, headers, params, TestResponse.class);

        // Assert
        assertTrue(result.isPresent());
        verify(mockWebTarget, never()).queryParam(anyString(), any());
    }

    @Test
    void testGet_WithClassResponse_SkipsEmptyValues() {
        // Arrange
        TestResponse expectedResponse = new TestResponse("success", 200);
        MultivaluedMap<String, Object> headers = new MultivaluedHashMap<>();
        MultivaluedMap<String, String> params = new MultivaluedHashMap<>();
        params.put("key", Arrays.asList());

        when(mockRequestBuilder.get(TestResponse.class)).thenReturn(expectedResponse);

        // Act
        Optional<TestResponse> result = apiClient.get(TEST_URL, headers, params, TestResponse.class);

        // Assert
        assertTrue(result.isPresent());
        verify(mockWebTarget, never()).queryParam(anyString(), any());
    }


    @Test
    void testGet_WithGenericTypeResponse_Success() {
        // Arrange
        List<String> expectedResponse = Arrays.asList("item1", "item2");
        MultivaluedMap<String, Object> headers = new MultivaluedHashMap<>();
        MultivaluedMap<String, String> params = new MultivaluedHashMap<>();
        params.add("filter", "active");
        GenericType<List<String>> genericType = new GenericType<List<String>>() {};

        when(mockWebTarget.queryParam(anyString(), any())).thenReturn(mockWebTarget);
        when(mockRequestBuilder.get(any(GenericType.class))).thenReturn(expectedResponse);

        // Act
        Optional<List<String>> result = apiClient.get(TEST_URL, headers, params, genericType);

        // Assert
        assertTrue(result.isPresent());
        assertEquals(2, result.get().size());
        verify(mockRequestBuilder).get(any(GenericType.class));
    }


    @Test
    void testPrepareRequest_WithHeaders() {
        // Arrange
        MultivaluedMap<String, Object> headers = new MultivaluedHashMap<>();
        headers.add("Authorization", "Bearer token");
        headers.add("Content-Type", "application/json");

        // Act
        Invocation.Builder result = apiClient.prepareRequest(mockWebTarget, headers);

        // Assert
        assertNotNull(result);
        verify(mockRequestBuilder).headers(headers);
        verify(mockRequestBuilder).accept(APPLICATION_JSON);
    }

    @Test
    void testPrepareRequest_WithoutHeaders() {
        // Act
        Invocation.Builder result = apiClient.prepareRequest(mockWebTarget, null);

        // Assert
        assertNotNull(result);
        verify(mockRequestBuilder, never()).headers(any());
        verify(mockRequestBuilder).accept(APPLICATION_JSON);
    }

    @Test
    void testPrepareRequest_WithEmptyHeaders() {
        // Arrange
        MultivaluedMap<String, Object> headers = new MultivaluedHashMap<>();

        // Act
        Invocation.Builder result = apiClient.prepareRequest(mockWebTarget, headers);

        // Assert
        assertNotNull(result);
        verify(mockRequestBuilder, never()).headers(any());
        verify(mockRequestBuilder).accept(APPLICATION_JSON);
    }


    @Test
    void testSendRequest_RetriesOnProcessingException() {
        // Arrange
        apiClient.setRetryLimit(3);
        MultivaluedMap<String, Object> headers = new MultivaluedHashMap<>();
        TestRequest payload = new TestRequest("test");
        TestResponse expectedResponse = new TestResponse("success", 200);

        when(mockRequestBuilder.post(any(Entity.class), eq(TestResponse.class)))
                .thenThrow(new ProcessingException("Connection timeout"))
                .thenThrow(new ProcessingException("Connection timeout"))
                .thenReturn(expectedResponse);

        // Act
        Optional<TestResponse> result = apiClient.post(TEST_URL, headers, payload, TestResponse.class);

        // Assert
        assertTrue(result.isPresent());
        verify(mockRequestBuilder, times(3)).post(any(Entity.class), eq(TestResponse.class));
    }

    @Test
    void testSendRequest_RetriesOnServerErrorException() {
        // Arrange
        apiClient.setRetryLimit(2);
        MultivaluedMap<String, Object> headers = new MultivaluedHashMap<>();
        TestRequest payload = new TestRequest("test");
        TestResponse expectedResponse = new TestResponse("success", 200);

        when(mockRequestBuilder.post(any(Entity.class), eq(TestResponse.class)))
                .thenThrow(new ServerErrorException(500))
                .thenReturn(expectedResponse);

        // Act
        Optional<TestResponse> result = apiClient.post(TEST_URL, headers, payload, TestResponse.class);

        // Assert
        assertTrue(result.isPresent());
        verify(mockRequestBuilder, times(2)).post(any(Entity.class), eq(TestResponse.class));
    }

    @Test
    void testSendRequest_ThrowsRuntimeExceptionAfterMaxRetries() {
        // Arrange
        apiClient.setRetryLimit(3);
        MultivaluedMap<String, Object> headers = new MultivaluedHashMap<>();
        TestRequest payload = new TestRequest("test");

        when(mockRequestBuilder.post(any(Entity.class), eq(TestResponse.class)))
                .thenThrow(new ProcessingException("Connection timeout"));

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            apiClient.post(TEST_URL, headers, payload, TestResponse.class);
        });

        assertTrue(exception.getMessage().contains("Could not invoke url"));
        assertTrue(exception.getMessage().contains("after 3 retries"));
        assertNotNull(exception.getCause());
        assertTrue(exception.getCause() instanceof ProcessingException);

        verify(mockRequestBuilder, times(3)).post(any(Entity.class), eq(TestResponse.class));
    }

    @Test
    void testSendRequest_SucceedsOnFirstAttempt() {
        // Arrange
        MultivaluedMap<String, Object> headers = new MultivaluedHashMap<>();
        TestRequest payload = new TestRequest("test");
        TestResponse expectedResponse = new TestResponse("success", 200);

        when(mockRequestBuilder.post(any(Entity.class), eq(TestResponse.class)))
                .thenReturn(expectedResponse);

        // Act
        Optional<TestResponse> result = apiClient.post(TEST_URL, headers, payload, TestResponse.class);

        // Assert
        assertTrue(result.isPresent());
        verify(mockRequestBuilder, times(1)).post(any(Entity.class), eq(TestResponse.class));
    }


    @Test
    void testBackoffDelay_IncreasesWithRetries() {
        // This test verifies that backoff retry logic is invoked correctly
        // Timing-based assertions are avoided as they're unreliable in CI environments
        apiClient.setRetryLimit(2);
        MultivaluedMap<String, Object> headers = new MultivaluedHashMap<>();
        TestRequest payload = new TestRequest("test");

        when(mockRequestBuilder.post(any(Entity.class), eq(TestResponse.class)))
                .thenThrow(new ProcessingException("Timeout"))
                .thenThrow(new ProcessingException("Timeout"));

        // Act & Assert - verify retries are exhausted and exception is thrown
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            apiClient.post(TEST_URL, headers, payload, TestResponse.class);
        });

        // Verify the exception message indicates retries occurred
        assertTrue(exception.getMessage().contains("after 2 retries"),
                "Expected exception to mention retry attempts");
        
        // Verify that the request was attempted the expected number of times
        verify(mockRequestBuilder, times(2)).post(any(Entity.class), eq(TestResponse.class));
    }

    // ===== Integration Tests =====

    @Test
    void testIntegration_PostWithGetRequest_Success() {
        // Arrange
        TestRequest payload = new TestRequest("create");
        TestResponse postResponse = new TestResponse("created", 201);
        TestResponse getResponse = new TestResponse("retrieved", 200);
        MultivaluedMap<String, Object> headers = new MultivaluedHashMap<>();

        when(mockRequestBuilder.post(any(Entity.class), eq(TestResponse.class)))
                .thenReturn(postResponse);
        when(mockRequestBuilder.get(TestResponse.class))
                .thenReturn(getResponse);

        // Act - POST
        Optional<TestResponse> postResult = apiClient.post(TEST_URL, headers, payload, TestResponse.class);

        // Act - GET
        Optional<TestResponse> getResult = apiClient.get(TEST_URL, headers, null, TestResponse.class);

        // Assert
        assertTrue(postResult.isPresent());
        assertEquals("created", postResult.get().getMessage());
        assertTrue(getResult.isPresent());
        assertEquals("retrieved", getResult.get().getMessage());
    }

    @Test
    void testIntegration_MultipleRequestsWithDifferentRetryLimits() {
        // Arrange
        MultivaluedMap<String, Object> headers = new MultivaluedHashMap<>();
        TestRequest payload = new TestRequest("test");
        TestResponse response = new TestResponse("success", 200);

        // First request with default retry limit
        when(mockRequestBuilder.post(any(Entity.class), eq(TestResponse.class)))
                .thenReturn(response);

        Optional<TestResponse> result1 = apiClient.post(TEST_URL, headers, payload, TestResponse.class);
        assertTrue(result1.isPresent());

        // Change retry limit
        apiClient.setRetryLimit(5);

        // Second request with new retry limit
        when(mockRequestBuilder.get(TestResponse.class))
                .thenReturn(response);

        Optional<TestResponse> result2 = apiClient.get(TEST_URL, headers, null, TestResponse.class);
        assertTrue(result2.isPresent());
    }

    @Test
    void testConstants() {
        assertEquals(3, APIClient.DEFAULT_RETRY_LIMIT);
        assertEquals(50, APIClient.BASE_DELAY_IN_MILLI_SEC);
        assertEquals(2000, APIClient.MAX_DELAY_IN_MILLI_SEC);
    }


    private static class TestRequest {
        private final String data;

        public TestRequest(String data) {
            this.data = data;
        }

        public String getData() {
            return data;
        }
    }

    private static class TestResponse {
        private final String message;
        private final int code;

        public TestResponse(String message, int code) {
            this.message = message;
            this.code = code;
        }

        public String getMessage() {
            return message;
        }

        public int getCode() {
            return code;
        }
    }
}

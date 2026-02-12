package com.inttra.mercury.oceanschedules.collector.client;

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
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static jakarta.ws.rs.core.MediaType.APPLICATION_JSON;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class APIClientTest {

    @Mock
    private Client client;

    @Mock
    private WebTarget webTarget;

    @Mock
    private Invocation.Builder builder;

    @Mock
    private Response response;

    private APIClient apiClient;

    @BeforeEach
    void setUp() {
        apiClient = new APIClient(client);
    }

    @Test
    void testConstructor() {
        assertNotNull(apiClient);
    }

    @Test
    void testSetRetryLimit() {
        apiClient.setRetryLimit(5);
        // Retry limit is set successfully - will be validated in retry tests
    }

    @Test
    void testPostWithClassResponse() {
        // Arrange
        String url = "http://test.api.com/endpoint";
        MultivaluedMap<String, Object> headers = new MultivaluedHashMap<>();
        headers.add("Content-Type", APPLICATION_JSON);
        TestPayload payload = new TestPayload("test");
        Class<TestResponse> responseClass = TestResponse.class;
        TestResponse expectedResponse = new TestResponse("success");

        when(client.target(url)).thenReturn(webTarget);
        when(webTarget.request()).thenReturn(builder);
        when(builder.headers(headers)).thenReturn(builder);
        when(builder.accept(APPLICATION_JSON)).thenReturn(builder);
        when(builder.post(any(Entity.class), eq(responseClass))).thenReturn(expectedResponse);

        // Act
        Optional<TestResponse> result = apiClient.post(url, headers, payload, responseClass);

        // Assert
        assertTrue(result.isPresent());
        assertEquals("success", result.get().getMessage());
        verify(client).target(url);
        verify(builder).post(any(Entity.class), eq(responseClass));
        
    }

    @Test
    void testPostWithGenericTypeResponse() {
        // Arrange
        String url = "http://test.api.com/endpoint";
        MultivaluedMap<String, Object> headers = new MultivaluedHashMap<>();
        MultivaluedMap<String, Object> params = new MultivaluedHashMap<>();
        TestPayload payload = new TestPayload("test");
        GenericType<List<TestResponse>> responseType = new GenericType<List<TestResponse>>() {};
        List<TestResponse> expectedResponse = Arrays.asList(new TestResponse("success"));

        lenient().when(client.target(url)).thenReturn(webTarget);
        lenient().when(webTarget.request()).thenReturn(builder);
        lenient().when(builder.headers(headers)).thenReturn(builder);
        lenient().when(builder.accept(APPLICATION_JSON)).thenReturn(builder);
        lenient().when(builder.post(any(Entity.class), eq(responseType))).thenReturn(expectedResponse);

        // Act
        Optional<List<TestResponse>> result = apiClient.post(url, headers, params, payload, responseType);

        // Assert
        assertTrue(result.isPresent());
        assertEquals(1, result.get().size());
        assertEquals("success", result.get().get(0).getMessage());
        verify(client).target(url);
        verify(builder).post(any(Entity.class), eq(responseType));
    }

    @Test
    void testGetWithClassResponse() {
        // Arrange
        String url = "http://test.api.com/endpoint";
        MultivaluedMap<String, Object> headers = new MultivaluedHashMap<>();
        MultivaluedMap<String, Object> params = new MultivaluedHashMap<>();
        params.add("key1", "value1");
        params.add("key2", "value2");
        Class<TestResponse> responseClass = TestResponse.class;
        TestResponse expectedResponse = new TestResponse("success");

        lenient().when(client.target(url)).thenReturn(webTarget);
        lenient().when(webTarget.queryParam(anyString(), any())).thenReturn(webTarget);
        lenient().when(webTarget.request()).thenReturn(builder);
        lenient().when(builder.headers(headers)).thenReturn(builder);
        lenient().when(builder.accept(APPLICATION_JSON)).thenReturn(builder);
        lenient().when(builder.get(responseClass)).thenReturn(expectedResponse);

        // Act
        Optional<TestResponse> result = apiClient.get(url, headers, params, responseClass);

        // Assert
        assertTrue(result.isPresent());
        assertEquals("success", result.get().getMessage());
        verify(client).target(url);
        verify(webTarget, times(2)).queryParam(anyString(), any());
        verify(builder).get(responseClass);
    }

    @Test
    void testGetWithGenericTypeResponse() {
        // Arrange
        String url = "http://test.api.com/endpoint";
        MultivaluedMap<String, Object> headers = new MultivaluedHashMap<>();
        MultivaluedMap<String, Object> params = new MultivaluedHashMap<>();
        String payload = "test";
        GenericType<List<TestResponse>> responseType = new GenericType<List<TestResponse>>() {};
        List<TestResponse> expectedResponse = Arrays.asList(new TestResponse("success"));

        lenient().when(client.target(url)).thenReturn(webTarget);
        lenient().when(webTarget.request()).thenReturn(builder);
        lenient().when(builder.headers(headers)).thenReturn(builder);
        lenient().when(builder.accept(APPLICATION_JSON)).thenReturn(builder);
        lenient().when(builder.get(responseType)).thenReturn(expectedResponse);

        // Act
        Optional<List<TestResponse>> result = apiClient.get(url, headers, params, payload, responseType);

        // Assert
        assertTrue(result.isPresent());
        assertEquals(1, result.get().size());
        assertEquals("success", result.get().get(0).getMessage());
        verify(client).target(url);
        verify(builder).get(responseType);
    }

    @Test
    void testGetWithNullHeaders() {
        // Arrange
        String url = "http://test.api.com/endpoint";
        MultivaluedMap<String, Object> params = new MultivaluedHashMap<>();
        Class<TestResponse> responseClass = TestResponse.class;
        TestResponse expectedResponse = new TestResponse("success");

        when(client.target(url)).thenReturn(webTarget);
        when(webTarget.request()).thenReturn(builder);
        when(builder.accept(APPLICATION_JSON)).thenReturn(builder);
        when(builder.get(responseClass)).thenReturn(expectedResponse);

        // Act
        Optional<TestResponse> result = apiClient.get(url, null, params, responseClass);

        // Assert
        assertTrue(result.isPresent());
        verify(builder, never()).headers(any());
        verify(builder).accept(APPLICATION_JSON);
    }

    @Test
    void testGetWithEmptyHeaders() {
        // Arrange
        String url = "http://test.api.com/endpoint";
        MultivaluedMap<String, Object> headers = new MultivaluedHashMap<>();
        MultivaluedMap<String, Object> params = new MultivaluedHashMap<>();
        Class<TestResponse> responseClass = TestResponse.class;
        TestResponse expectedResponse = new TestResponse("success");

        when(client.target(url)).thenReturn(webTarget);
        when(webTarget.request()).thenReturn(builder);
        when(builder.accept(APPLICATION_JSON)).thenReturn(builder);
        when(builder.get(responseClass)).thenReturn(expectedResponse);

        // Act
        Optional<TestResponse> result = apiClient.get(url, headers, params, responseClass);

        // Assert
        assertTrue(result.isPresent());
        verify(builder, never()).headers(any());
        verify(builder).accept(APPLICATION_JSON);
    }

    @Test
    void testGetWithNullParams() {
        // Arrange
        String url = "http://test.api.com/endpoint";
        MultivaluedMap<String, Object> headers = new MultivaluedHashMap<>();
        Class<TestResponse> responseClass = TestResponse.class;
        TestResponse expectedResponse = new TestResponse("success");

        lenient().when(client.target(url)).thenReturn(webTarget);
        lenient().when(webTarget.request()).thenReturn(builder);
        lenient().when(builder.headers(headers)).thenReturn(builder);
        lenient().when(builder.accept(APPLICATION_JSON)).thenReturn(builder);
        lenient().when(builder.get(responseClass)).thenReturn(expectedResponse);

        // Act
        Optional<TestResponse> result = apiClient.get(url, headers, null, responseClass);

        // Assert
        assertTrue(result.isPresent());
        verify(webTarget, never()).queryParam(anyString(), any());
    }

    @Test
    void testGetWithMultipleValuesForSameParam() {
        // Arrange
        String url = "http://test.api.com/endpoint";
        MultivaluedMap<String, Object> headers = new MultivaluedHashMap<>();
        MultivaluedMap<String, Object> params = new MultivaluedHashMap<>();
        params.addAll("key1", Arrays.asList("value1", "value2", "value3"));
        Class<TestResponse> responseClass = TestResponse.class;
        TestResponse expectedResponse = new TestResponse("success");

        lenient().when(client.target(url)).thenReturn(webTarget);
        lenient().when(webTarget.queryParam(anyString(), any())).thenReturn(webTarget);
        lenient().when(webTarget.request()).thenReturn(builder);
        lenient().when(builder.headers(headers)).thenReturn(builder);
        lenient().when(builder.accept(APPLICATION_JSON)).thenReturn(builder);
        lenient().when(builder.get(responseClass)).thenReturn(expectedResponse);

        // Act
        Optional<TestResponse> result = apiClient.get(url, headers, params, responseClass);

        // Assert
        assertTrue(result.isPresent());
        verify(webTarget, times(3)).queryParam(eq("key1"), any());
    }

    @Test
    void testGetWithNullParamKey() {
        // Arrange
        String url = "http://test.api.com/endpoint";
        MultivaluedMap<String, Object> headers = new MultivaluedHashMap<>();
        MultivaluedMap<String, Object> params = new MultivaluedHashMap<>();
        params.add(null, "value1");
        Class<TestResponse> responseClass = TestResponse.class;
        TestResponse expectedResponse = new TestResponse("success");

        lenient().when(client.target(url)).thenReturn(webTarget);
        lenient().when(webTarget.request()).thenReturn(builder);
        lenient().when(builder.headers(headers)).thenReturn(builder);
        lenient().when(builder.accept(APPLICATION_JSON)).thenReturn(builder);
        lenient().when(builder.get(responseClass)).thenReturn(expectedResponse);

        // Act
        Optional<TestResponse> result = apiClient.get(url, headers, params, responseClass);

        // Assert
        assertTrue(result.isPresent());
        verify(webTarget, never()).queryParam(anyString(), any());
    }

    @Test
    void testRetryOnProcessingException() {
        // Arrange
        String url = "http://test.api.com/endpoint";
        MultivaluedMap<String, Object> headers = new MultivaluedHashMap<>();
        MultivaluedMap<String, Object> params = new MultivaluedHashMap<>();
        Class<TestResponse> responseClass = TestResponse.class;
        TestResponse expectedResponse = new TestResponse("success");

        lenient().when(client.target(url)).thenReturn(webTarget);
        lenient().when(webTarget.request()).thenReturn(builder);
        lenient().when(builder.headers(headers)).thenReturn(builder);
        lenient().when(builder.accept(APPLICATION_JSON)).thenReturn(builder);
        lenient().when(builder.get(responseClass))
                .thenThrow(new ProcessingException("Network error"))
                .thenThrow(new ProcessingException("Network error"))
                .thenReturn(expectedResponse);

        // Act
        Optional<TestResponse> result = apiClient.get(url, headers, params, responseClass);

        // Assert
        assertTrue(result.isPresent());
        assertEquals("success", result.get().getMessage());
        verify(builder, times(3)).get(responseClass);
    }

    @Test
    void testRetryOnServerErrorException() {
        // Arrange
        String url = "http://test.api.com/endpoint";
        MultivaluedMap<String, Object> headers = new MultivaluedHashMap<>();
        MultivaluedMap<String, Object> params = new MultivaluedHashMap<>();
        Class<TestResponse> responseClass = TestResponse.class;
        TestResponse expectedResponse = new TestResponse("success");

        lenient().when(client.target(url)).thenReturn(webTarget);
        lenient().when(webTarget.request()).thenReturn(builder);
        lenient().when(builder.headers(headers)).thenReturn(builder);
        lenient().when(builder.accept(APPLICATION_JSON)).thenReturn(builder);
        lenient().when(builder.get(responseClass))
                .thenThrow(new ServerErrorException(500))
                .thenReturn(expectedResponse);

        // Act
        Optional<TestResponse> result = apiClient.get(url, headers, params, responseClass);

        // Assert
        assertTrue(result.isPresent());
        assertEquals("success", result.get().getMessage());
        verify(builder, times(2)).get(responseClass);
    }

    @Test
    void testMaxRetriesExceeded() {
        // Arrange
        apiClient.setRetryLimit(2);
        String url = "http://test.api.com/endpoint";
        MultivaluedMap<String, Object> headers = new MultivaluedHashMap<>();
        MultivaluedMap<String, Object> params = new MultivaluedHashMap<>();
        Class<TestResponse> responseClass = TestResponse.class;

        lenient().when(client.target(url)).thenReturn(webTarget);
        lenient().when(webTarget.request()).thenReturn(builder);
        lenient().when(builder.headers(headers)).thenReturn(builder);
        lenient().when(builder.accept(APPLICATION_JSON)).thenReturn(builder);
        lenient().when(builder.get(responseClass))
                .thenThrow(new ProcessingException("Network error"));

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            apiClient.get(url, headers, params, responseClass);
        });

        assertTrue(exception.getMessage().contains("Could not invoke url"));
        assertTrue(exception.getMessage().contains("after 2 retries"));
        verify(builder, atLeast(2)).get(responseClass); // At least initial + retries
    }

    @Test
    void testReturnEmptyOptionalWhenResponseIsNull() {
        // Arrange
        String url = "http://test.api.com/endpoint";
        MultivaluedMap<String, Object> headers = new MultivaluedHashMap<>();
        MultivaluedMap<String, Object> params = new MultivaluedHashMap<>();
        Class<TestResponse> responseClass = TestResponse.class;

        lenient().when(client.target(url)).thenReturn(webTarget);
        lenient().when(webTarget.request()).thenReturn(builder);
        lenient().when(builder.headers(headers)).thenReturn(builder);
        lenient().when(builder.accept(APPLICATION_JSON)).thenReturn(builder);
        lenient().when(builder.get(responseClass)).thenReturn(null);

        // Act
        Optional<TestResponse> result = apiClient.get(url, headers, params, responseClass);

        // Assert
        assertFalse(result.isPresent());
    }

    @Test
    void testBackoffDelayIncreases() {
        // Arrange
        apiClient.setRetryLimit(3);
        String url = "http://test.api.com/endpoint";
        MultivaluedMap<String, Object> headers = new MultivaluedHashMap<>();
        TestPayload payload = new TestPayload("test");
        Class<TestResponse> responseClass = TestResponse.class;

        lenient().when(client.target(url)).thenReturn(webTarget);
        lenient().when(webTarget.request()).thenReturn(builder);
        lenient().when(builder.headers(headers)).thenReturn(builder);
        lenient().when(builder.accept(APPLICATION_JSON)).thenReturn(builder);
        lenient().when(builder.post(any(Entity.class), eq(responseClass)))
                .thenThrow(new ProcessingException("Network error"));

        long startTime = System.currentTimeMillis();

        // Act & Assert
        assertThrows(RuntimeException.class, () -> {
            apiClient.post(url, headers, payload, responseClass);
        });

        long endTime = System.currentTimeMillis();
        long duration = endTime - startTime;

        // Verify that some backoff delay was applied (at least base delay)
        assertTrue(duration >= APIClient.BASE_DELAY_IN_MILLI_SEC);
        verify(builder, atLeast(3)).post(any(Entity.class), eq(responseClass)); // At least initial + retries
    }

    @Test
    void testPrepareRequestWithHeaders() {
        // Arrange
        MultivaluedMap<String, Object> headers = new MultivaluedHashMap<>();
        headers.add("Authorization", "Bearer token");
        headers.add("Content-Type", APPLICATION_JSON);

        when(webTarget.request()).thenReturn(builder);
        when(builder.headers(headers)).thenReturn(builder);
        when(builder.accept(APPLICATION_JSON)).thenReturn(builder);

        // Act
        Invocation.Builder result = apiClient.prepareRequest(webTarget, headers);

        // Assert
        assertNotNull(result);
        verify(builder).headers(headers);
        verify(builder).accept(APPLICATION_JSON);
    }

    @Test
    void testPrepareRequestWithoutHeaders() {
        // Arrange
        when(webTarget.request()).thenReturn(builder);
        when(builder.accept(APPLICATION_JSON)).thenReturn(builder);

        // Act
        Invocation.Builder result = apiClient.prepareRequest(webTarget, null);

        // Assert
        assertNotNull(result);
        verify(builder, never()).headers(any());
        verify(builder).accept(APPLICATION_JSON);
    }

    // Helper classes for testing
    static class TestPayload {
        private String data;

        public TestPayload(String data) {
            this.data = data;
        }

        public String getData() {
            return data;
        }
    }

    static class TestResponse {
        private String message;

        public TestResponse() {}

        public TestResponse(String message) {
            this.message = message;
        }

        public String getMessage() {
            return message;
        }

        public void setMessage(String message) {
            this.message = message;
        }
    }
}

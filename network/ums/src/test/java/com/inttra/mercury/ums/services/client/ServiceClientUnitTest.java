package com.inttra.mercury.ums.services.client;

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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.net.SocketTimeoutException;
import java.net.URI;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static jakarta.ws.rs.core.MediaType.APPLICATION_JSON;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.atLeast;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("ServiceClient - Unit Tests")
class ServiceClientUnitTest {

    @Mock
    private Client client;

    @Mock
    private WebTarget webTarget;

    @Mock
    private Invocation.Builder builder;

    @InjectMocks
    private ServiceClient serviceClient;

    private static final String TEST_TOKEN = "Bearer test-token-123";
    private static final String TEST_URL = "http://test.example.com/api/endpoint";

    @BeforeEach
    void setUp() throws Exception {
        // Setup common mocking behavior
        when(client.target(anyString())).thenReturn(webTarget);
        when(webTarget.queryParam(anyString(), any())).thenReturn(webTarget);
        when(webTarget.request()).thenReturn(builder);
        when(webTarget.getUri()).thenReturn(new URI(TEST_URL));
        when(builder.header(anyString(), anyString())).thenReturn(builder);
        when(builder.accept(anyString())).thenReturn(builder);
    }

    // ==================== post(token, url, payload, Class) Tests ====================

    @Test
    @DisplayName("post with Class response - successful call - should return response object")
    void post_withClassResponse_successfulCall_shouldReturnResponseObject() {
        TestRequest request = new TestRequest("test");
        TestResponse expectedResponse = new TestResponse("success");
        
        when(builder.post(any(Entity.class), eq(TestResponse.class))).thenReturn(expectedResponse);

        TestResponse result = serviceClient.post(TEST_TOKEN, TEST_URL, request, TestResponse.class);

        assertNotNull(result);
        assertEquals("success", result.getMessage());
        verify(client, times(1)).target(TEST_URL);
        verify(builder, times(1)).post(any(Entity.class), eq(TestResponse.class));
    }

    @Test
    @DisplayName("post with Class response - null token - should throw RuntimeException")
    void post_withClassResponse_nullToken_shouldThrowRuntimeException() {
        TestRequest request = new TestRequest("test");

        RuntimeException exception = assertThrows(RuntimeException.class, () ->
                serviceClient.post(null, TEST_URL, request, TestResponse.class)
        );

        assertEquals("Token is missing", exception.getMessage());
    }

    @Test
    @DisplayName("post with Class response - empty token - should throw RuntimeException")
    void post_withClassResponse_emptyToken_shouldThrowRuntimeException() {
        TestRequest request = new TestRequest("test");

        RuntimeException exception = assertThrows(RuntimeException.class, () ->
                serviceClient.post("", TEST_URL, request, TestResponse.class)
        );

        assertEquals("Token is missing", exception.getMessage());
    }

    @Test
    @DisplayName("post with Class response - ProcessingException with SocketTimeoutException - should retry and throw RuntimeException")
    void post_withClassResponse_processingExceptionWithSocketTimeout_shouldRetryAndThrowRuntimeException() {
        TestRequest request = new TestRequest("test");
        ProcessingException exception = new ProcessingException(new SocketTimeoutException("Timeout"));
        
        when(builder.post(any(Entity.class), eq(TestResponse.class))).thenThrow(exception);

        RuntimeException thrownException = assertThrows(RuntimeException.class, () ->
                serviceClient.post(TEST_TOKEN, TEST_URL, request, TestResponse.class)
        );

        assertTrue(thrownException.getMessage().contains("Could not connect / retrieve"));
        verify(builder, times(3)).post(any(Entity.class), eq(TestResponse.class));
    }

    @Test
    @DisplayName("post with Class response - ProcessingException without SocketTimeoutException - should retry and throw RuntimeException")
    void post_withClassResponse_processingExceptionWithoutSocketTimeout_shouldRetryAndThrowRuntimeException() {
        TestRequest request = new TestRequest("test");
        ProcessingException exception = new ProcessingException("Processing error");
        
        when(builder.post(any(Entity.class), eq(TestResponse.class))).thenThrow(exception);

        RuntimeException thrownException = assertThrows(RuntimeException.class, () ->
                serviceClient.post(TEST_TOKEN, TEST_URL, request, TestResponse.class)
        );

        assertTrue(thrownException.getMessage().contains("Could not connect / retrieve"));
        verify(builder, times(3)).post(any(Entity.class), eq(TestResponse.class));
    }

    @Test
    @DisplayName("post with Class response - ServerErrorException - should retry and throw RuntimeException")
    void post_withClassResponse_serverErrorException_shouldRetryAndThrowRuntimeException() {
        TestRequest request = new TestRequest("test");
        ServerErrorException exception = new ServerErrorException(Response.status(500).build());
        
        when(builder.post(any(Entity.class), eq(TestResponse.class))).thenThrow(exception);

        RuntimeException thrownException = assertThrows(RuntimeException.class, () ->
                serviceClient.post(TEST_TOKEN, TEST_URL, request, TestResponse.class)
        );

        assertTrue(thrownException.getMessage().contains("Could not connect / retrieve"));
        verify(builder, times(3)).post(any(Entity.class), eq(TestResponse.class));
    }

    @Test
    @DisplayName("post with Class response - NotFoundException - should return null")
    void post_withClassResponse_notFoundException_shouldReturnNull() {
        TestRequest request = new TestRequest("test");
        NotFoundException exception = new NotFoundException("Not found");
        
        when(builder.post(any(Entity.class), eq(TestResponse.class))).thenThrow(exception);

        TestResponse result = serviceClient.post(TEST_TOKEN, TEST_URL, request, TestResponse.class);

        assertNull(result);
        verify(builder, times(1)).post(any(Entity.class), eq(TestResponse.class));
    }

    @Test
    @DisplayName("post with Class response - WebApplicationException - should throw exception without retry")
    void post_withClassResponse_webApplicationException_shouldThrowExceptionWithoutRetry() {
        TestRequest request = new TestRequest("test");
        WebApplicationException exception = new WebApplicationException("Bad request", Response.status(400).build());
        
        when(builder.post(any(Entity.class), eq(TestResponse.class))).thenThrow(exception);

        WebApplicationException thrownException = assertThrows(WebApplicationException.class, () ->
                serviceClient.post(TEST_TOKEN, TEST_URL, request, TestResponse.class)
        );

        assertEquals(exception, thrownException);
        verify(builder, times(1)).post(any(Entity.class), eq(TestResponse.class));
    }

    @Test
    @DisplayName("post with Class response - retry succeeds on second attempt - should return response")
    void post_withClassResponse_retrySucceedsOnSecondAttempt_shouldReturnResponse() {
        TestRequest request = new TestRequest("test");
        TestResponse expectedResponse = new TestResponse("success");
        ProcessingException exception = new ProcessingException("Temporary error");
        
        when(builder.post(any(Entity.class), eq(TestResponse.class)))
                .thenThrow(exception)
                .thenReturn(expectedResponse);

        TestResponse result = serviceClient.post(TEST_TOKEN, TEST_URL, request, TestResponse.class);

        assertNotNull(result);
        assertEquals("success", result.getMessage());
        verify(builder, times(2)).post(any(Entity.class), eq(TestResponse.class));
    }

    // ==================== post(token, url, payload, GenericType) Tests ====================

    @Test
    @DisplayName("post with GenericType response - successful call - should return response object")
    void post_withGenericTypeResponse_successfulCall_shouldReturnResponseObject() {
        TestRequest request = new TestRequest("test");
        List<TestResponse> expectedResponse = Arrays.asList(new TestResponse("success"));
        GenericType<List<TestResponse>> genericType = new GenericType<List<TestResponse>>() {};
        
        when(builder.post(any(Entity.class), any(GenericType.class))).thenReturn(expectedResponse);

        List<TestResponse> result = serviceClient.post(TEST_TOKEN, TEST_URL, request, genericType);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("success", result.get(0).getMessage());
        verify(builder, times(1)).post(any(Entity.class), any(GenericType.class));
    }

    @Test
    @DisplayName("post with GenericType response - NotFoundException - should return null")
    void post_withGenericTypeResponse_notFoundException_shouldReturnNull() {
        TestRequest request = new TestRequest("test");
        GenericType<List<TestResponse>> genericType = new GenericType<List<TestResponse>>() {};
        NotFoundException exception = new NotFoundException("Not found");
        
        when(builder.post(any(Entity.class), any(GenericType.class))).thenThrow(exception);

        List<TestResponse> result = serviceClient.post(TEST_TOKEN, TEST_URL, request, genericType);

        assertNull(result);
        verify(builder, times(1)).post(any(Entity.class), any(GenericType.class));
    }

    // ==================== post(token, url, payload) void Tests ====================

    @Test
    @DisplayName("post void - successful call - should complete without exception")
    void post_void_successfulCall_shouldCompleteWithoutException() {
        TestRequest request = new TestRequest("test");
        
        when(builder.post(any(Entity.class))).thenReturn(Response.ok().build());

        serviceClient.post(TEST_TOKEN, TEST_URL, request);

        verify(builder, times(1)).post(any(Entity.class));
    }

    @Test
    @DisplayName("post void - null token - should throw RuntimeException")
    void post_void_nullToken_shouldThrowRuntimeException() {
        TestRequest request = new TestRequest("test");

        RuntimeException exception = assertThrows(RuntimeException.class, () ->
                serviceClient.post(null, TEST_URL, request)
        );

        assertEquals("Token is missing", exception.getMessage());
    }

    @Test
    @DisplayName("post void - ProcessingException - should retry and throw RuntimeException")
    void post_void_processingException_shouldRetryAndThrowRuntimeException() {
        TestRequest request = new TestRequest("test");
        ProcessingException exception = new ProcessingException("Processing error");
        
        when(builder.post(any(Entity.class))).thenThrow(exception);

        RuntimeException thrownException = assertThrows(RuntimeException.class, () ->
                serviceClient.post(TEST_TOKEN, TEST_URL, request)
        );

        assertTrue(thrownException.getMessage().contains("Could not connect / retrieve"));
        verify(builder, times(3)).post(any(Entity.class));
    }

    // ==================== put(token, url, payload) Tests ====================

    @Test
    @DisplayName("put - successful call - should complete without exception")
    void put_successfulCall_shouldCompleteWithoutException() {
        TestRequest request = new TestRequest("test");
        
        when(builder.put(any(Entity.class))).thenReturn(Response.ok().build());

        serviceClient.put(TEST_TOKEN, TEST_URL, request);

        verify(builder, times(1)).put(any(Entity.class));
    }

    @Test
    @DisplayName("put - null token - should throw RuntimeException")
    void put_nullToken_shouldThrowRuntimeException() {
        TestRequest request = new TestRequest("test");

        RuntimeException exception = assertThrows(RuntimeException.class, () ->
                serviceClient.put(null, TEST_URL, request)
        );

        assertEquals("Token is missing", exception.getMessage());
    }

    @Test
    @DisplayName("put - ProcessingException with SocketTimeoutException - should retry and throw RuntimeException")
    void put_processingExceptionWithSocketTimeout_shouldRetryAndThrowRuntimeException() {
        TestRequest request = new TestRequest("test");
        ProcessingException exception = new ProcessingException(new SocketTimeoutException("Timeout"));
        
        when(builder.put(any(Entity.class))).thenThrow(exception);

        RuntimeException thrownException = assertThrows(RuntimeException.class, () ->
                serviceClient.put(TEST_TOKEN, TEST_URL, request)
        );

        assertTrue(thrownException.getMessage().contains("Could not connect / retrieve"));
        verify(builder, times(3)).put(any(Entity.class));
    }

    @Test
    @DisplayName("put - ServerErrorException - should retry and throw RuntimeException")
    void put_serverErrorException_shouldRetryAndThrowRuntimeException() {
        TestRequest request = new TestRequest("test");
        ServerErrorException exception = new ServerErrorException(Response.status(500).build());
        
        when(builder.put(any(Entity.class))).thenThrow(exception);

        RuntimeException thrownException = assertThrows(RuntimeException.class, () ->
                serviceClient.put(TEST_TOKEN, TEST_URL, request)
        );

        assertTrue(thrownException.getMessage().contains("Could not connect / retrieve"));
        verify(builder, times(3)).put(any(Entity.class));
    }

    @Test
    @DisplayName("put - NotFoundException - should complete without exception")
    void put_notFoundException_shouldCompleteWithoutException() {
        TestRequest request = new TestRequest("test");
        NotFoundException exception = new NotFoundException("Not found");
        
        when(builder.put(any(Entity.class))).thenThrow(exception);

        serviceClient.put(TEST_TOKEN, TEST_URL, request);

        verify(builder, times(1)).put(any(Entity.class));
    }

    @Test
    @DisplayName("put - WebApplicationException - should throw exception without retry")
    void put_webApplicationException_shouldThrowExceptionWithoutRetry() {
        TestRequest request = new TestRequest("test");
        WebApplicationException exception = new WebApplicationException("Bad request", Response.status(400).build());
        
        when(builder.put(any(Entity.class))).thenThrow(exception);

        WebApplicationException thrownException = assertThrows(WebApplicationException.class, () ->
                serviceClient.put(TEST_TOKEN, TEST_URL, request)
        );

        assertEquals(exception, thrownException);
        verify(builder, times(1)).put(any(Entity.class));
    }

    // ==================== delete(token, url) Tests ====================

    @Test
    @DisplayName("delete - successful call - should complete without exception")
    void delete_successfulCall_shouldCompleteWithoutException() {
        when(builder.delete()).thenReturn(Response.ok().build());

        serviceClient.delete(TEST_TOKEN, TEST_URL);

        verify(builder, times(1)).delete();
    }

    @Test
    @DisplayName("delete - null token - should throw RuntimeException")
    void delete_nullToken_shouldThrowRuntimeException() {
        RuntimeException exception = assertThrows(RuntimeException.class, () ->
                serviceClient.delete(null, TEST_URL)
        );

        assertEquals("Token is missing", exception.getMessage());
    }

    @Test
    @DisplayName("delete - ProcessingException - should retry and throw RuntimeException")
    void delete_processingException_shouldRetryAndThrowRuntimeException() {
        ProcessingException exception = new ProcessingException("Processing error");
        
        when(builder.delete()).thenThrow(exception);

        RuntimeException thrownException = assertThrows(RuntimeException.class, () ->
                serviceClient.delete(TEST_TOKEN, TEST_URL)
        );

        assertTrue(thrownException.getMessage().contains("Could not connect / retrieve"));
        verify(builder, times(3)).delete();
    }

    @Test
    @DisplayName("delete - ServerErrorException - should retry and throw RuntimeException")
    void delete_serverErrorException_shouldRetryAndThrowRuntimeException() {
        ServerErrorException exception = new ServerErrorException(Response.status(500).build());
        
        when(builder.delete()).thenThrow(exception);

        RuntimeException thrownException = assertThrows(RuntimeException.class, () ->
                serviceClient.delete(TEST_TOKEN, TEST_URL)
        );

        assertTrue(thrownException.getMessage().contains("Could not connect / retrieve"));
        verify(builder, times(3)).delete();
    }

    @Test
    @DisplayName("delete - NotFoundException - should complete without exception")
    void delete_notFoundException_shouldCompleteWithoutException() {
        NotFoundException exception = new NotFoundException("Not found");
        
        when(builder.delete()).thenThrow(exception);

        serviceClient.delete(TEST_TOKEN, TEST_URL);

        verify(builder, times(1)).delete();
    }

    @Test
    @DisplayName("delete - WebApplicationException - should throw exception without retry")
    void delete_webApplicationException_shouldThrowExceptionWithoutRetry() {
        WebApplicationException exception = new WebApplicationException("Bad request", Response.status(400).build());
        
        when(builder.delete()).thenThrow(exception);

        WebApplicationException thrownException = assertThrows(WebApplicationException.class, () ->
                serviceClient.delete(TEST_TOKEN, TEST_URL)
        );

        assertEquals(exception, thrownException);
        verify(builder, times(1)).delete();
    }

    // ==================== get(token, url, params, Class) Tests ====================

    @Test
    @DisplayName("get with Class response - successful call without params - should return Optional with response")
    void get_withClassResponse_successfulCallWithoutParams_shouldReturnOptionalWithResponse() {
        TestResponse expectedResponse = new TestResponse("success");
        
        when(builder.get(TestResponse.class)).thenReturn(expectedResponse);

        Optional<TestResponse> result = serviceClient.get(TEST_TOKEN, TEST_URL, null, TestResponse.class);

        assertTrue(result.isPresent());
        assertEquals("success", result.get().getMessage());
        verify(builder, times(1)).get(TestResponse.class);
    }

    @Test
    @DisplayName("get with Class response - successful call with params - should return Optional with response")
    void get_withClassResponse_successfulCallWithParams_shouldReturnOptionalWithResponse() {
        TestResponse expectedResponse = new TestResponse("success");
        MultivaluedMap<String, String> params = new MultivaluedHashMap<>();
        params.add("key1", "value1");
        params.add("key2", "value2");
        
        when(builder.get(TestResponse.class)).thenReturn(expectedResponse);

        Optional<TestResponse> result = serviceClient.get(TEST_TOKEN, TEST_URL, params, TestResponse.class);

        assertTrue(result.isPresent());
        assertEquals("success", result.get().getMessage());
        verify(webTarget, times(2)).queryParam(anyString(), anyString());
        verify(builder, times(1)).get(TestResponse.class);
    }

    @Test
    @DisplayName("get with Class response - params with null key - should skip null key")
    void get_withClassResponse_paramsWithNullKey_shouldSkipNullKey() {
        TestResponse expectedResponse = new TestResponse("success");
        MultivaluedMap<String, String> params = new MultivaluedHashMap<>();
        params.put(null, Arrays.asList("value1"));
        params.add("key2", "value2");
        
        when(builder.get(TestResponse.class)).thenReturn(expectedResponse);

        Optional<TestResponse> result = serviceClient.get(TEST_TOKEN, TEST_URL, params, TestResponse.class);

        assertTrue(result.isPresent());
        verify(webTarget, times(1)).queryParam(anyString(), anyString());
    }

    @Test
    @DisplayName("get with Class response - params with null value - should skip null value")
    void get_withClassResponse_paramsWithNullValue_shouldSkipNullValue() {
        TestResponse expectedResponse = new TestResponse("success");
        MultivaluedMap<String, String> params = new MultivaluedHashMap<>();
        params.put("key1", null);
        params.add("key2", "value2");
        
        when(builder.get(TestResponse.class)).thenReturn(expectedResponse);

        Optional<TestResponse> result = serviceClient.get(TEST_TOKEN, TEST_URL, params, TestResponse.class);

        assertTrue(result.isPresent());
        verify(webTarget, times(1)).queryParam(anyString(), anyString());
    }

    @Test
    @DisplayName("get with Class response - params with empty value list - should skip empty value list")
    void get_withClassResponse_paramsWithEmptyValueList_shouldSkipEmptyValueList() {
        TestResponse expectedResponse = new TestResponse("success");
        MultivaluedMap<String, String> params = new MultivaluedHashMap<>();
        params.put("key1", Collections.emptyList());
        params.add("key2", "value2");
        
        when(builder.get(TestResponse.class)).thenReturn(expectedResponse);

        Optional<TestResponse> result = serviceClient.get(TEST_TOKEN, TEST_URL, params, TestResponse.class);

        assertTrue(result.isPresent());
        verify(webTarget, times(1)).queryParam(anyString(), anyString());
    }

    @Test
    @DisplayName("get with Class response - params with multiple values for same key - should add all values")
    void get_withClassResponse_paramsWithMultipleValues_shouldAddAllValues() {
        TestResponse expectedResponse = new TestResponse("success");
        MultivaluedMap<String, String> params = new MultivaluedHashMap<>();
        params.addAll("key1", "value1", "value2", "value3");
        
        when(builder.get(TestResponse.class)).thenReturn(expectedResponse);

        Optional<TestResponse> result = serviceClient.get(TEST_TOKEN, TEST_URL, params, TestResponse.class);

        assertTrue(result.isPresent());
        verify(webTarget, times(3)).queryParam(eq("key1"), anyString());
    }

    @Test
    @DisplayName("get with Class response - null token - should throw RuntimeException")
    void get_withClassResponse_nullToken_shouldThrowRuntimeException() {
        RuntimeException exception = assertThrows(RuntimeException.class, () ->
                serviceClient.get(null, TEST_URL, null, TestResponse.class)
        );

        assertEquals("Token is missing", exception.getMessage());
    }

    @Test
    @DisplayName("get with Class response - empty token - should throw RuntimeException")
    void get_withClassResponse_emptyToken_shouldThrowRuntimeException() {
        RuntimeException exception = assertThrows(RuntimeException.class, () ->
                serviceClient.get("", TEST_URL, null, TestResponse.class)
        );

        assertEquals("Token is missing", exception.getMessage());
    }

    @Test
    @DisplayName("get with Class response - ProcessingException - should retry and throw RuntimeException")
    void get_withClassResponse_processingException_shouldRetryAndThrowRuntimeException() {
        ProcessingException exception = new ProcessingException("Processing error");
        
        when(builder.get(TestResponse.class)).thenThrow(exception);

        RuntimeException thrownException = assertThrows(RuntimeException.class, () ->
                serviceClient.get(TEST_TOKEN, TEST_URL, null, TestResponse.class)
        );

        assertTrue(thrownException.getMessage().contains("Could not connect / retrieve"));
        verify(builder, times(3)).get(TestResponse.class);
    }

    @Test
    @DisplayName("get with Class response - NotFoundException - should return empty Optional")
    void get_withClassResponse_notFoundException_shouldReturnEmptyOptional() {
        NotFoundException exception = new NotFoundException("Not found");
        
        when(builder.get(TestResponse.class)).thenThrow(exception);

        Optional<TestResponse> result = serviceClient.get(TEST_TOKEN, TEST_URL, null, TestResponse.class);

        assertTrue(result.isEmpty());
        verify(builder, times(1)).get(TestResponse.class);
    }

    @Test
    @DisplayName("get with Class response - WebApplicationException - should throw exception without retry")
    void get_withClassResponse_webApplicationException_shouldThrowExceptionWithoutRetry() {
        WebApplicationException exception = new WebApplicationException("Bad request", Response.status(400).build());
        
        when(builder.get(TestResponse.class)).thenThrow(exception);

        WebApplicationException thrownException = assertThrows(WebApplicationException.class, () ->
                serviceClient.get(TEST_TOKEN, TEST_URL, null, TestResponse.class)
        );

        assertEquals(exception, thrownException);
        verify(builder, times(1)).get(TestResponse.class);
    }

    @Test
    @DisplayName("get with Class response - null response - should return empty Optional")
    void get_withClassResponse_nullResponse_shouldReturnEmptyOptional() {
        when(builder.get(TestResponse.class)).thenReturn(null);

        Optional<TestResponse> result = serviceClient.get(TEST_TOKEN, TEST_URL, null, TestResponse.class);

        assertTrue(result.isEmpty());
        verify(builder, times(1)).get(TestResponse.class);
    }

    // ==================== get(token, url, params, GenericType) Tests ====================

    @Test
    @DisplayName("get with GenericType response - successful call - should return Optional with response")
    void get_withGenericTypeResponse_successfulCall_shouldReturnOptionalWithResponse() {
        List<TestResponse> expectedResponse = Arrays.asList(new TestResponse("success"));
        GenericType<List<TestResponse>> genericType = new GenericType<List<TestResponse>>() {};
        
        when(builder.get(any(GenericType.class))).thenReturn(expectedResponse);

        Optional<List<TestResponse>> result = serviceClient.get(TEST_TOKEN, TEST_URL, null, genericType);

        assertTrue(result.isPresent());
        assertEquals(1, result.get().size());
        assertEquals("success", result.get().get(0).getMessage());
        verify(builder, times(1)).get(any(GenericType.class));
    }

    @Test
    @DisplayName("get with GenericType response - NotFoundException - should return empty Optional")
    void get_withGenericTypeResponse_notFoundException_shouldReturnEmptyOptional() {
        GenericType<List<TestResponse>> genericType = new GenericType<List<TestResponse>>() {};
        NotFoundException exception = new NotFoundException("Not found");
        
        when(builder.get(any(GenericType.class))).thenThrow(exception);

        Optional<List<TestResponse>> result = serviceClient.get(TEST_TOKEN, TEST_URL, null, genericType);

        assertTrue(result.isEmpty());
        verify(builder, times(1)).get(any(GenericType.class));
    }

    @Test
    @DisplayName("get with GenericType response - ProcessingException - should retry and throw RuntimeException")
    void get_withGenericTypeResponse_processingException_shouldRetryAndThrowRuntimeException() {
        GenericType<List<TestResponse>> genericType = new GenericType<List<TestResponse>>() {};
        ProcessingException exception = new ProcessingException("Processing error");
        
        when(builder.get(any(GenericType.class))).thenThrow(exception);

        RuntimeException thrownException = assertThrows(RuntimeException.class, () ->
                serviceClient.get(TEST_TOKEN, TEST_URL, null, genericType)
        );

        assertTrue(thrownException.getMessage().contains("Could not connect / retrieve"));
        verify(builder, times(3)).get(any(GenericType.class));
    }

    // ==================== Private method coverage via public methods ====================

    @Test
    @DisplayName("prepareAuthenticatedRequest - with space prefix in token - should add token with space prefix")
    void prepareAuthenticatedRequest_withSpacePrefixInToken_shouldAddTokenWithSpacePrefix() {
        TestResponse expectedResponse = new TestResponse("success");
        when(builder.get(TestResponse.class)).thenReturn(expectedResponse);

        serviceClient.get(TEST_TOKEN, TEST_URL, null, TestResponse.class);

        verify(builder, times(1)).header(eq("Authorization"), eq(" " + TEST_TOKEN));
        verify(builder, times(1)).accept(APPLICATION_JSON);
    }

    @Test
    @DisplayName("prepareWebTarget - with integer params - should add params correctly")
    void prepareWebTarget_withIntegerParams_shouldAddParamsCorrectly() {
        TestResponse expectedResponse = new TestResponse("success");
        MultivaluedMap<String, Integer> params = new MultivaluedHashMap<>();
        params.add("id", 123);
        params.add("count", 456);
        
        when(builder.get(TestResponse.class)).thenReturn(expectedResponse);

        Optional<TestResponse> result = serviceClient.get(TEST_TOKEN, TEST_URL, params, TestResponse.class);

        assertTrue(result.isPresent());
        verify(webTarget, atLeast(2)).queryParam(anyString(), any(Integer.class));
    }

    // ==================== Helper Classes ====================

    private static class TestRequest {
        private String message;

        public TestRequest(String message) {
            this.message = message;
        }

        public String getMessage() {
            return message;
        }

        public void setMessage(String message) {
            this.message = message;
        }
    }

    private static class TestResponse {
        private String message;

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

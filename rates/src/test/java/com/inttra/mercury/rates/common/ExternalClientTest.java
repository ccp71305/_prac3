package com.inttra.mercury.rates.common;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.net.URI;
import java.util.Arrays;

import org.glassfish.jersey.client.ClientProperties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import jakarta.ws.rs.ProcessingException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.Invocation;
import jakarta.ws.rs.client.WebTarget;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MultivaluedHashMap;
import jakarta.ws.rs.core.MultivaluedMap;
import jakarta.ws.rs.core.Response;

@ExtendWith(MockitoExtension.class)
class ExternalClientTest {

    @Mock
    private Client client;

    @Mock
    private WebTarget webTarget;

    @Mock
    private Invocation.Builder requestBuilder;

    @Mock
    private Response response;

    private ExternalClient externalClient;

    @BeforeEach
    void setUp() {
        externalClient = new ExternalClient(client);
    }

    @Test
    void setConnectionTimeout_shouldSetClientProperty() {
        // Given
        int timeout = 5000;

        // When
        externalClient.setConnectionTimeout(timeout);

        // Then
        verify(client).property(ClientProperties.CONNECT_TIMEOUT, timeout);
    }

    @Test
    void setReadTimeout_shouldSetClientProperty() {
        // Given
        int timeout = 10000;

        // When
        externalClient.setReadTimeout(timeout);

        // Then
        verify(client).property(ClientProperties.READ_TIMEOUT, timeout);
    }

    @Test
    void createRequest_shouldReturnGetFunction_whenMethodIsGet() {
        // When
        ExternalRequest<String> request = externalClient.createRequest("GET");

        // Then
        assertThat(request).isNotNull();
    }

    @Test
    void createRequest_shouldReturnGetFunction_whenMethodIsGetLowercase() {
        // When
        ExternalRequest<String> request = externalClient.createRequest("get");

        // Then
        assertThat(request).isNotNull();
    }

    @Test
    void createRequest_shouldReturnPostFunction_whenMethodIsPost() {
        // When
        ExternalRequest<String> request = externalClient.createRequest("POST");

        // Then
        assertThat(request).isNotNull();
    }

    @Test
    void createRequest_shouldReturnPostFunction_whenMethodIsPostLowercase() {
        // When
        ExternalRequest<String> request = externalClient.createRequest("post");

        // Then
        assertThat(request).isNotNull();
    }

    @Test
    void createRequest_shouldThrowException_whenMethodIsInvalid() {
        // When/Then
        assertThatThrownBy(() -> externalClient.createRequest("PUT"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Invalid method type PUT");
    }

    @Test
    void get_shouldReturnResponse_whenRequestSucceeds() throws Exception {
        // Given
        String url = "http://example.com/api/resource";
        MultivaluedMap<String, String> params = new MultivaluedHashMap<>();
        params.add("key1", "value1");
        MultivaluedMap<String, Object> headers = new MultivaluedHashMap<>();
        headers.add("Authorization", "Bearer token");
        GenericType<String> responseType = new GenericType<String>() {};
        
        when(client.target(url)).thenReturn(webTarget);
        when(webTarget.queryParam(anyString(), any())).thenReturn(webTarget);
        when(webTarget.getUri()).thenReturn(new URI(url));
        when(webTarget.request()).thenReturn(requestBuilder);
        when(requestBuilder.headers(headers)).thenReturn(requestBuilder);
        when(requestBuilder.accept(anyString())).thenReturn(requestBuilder);
        when(requestBuilder.get(responseType)).thenReturn("Success");

        // When
        String result = externalClient.get(url, params, headers, 1, responseType);

        // Then
        assertThat(result).isEqualTo("Success");
        verify(requestBuilder).get(responseType);
    }

    @Test
    void get_shouldReturnResponse_whenParamsAreNull() throws Exception {
        // Given
        String url = "http://example.com/api/resource";
        MultivaluedMap<String, Object> headers = new MultivaluedHashMap<>();
        GenericType<String> responseType = new GenericType<String>() {};
        
        when(client.target(url)).thenReturn(webTarget);
        when(webTarget.getUri()).thenReturn(new URI(url));
        when(webTarget.request()).thenReturn(requestBuilder);
        when(requestBuilder.headers(headers)).thenReturn(requestBuilder);
        when(requestBuilder.accept(anyString())).thenReturn(requestBuilder);
        when(requestBuilder.get(responseType)).thenReturn("Success");

        // When
        String result = externalClient.get(url, null, headers, 1, responseType);

        // Then
        assertThat(result).isEqualTo("Success");
        verify(webTarget, never()).queryParam(anyString(), any());
    }

    @Test
    void get_shouldReturnResponse_whenHeadersAreNull() throws Exception {
        // Given
        String url = "http://example.com/api/resource";
        MultivaluedMap<String, String> params = new MultivaluedHashMap<>();
        GenericType<String> responseType = new GenericType<String>() {};
        
        when(client.target(url)).thenReturn(webTarget);
        when(webTarget.getUri()).thenReturn(new URI(url));
        when(webTarget.request()).thenReturn(requestBuilder);
        when(requestBuilder.accept(anyString())).thenReturn(requestBuilder);
        when(requestBuilder.get(responseType)).thenReturn("Success");

        // When
        String result = externalClient.get(url, params, null, 1, responseType);

        // Then
        assertThat(result).isEqualTo("Success");
        verify(requestBuilder, never()).headers(any());
    }

    @Test
    void get_shouldRetryOnWebApplicationException() throws Exception {
        // Given
        String url = "http://example.com/api/resource";
        MultivaluedMap<String, String> params = new MultivaluedHashMap<>();
        MultivaluedMap<String, Object> headers = new MultivaluedHashMap<>();
        GenericType<String> responseType = new GenericType<String>() {};
        
        when(client.target(url)).thenReturn(webTarget);
        when(webTarget.getUri()).thenReturn(new URI(url));
        when(webTarget.request()).thenReturn(requestBuilder);
        when(requestBuilder.headers(headers)).thenReturn(requestBuilder);
        when(requestBuilder.accept(anyString())).thenReturn(requestBuilder);
        when(response.getEntity()).thenReturn("Error response");
        
        WebApplicationException exception = new WebApplicationException("Service error", response);
        when(requestBuilder.get(responseType))
                .thenThrow(exception)
                .thenThrow(exception)
                .thenReturn("Success");

        // When
        String result = externalClient.get(url, params, headers, 3, responseType);

        // Then
        assertThat(result).isEqualTo("Success");
        verify(requestBuilder, times(3)).get(responseType);
    }

    @Test
    void get_shouldRetryOnProcessingException() throws Exception {
        // Given
        String url = "http://example.com/api/resource";
        MultivaluedMap<String, String> params = new MultivaluedHashMap<>();
        MultivaluedMap<String, Object> headers = new MultivaluedHashMap<>();
        GenericType<String> responseType = new GenericType<String>() {};
        
        when(client.target(url)).thenReturn(webTarget);
        when(webTarget.getUri()).thenReturn(new URI(url));
        when(webTarget.request()).thenReturn(requestBuilder);
        when(requestBuilder.headers(headers)).thenReturn(requestBuilder);
        when(requestBuilder.accept(anyString())).thenReturn(requestBuilder);
        
        ProcessingException exception = new ProcessingException("Network error");
        when(requestBuilder.get(responseType))
                .thenThrow(exception)
                .thenReturn("Success");

        // When
        String result = externalClient.get(url, params, headers, 2, responseType);

        // Then
        assertThat(result).isEqualTo("Success");
        verify(requestBuilder, times(2)).get(responseType);
    }

    @Test
    void get_shouldThrowWebApplicationException_whenRetriesExhausted() throws Exception {
        // Given
        String url = "http://example.com/api/resource";
        MultivaluedMap<String, String> params = new MultivaluedHashMap<>();
        MultivaluedMap<String, Object> headers = new MultivaluedHashMap<>();
        GenericType<String> responseType = new GenericType<String>() {};
        
        when(client.target(url)).thenReturn(webTarget);
        when(webTarget.getUri()).thenReturn(new URI(url));
        when(webTarget.request()).thenReturn(requestBuilder);
        when(requestBuilder.headers(headers)).thenReturn(requestBuilder);
        when(requestBuilder.accept(anyString())).thenReturn(requestBuilder);
        when(response.getEntity()).thenReturn("Error response");
        
        WebApplicationException exception = new WebApplicationException("Service error", response);
        when(requestBuilder.get(responseType)).thenThrow(exception);

        // When/Then
        assertThatThrownBy(() -> externalClient.get(url, params, headers, 3, responseType))
                .isInstanceOf(WebApplicationException.class)
                .hasMessageContaining("Error calling")
                .hasMessageContaining("after 3 retries");
        
        verify(requestBuilder, times(3)).get(responseType);
    }

    @Test
    void get_shouldConvertInputStreamResponse_whenWebApplicationExceptionHasInputStream() throws Exception {
        // Given
        String url = "http://example.com/api/resource";
        MultivaluedMap<String, String> params = new MultivaluedHashMap<>();
        MultivaluedMap<String, Object> headers = new MultivaluedHashMap<>();
        GenericType<String> responseType = new GenericType<String>() {};
        
        when(client.target(url)).thenReturn(webTarget);
        when(webTarget.getUri()).thenReturn(new URI(url));
        when(webTarget.request()).thenReturn(requestBuilder);
        when(requestBuilder.headers(headers)).thenReturn(requestBuilder);
        when(requestBuilder.accept(anyString())).thenReturn(requestBuilder);
        
        InputStream errorStream = new ByteArrayInputStream("Error message from stream".getBytes());
        when(response.getEntity()).thenReturn(errorStream);
        
        WebApplicationException exception = new WebApplicationException("Service error", response);
        when(requestBuilder.get(responseType)).thenThrow(exception);

        // When/Then
        assertThatThrownBy(() -> externalClient.get(url, params, headers, 1, responseType))
                .isInstanceOf(WebApplicationException.class);
        
        verify(response, atLeastOnce()).getEntity();
    }

    @Test
    void get_shouldThrowWebApplicationException_whenCriticalErrorOccurs() throws Exception {
        // Given
        String url = "http://example.com/api/resource";
        MultivaluedMap<String, String> params = new MultivaluedHashMap<>();
        MultivaluedMap<String, Object> headers = new MultivaluedHashMap<>();
        GenericType<String> responseType = new GenericType<String>() {};
        
        when(client.target(url)).thenReturn(webTarget);
        when(webTarget.getUri()).thenReturn(new URI(url));
        when(webTarget.request()).thenReturn(requestBuilder);
        when(requestBuilder.headers(headers)).thenReturn(requestBuilder);
        when(requestBuilder.accept(anyString())).thenReturn(requestBuilder);
        
        RuntimeException exception = new RuntimeException("Critical error");
        when(requestBuilder.get(responseType)).thenThrow(exception);

        // When/Then
        assertThatThrownBy(() -> externalClient.get(url, params, headers, 1, responseType))
                .isInstanceOf(WebApplicationException.class)
                .hasMessageContaining("Critical error making a GET request");
    }

    @Test
    void post_shouldReturnResponse_whenRequestSucceeds() throws Exception {
        // Given
        String url = "http://example.com/api/resource";
        MultivaluedMap<String, String> params = new MultivaluedHashMap<>();
        params.add("key1", "value1");
        MultivaluedMap<String, Object> headers = new MultivaluedHashMap<>();
        headers.add("Authorization", "Bearer token");
        GenericType<String> responseType = new GenericType<String>() {};
        
        when(client.target(url)).thenReturn(webTarget);
        when(webTarget.queryParam(anyString(), any())).thenReturn(webTarget);
        when(webTarget.getUri()).thenReturn(new URI(url));
        when(webTarget.request()).thenReturn(requestBuilder);
        when(requestBuilder.headers(headers)).thenReturn(requestBuilder);
        when(requestBuilder.accept(anyString())).thenReturn(requestBuilder);
        when(requestBuilder.post(isNull(), eq(responseType))).thenReturn("Posted");

        // When
        String result = externalClient.post(url, params, headers, 1, responseType);

        // Then
        assertThat(result).isEqualTo("Posted");
        verify(requestBuilder).post(isNull(), eq(responseType));
    }

    @Test
    void post_shouldRetryOnFailure() throws Exception {
        // Given
        String url = "http://example.com/api/resource";
        MultivaluedMap<String, String> params = new MultivaluedHashMap<>();
        MultivaluedMap<String, Object> headers = new MultivaluedHashMap<>();
        GenericType<String> responseType = new GenericType<String>() {};
        
        when(client.target(url)).thenReturn(webTarget);
        when(webTarget.getUri()).thenReturn(new URI(url));
        when(webTarget.request()).thenReturn(requestBuilder);
        when(requestBuilder.headers(headers)).thenReturn(requestBuilder);
        when(requestBuilder.accept(anyString())).thenReturn(requestBuilder);
        when(response.getEntity()).thenReturn("Error");
        
        WebApplicationException exception = new WebApplicationException("Service error", response);
        when(requestBuilder.post(isNull(), eq(responseType)))
                .thenThrow(exception)
                .thenReturn("Posted");

        // When
        String result = externalClient.post(url, params, headers, 2, responseType);

        // Then
        assertThat(result).isEqualTo("Posted");
        verify(requestBuilder, times(2)).post(isNull(), eq(responseType));
    }

    @Test
    void post_shouldThrowWebApplicationException_whenRetriesExhausted() throws Exception {
        // Given
        String url = "http://example.com/api/resource";
        MultivaluedMap<String, String> params = new MultivaluedHashMap<>();
        MultivaluedMap<String, Object> headers = new MultivaluedHashMap<>();
        GenericType<String> responseType = new GenericType<String>() {};
        
        when(client.target(url)).thenReturn(webTarget);
        when(webTarget.getUri()).thenReturn(new URI(url));
        when(webTarget.request()).thenReturn(requestBuilder);
        when(requestBuilder.headers(headers)).thenReturn(requestBuilder);
        when(requestBuilder.accept(anyString())).thenReturn(requestBuilder);
        
        ProcessingException exception = new ProcessingException("Network error");
        when(requestBuilder.post(isNull(), eq(responseType))).thenThrow(exception);

        // When/Then
        assertThatThrownBy(() -> externalClient.post(url, params, headers, 2, responseType))
                .isInstanceOf(WebApplicationException.class)
                .hasMessageContaining("Error calling")
                .hasMessageContaining("after 2 retries");
        
        verify(requestBuilder, times(2)).post(isNull(), eq(responseType));
    }

    @Test
    void get_shouldHandleMultipleParamValues() throws Exception {
        // Given
        String url = "http://example.com/api/resource";
        MultivaluedMap<String, String> params = new MultivaluedHashMap<>();
        params.put("tags", Arrays.asList("tag1", "tag2", "tag3"));
        MultivaluedMap<String, Object> headers = new MultivaluedHashMap<>();
        GenericType<String> responseType = new GenericType<String>() {};
        
        when(client.target(url)).thenReturn(webTarget);
        when(webTarget.queryParam(anyString(), any())).thenReturn(webTarget);
        when(webTarget.getUri()).thenReturn(new URI(url));
        when(webTarget.request()).thenReturn(requestBuilder);
        when(requestBuilder.headers(headers)).thenReturn(requestBuilder);
        when(requestBuilder.accept(anyString())).thenReturn(requestBuilder);
        when(requestBuilder.get(responseType)).thenReturn("Success");

        // When
        String result = externalClient.get(url, params, headers, 1, responseType);

        // Then
        assertThat(result).isEqualTo("Success");
        verify(webTarget, times(3)).queryParam(eq("tags"), anyString());
    }

    @Test
    void get_shouldSkipNullParamKeys() throws Exception {
        // Given
        String url = "http://example.com/api/resource";
        MultivaluedMap<String, String> params = new MultivaluedHashMap<>();
        params.put(null, Arrays.asList("value1"));
        params.put("key1", Arrays.asList("value2"));
        MultivaluedMap<String, Object> headers = new MultivaluedHashMap<>();
        GenericType<String> responseType = new GenericType<String>() {};
        
        when(client.target(url)).thenReturn(webTarget);
        when(webTarget.queryParam(anyString(), any())).thenReturn(webTarget);
        when(webTarget.getUri()).thenReturn(new URI(url));
        when(webTarget.request()).thenReturn(requestBuilder);
        when(requestBuilder.headers(headers)).thenReturn(requestBuilder);
        when(requestBuilder.accept(anyString())).thenReturn(requestBuilder);
        when(requestBuilder.get(responseType)).thenReturn("Success");

        // When
        String result = externalClient.get(url, params, headers, 1, responseType);

        // Then
        assertThat(result).isEqualTo("Success");
        verify(webTarget, times(1)).queryParam(eq("key1"), eq("value2"));
        verify(webTarget, never()).queryParam(isNull(), any());
    }

    @Test
    void get_shouldSkipEmptyParamValues() throws Exception {
        // Given
        String url = "http://example.com/api/resource";
        MultivaluedMap<String, String> params = new MultivaluedHashMap<>();
        params.put("key1", Arrays.asList());
        params.put("key2", Arrays.asList("value2"));
        MultivaluedMap<String, Object> headers = new MultivaluedHashMap<>();
        GenericType<String> responseType = new GenericType<String>() {};
        
        when(client.target(url)).thenReturn(webTarget);
        when(webTarget.queryParam(anyString(), any())).thenReturn(webTarget);
        when(webTarget.getUri()).thenReturn(new URI(url));
        when(webTarget.request()).thenReturn(requestBuilder);
        when(requestBuilder.headers(headers)).thenReturn(requestBuilder);
        when(requestBuilder.accept(anyString())).thenReturn(requestBuilder);
        when(requestBuilder.get(responseType)).thenReturn("Success");

        // When
        String result = externalClient.get(url, params, headers, 1, responseType);

        // Then
        assertThat(result).isEqualTo("Success");
        verify(webTarget, times(1)).queryParam(eq("key2"), eq("value2"));
        verify(webTarget, never()).queryParam(eq("key1"), any());
    }

    @Test
    void get_shouldSkipNullParamValues() throws Exception {
        // Given
        String url = "http://example.com/api/resource";
        MultivaluedMap<String, String> params = new MultivaluedHashMap<>();
        params.put("key1", null);
        params.put("key2", Arrays.asList("value2"));
        MultivaluedMap<String, Object> headers = new MultivaluedHashMap<>();
        GenericType<String> responseType = new GenericType<String>() {};
        
        when(client.target(url)).thenReturn(webTarget);
        when(webTarget.queryParam(anyString(), any())).thenReturn(webTarget);
        when(webTarget.getUri()).thenReturn(new URI(url));
        when(webTarget.request()).thenReturn(requestBuilder);
        when(requestBuilder.headers(headers)).thenReturn(requestBuilder);
        when(requestBuilder.accept(anyString())).thenReturn(requestBuilder);
        when(requestBuilder.get(responseType)).thenReturn("Success");

        // When
        String result = externalClient.get(url, params, headers, 1, responseType);

        // Then
        assertThat(result).isEqualTo("Success");
        verify(webTarget, times(1)).queryParam(eq("key2"), eq("value2"));
        verify(webTarget, never()).queryParam(eq("key1"), any());
    }
}

package com.inttra.mercury.rates.networkservices;

import com.inttra.mercury.auth.model.Token;
import com.inttra.mercury.rates.networkservices.auth.AuthClient;
import jakarta.ws.rs.NotAuthorizedException;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.ServerErrorException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.Invocation;
import jakarta.ws.rs.client.WebTarget;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MultivaluedHashMap;
import jakarta.ws.rs.core.MultivaluedMap;
import jakarta.ws.rs.core.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.net.URI;
import java.util.Arrays;
import java.util.List;

import static jakarta.ws.rs.core.MediaType.APPLICATION_JSON;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class NetworkClientTest {

    private Client client;
    private AuthClient authClient;
    private NetworkClient networkClient;
    private WebTarget webTarget;
    private Invocation.Builder requestBuilder;
    private Token token;

    @BeforeEach
    void setUp() {
        client = mock(Client.class);
        authClient = mock(AuthClient.class);
        webTarget = mock(WebTarget.class);
        requestBuilder = mock(Invocation.Builder.class);
        token = createMockToken();

        networkClient = new NetworkClient(client, authClient);

        when(client.target(anyString())).thenReturn(webTarget);
        when(webTarget.request()).thenReturn(requestBuilder);
        when(requestBuilder.header(anyString(), any())).thenReturn(requestBuilder);
        when(requestBuilder.accept(anyString())).thenReturn(requestBuilder);
        when(authClient.getToken()).thenReturn(token);
    }

    @Test
    void constructor_shouldInitializeWithClientAndAuthClient() {
        // When
        NetworkClient client = new NetworkClient(this.client, authClient);

        // Then
        assertThat(client).isNotNull();
    }

    @Test
    void get_shouldReturnResponse_whenRequestSucceeds() {
        // Given
        String url = "http://test.com/api/resource";
        MultivaluedMap<String, String> params = new MultivaluedHashMap<>();
        params.add("key1", "value1");
        GenericType<List<String>> responseType = new GenericType<List<String>>() {};
        List<String> expectedResponse = Arrays.asList("item1", "item2");

        when(webTarget.queryParam(anyString(), any())).thenReturn(webTarget);
        when(requestBuilder.get(responseType)).thenReturn(expectedResponse);

        // When
        List<String> result = networkClient.get(url, params, responseType);

        // Then
        assertThat(result).isEqualTo(expectedResponse);
        verify(client).target(url);
        verify(authClient).getToken();
        verify(requestBuilder).header("Authorization", "Bearer test-access-token");
        verify(requestBuilder).accept(APPLICATION_JSON);
    }

    @Test
    void get_shouldAddQueryParameters_whenParamsProvided() {
        // Given
        String url = "http://test.com/api/resource";
        MultivaluedMap<String, String> params = new MultivaluedHashMap<>();
        params.add("param1", "value1");
        params.add("param2", "value2");
        params.add("param2", "value3");
        GenericType<String> responseType = new GenericType<String>() {};

        when(webTarget.queryParam(anyString(), any())).thenReturn(webTarget);
        when(requestBuilder.get(responseType)).thenReturn("success");

        // When
        networkClient.get(url, params, responseType);

        // Then
        verify(webTarget).queryParam("param1", "value1");
        verify(webTarget).queryParam("param2", "value2");
        verify(webTarget).queryParam("param2", "value3");
    }

    @Test
    void get_shouldNotAddQueryParameters_whenParamsAreNull() {
        // Given
        String url = "http://test.com/api/resource";
        GenericType<String> responseType = new GenericType<String>() {};

        when(requestBuilder.get(responseType)).thenReturn("success");

        // When
        networkClient.get(url, null, responseType);

        // Then
        verify(webTarget, never()).queryParam(anyString(), any());
    }

    @Test
    void get_shouldNotAddQueryParameters_whenParamsAreEmpty() {
        // Given
        String url = "http://test.com/api/resource";
        MultivaluedMap<String, String> params = new MultivaluedHashMap<>();
        GenericType<String> responseType = new GenericType<String>() {};

        when(requestBuilder.get(responseType)).thenReturn("success");

        // When
        networkClient.get(url, params, responseType);

        // Then
        verify(webTarget, never()).queryParam(anyString(), any());
    }

    @Test
    void get_shouldSkipNullKeys_whenAddingQueryParameters() {
        // Given
        String url = "http://test.com/api/resource";
        MultivaluedMap<String, String> params = new MultivaluedHashMap<>();
        params.put(null, Arrays.asList("value1"));
        params.add("validKey", "validValue");
        GenericType<String> responseType = new GenericType<String>() {};

        when(webTarget.queryParam(anyString(), any())).thenReturn(webTarget);
        when(requestBuilder.get(responseType)).thenReturn("success");

        // When
        networkClient.get(url, params, responseType);

        // Then
        verify(webTarget).queryParam("validKey", "validValue");
        verify(webTarget, never()).queryParam(eq(null), any());
    }

    @Test
    void get_shouldSkipNullValues_whenAddingQueryParameters() {
        // Given
        String url = "http://test.com/api/resource";
        MultivaluedMap<String, String> params = new MultivaluedHashMap<>();
        params.put("keyWithNullValue", null);
        params.add("validKey", "validValue");
        GenericType<String> responseType = new GenericType<String>() {};

        when(webTarget.queryParam(anyString(), any())).thenReturn(webTarget);
        when(requestBuilder.get(responseType)).thenReturn("success");

        // When
        networkClient.get(url, params, responseType);

        // Then
        verify(webTarget).queryParam("validKey", "validValue");
        verify(webTarget, never()).queryParam(eq("keyWithNullValue"), any());
    }

    @Test
    void get_shouldSkipEmptyValueLists_whenAddingQueryParameters() {
        // Given
        String url = "http://test.com/api/resource";
        MultivaluedMap<String, String> params = new MultivaluedHashMap<>();
        params.put("keyWithEmptyList", Arrays.asList());
        params.add("validKey", "validValue");
        GenericType<String> responseType = new GenericType<String>() {};

        when(webTarget.queryParam(anyString(), any())).thenReturn(webTarget);
        when(requestBuilder.get(responseType)).thenReturn("success");

        // When
        networkClient.get(url, params, responseType);

        // Then
        verify(webTarget).queryParam("validKey", "validValue");
        verify(webTarget, never()).queryParam(eq("keyWithEmptyList"), any());
    }

    @Test
    void get_shouldRetryOnNotAuthorizedException() {
        // Given
        String url = "http://test.com/api/resource";
        GenericType<String> responseType = new GenericType<String>() {};
        Response mockResponse = mock(Response.class);
        when(mockResponse.getStatus()).thenReturn(401);
        when(mockResponse.getStatusInfo()).thenReturn(Response.Status.UNAUTHORIZED);
        when(mockResponse.getEntity()).thenReturn("Unauthorized");

        NotAuthorizedException exception = new NotAuthorizedException("Unauthorized", mockResponse);

        when(webTarget.getUri()).thenReturn(URI.create(url));
        when(requestBuilder.get(responseType))
                .thenThrow(exception)
                .thenReturn("success");

        // When
        String result = networkClient.get(url, null, responseType);

        // Then
        assertThat(result).isEqualTo("success");
        verify(requestBuilder, times(2)).get(responseType);
    }

    @Test
    void get_shouldRetryOnServerErrorException() {
        // Given
        String url = "http://test.com/api/resource";
        GenericType<String> responseType = new GenericType<String>() {};
        Response mockResponse = mock(Response.class);
        when(mockResponse.getStatus()).thenReturn(500);
        when(mockResponse.getStatusInfo()).thenReturn(Response.Status.INTERNAL_SERVER_ERROR);
        when(mockResponse.getEntity()).thenReturn("Server Error");

        ServerErrorException exception = new ServerErrorException("Server Error", mockResponse);

        when(webTarget.getUri()).thenReturn(URI.create(url));
        when(requestBuilder.get(responseType))
                .thenThrow(exception)
                .thenReturn("success");

        // When
        String result = networkClient.get(url, null, responseType);

        // Then
        assertThat(result).isEqualTo("success");
        verify(requestBuilder, times(2)).get(responseType);
    }

    @Test
    void get_shouldRetryOnNotFoundException() {
        // Given
        String url = "http://test.com/api/resource";
        GenericType<String> responseType = new GenericType<String>() {};
        Response mockResponse = mock(Response.class);
        when(mockResponse.getStatus()).thenReturn(404);
        when(mockResponse.getStatusInfo()).thenReturn(Response.Status.NOT_FOUND);
        when(mockResponse.getEntity()).thenReturn("Not Found");
        when(mockResponse.getStatusInfo()).thenReturn(Response.Status.NOT_FOUND);
        when(mockResponse.getEntity()).thenReturn("Not Found");

        NotFoundException exception = new NotFoundException("Not Found", mockResponse);

        when(webTarget.getUri()).thenReturn(URI.create(url));
        when(requestBuilder.get(responseType))
                .thenThrow(exception)
                .thenReturn("success");

        // When
        String result = networkClient.get(url, null, responseType);

        // Then
        assertThat(result).isEqualTo("success");
        verify(requestBuilder, times(2)).get(responseType);
    }

    @Test
    void get_shouldThrowWebApplicationException_whenRetriesExhausted() {
        // Given
        String url = "http://test.com/api/resource";
        GenericType<String> responseType = new GenericType<String>() {};
        Response mockResponse = mock(Response.class);
        when(mockResponse.getStatus()).thenReturn(401);
        when(mockResponse.getStatusInfo()).thenReturn(Response.Status.UNAUTHORIZED);
        when(mockResponse.getEntity()).thenReturn("Unauthorized");

        NotAuthorizedException exception = new NotAuthorizedException("Unauthorized", mockResponse);

        when(webTarget.getUri()).thenReturn(URI.create(url));
        when(requestBuilder.get(responseType)).thenThrow(exception);

        // When/Then
        assertThatThrownBy(() -> networkClient.get(url, null, responseType))
                .isInstanceOf(WebApplicationException.class)
                .hasMessageContaining("Error calling " + url + " after 2 retries")
                .hasCause(exception);

        verify(requestBuilder, times(2)).get(responseType);
    }

    @Test
    void get_shouldReturnNull_whenNonRetryableWebApplicationExceptionOccurs() {
        // Given
        String url = "http://test.com/api/resource";
        GenericType<String> responseType = new GenericType<String>() {};
        Response mockResponse = mock(Response.class);
        when(mockResponse.getEntity()).thenReturn("Bad Request");

        WebApplicationException exception = new WebApplicationException("Bad Request", mockResponse);

        when(webTarget.getUri()).thenReturn(URI.create(url));
        when(requestBuilder.get(responseType)).thenThrow(exception);

        // When
        String result = networkClient.get(url, null, responseType);

        // Then
        assertThat(result).isNull();
        verify(requestBuilder, times(1)).get(responseType);
    }

    @Test
    void get_shouldRethrowException_whenCriticalErrorOccurs() {
        // Given
        String url = "http://test.com/api/resource";
        GenericType<String> responseType = new GenericType<String>() {};

        RuntimeException exception = new RuntimeException("Critical error");

        when(webTarget.getUri()).thenReturn(URI.create(url));
        when(requestBuilder.get(responseType)).thenThrow(exception);

        // When/Then
        assertThatThrownBy(() -> networkClient.get(url, null, responseType))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Critical error");

        verify(requestBuilder, times(1)).get(responseType);
    }

    @Test
    void get_shouldUseTokenFromAuthClient() {
        // Given
        String url = "http://test.com/api/resource";
        GenericType<String> responseType = new GenericType<String>() {};

        when(requestBuilder.get(responseType)).thenReturn("success");

        // When
        networkClient.get(url, null, responseType);

        // Then
        ArgumentCaptor<String> headerCaptor = ArgumentCaptor.forClass(String.class);
        verify(requestBuilder).header(eq("Authorization"), headerCaptor.capture());
        assertThat(headerCaptor.getValue()).isEqualTo("Bearer test-access-token");
    }

    @Test
    void get_shouldSetAcceptHeaderToApplicationJson() {
        // Given
        String url = "http://test.com/api/resource";
        GenericType<String> responseType = new GenericType<String>() {};

        when(requestBuilder.get(responseType)).thenReturn("success");

        // When
        networkClient.get(url, null, responseType);

        // Then
        verify(requestBuilder).accept(APPLICATION_JSON);
    }

    @Test
    void get_shouldHandleMultipleValuesForSameParameter() {
        // Given
        String url = "http://test.com/api/resource";
        MultivaluedMap<String, String> params = new MultivaluedHashMap<>();
        params.addAll("tags", "tag1", "tag2", "tag3");
        GenericType<String> responseType = new GenericType<String>() {};

        when(webTarget.queryParam(anyString(), any())).thenReturn(webTarget);
        when(requestBuilder.get(responseType)).thenReturn("success");

        // When
        networkClient.get(url, params, responseType);

        // Then
        verify(webTarget).queryParam("tags", "tag1");
        verify(webTarget).queryParam("tags", "tag2");
        verify(webTarget).queryParam("tags", "tag3");
    }

    @Test
    void get_shouldCreateWebTargetWithCorrectUrl() {
        // Given
        String url = "http://api.example.com/v1/resources";
        GenericType<String> responseType = new GenericType<String>() {};

        when(requestBuilder.get(responseType)).thenReturn("success");

        // When
        networkClient.get(url, null, responseType);

        // Then
        verify(client).target(url);
    }

    @Test
    void get_shouldRetryExactlyTwice_whenRetryableErrorsPersist() {
        // Given
        String url = "http://test.com/api/resource";
        GenericType<String> responseType = new GenericType<String>() {};
        Response mockResponse = mock(Response.class);
        when(mockResponse.getStatus()).thenReturn(404);
        when(mockResponse.getStatusInfo()).thenReturn(Response.Status.NOT_FOUND);
        when(mockResponse.getEntity()).thenReturn("Error");

        NotFoundException exception = new NotFoundException("Not Found", mockResponse);

        when(webTarget.getUri()).thenReturn(URI.create(url));
        when(requestBuilder.get(responseType)).thenThrow(exception);

        // When/Then
        assertThatThrownBy(() -> networkClient.get(url, null, responseType))
                .isInstanceOf(WebApplicationException.class);

        // Verify exactly 2 attempts (RETRY_LIMIT = 2)
        verify(requestBuilder, times(2)).get(responseType);
    }

    @Test
    void get_shouldHandleComplexQueryParameters() {
        // Given
        String url = "http://test.com/api/resource";
        MultivaluedMap<String, Object> params = new MultivaluedHashMap<>();
        params.add("stringParam", "value");
        params.add("intParam", 123);
        params.add("boolParam", true);
        GenericType<String> responseType = new GenericType<String>() {};

        when(webTarget.queryParam(anyString(), any())).thenReturn(webTarget);
        when(requestBuilder.get(responseType)).thenReturn("success");

        // When
        networkClient.get(url, params, responseType);

        // Then
        verify(webTarget).queryParam("stringParam", "value");
        verify(webTarget).queryParam("intParam", 123);
        verify(webTarget).queryParam("boolParam", true);
    }

    // Helper method
    private Token createMockToken() {
        return Token.builder()
                .accessToken("test-access-token")
                .tokenType("Bearer")
                .build();
    }
}

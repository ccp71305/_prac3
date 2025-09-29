package com.inttra.mercury.booking.bridge.networkservices;

import com.inttra.mercury.booking.bridge.config.BookingBridgeConfig;
import com.inttra.mercury.booking.bridge.exceptions.InternalException;
import com.inttra.mercury.booking.bridge.networkservices.NetworkServiceClient;
import com.inttra.mercury.booking.bridge.networkservices.auth.AuthClient;
import com.inttra.mercury.booking.bridge.networkservices.auth.Token;
import com.inttra.mercury.booking.bridge.networkservices.exception.NetworkServicesException;
import jakarta.ws.rs.NotAuthorizedException;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.ProcessingException;
import jakarta.ws.rs.ServerErrorException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.Invocation;
import jakarta.ws.rs.client.WebTarget;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MultivaluedHashMap;
import jakarta.ws.rs.core.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.net.SocketTimeoutException;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
public class NetworkServiceClientTest {

    @Mock
    WebTarget webTarget;
    @Mock
    Invocation.Builder request;
    @Mock
    Token token;
    @Mock
    private Client client;
    @Mock
    private AuthClient authClient;
    @Mock
    BookingBridgeConfig config;
    private NetworkServiceClient networkServiceClient;

    @BeforeEach
    public void setUp() {
        networkServiceClient = new NetworkServiceClient(client, authClient,config);
    }

    @Test
    public void failedGetInternal() throws URISyntaxException {
        String url = "http://api.com/api";
        GenericType<String> genericType = new GenericType<String>() {
        };
        doReturn(true).when(authClient).newToken();
        doReturn(token).when(authClient).getToken();
        doThrow(new WebApplicationException()).when(request).get(genericType);
        doReturn(webTarget).when(client).target(anyString());
        doReturn(new URI("http://loalhost:8080/something")).when(webTarget).getUri();
        doReturn(request).when(webTarget).request();
        doReturn(request).when(request).header(anyString(), anyString());
        doReturn(request).when(request).accept(anyString());
        doReturn("token_type").when(token).getTokenType();
        doReturn("access_token").when(token).getAccessToken();
        assertThrows(WebApplicationException.class, () -> networkServiceClient.get(url, null, genericType));
        verify(authClient, times(1)).newToken();

        doThrow(new ProcessingException("Test Exception Message", new SocketTimeoutException())).when(request).get(genericType);
        assertThrows(NetworkServicesException.class, () -> networkServiceClient.get(url, null, genericType));

        doThrow(new NotAuthorizedException("Test Exception Message", new RuntimeException())).when(request).get(genericType);
        assertThrows(NetworkServicesException.class, () -> networkServiceClient.get(url, null, genericType));

        doThrow(new ServerErrorException(Response.Status.BAD_GATEWAY)).when(request).get(genericType);
        assertThrows(NetworkServicesException.class, () -> networkServiceClient.get(url, null, genericType));

        doThrow(new NotFoundException("url", new RuntimeException())).when(request).get(genericType);
        assertThat(networkServiceClient.get(url, null, genericType)).isNotNull().isEmpty();

        doThrow(new WebApplicationException("test exception", new RuntimeException())).when(request).get(genericType);
        assertThrows(WebApplicationException.class, () -> networkServiceClient.get(url, null, genericType));
    }

    @Test
    public void failedPostInternal() throws URISyntaxException {
        String url = "http://api.com/api";
        GenericType<String> genericType = new GenericType<String>() {
        };
        doReturn(true).when(authClient).newToken();
        doReturn(token).when(authClient).getToken();
        doThrow(new WebApplicationException()).when(request).post(any(), eq(genericType));
        doReturn(webTarget).when(client).target(anyString());
        doReturn(new URI("http://loalhost:8080/something")).when(webTarget).getUri();
        doReturn(request).when(webTarget).request();
        doReturn(request).when(request).header(anyString(), anyString());
        doReturn(request).when(request).accept(anyString());
        doReturn("token_type").when(token).getTokenType();
        doReturn("access_token").when(token).getAccessToken();
        assertThrows(WebApplicationException.class, () -> networkServiceClient.post(url, null, genericType));
        verify(authClient, times(1)).newToken();

        doThrow(new ProcessingException("Test Exception Message", new SocketTimeoutException())).when(request).post(any(), eq(genericType));
        assertThrows(InternalException.class, () -> networkServiceClient.post(url, null, genericType));

        doThrow(new NotAuthorizedException("Test Exception Message", new RuntimeException())).when(request).post(any(), eq(genericType));
        assertThrows(InternalException.class, () -> networkServiceClient.post(url, null, genericType));

        doThrow(new ServerErrorException(Response.Status.BAD_GATEWAY)).when(request).post(any(), eq(genericType));
        assertThrows(InternalException.class, () -> networkServiceClient.post(url, null, genericType));

        doThrow(new NotFoundException("url", new RuntimeException())).when(request).post(any(), eq(genericType));
        assertThrows(InternalException.class, () -> networkServiceClient.post(url, null, genericType));

        doThrow(new WebApplicationException("test exception", new RuntimeException())).when(request).post(any(), eq(genericType));
        assertThrows(WebApplicationException.class, () -> networkServiceClient.post(url, null, genericType));
    }

    @Test
    public void successfullGetInternal() throws URISyntaxException {
        String url = "http://api.com/api";
        GenericType<String> genericType = new GenericType<String>() {
        };
        doReturn(true).when(authClient).newToken();
        doReturn(token).when(authClient).getToken();
        doReturn("Sample Response").when(request).get(genericType);
        doReturn(webTarget).when(client).target(anyString());
        lenient().doReturn(new URI("http://loalhost:8080/something")).when(webTarget).getUri();
        doReturn(request).when(webTarget).request();
        doReturn(request).when(request).header(anyString(), anyString());
        doReturn(request).when(request).accept(anyString());
        doReturn("token_type").when(token).getTokenType();
        doReturn("access_token").when(token).getAccessToken();
        assertThat(networkServiceClient.get(url, null, genericType)).isNotNull().isEqualTo(Optional.of("Sample Response"));
        verify(authClient, times(1)).newToken();

        MultivaluedHashMap<String, Object> params = new MultivaluedHashMap<>(1);
        params.putSingle("participantId", 123);
        doReturn(webTarget).when(webTarget).queryParam(any(), any());
        assertThat(networkServiceClient.get(url, params, genericType)).isNotNull().isEqualTo(Optional.of("Sample Response"));

        params.put("test", List.of(1,2,3));
        assertThat(networkServiceClient.get(url, params, genericType)).isNotNull().isEqualTo(Optional.of("Sample Response"));

        assertThat(networkServiceClient.get("url", params, String.class)).isNotNull().isEqualTo(Optional.empty());
    }

    @Test
    public void successfulPostInternal() throws URISyntaxException {
        String url = "http://api.com/api";
        GenericType<String> genericType = new GenericType<String>() {
        };
        doReturn(true).when(authClient).newToken();
        doReturn(token).when(authClient).getToken();
        lenient().doReturn("Post Response").when(request).post(any(), eq(genericType));
        doReturn(webTarget).when(client).target(anyString());
        doReturn(request).when(webTarget).request();
        doReturn(request).when(request).header(anyString(), anyString());
        doReturn(request).when(request).accept(anyString());
        doReturn("token_type").when(token).getTokenType();
        doReturn("access_token").when(token).getAccessToken();
        assertThat(networkServiceClient.post(url, null, genericType)).isNotNull();

    }


    @Test
    public void successfulPutInternal() throws URISyntaxException {
        String url = "http://api.com/api";
        GenericType<String> genericType = new GenericType<String>() {
        };
        doReturn(true).when(authClient).newToken();
        doReturn(token).when(authClient).getToken();
        lenient().doReturn("Put Response").when(request).put(any(), eq(genericType));
        doReturn(webTarget).when(client).target(anyString());
        doReturn(request).when(webTarget).request();
        doReturn(request).when(request).header(anyString(), anyString());
        doReturn(request).when(request).accept(anyString());
        doReturn("token_type").when(token).getTokenType();
        doReturn("access_token").when(token).getAccessToken();
        assertThat(networkServiceClient.put(url, null, genericType)).isNotNull();

    }


    @Test
    public void failedPutInternal() throws URISyntaxException {
        String url = "http://api.com/api";
        GenericType<String> genericType = new GenericType<String>() {
        };
        doReturn(true).when(authClient).newToken();
        doReturn(token).when(authClient).getToken();
        doThrow(new WebApplicationException()).when(request).put(any(), eq(genericType));
        doReturn(webTarget).when(client).target(anyString());
        doReturn(new URI("http://loalhost:8080/something")).when(webTarget).getUri();
        doReturn(request).when(webTarget).request();
        doReturn(request).when(request).header(anyString(), anyString());
        doReturn(request).when(request).accept(anyString());
        doReturn("token_type").when(token).getTokenType();
        doReturn("access_token").when(token).getAccessToken();
        assertThrows(WebApplicationException.class, () -> networkServiceClient.put(url, null, genericType));
        verify(authClient, times(1)).newToken();

        doThrow(new ProcessingException("Test Exception Message", new SocketTimeoutException())).when(request).put(any(), eq(genericType));
        assertThrows(ProcessingException.class, () -> networkServiceClient.put(url, null, genericType));

        doThrow(new NotAuthorizedException("Test Exception Message", new RuntimeException())).when(request).put(any(), eq(genericType));
        assertThrows(WebApplicationException.class, () -> networkServiceClient.put(url, null, genericType));

        doThrow(new ServerErrorException(Response.Status.BAD_GATEWAY)).when(request).put(any(), eq(genericType));
        assertThrows(ServerErrorException.class, () -> networkServiceClient.put(url, null, genericType));

        doThrow(new WebApplicationException("test exception", new RuntimeException())).when(request).put(any(), eq(genericType));
        assertThrows(WebApplicationException.class, () -> networkServiceClient.put(url, null, genericType));
    }
}
package com.inttra.mercury.visibility.inbound.networkservices;

import com.inttra.mercury.visibility.common.networkservices.auth.Token;
import com.inttra.mercury.visibility.common.networkservices.exception.NetworkServicesException;
import com.inttra.mercury.visibility.common.networkservices.subscription.model.Subscription;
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
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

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

@ExtendWith(MockitoExtension.class)
class NetworkServicesUserClientTest {

    @Mock
    WebTarget webTarget;
    @Mock
    Invocation.Builder request;
    @Mock
    Token token;
    @Mock
    private Client client;

    private NetworkServicesUserClient networkServiceClient;

    @BeforeEach
    public void setUp() {
        networkServiceClient = new NetworkServicesUserClient(client);
    }

    @Test
    public void testPost() throws URISyntaxException {
        String url = "http://api.com/api";
        GenericType<String> genericType = new GenericType<String>() {
        };

        doReturn(webTarget).when(client).target(anyString());
        doReturn(new URI("http://loalhost:8080/something")).when(webTarget).getUri();
        doReturn(request).when(webTarget).request();
        doReturn(request).when(request).header(anyString(), anyString());
        doReturn(request).when(request).accept(anyString());

        //Failure Cases
        doThrow(new ProcessingException("error")).when(request).post(any(Entity.class), any(GenericType.class));
        assertThrows(NetworkServicesException.class, () -> networkServiceClient.post(url, "some Payload", "123", genericType));

        doThrow(new ProcessingException("error")).when(request).post(any(Entity.class), eq(Subscription.class));
        assertThrows(NetworkServicesException.class, () -> networkServiceClient.post(url, "some Payload", "123", Subscription.class));

        doThrow(new ServerErrorException(Response.Status.BAD_GATEWAY)).when(request).post(any(Entity.class), any(GenericType.class));
        assertThrows(NetworkServicesException.class, () -> networkServiceClient.post(url, "some Payload", "123", genericType));

        doThrow(new ServerErrorException(Response.Status.BAD_GATEWAY)).when(request).post(any(Entity.class), eq(Subscription.class));
        assertThrows(NetworkServicesException.class, () -> networkServiceClient.post(url, "some Payload", "123", Subscription.class));

        //Success Cases
        Subscription subscription = Subscription.builder().build();
        doReturn(subscription).when(request).post(any(Entity.class), any(GenericType.class));
        assertThat(networkServiceClient.post(url, null, "123", new GenericType<Subscription>() {
        })).isNotNull().isSameAs(subscription);

        doReturn(subscription).when(request).post(any(Entity.class), eq(Subscription.class));
        assertThat(networkServiceClient.post(url, null, "123", Subscription.class)).isNotNull().isSameAs(subscription);
    }

    @Test
    public void testGet() throws URISyntaxException {
        String url = "http://api.com/api";
        GenericType<String> genericType = new GenericType<String>() {
        };

        doReturn(webTarget).when(client).target(anyString());
        doReturn(new URI("http://loalhost:8080/something")).when(webTarget).getUri();
        doReturn(request).when(webTarget).request();
        doReturn(request).when(request).header(anyString(), anyString());
        doReturn(request).when(request).accept(anyString());
        doReturn(webTarget).when(webTarget).queryParam(anyString(), any());
        MultivaluedMap params = new MultivaluedHashMap();
        params.put("key", List.of("value"));
        params.put("key2", List.of("value2", "value3"));

        //Failure Cases
        doThrow(new ProcessingException("error")).when(request).get(any(GenericType.class));
        assertThrows(NetworkServicesException.class, () -> networkServiceClient.get(url, params, "123", genericType));

        doThrow(new ProcessingException("error")).when(request).get(eq(Subscription.class));
        assertThrows(NetworkServicesException.class, () -> networkServiceClient.get(url, params, "123", Subscription.class));

        doThrow(new ServerErrorException(Response.Status.BAD_GATEWAY)).when(request).get(any(GenericType.class));
        assertThrows(NetworkServicesException.class, () -> networkServiceClient.get(url, null, "123", genericType));

        doThrow(new ServerErrorException(Response.Status.BAD_GATEWAY)).when(request).get(eq(Subscription.class));
        assertThrows(NetworkServicesException.class, () -> networkServiceClient.get(url, null, "123", Subscription.class));

        //Success Cases
        Subscription subscription = Subscription.builder().build();
        doReturn(subscription).when(request).get(any(GenericType.class));
        assertThat(networkServiceClient.get(url, null, "123", new GenericType<Subscription>() {
        })).isNotNull().isEqualTo(Optional.ofNullable(subscription));

        doReturn(subscription).when(request).get(eq(Subscription.class));
        assertThat(networkServiceClient.get(url, null, "123", Subscription.class)).isNotNull().isEqualTo(Optional.ofNullable(subscription));
    }

    @Test
    public void testPut() throws URISyntaxException {
        String url = "http://api.com/api";
        GenericType<String> genericType = new GenericType<String>() {
        };

        doReturn(webTarget).when(client).target(anyString());
        //doReturn(new URI("http://loalhost:8080/something")).when(webTarget).getUri();
        doReturn(request).when(webTarget).request();
        doReturn(request).when(request).header(anyString(), anyString());
        doReturn(request).when(request).accept(anyString());

        //Success Cases
        Subscription subscription = Subscription.builder().build();
        doReturn(subscription).when(request).put(any(Entity.class), any(GenericType.class));
        assertThat(networkServiceClient.put(url, null, "123", new GenericType<Subscription>() {
        })).isNotNull().isEqualTo(subscription);

        doReturn(subscription).when(request).put(any(Entity.class), eq(Subscription.class));
        assertThat(networkServiceClient.put(url, null, "123", Subscription.class)).isNotNull().isEqualTo(subscription);
    }
}
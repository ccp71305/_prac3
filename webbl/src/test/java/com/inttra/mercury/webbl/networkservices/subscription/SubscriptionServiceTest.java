package com.inttra.mercury.webbl.networkservices.subscription;


import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.networkservices.subscription.model.Subscription;
import com.inttra.mercury.webbl.externalwrapper.exception.RecoverableException;
import com.inttra.mercury.webbl.networkservices.NetworkServiceClient;
import com.inttra.mercury.webbl.networkservices.NetworkServicesException;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MultivaluedHashMap;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class SubscriptionServiceTest {

    private NetworkServiceClient client;
    private ServiceDefinition serviceDefinition;
    private SubscriptionService service;

    @BeforeEach
    void setUp() {
        client = mock(NetworkServiceClient.class);
        serviceDefinition = mock(ServiceDefinition.class);
        when(serviceDefinition.getUri()).thenReturn("http://subscription");
        service = new SubscriptionService(serviceDefinition, client);
    }

    @Test
    void getSubscriptionList_returnsList_whenPresent() {
        Subscription sub = mock(Subscription.class);
        when(client.get(eq("http://subscription/webBL/COMP1"), any(MultivaluedHashMap.class), any(GenericType.class)))
                .thenReturn(Optional.of(List.of(sub)));

        List<Subscription> result = service.getSubscriptionList("COMP1");

        assertThat(result).containsExactly(sub);
    }

    @Test
    void getSubscriptionList_returnsEmpty_whenNotPresent() {
        when(client.get(anyString(), any(MultivaluedHashMap.class), any(GenericType.class)))
                .thenReturn(Optional.empty());

        List<Subscription> result = service.getSubscriptionList("UNKNOWN");

        assertThat(result).isEmpty();
    }

    @Test
    void getFTPIdSubscriptions_returnsList_whenPresent() {
        Subscription sub = mock(Subscription.class);
        when(client.get(eq("http://subscription/webBL/ftpid/FTP1"), any(MultivaluedHashMap.class), any(GenericType.class)))
                .thenReturn(Optional.of(List.of(sub)));

        List<Subscription> result = service.getFTPIdSubscriptions("FTP1");

        assertThat(result).containsExactly(sub);
    }

    @Test
    void getFTPIdSubscriptions_returnsEmpty_whenNotPresent() {
        when(client.get(anyString(), any(MultivaluedHashMap.class), any(GenericType.class)))
                .thenReturn(Optional.empty());

        List<Subscription> result = service.getFTPIdSubscriptions("UNKNOWN");

        assertThat(result).isEmpty();
    }

    @Test
    void getSubscriptionsByHashKeys_returnsSet_whenPresent() {
        Subscription sub1 = mock(Subscription.class);
        Subscription sub2 = mock(Subscription.class);

        when(client.get(eq("http://subscription/subscription/hash1"), any(MultivaluedHashMap.class), any(GenericType.class)))
                .thenReturn(Optional.of(sub1));
        when(client.get(eq("http://subscription/subscription/hash2"), any(MultivaluedHashMap.class), any(GenericType.class)))
                .thenReturn(Optional.of(sub2));

        Set<Subscription> result = service.getSubscriptionsByHashKeys(List.of("hash1", "hash2"));

        assertThat(result).containsExactlyInAnyOrder(sub1, sub2);
    }

    @Test
    void getSubscriptionsByHashKeys_returnsEmptySet_whenNoKeys() {
        Set<Subscription> result = service.getSubscriptionsByHashKeys(Collections.emptyList());
        assertThat(result).isNull();
    }

    @Test
    void getSubscriptionsByHashKeys_throwsRecoverableException_whenRecoverableExceptionOccurs() {
        when(client.get(eq("http://subscription/subscription/hash1"), any(MultivaluedHashMap.class), any(GenericType.class)))
                .thenThrow(new RecoverableException("recoverable", new Throwable()));

        assertThatThrownBy(() -> service.getSubscriptionsByHashKeys(List.of("hash1")))
                .isInstanceOf(NetworkServicesException.class)
                .hasMessageContaining("recoverable");
    }

    @Test
    void getSubscriptionsByHashKeys_throwsNetworkServicesException_whenOtherExceptionOccurs() {
        when(client.get(eq("http://subscription/subscription/hash1"), any(MultivaluedHashMap.class), any(GenericType.class)))
                .thenThrow(new RuntimeException("other"));

        assertThatThrownBy(() -> service.getSubscriptionsByHashKeys(List.of("hash1")))
                .isInstanceOf(NetworkServicesException.class)
                .hasCauseInstanceOf(RuntimeException.class);
    }
}
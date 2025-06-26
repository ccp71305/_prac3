package com.inttra.mercury.sefeed.outprocessor.service;


import com.inttra.mercury.common.messaging.RecoverableException;
import com.inttra.mercury.common.networkservices.NetworkServiceClient;
import com.inttra.mercury.common.networkservices.NetworkServicesException;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.common.Subscription.Subscription;
import jakarta.ws.rs.core.GenericType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;


class SubscriptionServiceTest {

    private NetworkServiceClient client;
    private ServiceDefinition serviceDefinition;
    private SubscriptionService subscriptionService;

    @BeforeEach
    void setUp() {
        client = mock(NetworkServiceClient.class);
        serviceDefinition = mock(ServiceDefinition.class);
        when(serviceDefinition.getUri()).thenReturn("http://test");
        subscriptionService = new SubscriptionService(serviceDefinition, client);
    }

    @Test
    void testGetSubscriptionListReturnsSubscriptions() {
        List<Subscription> expected = Arrays.asList(mock(Subscription.class));
        when(client.get(anyString(), any(), ArgumentMatchers.<GenericType<List<Subscription>>>any()))
                .thenReturn(Optional.of(expected));
        List<Subscription> result = subscriptionService.getSubscriptionList(123);
        assertEquals(expected, result);
    }

    @Test
    void testGetSubscriptionListReturnsEmptyList() {
        when(client.get(anyString(), any(), ArgumentMatchers.<GenericType<List<Subscription>>>any()))
                .thenReturn(Optional.empty());
        List<Subscription> result = subscriptionService.getSubscriptionList(123);
        assertTrue(result.isEmpty());
    }

    @Test
    void testGetSubscriptionsByHashKeysReturnsSet() {
        Subscription sub = mock(Subscription.class);
        when(client.get(contains("/subscription/"), any(), ArgumentMatchers.<GenericType<Subscription>>any()))
                .thenReturn(Optional.of(sub));
        List<String> hashKeys = Arrays.asList("key1", "key2");
        Set<Subscription> result = subscriptionService.getSubscriptionsByHashKeys(hashKeys);
        assertEquals(1, result.size());
        assertTrue(result.contains(sub));
    }

    @Test
    void testGetSubscriptionsByHashKeysEmptyInput() {
        Set<Subscription> result = subscriptionService.getSubscriptionsByHashKeys(Collections.emptyList());
        assertNull(result);
    }

    @Test
    void testGetSubscriptionsByHashKeysRecoverableException() {
        List<String> hashKeys = Collections.singletonList("key1");
        when(client.get(anyString(), any(), ArgumentMatchers.<GenericType<Subscription>>any()))
                .thenThrow(new RuntimeException(new RecoverableException(new Throwable("recoverable"))));
        assertThrows(RecoverableException.class, () -> subscriptionService.getSubscriptionsByHashKeys(hashKeys));
    }

    @Test
    void testGetSubscriptionsByHashKeysNetworkServicesException() {
        List<String> hashKeys = Collections.singletonList("key1");
        when(client.get(anyString(), any(), ArgumentMatchers.<GenericType<Subscription>>any()))
                .thenThrow(new RuntimeException("other"));
        assertThrows(NetworkServicesException.class, () -> subscriptionService.getSubscriptionsByHashKeys(hashKeys));
    }
}
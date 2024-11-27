package com.inttra.mercury.visibility.common.networkservices.subscription;

import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.visibility.common.networkservices.NetworkServiceClient;
import com.inttra.mercury.visibility.common.networkservices.participant.model.ModuleType;
import com.inttra.mercury.visibility.common.networkservices.subscription.model.Subscription;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.GenericType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class SubscriptionServiceImplTest {
    @Mock
    private NetworkServiceClient client;
    private final String module = ModuleType.ContainerEvent.name();
    private ServiceDefinition serviceDefinition;
    private SubscriptionServiceImpl subscriptionService;

    @BeforeEach
    public void setup() {
        serviceDefinition = new ServiceDefinition();
        serviceDefinition.setUri("subscription");
        serviceDefinition.setName("subscription");
        subscriptionService = new SubscriptionServiceImpl(serviceDefinition, client);
    }

    @Test
    public void nullInttraCompanyId() {
        String inttraCompanyId = null;
        String url = serviceDefinition.getUri() + "/" + module;
        List<Subscription> subscriptions = List.of(new Subscription());
        Optional<List<Subscription>> optSubscriptions = Optional.of(subscriptions);
        when(client.get(eq(url), eq(null), (GenericType<List<Subscription>>)any())).thenReturn(optSubscriptions);
        assertEquals(subscriptions, subscriptionService.getSubscriptionsByCompanyId(inttraCompanyId));
    }

    @Test
    public void noResultsForInttraCompanyId() {
        String inttraCompanyId = "10";
        String url = serviceDefinition.getUri() + "/" + module + "/" + inttraCompanyId;
        Optional<List<Subscription>> optSubscriptions = Optional.empty();
        when(client.get(eq(url), eq(null), (GenericType<List<Subscription>>)any())).thenReturn(optSubscriptions);
        assertEquals(0, subscriptionService.getSubscriptionsByCompanyId(inttraCompanyId).size());
    }

    @Test
    public void validResultsForInttraCompanyId() {
        String inttraCompanyId = "10";
        String url = serviceDefinition.getUri() + "/" + module + "/" + inttraCompanyId;
        List<Subscription> subscriptions = List.of(new Subscription());
        Optional<List<Subscription>> optSubscriptions = Optional.of(subscriptions);
        when(client.get(eq(url), eq(null), (GenericType<List<Subscription>>)any())).thenReturn(optSubscriptions);
        assertEquals(subscriptions, subscriptionService.getSubscriptionsByCompanyId(inttraCompanyId));
    }

    @Test
    public void getAll() {
        String url = serviceDefinition.getUri() + "/" + module;
        List<Subscription> subscriptions = List.of(new Subscription());
        Optional<List<Subscription>> optSubscriptions = Optional.of(subscriptions);
        when(client.get(eq(url), eq(null), (GenericType<List<Subscription>>)any())).thenReturn(optSubscriptions);
        assertEquals(subscriptions, subscriptionService.getSubscriptions());
    }

    @Test
    public void getByIdWithNullValue() {
        String hashKey = null;
        assertNull(subscriptionService.findByHashKey(hashKey));
    }

    @Test
    public void getByIdWithError() {
        String hashKey = "id";
        String url = serviceDefinition.getUri() + "/subscription/" + hashKey;
        when(client.get(url, null, Subscription.class)).thenThrow(new WebApplicationException("mocked error"));
        assertThrows(WebApplicationException.class, ()->subscriptionService.findByHashKey(hashKey));
    }

    @Test
    public void getByIdNoResults() {
        String hashKey = "id";
        String url = serviceDefinition.getUri() + "/subscription/" + hashKey;
        Optional<Subscription> optSubscription = Optional.empty();
        when(client.get(url, null, Subscription.class)).thenReturn(optSubscription);
        assertNull(subscriptionService.findByHashKey(hashKey));
    }

    @Test
    public void getByIdValidResults() {
        String hashKey = "id";
        String url = serviceDefinition.getUri() + "/subscription/" + hashKey;
        Subscription subscription = new Subscription();
        Optional<Subscription> optSubscription = Optional.of(subscription);
        when(client.get(url, null, Subscription.class)).thenReturn(optSubscription);
        assertEquals(subscription, subscriptionService.findByHashKey(hashKey));
    }

    @Test
    public void getByEdiId() {
        String ediId = "10";
        String url = serviceDefinition.getUri() + "/" + module + "/ediid/" + ediId;
        System.out.println(url);
        List<Subscription> subscriptions = List.of(new Subscription());
        Optional<List<Subscription>> optSubscriptions = Optional.of(subscriptions);
        when(client.get(eq(url), eq(null), (GenericType<List<Subscription>>)any())).thenReturn(optSubscriptions);
        assertEquals(subscriptions, subscriptionService.getSubscriptionsByEdiId(ediId));
    }
}

package com.inttra.mercury.visibility.common.networkservices.subscription;

import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.visibility.common.networkservices.NetworkServiceClient;
import com.inttra.mercury.visibility.common.networkservices.participant.model.ModuleType;
import com.inttra.mercury.visibility.common.networkservices.subscription.model.Subscription;
import mockit.Expectations;
import mockit.Mocked;
import org.junit.Before;
import org.junit.Test;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.GenericType;
import java.util.List;
import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

public class SubscriptionServiceImplTest {
    @Mocked
    private NetworkServiceClient client;

    private String module = ModuleType.ContainerEvent.name();
    private ServiceDefinition serviceDefinition;
    private SubscriptionServiceImpl subscriptionService;

    @Before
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
        new Expectations() {{
            client.get(url, null, (GenericType<List<Subscription>>)any);
            result = optSubscriptions;
        }};
        assertEquals(subscriptions, subscriptionService.getSubscriptionsByCompanyId(inttraCompanyId));
    }

    @Test
    public void noResultsForInttraCompanyId() {
        String inttraCompanyId = "10";
        String url = serviceDefinition.getUri() + "/" + module + "/" + inttraCompanyId;
        Optional<List<Subscription>> optSubscriptions = Optional.empty();
        new Expectations() {{
            client.get(url, null, (GenericType<List<Subscription>>)any);
            result = optSubscriptions;
        }};
        assertEquals(0, subscriptionService.getSubscriptionsByCompanyId(inttraCompanyId).size());
    }

    @Test
    public void validResultsForInttraCompanyId() {
        String inttraCompanyId = "10";
        String url = serviceDefinition.getUri() + "/" + module + "/" + inttraCompanyId;
        List<Subscription> subscriptions = List.of(new Subscription());
        Optional<List<Subscription>> optSubscriptions = Optional.of(subscriptions);
        new Expectations() {{
            client.get(url, null, (GenericType<List<Subscription>>)any);
            result = optSubscriptions;
        }};
        assertEquals(subscriptions, subscriptionService.getSubscriptionsByCompanyId(inttraCompanyId));
    }

    @Test
    public void getAll() {
        String inttraCompanyId = null;
        String url = serviceDefinition.getUri() + "/" + module;
        List<Subscription> subscriptions = List.of(new Subscription());
        Optional<List<Subscription>> optSubscriptions = Optional.of(subscriptions);
        new Expectations() {{
            client.get(url, null, (GenericType<List<Subscription>>)any);
            result = optSubscriptions;
        }};
        assertEquals(subscriptions, subscriptionService.getSubscriptions());
    }

    @Test
    public void getByIdWithNullValue() {
        String hashKey = null;
        assertNull(subscriptionService.findByHashKey(hashKey));
    }

    @Test(expected = WebApplicationException.class)
    public void getByIdWithError() {
        String hashKey = "id";
        String url = serviceDefinition.getUri() + "/subscription/" + hashKey;
        new Expectations() {{
            client.get(url, null, Subscription.class);
            result = new WebApplicationException("mocked error");
        }};
        subscriptionService.findByHashKey(hashKey);
    }

    @Test
    public void getByIdNoResults() {
        String hashKey = "id";
        String url = serviceDefinition.getUri() + "/subscription/" + hashKey;
        Optional<Subscription> optSubscription = Optional.empty();
        new Expectations() {{
            client.get(url, null, Subscription.class);
            result = optSubscription;
        }};
        assertNull(subscriptionService.findByHashKey(hashKey));
    }

    @Test
    public void getByIdValidResults() {
        String hashKey = "id";
        String url = serviceDefinition.getUri() + "/subscription/" + hashKey;
        Subscription subscription = new Subscription();
        Optional<Subscription> optSubscription = Optional.of(subscription);
        new Expectations() {{
            client.get(url, null, Subscription.class);
            result = optSubscription;
        }};
        assertEquals(subscription, subscriptionService.findByHashKey(hashKey));
    }

    @Test
    public void getByEdiId() {
        String ediId = "10";
        String url = serviceDefinition.getUri() + "/" + module + "/ediid/" + ediId;
        System.out.println(url);
        List<Subscription> subscriptions = List.of(new Subscription());
        Optional<List<Subscription>> optSubscriptions = Optional.of(subscriptions);
        new Expectations() {{
            client.get(url, null, (GenericType<List<Subscription>>)any);
            result = optSubscriptions;
        }};
        assertEquals(subscriptions, subscriptionService.getSubscriptionsByEdiId(ediId));
    }
}

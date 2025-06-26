package com.inttra.mercury.sefeed.outprocessor.service;

import com.inttra.mercury.common.support.Json;
import com.inttra.mercury.common.Subscription.Subscription;
import com.inttra.mercury.visibility.common.TestUtil;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEvent;
import org.apache.commons.io.IOUtils;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

@ExtendWith(MockitoExtension.class)
public class SubscriptionHelperTest {
    @Test
    public void shouldMatchSubscriptions() throws Exception {
        SubscriptionHelper subscriptionHelper = new SubscriptionHelper();
        Subscription subscription = Json.fromJsonString(loadResource("subscription_1.json"), Subscription.class);
        List<Subscription> listSubscriptions = new ArrayList<>();
        listSubscriptions.add(subscription);
        ContainerEvent containerEvent = TestUtil.loadContainerEventFromFile("container_1.json");

        List<Subscription> lst = subscriptionHelper.filterSubscriptions(containerEvent, listSubscriptions);
        assertEquals(1, lst.size());
    }

    @Test
    public void shouldMatchMultipleSubscriptions() throws Exception {
        SubscriptionHelper subscriptionHelper = new SubscriptionHelper();
        Subscription subscription = Json.fromJsonString(loadResource("subscription_1.json"), Subscription.class);
        List<Subscription> listSubscriptions = new ArrayList<>();
        Subscription subscription1 = Json.fromJsonString(loadResource("subscription_2.json"), Subscription.class);
        listSubscriptions.add(subscription);
        listSubscriptions.add(subscription1);
        ContainerEvent containerEvent = TestUtil.loadContainerEventFromFile("container_1.json");

        List<Subscription> lst = subscriptionHelper.filterSubscriptions(containerEvent, listSubscriptions);
        assertEquals(lst.size(), 2);
    }

    @Test
    public void shouldNotMatchSubscriptions() throws Exception {
        SubscriptionHelper subscriptionHelper = new SubscriptionHelper();
        Subscription subscription = Json.fromJsonString(loadResource("subscription_1.json"), Subscription.class);
        List<Subscription> listSubscriptions = new ArrayList<>();
        listSubscriptions.add(subscription);
        ContainerEvent containerEvent = TestUtil.loadContainerEventFromFile("container_2.json");

        List<Subscription> lst = subscriptionHelper.filterSubscriptions(containerEvent, listSubscriptions);
        assertEquals(lst.size(), 0);
    }

    private static String loadResource(String resourceName) {
        String value;
        try (InputStream inputStream = SubscriptionHelperTest.class.getClassLoader().getResourceAsStream(resourceName)) {
            value = (inputStream == null) ? null : IOUtils.toString(inputStream, StandardCharsets.UTF_8);
        } catch (IOException e) {
            value = null;
        }
        return value;
    }
}
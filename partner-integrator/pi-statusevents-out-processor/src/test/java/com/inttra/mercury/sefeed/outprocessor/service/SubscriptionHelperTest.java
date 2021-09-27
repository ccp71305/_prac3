package com.inttra.mercury.sefeed.outprocessor.service;

import com.inttra.mercury.common.support.Json;
import com.inttra.mercury.common.vo.ContainerEvent;
import com.inttra.mercury.subscription.model.Subscription;
import org.apache.commons.io.IOUtils;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

@RunWith(org.mockito.junit.MockitoJUnitRunner.class)
public class SubscriptionHelperTest {

    @Test
    public void shouldMatchSubscriptions() {
        SubscriptionHelper subscriptionHelper = new SubscriptionHelper();
        Subscription subscription = Json.fromJsonString(loadResource("subscription_1.json"), Subscription.class);
        List<Subscription> listSubscriptions = new ArrayList<>();
        listSubscriptions.add(subscription);
        ContainerEvent containerEvent = Json.fromJsonString(loadResource("container_1.json"), ContainerEvent.class);

        List<Subscription> lst = subscriptionHelper.filterSubscriptions(containerEvent, listSubscriptions);
        Assert.assertEquals(lst.size(), 1);
    }

    @Test
    public void shouldMatchMultipleSubscriptions() {
        SubscriptionHelper subscriptionHelper = new SubscriptionHelper();
        Subscription subscription = Json.fromJsonString(loadResource("subscription_1.json"), Subscription.class);
        List<Subscription> listSubscriptions = new ArrayList<>();
        Subscription subscription1 = Json.fromJsonString(loadResource("subscription_2.json"), Subscription.class);
        listSubscriptions.add(subscription);
        listSubscriptions.add(subscription1);
        ContainerEvent containerEvent = Json.fromJsonString(loadResource("container_1.json"), ContainerEvent.class);

        List<Subscription> lst = subscriptionHelper.filterSubscriptions(containerEvent, listSubscriptions);
        Assert.assertEquals(lst.size(), 2);
    }

    @Test
    public void shouldNotMatchSubscriptions() {
        SubscriptionHelper subscriptionHelper = new SubscriptionHelper();
        Subscription subscription = Json.fromJsonString(loadResource("subscription_1.json"), Subscription.class);
        List<Subscription> listSubscriptions = new ArrayList<>();
        listSubscriptions.add(subscription);
        ContainerEvent containerEvent = Json.fromJsonString(loadResource("container_2.json"), ContainerEvent.class);

        List<Subscription> lst = subscriptionHelper.filterSubscriptions(containerEvent, listSubscriptions);
        Assert.assertEquals(lst.size(), 0);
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
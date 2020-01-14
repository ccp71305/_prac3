package com.inttra.mercury.rates.networkservices.subscription;

import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.rates.common.ServiceCache;
import com.inttra.mercury.rates.networkservices.NetworkClient;
import com.inttra.mercury.subscription.model.Subscription;
import mockit.Expectations;
import mockit.Mocked;
import org.junit.Before;
import org.junit.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

public class SubscriptionClientTest {
    private SubscriptionClient subscriptionClient;

    @Mocked
    private ServiceDefinition serviceDefinition;

    @Mocked
    private NetworkClient networkClient;

    @Before
    public void setUp() throws Exception {
        subscriptionClient = new SubscriptionClient(serviceDefinition, networkClient);
    }


    @Test
    public void testGetSubscriptionByInttraCompanyIdAndActiveStatusWithActiveSubscriptionAndTrueActiveFlag(@Mocked ServiceCache<String, List<Subscription>> cachedSubscriptions) {
        Subscription subscription = new Subscription();
        subscription.setActiveFlag(true);
        subscription.setInttraCompanyId(1);
        List<Subscription> subscriptions = Arrays.asList(subscription);
        new Expectations() {{
            cachedSubscriptions.getValue(anyString); result = subscriptions;
        }};
        Subscription foundSubscription  = subscriptionClient.getSubscriptionByInttraCompanyIdAndActiveStatus(1,true);
        assertEquals(subscription, foundSubscription);
    }

    @Test
    public void testGetSubscriptionByInttraCompanyIdAndActiveStatusWithActiveSubscriptionAndFalseActiveFlag(@Mocked ServiceCache<String, List<Subscription>> cachedSubscriptions) {
        Subscription subscription = new Subscription();
        subscription.setActiveFlag(true);
        subscription.setInttraCompanyId(1);
        List<Subscription> subscriptions = Arrays.asList(subscription);
        new Expectations() {{
            cachedSubscriptions.getValue(anyString); result = subscriptions;
        }};
        Subscription foundSubscription  = subscriptionClient.getSubscriptionByInttraCompanyIdAndActiveStatus(1,false);
        assertNull(foundSubscription);
    }

    @Test
    public void testGetSubscriptionByInttraCompanyIdAndActiveStatusWithInactiveSubscriptionAndTrueActiveFlag(@Mocked ServiceCache<String, List<Subscription>> cachedSubscriptions) {
        Subscription subscription = new Subscription();
        subscription.setActiveFlag(false);
        subscription.setInttraCompanyId(1);
        List<Subscription> subscriptions = Arrays.asList(subscription);
        new Expectations() {{
            cachedSubscriptions.getValue(anyString); result = subscriptions;
        }};
        Subscription foundSubscription  = subscriptionClient.getSubscriptionByInttraCompanyIdAndActiveStatus(1,true);
        assertNull(foundSubscription);
    }

    @Test
    public void testGetSubscriptionByInttraCompanyIdAndActiveStatusWithInactiveSubscriptionAndFalseActiveFlag(@Mocked ServiceCache<String, List<Subscription>> cachedSubscriptions) {
        Subscription subscription = new Subscription();
        subscription.setActiveFlag(false);
        subscription.setInttraCompanyId(1);
        List<Subscription> subscriptions = Arrays.asList(subscription);
        new Expectations() {{
            cachedSubscriptions.getValue(anyString); result = subscriptions;
        }};
        Subscription foundSubscription  = subscriptionClient.getSubscriptionByInttraCompanyIdAndActiveStatus(1,false);
        assertEquals(subscription, foundSubscription);
    }

    @Test
    public void testGetSubscriptionByInttraCompanyIdAndActiveStatusWithInactiveSubscriptionAndFalseActiveFlagAndNullInttraCompanyId(@Mocked ServiceCache<String, List<Subscription>> cachedSubscriptions) {
        Subscription subscription = new Subscription();
        subscription.setActiveFlag(false);
        subscription.setInttraCompanyId(1);
        List<Subscription> subscriptions = Arrays.asList(subscription);
        new Expectations() {{
            cachedSubscriptions.getValue(anyString); result = subscriptions;
        }};
        Subscription foundSubscription  = subscriptionClient.getSubscriptionByInttraCompanyIdAndActiveStatus(null,false);
        assertNull(foundSubscription);
    }
}
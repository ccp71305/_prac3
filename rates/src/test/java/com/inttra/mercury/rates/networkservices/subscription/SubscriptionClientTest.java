package com.inttra.mercury.rates.networkservices.subscription;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.rates.common.ServiceCache;
import com.inttra.mercury.rates.networkservices.NetworkClient;

import jakarta.ws.rs.core.GenericType;

public class SubscriptionClientTest {
    private SubscriptionClient subscriptionClient;

    private ServiceDefinition serviceDefinition;

    private NetworkClient networkClient;
    
    ServiceCache<String,List<Subscription>> cachedSubscriptions;

    @BeforeEach
    public void setUp() throws Exception {
        serviceDefinition = mock(ServiceDefinition.class);
        networkClient = mock(NetworkClient.class);
        cachedSubscriptions = mock(ServiceCache.class);
        subscriptionClient = new SubscriptionClient(serviceDefinition, networkClient);
    }


    @Test
    public void testGetSubscriptionByInttraCompanyIdAndActiveStatusWithActiveSubscriptionAndTrueActiveFlag() {
        Subscription subscription = new Subscription();
        subscription.setActiveFlag(true);
        subscription.setInttraCompanyId(1);
        List<Subscription> subscriptions = Arrays.asList(subscription);
        when(networkClient.get(Mockito.any(),Mockito.any(),Mockito.any(GenericType.class))).thenReturn(subscriptions);
        when(cachedSubscriptions.getValue(Mockito.any())).thenReturn(subscriptions);
        Subscription foundSubscription  = subscriptionClient.getSubscriptionByInttraCompanyIdAndActiveStatus(1,true);
        assertEquals(subscription, foundSubscription);
    }

    @Test
    public void testGetSubscriptionByInttraCompanyIdAndActiveStatusWithActiveSubscriptionAndFalseActiveFlag() {
        Subscription subscription = new Subscription();
        subscription.setActiveFlag(true);
        subscription.setInttraCompanyId(1);
        List<Subscription> subscriptions = Arrays.asList(subscription);
        when(networkClient.get(Mockito.any(),Mockito.any(),Mockito.any(GenericType.class))).thenReturn(subscriptions);
        when(cachedSubscriptions.getValue(Mockito.anyString())).thenReturn( subscriptions);
        Subscription foundSubscription  = subscriptionClient.getSubscriptionByInttraCompanyIdAndActiveStatus(1,false);
        assertNull(foundSubscription);
    }

    @Test
    public void testGetSubscriptionByInttraCompanyIdAndActiveStatusWithInactiveSubscriptionAndTrueActiveFlag() {
        Subscription subscription = new Subscription();
        subscription.setActiveFlag(false);
        subscription.setInttraCompanyId(1);
        List<Subscription> subscriptions = Arrays.asList(subscription);
        when(networkClient.get(Mockito.any(),Mockito.any(),Mockito.any(GenericType.class))).thenReturn(subscriptions);
        when(cachedSubscriptions.getValue(Mockito.anyString())).thenReturn( subscriptions);
        Subscription foundSubscription  = subscriptionClient.getSubscriptionByInttraCompanyIdAndActiveStatus(1,true);
        assertNull(foundSubscription);
    }

    @Test
    public void testGetSubscriptionByInttraCompanyIdAndActiveStatusWithInactiveSubscriptionAndFalseActiveFlag() {
        Subscription subscription = new Subscription();
        subscription.setActiveFlag(false);
        subscription.setInttraCompanyId(1);
        List<Subscription> subscriptions = Arrays.asList(subscription);
        when(networkClient.get(Mockito.any(),Mockito.any(),Mockito.any(GenericType.class))).thenReturn(subscriptions);
        when(cachedSubscriptions.getValue(Mockito.anyString())).thenReturn( subscriptions);
        Subscription foundSubscription  = subscriptionClient.getSubscriptionByInttraCompanyIdAndActiveStatus(1,false);
        assertEquals(subscription, foundSubscription);
    }

    @Test
    public void testGetSubscriptionByInttraCompanyIdAndActiveStatusWithInactiveSubscriptionAndFalseActiveFlagAndNullInttraCompanyId() {
        Subscription subscription = new Subscription();
        subscription.setActiveFlag(false);
        subscription.setInttraCompanyId(1);
        List<Subscription> subscriptions = Arrays.asList(subscription);
        when(networkClient.get(Mockito.any(),Mockito.any(),Mockito.any(GenericType.class))).thenReturn(subscriptions);
        when(cachedSubscriptions.getValue(Mockito.anyString())).thenReturn( subscriptions);
        Subscription foundSubscription  = subscriptionClient.getSubscriptionByInttraCompanyIdAndActiveStatus(null,false);
        assertNull(foundSubscription);
    }
}
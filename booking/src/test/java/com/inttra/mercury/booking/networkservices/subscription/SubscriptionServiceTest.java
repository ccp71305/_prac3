package com.inttra.mercury.booking.networkservices.subscription;

import com.inttra.mercury.booking.networkservices.NetworkServiceClient;
import com.inttra.mercury.booking.networkservices.subscription.model.Subscription;
import com.inttra.mercury.config.ServiceDefinition;
import jakarta.ws.rs.core.GenericType;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class SubscriptionServiceTest {

    SubscriptionService subscriptionService;

    NetworkServiceClient client;
    ServiceDefinition serviceDefinition;

    @BeforeEach
    public void setUp(){
        client = mock(NetworkServiceClient.class);
        serviceDefinition = mock(ServiceDefinition.class);
        when(serviceDefinition.getUri()).thenReturn("url");
        subscriptionService = new SubscriptionServiceImpl(serviceDefinition,client);
    }

    @Test
    public void testGetSubscriptions(){

        Subscription subscription = Subscription.builder().hashKey("5555").name("test")
                .inttraCompanyId(112233).build();
        List<Subscription> subscriptions = new ArrayList<>();
        subscriptions.add(subscription);
        doReturn(Optional.ofNullable(subscriptions)).when(client).get(any(),any(),any(GenericType.class));

        List<Subscription> subscriptionsList = subscriptionService.getSubscriptions();

        Assertions.assertTrue(subscriptionsList!=null);
        Assertions.assertTrue(subscriptionsList.size()==1);

    }

    @Test
    public void testGetSubscriptionsByHashkey(){

        Subscription subscription = Subscription.builder().hashKey("5555").name("test")
                .inttraCompanyId(112233).build();
        List<Subscription> subscriptions = new ArrayList<>();
        subscriptions.add(subscription);
        doReturn(Optional.of(subscription)).when(client).get(any(),any(),eq(Subscription.class));
        Subscription result = subscriptionService.findByHashKey("555");

        Assertions.assertTrue(result!=null);
        Assertions.assertTrue(result.getHashKey().equals("5555"));

    }

    @Test
    public void testGetSubscriptionsByEDIId(){

        Subscription subscription = Subscription.builder().hashKey("5555").name("test")
                .inttraCompanyId(112233).build();
        List<Subscription> subscriptions = new ArrayList<>();
        subscriptions.add(subscription);
        doReturn(Optional.ofNullable(subscriptions)).when(client).get(any(),any(),any(GenericType.class));

        List<Subscription> subscriptionsList = subscriptionService.getSubscriptions();

        Assertions.assertTrue(subscriptionsList!=null);
        Assertions.assertTrue(subscriptionsList.size()==1);

    }


}

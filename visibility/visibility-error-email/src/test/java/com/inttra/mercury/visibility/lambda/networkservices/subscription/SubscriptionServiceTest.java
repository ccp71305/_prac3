package com.inttra.mercury.visibility.lambda.networkservices.subscription;

import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.visibility.common.networkservices.NetworkServiceClient;
import com.inttra.mercury.visibility.lambda.networkservices.subscription.model.Subscription;
import jakarta.ws.rs.core.GenericType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class SubscriptionServiceTest {

    SubscriptionService subscriptionService;

    @Mock
    NetworkServiceClient client;

    @BeforeEach
    public void setUp() {
        ServiceDefinition serviceDefinition = new ServiceDefinition();
        serviceDefinition.setUri("http://example.com");
        serviceDefinition.setName("service");
        subscriptionService = new SubscriptionService(serviceDefinition, client);
    }

    @Test
    void sendEmailByCompanyId() {
        List<Subscription> subscriptions = new ArrayList<>();
        subscriptions.add(Subscription.builder().hashKey("123").inttraCompanyId(802435).build());
        doReturn(Optional.of(subscriptions)).when(client).get(anyString(), eq(null), any(GenericType.class));
        assertEquals(subscriptionService.getSubscriptions(), subscriptions);
        verify(client).get(anyString(), eq(null), any(GenericType.class));
    }
}
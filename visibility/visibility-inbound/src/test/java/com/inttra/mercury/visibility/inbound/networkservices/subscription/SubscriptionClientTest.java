package com.inttra.mercury.visibility.inbound.networkservices.subscription;

import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.visibility.common.networkservices.subscription.model.Subscription;
import com.inttra.mercury.visibility.inbound.networkservices.NetworkServicesUserClient;
import jakarta.validation.ValidationException;
import jakarta.ws.rs.core.GenericType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class SubscriptionClientTest {

    @Mock
    NetworkServicesUserClient userClient;

    SubscriptionClient subscriptionClient;

    ServiceDefinition serviceDefinition;

    @BeforeEach
    public void setUp() {
        serviceDefinition = new ServiceDefinition();
        serviceDefinition.setName("integrationprofile");
        serviceDefinition.setUri("url");
        subscriptionClient = new SubscriptionClient(serviceDefinition, userClient);
    }

    @Test
    void getFirstActiveSubscription() {
        assertThrows(ValidationException.class, () -> subscriptionClient.getFirstActiveSubscription(null, "123"));

        doReturn(Optional.ofNullable(null)).when(userClient).get(anyString(), eq(null), eq("123"), any(GenericType.class));
        assertNull(subscriptionClient.getFirstActiveSubscription("1", "123"));

        doReturn(Optional.of(Collections.emptyList())).when(userClient).get(anyString(), eq(null), eq("123"), any(GenericType.class));
        assertNull(subscriptionClient.getFirstActiveSubscription("1", "123"));

        doReturn(Optional.of(Collections.emptyList())).when(userClient).get(anyString(), eq(null), eq("123"), any(GenericType.class));
        assertNull(subscriptionClient.getFirstActiveSubscription("1", "123"));

        List<Subscription> subscriptions = List.of(Subscription.builder().activeFlag(false).build(),
                Subscription.builder().activeFlag(true).build());
        doReturn(Optional.of(subscriptions)).when(userClient).get(anyString(), eq(null), eq("123"), any(GenericType.class));
        assertThat(subscriptionClient.getFirstActiveSubscription("1", "123")).isNotNull().extracting("activeFlag").isEqualTo(true);
    }

    @Test
    void getSubscriptionByHashKey() {
        assertThrows(ValidationException.class, () -> subscriptionClient.getSubscriptionByHashKey(null, "123"));
        Subscription subscription = Subscription.builder().activeFlag(true).build();
        doReturn(Optional.of(subscription)).when(userClient).get(anyString(), eq(null), eq("123"), eq(Subscription.class));
        assertThat(subscriptionClient.getSubscriptionByHashKey("1", "123")).isNotNull().get().isSameAs(subscription);
        verify(userClient).get(anyString(), eq(null), eq("123"), eq(Subscription.class));
    }

    @Test
    void createOrUpdateSubscription() {
        Subscription subscription = Subscription.builder().activeFlag(true).build();
        doReturn(subscription).when(userClient).put(anyString(), eq(subscription), eq("123"), any(GenericType.class));
        assertThat(subscriptionClient.createOrUpdateSubscription(subscription, "123")).isNotNull().isSameAs(subscription);
        verify(userClient).put(anyString(), eq(subscription), eq("123"), any(GenericType.class));
    }

    @Test
    void disableSubscription() {
        assertThrows(ValidationException.class, () -> subscriptionClient.disableSubscription(null, "123"));

        Subscription subscription = Subscription.builder().activeFlag(true).build();
        doReturn(subscription).when(userClient).post(anyString(), eq(null), eq("123"), any(GenericType.class));
        assertThat(subscriptionClient.disableSubscription("key", "123")).isNotNull().isSameAs(subscription);
        verify(userClient).post(anyString(), eq(null), eq("123"), any(GenericType.class));
    }
}
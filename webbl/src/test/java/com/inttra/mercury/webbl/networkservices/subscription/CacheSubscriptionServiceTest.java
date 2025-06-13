package com.inttra.mercury.webbl.networkservices.subscription;

import com.inttra.mercury.networkservices.subscription.model.Subscription;
import com.inttra.mercury.webbl.externalwrapper.exception.RecoverableException;
import com.inttra.mercury.webbl.networkservices.NetworkServicesException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CacheSubscriptionServiceTest {

    private SubscriptionService subscriptionService;
    private CacheSubscriptionService cacheService;

    @BeforeEach
    void setUp() {
        subscriptionService = mock(SubscriptionService.class);
        cacheService = new CacheSubscriptionService(subscriptionService);
    }

    @Test
    void getSubscriptions_returnsList_whenPresent() {
        Subscription sub = mock(Subscription.class);
        when(subscriptionService.getSubscriptionList("COMP1")).thenReturn(List.of(sub));

        List<Subscription> result = cacheService.getSubscriptions("COMP1");

        assertThat(result).containsExactly(sub);
        verify(subscriptionService).getSubscriptionList("COMP1");
    }

    @Test
    void getFTPIdSubscriptions_returnsList_whenPresent() {
        Subscription sub = mock(Subscription.class);
        when(subscriptionService.getFTPIdSubscriptions("FTP1")).thenReturn(List.of(sub));

        List<Subscription> result = cacheService.getFTPIdSubscriptions("FTP1");

        assertThat(result).containsExactly(sub);
        verify(subscriptionService).getFTPIdSubscriptions("FTP1");
    }

    @Test
    void getSubscriptions_throwsRecoverableException_whenRecoverableExceptionOccurs() {
        when(subscriptionService.getSubscriptionList("RECOVER"))
                .thenThrow(new RecoverableException("recoverable", new Throwable()));

        assertThatThrownBy(() -> cacheService.getSubscriptions("RECOVER"))
                .isInstanceOf(RecoverableException.class)
                .hasMessageContaining("recoverable");
    }

    @Test
    void getFTPIdSubscriptions_throwsRecoverableException_whenRecoverableExceptionOccurs() {
        when(subscriptionService.getFTPIdSubscriptions("RECOVER"))
                .thenThrow(new RecoverableException("recoverable", new Throwable()));

        assertThatThrownBy(() -> cacheService.getFTPIdSubscriptions("RECOVER"))
                .isInstanceOf(RecoverableException.class)
                .hasMessageContaining("recoverable");
    }

    @Test
    void getSubscriptions_throwsNetworkServicesException_whenOtherExceptionOccurs() {
        when(subscriptionService.getSubscriptionList("FAIL"))
                .thenThrow(new RuntimeException("other"));

        assertThatThrownBy(() -> cacheService.getSubscriptions("FAIL"))
                .isInstanceOf(NetworkServicesException.class)
                .hasCauseInstanceOf(RuntimeException.class);
    }

    @Test
    void getFTPIdSubscriptions_throwsNetworkServicesException_whenOtherExceptionOccurs() {
        when(subscriptionService.getFTPIdSubscriptions("FAIL"))
                .thenThrow(new RuntimeException("other"));

        assertThatThrownBy(() -> cacheService.getFTPIdSubscriptions("FAIL"))
                .isInstanceOf(NetworkServicesException.class)
                .hasCauseInstanceOf(RuntimeException.class);
    }
}
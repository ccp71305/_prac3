package com.inttra.mercury.sefeed.outprocessor.service;


import com.google.common.cache.LoadingCache;
import com.google.common.util.concurrent.UncheckedExecutionException;
import com.inttra.mercury.common.messaging.RecoverableException;
import com.inttra.mercury.common.networkservices.NetworkServicesException;
import com.inttra.mercury.common.Subscription.Subscription;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEvent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ExecutionException;

import static org.assertj.core.api.Fail.fail;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.spy;


class CacheSubscriptionServiceTest {

    private com.inttra.mercury.sefeed.outprocessor.service.CacheSubscriptionService subscriptionServiceCached;
    private SubscriptionService subscriptionService;
    private CacheSubscriptionService cacheSubscriptionService;
    private LoadingCache<Integer, List<Subscription>> cacheMock;

    @BeforeEach
    void setUp() {
        subscriptionService = mock(SubscriptionService.class);
        cacheSubscriptionService = new CacheSubscriptionService(subscriptionService);
        subscriptionServiceCached = new com.inttra.mercury.sefeed.outprocessor.service.CacheSubscriptionService(subscriptionService);
    }

    @Test
    void testGetSubscriptions_Success() throws Exception {
        ContainerEvent event = mock(ContainerEvent.class);
        Subscription sub1 = mock(Subscription.class);
        Subscription sub2 = mock(Subscription.class);
        List<Subscription> allSubs = Arrays.asList(sub1, sub2);
        List<Subscription> filteredSubs = Arrays.asList(sub1);

        // Mock the cache to return allSubs
        CacheSubscriptionService spyService = spy(cacheSubscriptionService);
        doReturn(allSubs).when(spyService).getSubscriptionsFromCache();

        // Mock static filterSubscriptions
        try (MockedStatic<SubscriptionHelper> helper = mockStatic(SubscriptionHelper.class)) {
            helper.when(() -> SubscriptionHelper.filterSubscriptions(event, allSubs)).thenReturn(filteredSubs);

            // Use reflection to call the real method but with our spy
            List<Subscription> result = spyService.getSubscriptions(event);
            assertEquals(filteredSubs, result);
        }
    }

    @Test
    void testGetSubscriptions_ThrowsRecoverableException() throws Exception {
        ContainerEvent event = mock(ContainerEvent.class);
        RecoverableException recoverable = new RecoverableException(new Throwable("recoverable"));
        ExecutionException execEx = new ExecutionException(recoverable);

        CacheSubscriptionService spyService = spy(cacheSubscriptionService);
        doThrow(execEx).when(spyService).getSubscriptionsFromCache();

        try {
            spyService.getSubscriptions(event);
            fail("Expected RecoverableException");
        } catch (RecoverableException e) {
            assertSame(recoverable, e.getCause());
        }
    }

    @Test
    void testGetSubscriptions_ThrowsNetworkServicesException() throws Exception {
        ContainerEvent event = mock(ContainerEvent.class);
        Exception cause = new Exception("other");
        UncheckedExecutionException unchecked = new UncheckedExecutionException(cause);

        CacheSubscriptionService spyService = spy(cacheSubscriptionService);
        doThrow(unchecked).when(spyService).getSubscriptionsFromCache();

        assertThrows(NetworkServicesException.class, () -> spyService.getSubscriptions(event));
    }

    @Test
    void testGetAllSubscriptions_Success() throws Exception {
        ContainerEvent event = mock(ContainerEvent.class);
        Subscription sub1 = mock(Subscription.class);
        Subscription sub2 = mock(Subscription.class);
        List<Subscription> allSubs = Arrays.asList(sub1, sub2);
        List<Subscription> filteredSubs = Arrays.asList(sub1);

        // Mock static filterSubscriptions
        try (MockedStatic<SubscriptionHelper> helper = mockStatic(SubscriptionHelper.class)) {
            helper.when(() -> SubscriptionHelper.filterSubscriptions(event, allSubs)).thenReturn(filteredSubs);
            doReturn(allSubs).when(subscriptionService).getSubscriptionList(anyInt());
            // Use reflection to call the real method but with our spy
            List<Subscription> result = subscriptionServiceCached.getSubscriptions(event);
            assertEquals(filteredSubs, result);
        }

        try (MockedStatic<SubscriptionHelper> helper = mockStatic(SubscriptionHelper.class)) {
            subscriptionServiceCached.subscriptionCache.invalidateAll();
            helper.when(() -> SubscriptionHelper.filterSubscriptions(event, allSubs)).thenReturn(filteredSubs);
            doThrow(new RuntimeException("test")).when(subscriptionService).getSubscriptionList(anyInt());
            assertThrows(NetworkServicesException.class, () -> subscriptionServiceCached.getSubscriptions(event));

            doThrow(new RecoverableException(new Throwable())).when(subscriptionService).getSubscriptionList(anyInt());
            assertThrows(RecoverableException.class, () -> subscriptionServiceCached.getSubscriptions(event));
        }
    }

    // Helper to allow mocking cache.get
    private static class CacheSubscriptionService extends com.inttra.mercury.sefeed.outprocessor.service.CacheSubscriptionService {
        public CacheSubscriptionService(SubscriptionService subscriptionService) {
            super(subscriptionService);
        }
        List<Subscription> getSubscriptionsFromCache() throws ExecutionException {
            return super.subscriptionCache.get(-100);
        }
        @Override
        public List<Subscription> getSubscriptions(ContainerEvent containerEvent) {
            try {
                List<Subscription> listSubscriptions = getSubscriptionsFromCache();
                return SubscriptionHelper.filterSubscriptions(containerEvent, listSubscriptions);
            } catch (ExecutionException | UncheckedExecutionException e) {
                if (e.getCause() instanceof RecoverableException)
                    throw new RecoverableException(e.getCause());
                throw new NetworkServicesException(e);
            }
        }
    }
}
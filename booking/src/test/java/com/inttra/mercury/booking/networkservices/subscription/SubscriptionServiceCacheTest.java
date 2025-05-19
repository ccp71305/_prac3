package com.inttra.mercury.booking.networkservices.subscription;

import com.inttra.mercury.booking.networkservices.ServiceCache;
import com.inttra.mercury.booking.networkservices.subscription.model.Subscription;
import org.apache.commons.lang3.StringUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class SubscriptionServiceCacheTest {

    private SubscriptionServiceImpl subscriptionService;
    private ServiceCache<String, List<Subscription>> companyIdToSubscriptionCache;
    private ServiceCache<String, List<Subscription>> ediIdToSubscriptionCache;
    private SubscriptionServiceCacheImpl subscriptionServiceCache;

    @BeforeEach
    public void setUp() {
        subscriptionService = mock(SubscriptionServiceImpl.class);
        companyIdToSubscriptionCache = mock(ServiceCache.class);
        ediIdToSubscriptionCache = mock(ServiceCache.class);

        subscriptionServiceCache = new SubscriptionServiceCacheImpl(
                subscriptionService,
                companyIdToSubscriptionCache,
                ediIdToSubscriptionCache
        );
    }

    @Test
    public void testGetSubscriptionsWithValidCompanyId() {
        String companyId = "123";
        List<Subscription> mockSubscriptions = List.of(mock(Subscription.class));
        when(companyIdToSubscriptionCache.getValue(companyId)).thenReturn(Optional.of(mockSubscriptions));

        List<Subscription> result = subscriptionServiceCache.getSubscriptions(123);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(companyIdToSubscriptionCache).getValue(companyId);
    }

    @Test
    public void testGetSubscriptionsWithNullCompanyId() {
        List<Subscription> result = subscriptionServiceCache.getSubscriptions(null);

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    public void testGetSubscriptionsWithZeroCompanyId() {
        List<Subscription> result = subscriptionServiceCache.getSubscriptions(0);

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    public void testGetSubscriptionsDelegatesToService() {
        List<Subscription> mockSubscriptions = List.of(mock(Subscription.class));
        when(subscriptionService.getSubscriptions()).thenReturn(mockSubscriptions);

        List<Subscription> result = subscriptionServiceCache.getSubscriptions();

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(subscriptionService).getSubscriptions();
    }

    @Test
    public void testFindByHashKey() {
        String hashKey = "hashKey123";
        Subscription mockSubscription = mock(Subscription.class);
        when(subscriptionService.findByHashKey(hashKey)).thenReturn(mockSubscription);

        Subscription result = subscriptionServiceCache.findByHashKey(hashKey);

        assertNotNull(result);
        assertEquals(mockSubscription, result);
        verify(subscriptionService).findByHashKey(hashKey);
    }

    @Test
    public void testGetSubscriptionsByEdiIdWithValidEdiId() {
        String ediId = "edi123";
        List<Subscription> mockSubscriptions = List.of(mock(Subscription.class));
        when(ediIdToSubscriptionCache.getValue(ediId)).thenReturn(Optional.of(mockSubscriptions));

        List<Subscription> result = subscriptionServiceCache.getSubscriptionsByEdiId(ediId);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(ediIdToSubscriptionCache).getValue(ediId);
    }

    @Test
    public void testGetSubscriptionsByEdiIdWithBlankEdiId() {
        List<Subscription> result = subscriptionServiceCache.getSubscriptionsByEdiId(StringUtils.EMPTY);

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }
}
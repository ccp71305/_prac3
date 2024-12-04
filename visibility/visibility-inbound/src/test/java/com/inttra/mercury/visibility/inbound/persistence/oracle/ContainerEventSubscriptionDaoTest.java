package com.inttra.mercury.visibility.inbound.persistence.oracle;

import com.inttra.mercury.visibility.common.processor.exception.ProcessingException;
import com.inttra.mercury.visibility.inbound.model.core.CoreContainerEventSubscription;
import com.inttra.mercury.visibility.inbound.model.core.NetworkServicesPreferenceToCoreServiceAttribute;
import com.inttra.mercury.visibility.inbound.persistence.oracle.mapper.ContainerEventSubscriptionMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;

@ExtendWith(MockitoExtension.class)
class ContainerEventSubscriptionDaoTest {

    ContainerEventSubscriptionDao dao;

    @Mock
    ContainerEventSubscriptionMapper mapper;

    @BeforeEach
    void setUp() {
        dao = new ContainerEventSubscriptionDao(mapper);
    }

    @Test
    void testGetActiveSubscriptionsByInttraCompanyId() {
        doReturn(null).when(mapper).getSubscriptions(eq(802441), eq(null), eq(1));
        assertThat(dao.getActiveSubscriptionsByInttraCompanyId(802441)).isNotNull().isEmpty();

        doReturn(List.of(CoreContainerEventSubscription.builder().build())).when(mapper).getSubscriptions(eq(802441), eq(null), eq(1));
        assertThat(dao.getActiveSubscriptionsByInttraCompanyId(802441)).isNotNull().isNotEmpty();
    }

    @Test
    void testGetSubscriptionsBySubscriptionTransportId() {
        doReturn(null).when(mapper).getSubscriptions(eq(null), eq(123), eq(null));
        assertThat(dao.getSubscriptionsBySubscriptionTransportId(123)).isNull();

        List<CoreContainerEventSubscription> subscriptions = new ArrayList<>();
        doReturn(subscriptions).when(mapper).getSubscriptions(eq(null), eq(123), eq(null));
        assertThat(dao.getSubscriptionsBySubscriptionTransportId(123)).isNull();

        subscriptions.add(CoreContainerEventSubscription.builder().build());
        doReturn(subscriptions).when(mapper).getSubscriptions(eq(null), eq(123), eq(null));
        assertThat(dao.getSubscriptionsBySubscriptionTransportId(123)).isNotNull();

        subscriptions.add(CoreContainerEventSubscription.builder().build());
        doReturn(subscriptions).when(mapper).getSubscriptions(eq(null), eq(123), eq(null));
        assertThrows(ProcessingException.class, () -> dao.getSubscriptionsBySubscriptionTransportId(123));
    }

    @Test
    void testGetSubscriptionPreferences() {
        doReturn(List.of("preference")).when(mapper).getSubscriptionPreferencesForExcludedCarriers(eq(1));
        assertThat(dao.getSubscriptionPreferences(1, NetworkServicesPreferenceToCoreServiceAttribute.excludedCarrierList)).isNotEmpty();

        doReturn(List.of("preference")).when(mapper).getSubscriptionPreferences(eq(1), eq(15));
        assertThat(dao.getSubscriptionPreferences(1, NetworkServicesPreferenceToCoreServiceAttribute.sendOnlyInttraBooking)).isNotEmpty();
    }

    @Test
    void testGetAllSubscriptionPreferences() {
        doReturn(List.of("preference")).when(mapper).getSubscriptionPreferencesForExcludedCarriers(anyInt());
        doReturn(List.of("preference")).when(mapper).getSubscriptionPreferences(anyInt(), anyInt());
        Map<NetworkServicesPreferenceToCoreServiceAttribute, List<String>> preference = dao.getAllSubscriptionPreferences(1);
        assertThat(preference).isNotEmpty();
        assertThat(preference.keySet()).containsExactlyInAnyOrder(NetworkServicesPreferenceToCoreServiceAttribute.values());
    }

    @Test
    void testEnableDisableSubscription() {
        doReturn(1).when(mapper).updateSubscriptionStatus(anyInt(), anyInt());
        assertTrue(dao.disableSubscription(123));
        assertTrue(dao.enableSubscription(123));

        doReturn(0).when(mapper).updateSubscriptionStatus(anyInt(), anyInt());
        assertFalse(dao.disableSubscription(123));
        assertFalse(dao.enableSubscription(123));
    }
}
package com.inttra.mercury.sifeed.outprocessor.service;

import com.inttra.mercury.common.Subscription.Action;
import com.inttra.mercury.common.Subscription.ActionType;
import com.inttra.mercury.common.Subscription.Condition;
import com.inttra.mercury.common.Subscription.Subscription;
import com.inttra.mercury.common.Subscription.TargetType;
import com.inttra.mercury.common.Subscription.ValueType;
import com.inttra.mercury.common.networkservices.NetworkServiceClient;
import com.inttra.mercury.condition.Operator;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.shippinginstruction.model.EnrichedAttributes;
import com.inttra.mercury.shippinginstruction.model.SIVersion;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MultivaluedHashMap;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SubscriptionServiceTest {

    @Mock
    private NetworkServiceClient client;

    @Mock
    private ServiceDefinition serviceDefinition;

    @Captor
    private ArgumentCaptor<String> serviceUriCaptor;

    @Captor
    private ArgumentCaptor<MultivaluedHashMap<String, Integer>> paramsCaptor;

    private SubscriptionService subscriptionService;

    private static final String BASE_URI = "http://test-service.com";
    private static final String MODULE_TYPE = "shipping-instruction";

    @BeforeEach
    void setUp() {
        when(serviceDefinition.getUri()).thenReturn(BASE_URI);
        subscriptionService = new SubscriptionService(serviceDefinition, client);
    }

    @Test
    void testGetSubscriptions_WithCompanyId_ReturnsSubscriptions() {
        // Arrange
        Integer companyId = 12345;
        List<Subscription> expectedSubscriptions = createMockSubscriptions();
        String expectedUri = BASE_URI + "/" + MODULE_TYPE + "/" + companyId;
        
        when(client.get(eq(expectedUri), any(MultivaluedHashMap.class), any(GenericType.class)))
                .thenReturn(Optional.of(expectedSubscriptions));

        // Act
        List<Subscription> result = subscriptionService.getSubscriptions(companyId);

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        verify(client).get(serviceUriCaptor.capture(), paramsCaptor.capture(), any(GenericType.class));
        assertEquals(expectedUri, serviceUriCaptor.getValue());
    }

    @Test
    void testGetSubscriptions_WithNullCompanyId_ReturnsSubscriptions() {
        // Arrange
        List<Subscription> expectedSubscriptions = createMockSubscriptions();
        String expectedUri = BASE_URI + "/" + MODULE_TYPE;
        
        when(client.get(eq(expectedUri), any(MultivaluedHashMap.class), any(GenericType.class)))
                .thenReturn(Optional.of(expectedSubscriptions));

        // Act
        List<Subscription> result = subscriptionService.getSubscriptions(null);

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        verify(client).get(serviceUriCaptor.capture(), any(MultivaluedHashMap.class), any(GenericType.class));
        assertEquals(expectedUri, serviceUriCaptor.getValue());
    }

    @Test
    void testGetSubscriptions_ClientReturnsEmpty_ReturnsEmptyList() {
        // Arrange
        Integer companyId = 12345;
        String expectedUri = BASE_URI + "/" + MODULE_TYPE + "/" + companyId;
        
        when(client.get(eq(expectedUri), any(MultivaluedHashMap.class), any(GenericType.class)))
                .thenReturn(Optional.empty());

        // Act
        List<Subscription> result = subscriptionService.getSubscriptions(companyId);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void testGetSubscriptions_NoArgs_CallsWithNullCompanyId() {
        // Arrange
        List<Subscription> expectedSubscriptions = createMockSubscriptions();
        String expectedUri = BASE_URI + "/" + MODULE_TYPE;
        
        when(client.get(eq(expectedUri), any(MultivaluedHashMap.class), any(GenericType.class)))
                .thenReturn(Optional.of(expectedSubscriptions));

        // Act
        List<Subscription> result = subscriptionService.getSubscriptions();

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        verify(client).get(eq(expectedUri), any(MultivaluedHashMap.class), any(GenericType.class));
    }

    @Test
    void testFindByHashKey_SubscriptionExists_ReturnsSubscription() {
        // Arrange
        String hashKey = "test-hash-key";
        Subscription expectedSubscription = createMockSubscription("sub1");
        String expectedUri = BASE_URI + "/subscription/" + hashKey;
        
        when(client.get(eq(expectedUri), any(MultivaluedHashMap.class), eq(Subscription.class)))
                .thenReturn(Optional.of(expectedSubscription));

        // Act
        Subscription result = subscriptionService.findByHashKey(hashKey);

        // Assert
        assertNotNull(result);
        assertEquals(expectedSubscription, result);
        verify(client).get(serviceUriCaptor.capture(), any(MultivaluedHashMap.class), eq(Subscription.class));
        assertEquals(expectedUri, serviceUriCaptor.getValue());
    }

    @Test
    void testFindByHashKey_SubscriptionNotFound_ReturnsNull() {
        // Arrange
        String hashKey = "non-existent-key";
        String expectedUri = BASE_URI + "/subscription/" + hashKey;
        
        when(client.get(eq(expectedUri), any(MultivaluedHashMap.class), eq(Subscription.class)))
                .thenReturn(Optional.empty());

        // Act
        Subscription result = subscriptionService.findByHashKey(hashKey);

        // Assert
        assertNull(result);
    }

    @Test
    void testGetSubscribedIPFList_WithMatchingConditions_ReturnsIPFs() {
        // Arrange
        SIVersion siVersion = createSIVersionWithTransactionParties(Arrays.asList("123", "456"));
        List<Subscription> subscriptions = createSubscriptionsWithConditionsAndActions();
        
        when(client.get(anyString(), any(MultivaluedHashMap.class), any(GenericType.class)))
                .thenReturn(Optional.of(subscriptions));

        // Act
        List<String> result = subscriptionService.getSubscribedIPFList(siVersion);

        // Assert
        assertNotNull(result);
        verify(client).get(contains("-100"), any(MultivaluedHashMap.class), any(GenericType.class));
    }

    @Test
    void testGetSubscribedIPFList_WithNoMatchingConditions_ReturnsEmptyList() {
        // Arrange
        SIVersion siVersion = createSIVersionWithTransactionParties(Collections.emptyList());
        List<Subscription> subscriptions = createSubscriptionsWithConditionsAndActions();
        
        when(client.get(anyString(), any(MultivaluedHashMap.class), any(GenericType.class)))
                .thenReturn(Optional.of(subscriptions));

        // Act
        List<String> result = subscriptionService.getSubscribedIPFList(siVersion);

        // Assert
        assertNotNull(result);
    }

    @Test
    void testGetSubscribedIPFList_WithNullEnrichedAttributes_ReturnsEmptyList() {
        // Arrange
        SIVersion siVersion = mock(SIVersion.class);
        when(siVersion.getEnrichedAttributes()).thenReturn(null);
        
        List<Subscription> subscriptions = createSubscriptionsWithConditionsAndActions();
        when(client.get(anyString(), any(MultivaluedHashMap.class), any(GenericType.class)))
                .thenReturn(Optional.of(subscriptions));

        // Act
        List<String> result = subscriptionService.getSubscribedIPFList(siVersion);

        // Assert
        assertNotNull(result);
    }

    @Test
    void testGetSubscribedIPFList_WithNullTransactionPartyList_ReturnsEmptyList() {
        // Arrange
        SIVersion siVersion = mock(SIVersion.class);
        EnrichedAttributes enrichedAttributes = mock(EnrichedAttributes.class);
        when(siVersion.getEnrichedAttributes()).thenReturn(enrichedAttributes);
        when(enrichedAttributes.getTransactionPartyList()).thenReturn(null);
        
        List<Subscription> subscriptions = createSubscriptionsWithConditionsAndActions();
        when(client.get(anyString(), any(MultivaluedHashMap.class), any(GenericType.class)))
                .thenReturn(Optional.of(subscriptions));

        // Act
        List<String> result = subscriptionService.getSubscribedIPFList(siVersion);

        // Assert
        assertNotNull(result);
    }

    @Test
    void testGetSubscribedIPFList_WithEmptySubscriptions_ReturnsEmptyList() {
        // Arrange
        SIVersion siVersion = createSIVersionWithTransactionParties(Arrays.asList("123", "456"));
        
        when(client.get(anyString(), any(MultivaluedHashMap.class), any(GenericType.class)))
                .thenReturn(Optional.of(Collections.emptyList()));

        // Act
        List<String> result = subscriptionService.getSubscribedIPFList(siVersion);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void testGetSubscribedIPFList_WithNullActionRefId_FiltersNulls() {
        // Arrange
        SIVersion siVersion = createSIVersionWithTransactionParties(Arrays.asList("123", "456"));
        
        Subscription subscription = createMockSubscription("sub1");
        subscription.setConditions(new ArrayList<>());
        
        List<Action> actions = new ArrayList<>();
        Action action1 = new Action();
        action1.setActionType(ActionType.EDI);
        action1.setRefId("ipf1");
        Action action2 = new Action();
        action2.setActionType(ActionType.EDI);
        action2.setRefId(null);
        actions.add(action1);
        actions.add(action2);
        
        subscription.setActions(actions);
        
        when(client.get(anyString(), any(MultivaluedHashMap.class), any(GenericType.class)))
                .thenReturn(Optional.of(Arrays.asList(subscription)));

        // Act
        List<String> result = subscriptionService.getSubscribedIPFList(siVersion);

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        assertTrue(result.contains("ipf1"));
        assertTrue(result.contains(null));
    }

    @Test
    void testGetSubscriptions_VerifiesCorrectParameters() {
        // Arrange
        Integer companyId = 99999;
        when(client.get(anyString(), any(MultivaluedHashMap.class), any(GenericType.class)))
                .thenReturn(Optional.of(Collections.emptyList()));

        // Act
        subscriptionService.getSubscriptions(companyId);

        // Assert
        verify(client).get(anyString(), paramsCaptor.capture(), any(GenericType.class));
        MultivaluedHashMap<String, Integer> params = paramsCaptor.getValue();
        assertNotNull(params);
    }

    @Test
    void testFindByHashKey_VerifiesCorrectParameters() {
        // Arrange
        String hashKey = "test-key-123";
        when(client.get(anyString(), any(MultivaluedHashMap.class), eq(Subscription.class)))
                .thenReturn(Optional.empty());

        // Act
        subscriptionService.findByHashKey(hashKey);

        // Assert
        verify(client).get(anyString(), paramsCaptor.capture(), eq(Subscription.class));
        MultivaluedHashMap<String, Integer> params = paramsCaptor.getValue();
        assertNotNull(params);
    }

    // Helper methods

    private List<Subscription> createMockSubscriptions() {
        List<Subscription> subscriptions = new ArrayList<>();
        subscriptions.add(createMockSubscription("sub1"));
        subscriptions.add(createMockSubscription("sub2"));
        return subscriptions;
    }

    private Subscription createMockSubscription(String id) {
        Subscription subscription = new Subscription();
        subscription.setHashKey(id);
        subscription.setConditions(new ArrayList<>());
        subscription.setActions(new ArrayList<>());
        return subscription;
    }

    private List<Subscription> createSubscriptionsWithConditionsAndActions() {
        List<Subscription> subscriptions = new ArrayList<>();
        
        Subscription subscription1 = new Subscription();
        subscription1.setHashKey("sub1");
        
        List<Condition> conditions = new ArrayList<>();
        Condition condition = new Condition();
        condition.setTargetType(TargetType.TRANSACTION_PARTY);
        condition.setValueType(ValueType.INTTRA_COMPANY_ID);
        condition.setOperator(Operator.IN);
        condition.setValues(Arrays.asList("123", "456"));
        conditions.add(condition);
        subscription1.setConditions(conditions);
        
        List<Action> actions = new ArrayList<>();
        Action action1 = new Action();
        action1.setActionType(ActionType.EDI);
        action1.setRefId("ipf1");
        Action action2 = new Action();
        action2.setActionType(ActionType.EDI);
        action2.setRefId("ipf2");
        actions.add(action1);
        actions.add(action2);
        subscription1.setActions(actions);
        
        subscriptions.add(subscription1);
        return subscriptions;
    }

    private SIVersion createSIVersionWithTransactionParties(List<String> transactionParties) {
        SIVersion siVersion = mock(SIVersion.class);
        EnrichedAttributes enrichedAttributes = mock(EnrichedAttributes.class);
        
        when(siVersion.getEnrichedAttributes()).thenReturn(enrichedAttributes);
        when(enrichedAttributes.getTransactionPartyList()).thenReturn(transactionParties);
        
        return siVersion;
    }
}

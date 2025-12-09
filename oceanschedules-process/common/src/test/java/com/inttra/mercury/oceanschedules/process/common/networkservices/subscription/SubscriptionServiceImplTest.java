package com.inttra.mercury.oceanschedules.process.common.networkservices.subscription;

import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.oceanschedules.process.common.networkservices.NetworkServiceClient;
import com.inttra.mercury.oceanschedules.process.common.networkservices.subscription.model.Subscription;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MultivaluedMap;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class SubscriptionServiceImplTest {

    @Mock
    private NetworkServiceClient networkServiceClient;

    private ServiceDefinition serviceDefinition;
    private SubscriptionServiceImpl subscriptionService;

    private static final String BASE_SERVICE_URI = "https://subscription.example.com/api";
    private static final String MODULE_TYPE = "OceanSchedule";
    private static final String EXPECTED_SERVICE_URI = BASE_SERVICE_URI + "/" + MODULE_TYPE;
    private static final String INTTRA_COMPANY_ID = "12345";

    @Before
    public void setUp() {
        serviceDefinition = new ServiceDefinition();
        serviceDefinition.setName("subscription");
        serviceDefinition.setUri(BASE_SERVICE_URI);

        subscriptionService = new SubscriptionServiceImpl(serviceDefinition, networkServiceClient);
    }

    // ===== Constructor Tests =====

    @Test
    public void testConstructor_InitializesCorrectly() {
        // Arrange & Act
        SubscriptionServiceImpl service = new SubscriptionServiceImpl(serviceDefinition, networkServiceClient);

        // Assert
        assertNotNull(service);
    }

    @Test
    public void testConstructor_WithDifferentServiceDefinition() {
        // Arrange
        ServiceDefinition customDefinition = new ServiceDefinition();
        customDefinition.setName("custom-subscription");
        customDefinition.setUri("https://custom.example.com");

        // Act
        SubscriptionServiceImpl service = new SubscriptionServiceImpl(customDefinition, networkServiceClient);

        // Assert
        assertNotNull(service);
    }

    @Test
    public void testConstructor_BuildsCorrectServiceUri() {
        // Arrange
        ServiceDefinition definition = new ServiceDefinition();
        definition.setUri("https://test.com/api");
        ArgumentCaptor<String> uriCaptor = ArgumentCaptor.forClass(String.class);
        
        Set<Subscription> mockSubscriptions = new HashSet<>();
        when(networkServiceClient.get(anyString(), any(MultivaluedMap.class), any(GenericType.class)))
                .thenReturn(mockSubscriptions);

        // Act
        SubscriptionServiceImpl service = new SubscriptionServiceImpl(definition, networkServiceClient);
        service.getAllSubscriptions();

        // Assert
        verify(networkServiceClient).get(uriCaptor.capture(), any(MultivaluedMap.class), any(GenericType.class));
        assertTrue(uriCaptor.getValue().startsWith("https://test.com/api/OceanSchedule"));
    }

    // ===== getIndividualSubscription Tests - Success Cases =====

    @Test
    public void testGetIndividualSubscription_Found_ReturnsSubscriptions() {
        // Arrange
        Set<Subscription> expectedSubscriptions = createSubscriptionSet(3);
        
        when(networkServiceClient.get(
            eq(EXPECTED_SERVICE_URI + "/" + INTTRA_COMPANY_ID),
            any(MultivaluedMap.class),
            any(GenericType.class)
        )).thenReturn(expectedSubscriptions);

        // Act
        Set<Subscription> result = subscriptionService.getIndividualSubscription(INTTRA_COMPANY_ID);

        // Assert
        assertNotNull(result);
        assertEquals(3, result.size());
    }

    @Test
    public void testGetIndividualSubscription_CallsCorrectUrl() {
        // Arrange
        Set<Subscription> subscriptions = createSubscriptionSet(1);
        ArgumentCaptor<String> urlCaptor = ArgumentCaptor.forClass(String.class);
        
        when(networkServiceClient.get(
            anyString(),
            any(MultivaluedMap.class),
            any(GenericType.class)
        )).thenReturn(subscriptions);

        // Act
        subscriptionService.getIndividualSubscription(INTTRA_COMPANY_ID);

        // Assert
        verify(networkServiceClient).get(
            urlCaptor.capture(),
            any(MultivaluedMap.class),
            any(GenericType.class)
        );
        assertEquals(EXPECTED_SERVICE_URI + "/" + INTTRA_COMPANY_ID, urlCaptor.getValue());
    }

    @Test
    public void testGetIndividualSubscription_PassesEmptyParameters() {
        // Arrange
        Set<Subscription> subscriptions = createSubscriptionSet(1);
        ArgumentCaptor<MultivaluedMap> paramsCaptor = ArgumentCaptor.forClass(MultivaluedMap.class);
        
        when(networkServiceClient.get(
            anyString(),
            any(MultivaluedMap.class),
            any(GenericType.class)
        )).thenReturn(subscriptions);

        // Act
        subscriptionService.getIndividualSubscription(INTTRA_COMPANY_ID);

        // Assert
        verify(networkServiceClient).get(
            anyString(),
            paramsCaptor.capture(),
            any(GenericType.class)
        );
        
        MultivaluedMap<String, Integer> capturedParams = paramsCaptor.getValue();
        assertNotNull(capturedParams);
        assertTrue(capturedParams.isEmpty());
    }

    @Test
    public void testGetIndividualSubscription_SingleSubscription() {
        // Arrange
        Set<Subscription> expectedSubscriptions = createSubscriptionSet(1);
        
        when(networkServiceClient.get(
            eq(EXPECTED_SERVICE_URI + "/" + INTTRA_COMPANY_ID),
            any(MultivaluedMap.class),
            any(GenericType.class)
        )).thenReturn(expectedSubscriptions);

        // Act
        Set<Subscription> result = subscriptionService.getIndividualSubscription(INTTRA_COMPANY_ID);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    public void testGetIndividualSubscription_MultipleSubscriptions() {
        // Arrange
        Set<Subscription> expectedSubscriptions = createSubscriptionSet(10);
        
        when(networkServiceClient.get(
            eq(EXPECTED_SERVICE_URI + "/" + INTTRA_COMPANY_ID),
            any(MultivaluedMap.class),
            any(GenericType.class)
        )).thenReturn(expectedSubscriptions);

        // Act
        Set<Subscription> result = subscriptionService.getIndividualSubscription(INTTRA_COMPANY_ID);

        // Assert
        assertNotNull(result);
        assertEquals(10, result.size());
    }

    @Test
    public void testGetIndividualSubscription_DifferentCompanyIds() {
        // Arrange
        String companyId1 = "11111";
        String companyId2 = "22222";
        
        Set<Subscription> subscriptions1 = createSubscriptionSet(2);
        Set<Subscription> subscriptions2 = createSubscriptionSet(3);
        
        when(networkServiceClient.get(
            eq(EXPECTED_SERVICE_URI + "/" + companyId1),
            any(MultivaluedMap.class),
            any(GenericType.class)
        )).thenReturn(subscriptions1);
        
        when(networkServiceClient.get(
            eq(EXPECTED_SERVICE_URI + "/" + companyId2),
            any(MultivaluedMap.class),
            any(GenericType.class)
        )).thenReturn(subscriptions2);

        // Act
        Set<Subscription> result1 = subscriptionService.getIndividualSubscription(companyId1);
        Set<Subscription> result2 = subscriptionService.getIndividualSubscription(companyId2);

        // Assert
        assertEquals(2, result1.size());
        assertEquals(3, result2.size());
    }

    @Test
    public void testGetIndividualSubscription_WithSpecialCharactersInId() {
        // Arrange
        String specialId = "company-123_456";
        Set<Subscription> subscriptions = createSubscriptionSet(1);
        ArgumentCaptor<String> urlCaptor = ArgumentCaptor.forClass(String.class);
        
        when(networkServiceClient.get(
            anyString(),
            any(MultivaluedMap.class),
            any(GenericType.class)
        )).thenReturn(subscriptions);

        // Act
        subscriptionService.getIndividualSubscription(specialId);

        // Assert
        verify(networkServiceClient).get(
            urlCaptor.capture(),
            any(MultivaluedMap.class),
            any(GenericType.class)
        );
        assertTrue(urlCaptor.getValue().endsWith("/" + specialId));
    }

    // ===== getIndividualSubscription Tests - Empty/Null Cases =====

    @Test
    public void testGetIndividualSubscription_NoResults_ReturnsEmptySet() {
        // Arrange
        Set<Subscription> emptySet = Collections.emptySet();
        
        when(networkServiceClient.get(
            eq(EXPECTED_SERVICE_URI + "/" + INTTRA_COMPANY_ID),
            any(MultivaluedMap.class),
            any(GenericType.class)
        )).thenReturn(emptySet);

        // Act
        Set<Subscription> result = subscriptionService.getIndividualSubscription(INTTRA_COMPANY_ID);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    public void testGetIndividualSubscription_NullResponse_ReturnsNull() {
        // Arrange
        when(networkServiceClient.get(
            eq(EXPECTED_SERVICE_URI + "/" + INTTRA_COMPANY_ID),
            any(MultivaluedMap.class),
            any(GenericType.class)
        )).thenReturn(null);

        // Act
        Set<Subscription> result = subscriptionService.getIndividualSubscription(INTTRA_COMPANY_ID);

        // Assert
        assertNull(result);
    }

    @Test
    public void testGetIndividualSubscription_WithNullCompanyId() {
        // Arrange
        Set<Subscription> subscriptions = createSubscriptionSet(1);
        ArgumentCaptor<String> urlCaptor = ArgumentCaptor.forClass(String.class);
        
        when(networkServiceClient.get(
            anyString(),
            any(MultivaluedMap.class),
            any(GenericType.class)
        )).thenReturn(subscriptions);

        // Act
        subscriptionService.getIndividualSubscription(null);

        // Assert
        verify(networkServiceClient).get(
            urlCaptor.capture(),
            any(MultivaluedMap.class),
            any(GenericType.class)
        );
        assertTrue(urlCaptor.getValue().endsWith("/null"));
    }

    @Test
    public void testGetIndividualSubscription_WithEmptyCompanyId() {
        // Arrange
        String emptyId = "";
        Set<Subscription> subscriptions = createSubscriptionSet(1);
        ArgumentCaptor<String> urlCaptor = ArgumentCaptor.forClass(String.class);
        
        when(networkServiceClient.get(
            anyString(),
            any(MultivaluedMap.class),
            any(GenericType.class)
        )).thenReturn(subscriptions);

        // Act
        subscriptionService.getIndividualSubscription(emptyId);

        // Assert
        verify(networkServiceClient).get(
            urlCaptor.capture(),
            any(MultivaluedMap.class),
            any(GenericType.class)
        );
        assertTrue(urlCaptor.getValue().endsWith("/"));
    }

    // ===== getAllSubscriptions Tests - Success Cases =====

    @Test
    public void testGetAllSubscriptions_Found_ReturnsSubscriptions() {
        // Arrange
        Set<Subscription> expectedSubscriptions = createSubscriptionSet(5);
        
        when(networkServiceClient.get(
            eq(EXPECTED_SERVICE_URI),
            any(MultivaluedMap.class),
            any(GenericType.class)
        )).thenReturn(expectedSubscriptions);

        // Act
        Set<Subscription> result = subscriptionService.getAllSubscriptions();

        // Assert
        assertNotNull(result);
        assertEquals(5, result.size());
    }

    @Test
    public void testGetAllSubscriptions_CallsCorrectUrl() {
        // Arrange
        Set<Subscription> subscriptions = createSubscriptionSet(1);
        ArgumentCaptor<String> urlCaptor = ArgumentCaptor.forClass(String.class);
        
        when(networkServiceClient.get(
            anyString(),
            any(MultivaluedMap.class),
            any(GenericType.class)
        )).thenReturn(subscriptions);

        // Act
        subscriptionService.getAllSubscriptions();

        // Assert
        verify(networkServiceClient).get(
            urlCaptor.capture(),
            any(MultivaluedMap.class),
            any(GenericType.class)
        );
        assertEquals(EXPECTED_SERVICE_URI, urlCaptor.getValue());
    }

    @Test
    public void testGetAllSubscriptions_PassesEmptyParameters() {
        // Arrange
        Set<Subscription> subscriptions = createSubscriptionSet(1);
        ArgumentCaptor<MultivaluedMap> paramsCaptor = ArgumentCaptor.forClass(MultivaluedMap.class);
        
        when(networkServiceClient.get(
            anyString(),
            any(MultivaluedMap.class),
            any(GenericType.class)
        )).thenReturn(subscriptions);

        // Act
        subscriptionService.getAllSubscriptions();

        // Assert
        verify(networkServiceClient).get(
            anyString(),
            paramsCaptor.capture(),
            any(GenericType.class)
        );
        
        MultivaluedMap<String, Integer> capturedParams = paramsCaptor.getValue();
        assertNotNull(capturedParams);
        assertTrue(capturedParams.isEmpty());
    }

    @Test
    public void testGetAllSubscriptions_SingleSubscription() {
        // Arrange
        Set<Subscription> expectedSubscriptions = createSubscriptionSet(1);
        
        when(networkServiceClient.get(
            eq(EXPECTED_SERVICE_URI),
            any(MultivaluedMap.class),
            any(GenericType.class)
        )).thenReturn(expectedSubscriptions);

        // Act
        Set<Subscription> result = subscriptionService.getAllSubscriptions();

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    public void testGetAllSubscriptions_ManySubscriptions() {
        // Arrange
        Set<Subscription> expectedSubscriptions = createSubscriptionSet(100);
        
        when(networkServiceClient.get(
            eq(EXPECTED_SERVICE_URI),
            any(MultivaluedMap.class),
            any(GenericType.class)
        )).thenReturn(expectedSubscriptions);

        // Act
        Set<Subscription> result = subscriptionService.getAllSubscriptions();

        // Assert
        assertNotNull(result);
        assertEquals(100, result.size());
    }

    @Test
    public void testGetAllSubscriptions_CalledMultipleTimes() {
        // Arrange
        Set<Subscription> subscriptions = createSubscriptionSet(3);
        
        when(networkServiceClient.get(
            eq(EXPECTED_SERVICE_URI),
            any(MultivaluedMap.class),
            any(GenericType.class)
        )).thenReturn(subscriptions);

        // Act
        Set<Subscription> result1 = subscriptionService.getAllSubscriptions();
        Set<Subscription> result2 = subscriptionService.getAllSubscriptions();

        // Assert
        assertNotNull(result1);
        assertNotNull(result2);
        assertEquals(3, result1.size());
        assertEquals(3, result2.size());
        verify(networkServiceClient, times(2)).get(
            eq(EXPECTED_SERVICE_URI),
            any(MultivaluedMap.class),
            any(GenericType.class)
        );
    }

    // ===== getAllSubscriptions Tests - Empty/Null Cases =====

    @Test
    public void testGetAllSubscriptions_NoResults_ReturnsEmptySet() {
        // Arrange
        Set<Subscription> emptySet = Collections.emptySet();
        
        when(networkServiceClient.get(
            eq(EXPECTED_SERVICE_URI),
            any(MultivaluedMap.class),
            any(GenericType.class)
        )).thenReturn(emptySet);

        // Act
        Set<Subscription> result = subscriptionService.getAllSubscriptions();

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    public void testGetAllSubscriptions_NullResponse_ReturnsNull() {
        // Arrange
        when(networkServiceClient.get(
            eq(EXPECTED_SERVICE_URI),
            any(MultivaluedMap.class),
            any(GenericType.class)
        )).thenReturn(null);

        // Act
        Set<Subscription> result = subscriptionService.getAllSubscriptions();

        // Assert
        assertNull(result);
    }

    // ===== Exception Handling Tests =====

    @Test(expected = RuntimeException.class)
    public void testGetIndividualSubscription_NetworkException_ThrowsException() {
        // Arrange
        when(networkServiceClient.get(
            eq(EXPECTED_SERVICE_URI + "/" + INTTRA_COMPANY_ID),
            any(MultivaluedMap.class),
            any(GenericType.class)
        )).thenThrow(new RuntimeException("Network error"));

        // Act
        subscriptionService.getIndividualSubscription(INTTRA_COMPANY_ID);

        // Assert - exception expected
    }

    @Test(expected = RuntimeException.class)
    public void testGetAllSubscriptions_NetworkException_ThrowsException() {
        // Arrange
        when(networkServiceClient.get(
            eq(EXPECTED_SERVICE_URI),
            any(MultivaluedMap.class),
            any(GenericType.class)
        )).thenThrow(new RuntimeException("Network error"));

        // Act
        subscriptionService.getAllSubscriptions();

        // Assert - exception expected
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetIndividualSubscription_IllegalArgumentException_ThrowsException() {
        // Arrange
        when(networkServiceClient.get(
            anyString(),
            any(MultivaluedMap.class),
            any(GenericType.class)
        )).thenThrow(new IllegalArgumentException("Invalid company ID"));

        // Act
        subscriptionService.getIndividualSubscription(INTTRA_COMPANY_ID);

        // Assert - exception expected
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetAllSubscriptions_IllegalArgumentException_ThrowsException() {
        // Arrange
        when(networkServiceClient.get(
            eq(EXPECTED_SERVICE_URI),
            any(MultivaluedMap.class),
            any(GenericType.class)
        )).thenThrow(new IllegalArgumentException("Invalid request"));

        // Act
        subscriptionService.getAllSubscriptions();

        // Assert - exception expected
    }

    // ===== Integration Scenario Tests =====

    @Test
    public void testScenario_GetAllThenGetIndividual() {
        // Arrange
        Set<Subscription> allSubscriptions = createSubscriptionSet(10);
        Set<Subscription> individualSubscriptions = createSubscriptionSet(2);
        
        when(networkServiceClient.get(
            eq(EXPECTED_SERVICE_URI),
            any(MultivaluedMap.class),
            any(GenericType.class)
        )).thenReturn(allSubscriptions);
        
        when(networkServiceClient.get(
            eq(EXPECTED_SERVICE_URI + "/" + INTTRA_COMPANY_ID),
            any(MultivaluedMap.class),
            any(GenericType.class)
        )).thenReturn(individualSubscriptions);

        // Act
        Set<Subscription> allResult = subscriptionService.getAllSubscriptions();
        Set<Subscription> individualResult = subscriptionService.getIndividualSubscription(INTTRA_COMPANY_ID);

        // Assert
        assertNotNull(allResult);
        assertNotNull(individualResult);
        assertEquals(10, allResult.size());
        assertEquals(2, individualResult.size());
        verify(networkServiceClient, times(2)).get(
            anyString(),
            any(MultivaluedMap.class),
            any(GenericType.class)
        );
    }

    @Test
    public void testScenario_GetMultipleIndividualSubscriptions() {
        // Arrange
        String companyId1 = "111";
        String companyId2 = "222";
        String companyId3 = "333";
        
        Set<Subscription> subs1 = createSubscriptionSet(1);
        Set<Subscription> subs2 = createSubscriptionSet(2);
        Set<Subscription> subs3 = createSubscriptionSet(3);
        
        when(networkServiceClient.get(
            eq(EXPECTED_SERVICE_URI + "/" + companyId1),
            any(MultivaluedMap.class),
            any(GenericType.class)
        )).thenReturn(subs1);
        
        when(networkServiceClient.get(
            eq(EXPECTED_SERVICE_URI + "/" + companyId2),
            any(MultivaluedMap.class),
            any(GenericType.class)
        )).thenReturn(subs2);
        
        when(networkServiceClient.get(
            eq(EXPECTED_SERVICE_URI + "/" + companyId3),
            any(MultivaluedMap.class),
            any(GenericType.class)
        )).thenReturn(subs3);

        // Act
        Set<Subscription> result1 = subscriptionService.getIndividualSubscription(companyId1);
        Set<Subscription> result2 = subscriptionService.getIndividualSubscription(companyId2);
        Set<Subscription> result3 = subscriptionService.getIndividualSubscription(companyId3);

        // Assert
        assertEquals(1, result1.size());
        assertEquals(2, result2.size());
        assertEquals(3, result3.size());
        verify(networkServiceClient, times(3)).get(
            anyString(),
            any(MultivaluedMap.class),
            any(GenericType.class)
        );
    }

    @Test
    public void testScenario_SameCompanyIdRepeatedCalls() {
        // Arrange
        Set<Subscription> subscriptions = createSubscriptionSet(5);
        
        when(networkServiceClient.get(
            eq(EXPECTED_SERVICE_URI + "/" + INTTRA_COMPANY_ID),
            any(MultivaluedMap.class),
            any(GenericType.class)
        )).thenReturn(subscriptions);

        // Act
        Set<Subscription> result1 = subscriptionService.getIndividualSubscription(INTTRA_COMPANY_ID);
        Set<Subscription> result2 = subscriptionService.getIndividualSubscription(INTTRA_COMPANY_ID);
        Set<Subscription> result3 = subscriptionService.getIndividualSubscription(INTTRA_COMPANY_ID);

        // Assert
        assertEquals(5, result1.size());
        assertEquals(5, result2.size());
        assertEquals(5, result3.size());
        verify(networkServiceClient, times(3)).get(
            eq(EXPECTED_SERVICE_URI + "/" + INTTRA_COMPANY_ID),
            any(MultivaluedMap.class),
            any(GenericType.class)
        );
    }

    // ===== Helper Methods =====

    private Set<Subscription> createSubscriptionSet(int count) {
        Set<Subscription> subscriptions = new HashSet<>();
        for (int i = 1; i <= count; i++) {
            Subscription subscription = createSubscription(i);
            subscriptions.add(subscription);
        }
        return subscriptions;
    }

    private Subscription createSubscription(int id) {
        return Subscription.builder()
                .hashKey("hash-key-" + id)
                .inttraCompanyId(Integer.valueOf(INTTRA_COMPANY_ID) + id)
                .moduleType(MODULE_TYPE)
                .activeFlag(true)
                .build();
    }
}

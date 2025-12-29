package com.inttra.mercury.bl.networkservices.providers;

import com.inttra.mercury.bl.networkservices.NetworkServiceClient;
import com.inttra.mercury.bl.networkservices.providers.model.ProviderInvocation;
import com.inttra.mercury.bl.networkservices.providers.model.ProviderType;
import com.inttra.mercury.config.ServiceDefinition;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MultivaluedHashMap;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;


@RunWith(MockitoJUnitRunner.class)
public class ProvidersServiceImplTest {

    @Mock
    private NetworkServiceClient networkServiceClient;

    private ServiceDefinition serviceDefinition;
    private ProvidersServiceImpl providersService;

    private static final String SERVICE_URI = "https://providers.example.com/api";
    private static final Integer INTTRA_COMPANY_ID = 12345;

    @Before
    public void setUp() {
        serviceDefinition = new ServiceDefinition();
        serviceDefinition.setName("provides-get-latest-status");
        serviceDefinition.setUri(SERVICE_URI);

        providersService = new ProvidersServiceImpl(serviceDefinition, networkServiceClient);
    }

    @Test
    public void testConstructor_InitializesCorrectly() {
        // Arrange & Act
        ProvidersServiceImpl service = new ProvidersServiceImpl(serviceDefinition, networkServiceClient);

        // Assert
        assertNotNull(service);
    }

    @Test
    public void testConstructor_WithDifferentServiceDefinition() {
        // Arrange
        ServiceDefinition customDefinition = new ServiceDefinition();
        customDefinition.setName("custom-provider-service");
        customDefinition.setUri("https://custom.example.com");

        // Act
        ProvidersServiceImpl service = new ProvidersServiceImpl(customDefinition, networkServiceClient);

        // Assert
        assertNotNull(service);
    }

    @Test
    public void testGetProviderInvocations_ReturnsListOfInvocations() {
        // Arrange
        List<ProviderInvocation> expectedInvocations = Arrays.asList(
                createProviderInvocation(1, 100, 200, "ACTIVE"),
                createProviderInvocation(2, 101, 201, "PENDING")
        );

        when(networkServiceClient.get(
                eq(SERVICE_URI),
                any(MultivaluedHashMap.class),
                any(GenericType.class)
        )).thenReturn(Optional.of(expectedInvocations));

        // Act
        List<ProviderInvocation> result = providersService.getProviderInvocations(INTTRA_COMPANY_ID);

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals(1, result.get(0).getId());
        assertEquals("ACTIVE", result.get(0).getStatus());
        assertEquals(2, result.get(1).getId());
        assertEquals("PENDING", result.get(1).getStatus());
    }

    @Test
    public void testGetProviderInvocations_ReturnsEmptyList_WhenNoInvocationsFound() {
        // Arrange
        when(networkServiceClient.get(
                eq(SERVICE_URI),
                any(MultivaluedHashMap.class),
                any(GenericType.class)
        )).thenReturn(Optional.empty());

        // Act
        List<ProviderInvocation> result = providersService.getProviderInvocations(INTTRA_COMPANY_ID);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    public void testGetProviderInvocations_UsesCorrectServiceUri() {
        // Arrange
        when(networkServiceClient.get(
                eq(SERVICE_URI),
                any(MultivaluedHashMap.class),
                any(GenericType.class)
        )).thenReturn(Optional.of(Collections.emptyList()));

        // Act
        providersService.getProviderInvocations(INTTRA_COMPANY_ID);

        // Assert
        verify(networkServiceClient).get(
                eq(SERVICE_URI),
                any(MultivaluedHashMap.class),
                any(GenericType.class)
        );
    }

    @Test
    public void testGetProviderInvocations_SetsCorrectQueryParameters() {
        // Arrange
        when(networkServiceClient.get(
                eq(SERVICE_URI),
                any(MultivaluedHashMap.class),
                any(GenericType.class)
        )).thenReturn(Optional.of(Collections.emptyList()));

        // Act
        providersService.getProviderInvocations(INTTRA_COMPANY_ID);

        // Assert
        ArgumentCaptor<MultivaluedHashMap> paramsCaptor = ArgumentCaptor.forClass(MultivaluedHashMap.class);
        verify(networkServiceClient).get(
                eq(SERVICE_URI),
                paramsCaptor.capture(),
                any(GenericType.class)
        );

        MultivaluedHashMap<String, String> capturedParams = paramsCaptor.getValue();
        assertNotNull(capturedParams);
        assertTrue(capturedParams.containsKey("providertype"));
        assertTrue(capturedParams.containsKey("requestorInttraCompanyId"));
        assertEquals(ProviderType.EBillOfLadingProvider.name(), capturedParams.getFirst("providertype"));
        assertEquals(String.valueOf(INTTRA_COMPANY_ID), capturedParams.getFirst("requestorInttraCompanyId"));
    }

    @Test
    public void testGetProviderInvocations_SetsProviderTypeParameter() {
        // Arrange
        when(networkServiceClient.get(
                eq(SERVICE_URI),
                any(MultivaluedHashMap.class),
                any(GenericType.class)
        )).thenReturn(Optional.of(Collections.emptyList()));

        // Act
        providersService.getProviderInvocations(INTTRA_COMPANY_ID);

        // Assert
        ArgumentCaptor<MultivaluedHashMap> paramsCaptor = ArgumentCaptor.forClass(MultivaluedHashMap.class);
        verify(networkServiceClient).get(
                eq(SERVICE_URI),
                paramsCaptor.capture(),
                any(GenericType.class)
        );

        MultivaluedHashMap<String, String> capturedParams = paramsCaptor.getValue();
        List<String> providerTypes = capturedParams.get("providertype");
        assertNotNull(providerTypes);
        assertEquals(1, providerTypes.size());
        assertEquals("EBillOfLadingProvider", providerTypes.get(0));
    }

    @Test
    public void testGetProviderInvocations_SetsRequestorInttraCompanyIdParameter() {
        // Arrange
        Integer customCompanyId = 99999;
        when(networkServiceClient.get(
                eq(SERVICE_URI),
                any(MultivaluedHashMap.class),
                any(GenericType.class)
        )).thenReturn(Optional.of(Collections.emptyList()));

        // Act
        providersService.getProviderInvocations(customCompanyId);

        // Assert
        ArgumentCaptor<MultivaluedHashMap> paramsCaptor = ArgumentCaptor.forClass(MultivaluedHashMap.class);
        verify(networkServiceClient).get(
                eq(SERVICE_URI),
                paramsCaptor.capture(),
                any(GenericType.class)
        );

        MultivaluedHashMap<String, String> capturedParams = paramsCaptor.getValue();
        List<String> companyIds = capturedParams.get("requestorInttraCompanyId");
        assertNotNull(companyIds);
        assertEquals(1, companyIds.size());
        assertEquals("99999", companyIds.get(0));
    }

    @Test
    public void testGetProviderInvocations_ReturnsSingleInvocation() {
        // Arrange
        ProviderInvocation singleInvocation = createProviderInvocation(1, 100, 200, "COMPLETED");

        when(networkServiceClient.get(
                eq(SERVICE_URI),
                any(MultivaluedHashMap.class),
                any(GenericType.class)
        )).thenReturn(Optional.of(Collections.singletonList(singleInvocation)));

        // Act
        List<ProviderInvocation> result = providersService.getProviderInvocations(INTTRA_COMPANY_ID);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(1, result.get(0).getId());
        assertEquals("COMPLETED", result.get(0).getStatus());
    }

    @Test
    public void testGetProviderInvocations_ReturnsMultipleInvocations() {
        // Arrange
        List<ProviderInvocation> multipleInvocations = Arrays.asList(
                createProviderInvocation(1, 100, 200, "ACTIVE"),
                createProviderInvocation(2, 101, 201, "PENDING"),
                createProviderInvocation(3, 102, 202, "COMPLETED"),
                createProviderInvocation(4, 103, 203, "FAILED")
        );

        when(networkServiceClient.get(
                eq(SERVICE_URI),
                any(MultivaluedHashMap.class),
                any(GenericType.class)
        )).thenReturn(Optional.of(multipleInvocations));

        // Act
        List<ProviderInvocation> result = providersService.getProviderInvocations(INTTRA_COMPANY_ID);

        // Assert
        assertNotNull(result);
        assertEquals(4, result.size());
        assertEquals("ACTIVE", result.get(0).getStatus());
        assertEquals("PENDING", result.get(1).getStatus());
        assertEquals("COMPLETED", result.get(2).getStatus());
        assertEquals("FAILED", result.get(3).getStatus());
    }

    @Test
    public void testGetProviderInvocations_WithDifferentCompanyId() {
        // Arrange
        Integer differentCompanyId = 54321;
        List<ProviderInvocation> invocations = Collections.singletonList(
                createProviderInvocation(1, 100, 200, "ACTIVE")
        );

        when(networkServiceClient.get(
                eq(SERVICE_URI),
                any(MultivaluedHashMap.class),
                any(GenericType.class)
        )).thenReturn(Optional.of(invocations));

        // Act
        List<ProviderInvocation> result = providersService.getProviderInvocations(differentCompanyId);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());

        ArgumentCaptor<MultivaluedHashMap> paramsCaptor = ArgumentCaptor.forClass(MultivaluedHashMap.class);
        verify(networkServiceClient).get(
                eq(SERVICE_URI),
                paramsCaptor.capture(),
                any(GenericType.class)
        );

        MultivaluedHashMap<String, String> capturedParams = paramsCaptor.getValue();
        assertEquals("54321", capturedParams.getFirst("requestorInttraCompanyId"));
    }

    @Test
    public void testGetProviderInvocations_CallsClientGetOnce() {
        // Arrange
        when(networkServiceClient.get(
                eq(SERVICE_URI),
                any(MultivaluedHashMap.class),
                any(GenericType.class)
        )).thenReturn(Optional.of(Collections.emptyList()));

        // Act
        providersService.getProviderInvocations(INTTRA_COMPANY_ID);

        // Assert
        verify(networkServiceClient, times(1)).get(
                eq(SERVICE_URI),
                any(MultivaluedHashMap.class),
                any(GenericType.class)
        );
    }

    @Test
    public void testGetProviderInvocations_WithZeroCompanyId() {
        // Arrange
        Integer zeroCompanyId = 0;
        when(networkServiceClient.get(
                eq(SERVICE_URI),
                any(MultivaluedHashMap.class),
                any(GenericType.class)
        )).thenReturn(Optional.of(Collections.emptyList()));

        // Act
        List<ProviderInvocation> result = providersService.getProviderInvocations(zeroCompanyId);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());

        ArgumentCaptor<MultivaluedHashMap> paramsCaptor = ArgumentCaptor.forClass(MultivaluedHashMap.class);
        verify(networkServiceClient).get(
                eq(SERVICE_URI),
                paramsCaptor.capture(),
                any(GenericType.class)
        );

        MultivaluedHashMap<String, String> capturedParams = paramsCaptor.getValue();
        assertEquals("0", capturedParams.getFirst("requestorInttraCompanyId"));
    }

    @Test
    public void testGetProviderInvocations_WithNegativeCompanyId() {
        // Arrange
        Integer negativeCompanyId = -123;
        when(networkServiceClient.get(
                eq(SERVICE_URI),
                any(MultivaluedHashMap.class),
                any(GenericType.class)
        )).thenReturn(Optional.of(Collections.emptyList()));

        // Act
        List<ProviderInvocation> result = providersService.getProviderInvocations(negativeCompanyId);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());

        ArgumentCaptor<MultivaluedHashMap> paramsCaptor = ArgumentCaptor.forClass(MultivaluedHashMap.class);
        verify(networkServiceClient).get(
                eq(SERVICE_URI),
                paramsCaptor.capture(),
                any(GenericType.class)
        );

        MultivaluedHashMap<String, String> capturedParams = paramsCaptor.getValue();
        assertEquals("-123", capturedParams.getFirst("requestorInttraCompanyId"));
    }

    @Test
    public void testGetProviderInvocations_ReturnsEmptyListNotNull() {
        // Arrange
        when(networkServiceClient.get(
                eq(SERVICE_URI),
                any(MultivaluedHashMap.class),
                any(GenericType.class)
        )).thenReturn(Optional.empty());

        // Act
        List<ProviderInvocation> result = providersService.getProviderInvocations(INTTRA_COMPANY_ID);

        // Assert
        assertNotNull(result);
        assertEquals(0, result.size());
    }

    @Test
    public void testGetProviderInvocations_WithServiceDefinitionFromConstructor() {
        // Arrange
        String customUri = "https://different-provider-service.com/api";
        ServiceDefinition customServiceDefinition = new ServiceDefinition();
        customServiceDefinition.setName("custom-provider-service");
        customServiceDefinition.setUri(customUri);

        ProvidersServiceImpl customService = new ProvidersServiceImpl(customServiceDefinition, networkServiceClient);

        when(networkServiceClient.get(
                eq(customUri),
                any(MultivaluedHashMap.class),
                any(GenericType.class)
        )).thenReturn(Optional.of(Collections.emptyList()));

        // Act
        customService.getProviderInvocations(INTTRA_COMPANY_ID);

        // Assert
        verify(networkServiceClient).get(
                eq(customUri),
                any(MultivaluedHashMap.class),
                any(GenericType.class)
        );
    }

    @Test
    public void testGetProviderInvocations_ReturnsInvocationsWithAllFields() {
        // Arrange
        Date now = new Date();
        ProviderInvocation fullInvocation = ProviderInvocation.builder()
                .id(1)
                .providerType(ProviderType.EBillOfLadingProvider)
                .providerNetworkParticipantId(100)
                .requestorNetworkParticipantId(200)
                .requestId("REQ123")
                .status("ACTIVE")
                .statusDisplayValue("Active")
                .responseId("RESP123")
                .active(true)
                .createdDate(now)
                .createdBy("testuser")
                .lastModifiedDate(now)
                .lastModifiedBy("testuser")
                .build();

        when(networkServiceClient.get(
                eq(SERVICE_URI),
                any(MultivaluedHashMap.class),
                any(GenericType.class)
        )).thenReturn(Optional.of(Collections.singletonList(fullInvocation)));

        // Act
        List<ProviderInvocation> result = providersService.getProviderInvocations(INTTRA_COMPANY_ID);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        ProviderInvocation resultInvocation = result.get(0);
        assertEquals(1, resultInvocation.getId());
        assertEquals(ProviderType.EBillOfLadingProvider, resultInvocation.getProviderType());
        assertEquals(100, resultInvocation.getProviderNetworkParticipantId());
        assertEquals(200, resultInvocation.getRequestorNetworkParticipantId());
        assertEquals("REQ123", resultInvocation.getRequestId());
        assertEquals("ACTIVE", resultInvocation.getStatus());
        assertEquals("Active", resultInvocation.getStatusDisplayValue());
        assertEquals("RESP123", resultInvocation.getResponseId());
        assertTrue(resultInvocation.isActive());
        assertEquals(now, resultInvocation.getCreatedDate());
        assertEquals("testuser", resultInvocation.getCreatedBy());
        assertEquals(now, resultInvocation.getLastModifiedDate());
        assertEquals("testuser", resultInvocation.getLastModifiedBy());
    }

    @Test
    public void testGetProviderInvocations_MultipleCallsWithSameCompanyId() {
        // Arrange
        List<ProviderInvocation> invocations = Collections.singletonList(
                createProviderInvocation(1, 100, 200, "ACTIVE")
        );

        when(networkServiceClient.get(
                eq(SERVICE_URI),
                any(MultivaluedHashMap.class),
                any(GenericType.class)
        )).thenReturn(Optional.of(invocations));

        // Act
        List<ProviderInvocation> result1 = providersService.getProviderInvocations(INTTRA_COMPANY_ID);
        List<ProviderInvocation> result2 = providersService.getProviderInvocations(INTTRA_COMPANY_ID);

        // Assert
        assertNotNull(result1);
        assertNotNull(result2);
        assertEquals(1, result1.size());
        assertEquals(1, result2.size());
        verify(networkServiceClient, times(2)).get(
                eq(SERVICE_URI),
                any(MultivaluedHashMap.class),
                any(GenericType.class)
        );
    }

    // Helper methods

    private ProviderInvocation createProviderInvocation(int id, int providerNetworkParticipantId, 
                                                        int requestorNetworkParticipantId, String status) {
        return ProviderInvocation.builder()
                .id(id)
                .providerType(ProviderType.EBillOfLadingProvider)
                .providerNetworkParticipantId(providerNetworkParticipantId)
                .requestorNetworkParticipantId(requestorNetworkParticipantId)
                .requestId("REQ" + id)
                .status(status)
                .active(true)
                .createdDate(new Date())
                .createdBy("testuser")
                .build();
    }
}

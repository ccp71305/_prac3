package com.inttra.mercury.networkparticipant.service;

import com.inttra.mercury.integrationprofileformat.model.SubscriptionIPF;
import com.inttra.mercury.model.ParticipantIdentifier;
import com.inttra.mercury.model.ParticipantIdentifierType;
import com.inttra.mercury.networkparticipant.model.ModuleType;
import com.inttra.mercury.networkparticipant.model.NetworkFunction;
import com.inttra.mercury.networkparticipant.model.NetworkFunctionCodeType;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.model.NetworkParticipantSearchAttributes;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for NetworkParticipantReadService
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("NetworkParticipantReadService - Unit Tests")
class NetworkParticipantReadServiceUnitTest {

    @Mock
    private NetworkParticipantService networkParticipantService;

    @InjectMocks
    private NetworkParticipantReadService readService;

    private NetworkParticipant testCarrierParticipant;
    private NetworkParticipant testCustomerParticipant;
    private ParticipantIdentifier testIdentifier;

    @BeforeEach
    void setUp() {
        // Create test carrier participant
        testCarrierParticipant = NetworkParticipant.builder()
                .id(1)
                .inttraCompanyId(100)
                .name("Test Carrier")
                .networkFunction(Arrays.asList(
                        NetworkFunction.builder()
                                .functionCode(NetworkFunctionCodeType.Carrier_VO)
                                .active(true)
                                .build()
                ))
                .build();

        // Create test customer participant
        testCustomerParticipant = NetworkParticipant.builder()
                .id(2)
                .inttraCompanyId(200)
                .name("Test Customer")
                .networkFunction(Arrays.asList(
                        NetworkFunction.builder()
                                .functionCode(NetworkFunctionCodeType.Shipper)
                                .active(true)
                                .build()
                ))
                .build();

        // Create test identifier
        testIdentifier = ParticipantIdentifier.builder()
                .type(ParticipantIdentifierType.INTTRACompanyId)
                .inttraCompanyId("100")
                .build();
    }

    @Test
    @DisplayName("getNetworkParticipantById - with valid ID - should return participant")
    void getNetworkParticipantById_withValidId_shouldReturnParticipant() {
        // Given
        when(networkParticipantService.getNetworkParticipantById(1))
                .thenReturn(Optional.of(testCarrierParticipant));

        // When
        Optional<NetworkParticipant> result = readService.getNetworkParticipantById(1);

        // Then
        assertTrue(result.isPresent());
        assertEquals(testCarrierParticipant, result.get());
        verify(networkParticipantService, times(1)).getNetworkParticipantById(1);
    }

    @Test
    @DisplayName("getNetworkParticipantById - with non-existing ID - should return empty")
    void getNetworkParticipantById_withNonExistingId_shouldReturnEmpty() {
        // Given
        when(networkParticipantService.getNetworkParticipantById(999))
                .thenReturn(Optional.empty());

        // When
        Optional<NetworkParticipant> result = readService.getNetworkParticipantById(999);

        // Then
        assertTrue(result.isEmpty());
        verify(networkParticipantService, times(1)).getNetworkParticipantById(999);
    }

    @Test
    @DisplayName("getNetworkParticipantByINTTRACompanyId - with valid company ID - should return participant")
    void getNetworkParticipantByINTTRACompanyId_withValidCompanyId_shouldReturnParticipant() {
        // Given
        when(networkParticipantService.getNetworkParticipant(any(ParticipantIdentifier.class)))
                .thenReturn(Optional.of(testCarrierParticipant));

        // When
        Optional<NetworkParticipant> result = readService.getNetworkParticipantByINTTRACompanyId(100);

        // Then
        assertTrue(result.isPresent());
        assertEquals(testCarrierParticipant, result.get());
        verify(networkParticipantService, times(1)).getNetworkParticipant(any(ParticipantIdentifier.class));
    }

    @Test
    @DisplayName("getNetworkParticipantByINTTRACompanyId - with non-existing company ID - should return empty")
    void getNetworkParticipantByINTTRACompanyId_withNonExistingCompanyId_shouldReturnEmpty() {
        // Given
        when(networkParticipantService.getNetworkParticipant(any(ParticipantIdentifier.class)))
                .thenReturn(Optional.empty());

        // When
        Optional<NetworkParticipant> result = readService.getNetworkParticipantByINTTRACompanyId(999);

        // Then
        assertTrue(result.isEmpty());
        verify(networkParticipantService, times(1)).getNetworkParticipant(any(ParticipantIdentifier.class));
    }

    @Test
    @DisplayName("getNetworkParticipant - with valid identifier - should return participant")
    void getNetworkParticipant_withValidIdentifier_shouldReturnParticipant() {
        // Given
        when(networkParticipantService.getNetworkParticipant(testIdentifier))
                .thenReturn(Optional.of(testCarrierParticipant));

        // When
        Optional<NetworkParticipant> result = readService.getNetworkParticipant(testIdentifier);

        // Then
        assertTrue(result.isPresent());
        assertEquals(testCarrierParticipant, result.get());
        verify(networkParticipantService, times(1)).getNetworkParticipant(testIdentifier);
    }

    @Test
    @DisplayName("getNetworkParticipant - with null identifier - should return empty")
    void getNetworkParticipant_withNullIdentifier_shouldReturnEmpty() {
        // Given
        ParticipantIdentifier nullIdentifier = null;
        when(networkParticipantService.getNetworkParticipant(nullIdentifier))
                .thenReturn(Optional.empty());

        // When
        Optional<NetworkParticipant> result = readService.getNetworkParticipant(nullIdentifier);

        // Then
        assertTrue(result.isEmpty());
        verify(networkParticipantService, times(1)).getNetworkParticipant(nullIdentifier);
    }

    @Test
    @DisplayName("getNetworkParticipantChildren - with parent having children - should return children list")
    void getNetworkParticipantChildren_withParentHavingChildren_shouldReturnChildrenList() {
        // Given
        List<NetworkParticipant> children = Arrays.asList(testCarrierParticipant, testCustomerParticipant);
        when(networkParticipantService.getNetworkParticipantChildren(1))
                .thenReturn(children);

        // When
        List<NetworkParticipant> result = readService.getNetworkParticipantChildren(1);

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals(children, result);
        verify(networkParticipantService, times(1)).getNetworkParticipantChildren(1);
    }

    @Test
    @DisplayName("getNetworkParticipantChildren - with parent having no children - should return empty list")
    void getNetworkParticipantChildren_withParentHavingNoChildren_shouldReturnEmptyList() {
        // Given
        when(networkParticipantService.getNetworkParticipantChildren(999))
                .thenReturn(Collections.emptyList());

        // When
        List<NetworkParticipant> result = readService.getNetworkParticipantChildren(999);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(networkParticipantService, times(1)).getNetworkParticipantChildren(999);
    }

    @Test
    @DisplayName("getChildrenNetworkParticipantIds - with parent having children - should return children IDs")
    void getChildrenNetworkParticipantIds_withParentHavingChildren_shouldReturnChildrenIds() {
        // Given
        List<Integer> childrenIds = Arrays.asList(10, 20, 30);
        when(networkParticipantService.getChildrenNetworkParticipantIds(1))
                .thenReturn(childrenIds);

        // When
        List<Integer> result = readService.getChildrenNetworkParticipantIds(1);

        // Then
        assertNotNull(result);
        assertEquals(3, result.size());
        assertEquals(childrenIds, result);
        verify(networkParticipantService, times(1)).getChildrenNetworkParticipantIds(1);
    }

    @Test
    @DisplayName("getChildrenNetworkParticipantIds - with parent having no children - should return empty list")
    void getChildrenNetworkParticipantIds_withParentHavingNoChildren_shouldReturnEmptyList() {
        // Given
        when(networkParticipantService.getChildrenNetworkParticipantIds(999))
                .thenReturn(Collections.emptyList());

        // When
        List<Integer> result = readService.getChildrenNetworkParticipantIds(999);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(networkParticipantService, times(1)).getChildrenNetworkParticipantIds(999);
    }

    @Test
    @DisplayName("getSubModuleEntitlements - with valid module type and participant ID - should return entitlements")
    void getSubModuleEntitlements_withValidModuleTypeAndParticipantId_shouldReturnEntitlements() {
        // Given
        Map<String, String> entitlements = new HashMap<>();
        entitlements.put("module1", "enabled");
        entitlements.put("module2", "disabled");
        when(networkParticipantService.getSubmoduleEntitlements(ModuleType.Network, 1))
                .thenReturn(entitlements);

        // When
        Map<String, String> result = readService.getSubModuleEntitlements(ModuleType.Network, 1);

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("enabled", result.get("module1"));
        assertEquals("disabled", result.get("module2"));
        verify(networkParticipantService, times(1)).getSubmoduleEntitlements(ModuleType.Network, 1);
    }

    @Test
    @DisplayName("getSubModuleEntitlements - with no entitlements - should return empty map")
    void getSubModuleEntitlements_withNoEntitlements_shouldReturnEmptyMap() {
        // Given
        when(networkParticipantService.getSubmoduleEntitlements(ModuleType.Network, 999))
                .thenReturn(Collections.emptyMap());

        // When
        Map<String, String> result = readService.getSubModuleEntitlements(ModuleType.Network, 999);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(networkParticipantService, times(1)).getSubmoduleEntitlements(ModuleType.Network, 999);
    }

    @Test
    @DisplayName("searchNetworkParticipant - with search attributes - should return matching participants")
    void searchNetworkParticipant_withSearchAttributes_shouldReturnMatchingParticipants() {
        // Given
        NetworkParticipantSearchAttributes searchAttributes = NetworkParticipantSearchAttributes.builder()
                .name("Test")
                .build();
        List<NetworkParticipant> searchResults = Arrays.asList(testCarrierParticipant, testCustomerParticipant);
        when(networkParticipantService.searchNetworkParticipant(searchAttributes))
                .thenReturn(searchResults);

        // When
        List<NetworkParticipant> result = readService.searchNetworkParticipant(searchAttributes);

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals(searchResults, result);
        verify(networkParticipantService, times(1)).searchNetworkParticipant(searchAttributes);
    }

    @Test
    @DisplayName("searchNetworkParticipant - with no matching results - should return empty list")
    void searchNetworkParticipant_withNoMatchingResults_shouldReturnEmptyList() {
        // Given
        NetworkParticipantSearchAttributes searchAttributes = NetworkParticipantSearchAttributes.builder()
                .name("NonExistent")
                .build();
        when(networkParticipantService.searchNetworkParticipant(searchAttributes))
                .thenReturn(Collections.emptyList());

        // When
        List<NetworkParticipant> result = readService.searchNetworkParticipant(searchAttributes);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(networkParticipantService, times(1)).searchNetworkParticipant(searchAttributes);
    }

    @Test
    @DisplayName("getSubscriptionIPF - with valid IPF ID - should return subscription")
    void getSubscriptionIPF_withValidIpfId_shouldReturnSubscription() {
        // Given
        SubscriptionIPF subscriptionIPF = SubscriptionIPF.builder()
                .networkParticipantId(1)
                .integrationProfileFormatId(123)
                .active(true)
                .build();
        when(networkParticipantService.getSubscriptionIPF("ipf-123"))
                .thenReturn(subscriptionIPF);

        // When
        SubscriptionIPF result = readService.getSubscriptionIPF("ipf-123");

        // Then
        assertNotNull(result);
        assertEquals(123, result.getIntegrationProfileFormatId());
        verify(networkParticipantService, times(1)).getSubscriptionIPF("ipf-123");
    }

    @Test
    @DisplayName("getSubscriptionIPF - with null IPF ID - should return null")
    void getSubscriptionIPF_withNullIpfId_shouldReturnNull() {
        // Given
        when(networkParticipantService.getSubscriptionIPF(null))
                .thenReturn(null);

        // When
        SubscriptionIPF result = readService.getSubscriptionIPF(null);

        // Then
        assertEquals(null, result);
        verify(networkParticipantService, times(1)).getSubscriptionIPF(null);
    }

    @Test
    @DisplayName("validateAndGetCarrierNetworkParticipant - with valid carrier ID - should return carrier participant")
    void validateAndGetCarrierNetworkParticipant_withValidCarrierId_shouldReturnCarrierParticipant() {
        // Given
        when(networkParticipantService.getNetworkParticipantById(1))
                .thenReturn(Optional.of(testCarrierParticipant));

        // When
        Optional<NetworkParticipant> result = readService.validateAndGetCarrierNetworkParticipant(1L);

        // Then
        assertTrue(result.isPresent());
        assertEquals(testCarrierParticipant, result.get());
        assertTrue(result.get().hasCarrierFunctions());
        verify(networkParticipantService, times(1)).getNetworkParticipantById(1);
    }

    @Test
    @DisplayName("validateAndGetCarrierNetworkParticipant - with null ID - should throw WebApplicationException")
    void validateAndGetCarrierNetworkParticipant_withNullId_shouldThrowWebApplicationException() {
        // When/Then
        WebApplicationException exception = assertThrows(WebApplicationException.class, () ->
                readService.validateAndGetCarrierNetworkParticipant(null)
        );

        assertEquals("Invalid carrier network participant ID: null", exception.getMessage());
        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
    }

    @Test
    @DisplayName("validateAndGetCarrierNetworkParticipant - with zero ID - should throw WebApplicationException")
    void validateAndGetCarrierNetworkParticipant_withZeroId_shouldThrowWebApplicationException() {
        // When/Then
        WebApplicationException exception = assertThrows(WebApplicationException.class, () ->
                readService.validateAndGetCarrierNetworkParticipant(0L)
        );

        assertEquals("Invalid carrier network participant ID: 0", exception.getMessage());
        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
    }

    @Test
    @DisplayName("validateAndGetCarrierNetworkParticipant - with negative ID - should throw WebApplicationException")
    void validateAndGetCarrierNetworkParticipant_withNegativeId_shouldThrowWebApplicationException() {
        // When/Then
        WebApplicationException exception = assertThrows(WebApplicationException.class, () ->
                readService.validateAndGetCarrierNetworkParticipant(-1L)
        );

        assertEquals("Invalid carrier network participant ID: -1", exception.getMessage());
        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
    }

    @Test
    @DisplayName("validateAndGetCarrierNetworkParticipant - with non-existing ID - should throw WebApplicationException")
    void validateAndGetCarrierNetworkParticipant_withNonExistingId_shouldThrowWebApplicationException() {
        // Given
        when(networkParticipantService.getNetworkParticipantById(999))
                .thenReturn(Optional.empty());

        // When/Then
        WebApplicationException exception = assertThrows(WebApplicationException.class, () ->
                readService.validateAndGetCarrierNetworkParticipant(999L)
        );

        assertEquals("Network participant not found with ID: 999", exception.getMessage());
        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        verify(networkParticipantService, times(1)).getNetworkParticipantById(999);
    }

    @Test
    @DisplayName("validateAndGetCarrierNetworkParticipant - with non-carrier participant - should throw WebApplicationException")
    void validateAndGetCarrierNetworkParticipant_withNonCarrierParticipant_shouldThrowWebApplicationException() {
        // Given
        when(networkParticipantService.getNetworkParticipantById(2))
                .thenReturn(Optional.of(testCustomerParticipant));

        // When/Then
        WebApplicationException exception = assertThrows(WebApplicationException.class, () ->
                readService.validateAndGetCarrierNetworkParticipant(2L)
        );

        assertEquals("Network participant with ID: 2 does not have carrier functions", exception.getMessage());
        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        assertFalse(testCustomerParticipant.hasCarrierFunctions());
        verify(networkParticipantService, times(1)).getNetworkParticipantById(2);
    }

    @Test
    @DisplayName("validateAndGetCarrierNetworkParticipant - with participant without functions - should throw WebApplicationException")
    void validateAndGetCarrierNetworkParticipant_withParticipantWithoutFunctions_shouldThrowWebApplicationException() {
        // Given
        NetworkParticipant participantWithoutFunctions = NetworkParticipant.builder()
                .id(3)
                .inttraCompanyId(300)
                .name("Test Participant No Functions")
                .networkFunction(Collections.emptyList())
                .build();
        when(networkParticipantService.getNetworkParticipantById(3))
                .thenReturn(Optional.of(participantWithoutFunctions));

        // When/Then
        WebApplicationException exception = assertThrows(WebApplicationException.class, () ->
                readService.validateAndGetCarrierNetworkParticipant(3L)
        );

        assertEquals("Network participant with ID: 3 does not have carrier functions", exception.getMessage());
        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        assertFalse(participantWithoutFunctions.hasCarrierFunctions());
        verify(networkParticipantService, times(1)).getNetworkParticipantById(3);
    }
}

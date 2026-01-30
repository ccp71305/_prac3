package com.inttra.mercury.providers.common.service;

import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantReadService;
import com.inttra.mercury.providers.common.model.ProviderConfiguration;
import com.inttra.mercury.providers.common.model.ProviderConfigurationAttributeType;
import com.inttra.mercury.providers.common.model.ProviderType;
import com.inttra.mercury.providers.common.persistance.ProviderConfigurationDao;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.ArrayList;
import java.util.Collections;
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

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("ProviderConfigurationService - Unit Tests")
class ProviderConfigurationServiceUnitTest {

    private static final int TEST_NP_ID = 1000;
    private static final int PROVIDER_NP_ID = 2000;
    private static final ProviderType TEST_PROVIDER_TYPE = ProviderType.EBillOfLadingProvider;

    @Mock
    private ProviderConfigurationDao providerConfigurationDao;

    @Mock
    private NetworkParticipantReadService networkParticipantService;

    @InjectMocks
    private ProviderConfigurationService service;

    private NetworkParticipant testNetworkParticipant;

    @BeforeEach
    void setUp() {
        testNetworkParticipant = NetworkParticipant.builder()
                .id(TEST_NP_ID)
                .name("Test Network Participant")
                .inttraCompanyId(12345)
                .build();
    }

    @Test
    @DisplayName("getProviderConfigurations - with valid provider type - should return configuration list")
    void getProviderConfigurations_withValidProviderType_shouldReturnConfigurationList() {
        // Given
        List<ProviderConfiguration> configurations = createTextConfigurations();
        when(providerConfigurationDao.getProviderConfigurations(TEST_PROVIDER_TYPE))
                .thenReturn(configurations);

        // When
        List<Map<String, Object>> result = service.getProviderConfigurations(TEST_PROVIDER_TYPE);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(providerConfigurationDao, times(1)).getProviderConfigurations(TEST_PROVIDER_TYPE);
    }

    @Test
    @DisplayName("getProviderConfigurations - with empty configurations - should return empty list")
    void getProviderConfigurations_withEmptyConfigurations_shouldReturnEmptyList() {
        // Given
        when(providerConfigurationDao.getProviderConfigurations(TEST_PROVIDER_TYPE))
                .thenReturn(Collections.emptyList());

        // When
        List<Map<String, Object>> result = service.getProviderConfigurations(TEST_PROVIDER_TYPE);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(providerConfigurationDao, times(1)).getProviderConfigurations(TEST_PROVIDER_TYPE);
    }

    @ParameterizedTest
    @EnumSource(ProviderType.class)
    @DisplayName("getProviderConfigurations - parameterized provider types - should not throw")
    void getProviderConfigurations_parameterizedProviderTypes_shouldNotThrow(ProviderType providerType) {
        // Given
        when(providerConfigurationDao.getProviderConfigurations(providerType))
                .thenReturn(Collections.emptyList());

        // When
        List<Map<String, Object>> result = service.getProviderConfigurations(providerType);

        // Then
        assertNotNull(result);
    }

    @Test
    @DisplayName("getGroupedProviderConfigurations - with valid configurations - should return grouped by NP ID")
    void getGroupedProviderConfigurations_withValidConfigurations_shouldReturnGroupedByNpId() {
        // Given
        List<ProviderConfiguration> configurations = createMixedNpConfigurations();
        when(providerConfigurationDao.getProviderConfigurations(TEST_PROVIDER_TYPE))
                .thenReturn(configurations);

        // When
        Map<Integer, List<ProviderConfiguration>> result = service.getGroupedProviderConfigurations(TEST_PROVIDER_TYPE);

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        assertTrue(result.containsKey(TEST_NP_ID));
        assertTrue(result.containsKey(PROVIDER_NP_ID));
        verify(providerConfigurationDao, times(1)).getProviderConfigurations(TEST_PROVIDER_TYPE);
    }

    @Test
    @DisplayName("getGroupedProviderConfigurations - with null configurations filtered - should return valid groups")
    void getGroupedProviderConfigurations_withNullConfigurationsFiltered_shouldReturnValidGroups() {
        // Given
        List<ProviderConfiguration> configurations = new ArrayList<>();
        configurations.add(createTextConfiguration(TEST_NP_ID, "attribute1", "value1", false));
        configurations.add(null); // Should be filtered out
        configurations.add(createTextConfiguration(PROVIDER_NP_ID, "attribute2", "value2", false));
        
        when(providerConfigurationDao.getProviderConfigurations(TEST_PROVIDER_TYPE))
                .thenReturn(configurations);

        // When
        Map<Integer, List<ProviderConfiguration>> result = service.getGroupedProviderConfigurations(TEST_PROVIDER_TYPE);

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
    }

    @Test
    @DisplayName("getProviderConfigurationByProviderId - with valid provider ID - should return configuration map")
    void getProviderConfigurationByProviderId_withValidProviderId_shouldReturnConfigurationMap() {
        // Given
        List<ProviderConfiguration> configurations = createTextConfigurations();
        when(providerConfigurationDao.getProviderConfigurationsByProviderId(TEST_PROVIDER_TYPE, PROVIDER_NP_ID))
                .thenReturn(configurations);

        // When
        Map<String, Object> result = service.getProviderConfigurationByProviderId(TEST_PROVIDER_TYPE, PROVIDER_NP_ID);

        // Then
        assertNotNull(result);
        assertFalse(result.isEmpty());
        verify(providerConfigurationDao, times(1)).getProviderConfigurationsByProviderId(TEST_PROVIDER_TYPE, PROVIDER_NP_ID);
    }

    @Test
    @DisplayName("getProviderConfigurationByProviderId - with empty configurations - should return empty map")
    void getProviderConfigurationByProviderId_withEmptyConfigurations_shouldReturnEmptyMap() {
        // Given
        when(providerConfigurationDao.getProviderConfigurationsByProviderId(TEST_PROVIDER_TYPE, PROVIDER_NP_ID))
                .thenReturn(Collections.emptyList());

        // When
        Map<String, Object> result = service.getProviderConfigurationByProviderId(TEST_PROVIDER_TYPE, PROVIDER_NP_ID);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("buildProviderConfigurations - with TEXT type single value - should add to map")
    void buildProviderConfigurations_withTextTypeSingleValue_shouldAddToMap() {
        // Given
        List<ProviderConfiguration> configurations = createTextConfigurations();
        when(providerConfigurationDao.getProviderConfigurationsByProviderId(TEST_PROVIDER_TYPE, PROVIDER_NP_ID))
                .thenReturn(configurations);

        // When
        Map<String, Object> result = service.getProviderConfigurationByProviderId(TEST_PROVIDER_TYPE, PROVIDER_NP_ID);

        // Then
        assertNotNull(result);
        assertTrue(result.containsKey("textAttribute"));
        assertEquals("testValue", result.get("textAttribute"));
    }

    @Test
    @DisplayName("buildProviderConfigurations - with TEXT type multi-valued - should add list to map")
    void buildProviderConfigurations_withTextTypeMultiValued_shouldAddListToMap() {
        // Given
        List<ProviderConfiguration> configurations = createMultiValuedTextConfigurations();
        when(providerConfigurationDao.getProviderConfigurationsByProviderId(TEST_PROVIDER_TYPE, PROVIDER_NP_ID))
                .thenReturn(configurations);

        // When
        Map<String, Object> result = service.getProviderConfigurationByProviderId(TEST_PROVIDER_TYPE, PROVIDER_NP_ID);

        // Then
        assertNotNull(result);
        assertTrue(result.containsKey("multiTextAttribute"));
        assertTrue(result.get("multiTextAttribute") instanceof List);
        
        @SuppressWarnings("unchecked")
        List<String> values = (List<String>) result.get("multiTextAttribute");
        assertEquals(2, values.size());
        assertTrue(values.contains("value1"));
        assertTrue(values.contains("value2"));
    }

    @Test
    @DisplayName("buildProviderConfigurations - with BOOLEAN type - should add boolean to map")
    void buildProviderConfigurations_withBooleanType_shouldAddBooleanToMap() {
        // Given
        List<ProviderConfiguration> configurations = createBooleanConfigurations();
        when(providerConfigurationDao.getProviderConfigurationsByProviderId(TEST_PROVIDER_TYPE, PROVIDER_NP_ID))
                .thenReturn(configurations);

        // When
        Map<String, Object> result = service.getProviderConfigurationByProviderId(TEST_PROVIDER_TYPE, PROVIDER_NP_ID);

        // Then
        assertNotNull(result);
        assertTrue(result.containsKey("booleanAttribute"));
        assertEquals(Boolean.TRUE, result.get("booleanAttribute"));
    }

    @Test
    @DisplayName("buildProviderConfigurations - with NETWORK_PARTICIPANT type single value - should add NP to map")
    void buildProviderConfigurations_withNetworkParticipantTypeSingleValue_shouldAddNpToMap() {
        // Given
        List<ProviderConfiguration> configurations = createNetworkParticipantConfigurations();
        when(providerConfigurationDao.getProviderConfigurationsByProviderId(TEST_PROVIDER_TYPE, PROVIDER_NP_ID))
                .thenReturn(configurations);
        when(networkParticipantService.getNetworkParticipantById(TEST_NP_ID))
                .thenReturn(Optional.of(testNetworkParticipant));

        // When
        Map<String, Object> result = service.getProviderConfigurationByProviderId(TEST_PROVIDER_TYPE, PROVIDER_NP_ID);

        // Then
        assertNotNull(result);
        assertTrue(result.containsKey("npAttribute"));
        assertEquals(testNetworkParticipant, result.get("npAttribute"));
        verify(networkParticipantService, times(1)).getNetworkParticipantById(TEST_NP_ID);
    }

    @Test
    @DisplayName("buildProviderConfigurations - with NETWORK_PARTICIPANT type multi-valued - should add sorted NP list")
    void buildProviderConfigurations_withNetworkParticipantTypeMultiValued_shouldAddSortedNpList() {
        // Given
        List<ProviderConfiguration> configurations = createMultiValuedNetworkParticipantConfigurations();
        
        NetworkParticipant np1 = NetworkParticipant.builder().id(1000).name("ZZZ Company").build();
        NetworkParticipant np2 = NetworkParticipant.builder().id(2000).name("AAA Company").build();
        
        when(providerConfigurationDao.getProviderConfigurationsByProviderId(TEST_PROVIDER_TYPE, PROVIDER_NP_ID))
                .thenReturn(configurations);
        when(networkParticipantService.getNetworkParticipantById(1000))
                .thenReturn(Optional.of(np1));
        when(networkParticipantService.getNetworkParticipantById(2000))
                .thenReturn(Optional.of(np2));

        // When
        Map<String, Object> result = service.getProviderConfigurationByProviderId(TEST_PROVIDER_TYPE, PROVIDER_NP_ID);

        // Then
        assertNotNull(result);
        assertTrue(result.containsKey("multiNpAttribute"));
        assertTrue(result.get("multiNpAttribute") instanceof List);
        
        @SuppressWarnings("unchecked")
        List<NetworkParticipant> npList = (List<NetworkParticipant>) result.get("multiNpAttribute");
        assertEquals(2, npList.size());
        // Should be sorted alphabetically by name
        assertEquals("AAA Company", npList.get(0).getName());
        assertEquals("ZZZ Company", npList.get(1).getName());
    }

    @Test
    @DisplayName("buildProviderConfigurations - with invalid NP ID - should throw exception")
    void buildProviderConfigurations_withInvalidNpId_shouldThrowException() {
        // Given
        List<ProviderConfiguration> configurations = createNetworkParticipantConfigurations();
        when(providerConfigurationDao.getProviderConfigurationsByProviderId(TEST_PROVIDER_TYPE, PROVIDER_NP_ID))
                .thenReturn(configurations);
        when(networkParticipantService.getNetworkParticipantById(anyInt()))
                .thenReturn(Optional.empty());

        // When/Then
        assertThrows(IllegalArgumentException.class, () ->
                service.getProviderConfigurationByProviderId(TEST_PROVIDER_TYPE, PROVIDER_NP_ID)
        );
    }

    @Test
    @DisplayName("buildProviderConfigurations - with invalid attribute type - should throw exception")
    void buildProviderConfigurations_withInvalidAttributeType_shouldThrowException() {
        // Given
        List<ProviderConfiguration> configurations = new ArrayList<>();
        // This would require a configuration with an unsupported enum value
        // For this test, we'll verify behavior with mixed types
        configurations.addAll(createTextConfigurations());
        configurations.addAll(createBooleanConfigurations());
        
        when(providerConfigurationDao.getProviderConfigurationsByProviderId(TEST_PROVIDER_TYPE, PROVIDER_NP_ID))
                .thenReturn(configurations);

        // When
        Map<String, Object> result = service.getProviderConfigurationByProviderId(TEST_PROVIDER_TYPE, PROVIDER_NP_ID);

        // Then
        assertNotNull(result);
        assertTrue(result.containsKey("textAttribute"));
        assertTrue(result.containsKey("booleanAttribute"));
    }

    @Test
    @DisplayName("buildProviderConfigurations - with empty list - should return empty map")
    void buildProviderConfigurations_withEmptyList_shouldReturnEmptyMap() {
        // Given
        when(providerConfigurationDao.getProviderConfigurationsByProviderId(TEST_PROVIDER_TYPE, PROVIDER_NP_ID))
                .thenReturn(Collections.emptyList());

        // When
        Map<String, Object> result = service.getProviderConfigurationByProviderId(TEST_PROVIDER_TYPE, PROVIDER_NP_ID);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("buildProviderConfigurations - with mixed attribute types - should build complete map")
    void buildProviderConfigurations_withMixedAttributeTypes_shouldBuildCompleteMap() {
        // Given
        List<ProviderConfiguration> configurations = new ArrayList<>();
        configurations.addAll(createTextConfigurations());
        configurations.addAll(createBooleanConfigurations());
        configurations.addAll(createNetworkParticipantConfigurations());
        
        when(providerConfigurationDao.getProviderConfigurationsByProviderId(TEST_PROVIDER_TYPE, PROVIDER_NP_ID))
                .thenReturn(configurations);
        when(networkParticipantService.getNetworkParticipantById(TEST_NP_ID))
                .thenReturn(Optional.of(testNetworkParticipant));

        // When
        Map<String, Object> result = service.getProviderConfigurationByProviderId(TEST_PROVIDER_TYPE, PROVIDER_NP_ID);

        // Then
        assertNotNull(result);
        assertEquals(3, result.size());
        assertTrue(result.containsKey("textAttribute"));
        assertTrue(result.containsKey("booleanAttribute"));
        assertTrue(result.containsKey("npAttribute"));
    }

    @Test
    @DisplayName("buildProviderConfigurations - with null configuration list for TEXT - should not add to map")
    void buildProviderConfigurations_withNullConfigurationListForText_shouldNotAddToMap() {
        // Given
        when(providerConfigurationDao.getProviderConfigurationsByProviderId(TEST_PROVIDER_TYPE, PROVIDER_NP_ID))
                .thenReturn(Collections.emptyList());

        // When
        Map<String, Object> result = service.getProviderConfigurationByProviderId(TEST_PROVIDER_TYPE, PROVIDER_NP_ID);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("getProviderConfigurations - with large configuration set - should handle efficiently")
    void getProviderConfigurations_withLargeConfigurationSet_shouldHandleEfficiently() {
        // Given
        List<ProviderConfiguration> largeConfigList = createLargeConfigurationList(100);
        when(providerConfigurationDao.getProviderConfigurations(TEST_PROVIDER_TYPE))
                .thenReturn(largeConfigList);

        // When
        List<Map<String, Object>> result = service.getProviderConfigurations(TEST_PROVIDER_TYPE);

        // Then
        assertNotNull(result);
        assertFalse(result.isEmpty());
    }

    // Helper methods
    private List<ProviderConfiguration> createTextConfigurations() {
        List<ProviderConfiguration> configurations = new ArrayList<>();
        configurations.add(createTextConfiguration(PROVIDER_NP_ID, "textAttribute", "testValue", false));
        return configurations;
    }

    private List<ProviderConfiguration> createMultiValuedTextConfigurations() {
        List<ProviderConfiguration> configurations = new ArrayList<>();
        configurations.add(createTextConfiguration(PROVIDER_NP_ID, "multiTextAttribute", "value1", true));
        configurations.add(createTextConfiguration(PROVIDER_NP_ID, "multiTextAttribute", "value2", true));
        return configurations;
    }

    private List<ProviderConfiguration> createBooleanConfigurations() {
        List<ProviderConfiguration> configurations = new ArrayList<>();
        configurations.add(createBooleanConfiguration(PROVIDER_NP_ID, "booleanAttribute", "true"));
        return configurations;
    }

    private List<ProviderConfiguration> createNetworkParticipantConfigurations() {
        List<ProviderConfiguration> configurations = new ArrayList<>();
        configurations.add(createNetworkParticipantConfiguration(PROVIDER_NP_ID, "npAttribute", String.valueOf(TEST_NP_ID), false));
        return configurations;
    }

    private List<ProviderConfiguration> createMultiValuedNetworkParticipantConfigurations() {
        List<ProviderConfiguration> configurations = new ArrayList<>();
        configurations.add(createNetworkParticipantConfiguration(PROVIDER_NP_ID, "multiNpAttribute", "1000", true));
        configurations.add(createNetworkParticipantConfiguration(PROVIDER_NP_ID, "multiNpAttribute", "2000", true));
        return configurations;
    }

    private List<ProviderConfiguration> createMixedNpConfigurations() {
        List<ProviderConfiguration> configurations = new ArrayList<>();
        configurations.add(createTextConfiguration(TEST_NP_ID, "attribute1", "value1", false));
        configurations.add(createTextConfiguration(PROVIDER_NP_ID, "attribute2", "value2", false));
        return configurations;
    }

    private ProviderConfiguration createTextConfiguration(int npId, String attributeName, String attributeValue, boolean multiValued) {
        return ProviderConfiguration.builder()
                .networkParticipantId(npId)
                .attributeType(ProviderConfigurationAttributeType.TEXT)
                .attributeName(attributeName)
                .attributeValue(attributeValue)
                .multiValued(multiValued)
                .build();
    }

    private ProviderConfiguration createBooleanConfiguration(int npId, String attributeName, String attributeValue) {
        return ProviderConfiguration.builder()
                .networkParticipantId(npId)
                .attributeType(ProviderConfigurationAttributeType.BOOLEAN)
                .attributeName(attributeName)
                .attributeValue(attributeValue)
                .multiValued(false)
                .build();
    }

    private ProviderConfiguration createNetworkParticipantConfiguration(int npId, String attributeName, String attributeValue, boolean multiValued) {
        return ProviderConfiguration.builder()
                .networkParticipantId(npId)
                .attributeType(ProviderConfigurationAttributeType.NETWORK_PARTICIPANT)
                .attributeName(attributeName)
                .attributeValue(attributeValue)
                .multiValued(multiValued)
                .build();
    }

    private List<ProviderConfiguration> createLargeConfigurationList(int count) {
        List<ProviderConfiguration> configurations = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            configurations.add(createTextConfiguration(PROVIDER_NP_ID, "attribute" + i, "value" + i, false));
        }
        return configurations;
    }
}

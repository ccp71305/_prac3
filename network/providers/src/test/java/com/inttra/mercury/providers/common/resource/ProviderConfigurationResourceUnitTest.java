package com.inttra.mercury.providers.common.resource;

import com.inttra.mercury.providers.common.model.ProviderType;
import com.inttra.mercury.providers.common.service.ProviderConfigurationService;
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
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("ProviderConfigurationResource - Unit Tests")
class ProviderConfigurationResourceUnitTest {

    @Mock
    private ProviderConfigurationService providerConfigurationService;

    @InjectMocks
    private ProviderConfigurationResource providerConfigurationResource;

    private static final ProviderType TEST_PROVIDER_TYPE = ProviderType.EBillOfLadingProvider;

    @BeforeEach
    void setUp() {
        // Common setup can be added here if needed
    }

    @Test
    @DisplayName("getProviderConfiguration - with valid provider type - should return list of configurations")
    void getProviderConfiguration_withValidProviderType_shouldReturnListOfConfigurations() {
        // Given
        List<Map<String, Object>> expectedConfigurations = createTestConfigurationMaps();
        when(providerConfigurationService.getProviderConfigurations(TEST_PROVIDER_TYPE))
                .thenReturn(expectedConfigurations);

        // When
        List<Map<String, Object>> result = providerConfigurationResource
                .getProviderConfiguration(TEST_PROVIDER_TYPE);

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        verify(providerConfigurationService, times(1))
                .getProviderConfigurations(TEST_PROVIDER_TYPE);
    }

    @Test
    @DisplayName("getProviderConfiguration - with valid provider type - should return empty list")
    void getProviderConfiguration_withValidProviderType_shouldReturnEmptyList() {
        // Given
        when(providerConfigurationService.getProviderConfigurations(TEST_PROVIDER_TYPE))
                .thenReturn(Collections.emptyList());

        // When
        List<Map<String, Object>> result = providerConfigurationResource
                .getProviderConfiguration(TEST_PROVIDER_TYPE);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(providerConfigurationService, times(1))
                .getProviderConfigurations(TEST_PROVIDER_TYPE);
    }

    @ParameterizedTest
    @EnumSource(ProviderType.class)
    @DisplayName("getProviderConfiguration - parameterized provider types - should not throw")
    void getProviderConfiguration_parameterizedProviderTypes_shouldNotThrow(ProviderType providerType) {
        // Given
        when(providerConfigurationService.getProviderConfigurations(providerType))
                .thenReturn(Collections.emptyList());

        // When & Then
        assertDoesNotThrow(() -> providerConfigurationResource.getProviderConfiguration(providerType));
        verify(providerConfigurationService, times(1)).getProviderConfigurations(providerType);
    }

    @Test
    @DisplayName("getProviderConfiguration - with service returning data - should delegate to service")
    void getProviderConfiguration_withServiceReturningData_shouldDelegateToService() {
        // Given
        List<Map<String, Object>> expectedConfigurations = createTestConfigurationMaps();
        when(providerConfigurationService.getProviderConfigurations(TEST_PROVIDER_TYPE))
                .thenReturn(expectedConfigurations);

        // When
        List<Map<String, Object>> result = providerConfigurationResource
                .getProviderConfiguration(TEST_PROVIDER_TYPE);

        // Then
        assertNotNull(result);
        assertEquals(expectedConfigurations.size(), result.size());
        assertEquals(expectedConfigurations.get(0).get("configKey"), result.get(0).get("configKey"));
        verify(providerConfigurationService, times(1))
                .getProviderConfigurations(TEST_PROVIDER_TYPE);
    }

    @Test
    @DisplayName("getProviderConfiguration - multiple calls - should call service each time")
    void getProviderConfiguration_multipleCalls_shouldCallServiceEachTime() {
        // Given
        when(providerConfigurationService.getProviderConfigurations(TEST_PROVIDER_TYPE))
                .thenReturn(createTestConfigurationMaps());

        // When
        providerConfigurationResource.getProviderConfiguration(TEST_PROVIDER_TYPE);
        providerConfigurationResource.getProviderConfiguration(TEST_PROVIDER_TYPE);
        providerConfigurationResource.getProviderConfiguration(TEST_PROVIDER_TYPE);

        // Then
        verify(providerConfigurationService, times(3))
                .getProviderConfigurations(TEST_PROVIDER_TYPE);
    }

    @Test
    @DisplayName("getProviderConfiguration - with large configuration list - should return all configurations")
    void getProviderConfiguration_withLargeConfigurationList_shouldReturnAllConfigurations() {
        // Given
        List<Map<String, Object>> largeConfigList = createLargeConfigurationList(100);
        when(providerConfigurationService.getProviderConfigurations(TEST_PROVIDER_TYPE))
                .thenReturn(largeConfigList);

        // When
        List<Map<String, Object>> result = providerConfigurationResource
                .getProviderConfiguration(TEST_PROVIDER_TYPE);

        // Then
        assertNotNull(result);
        assertEquals(100, result.size());
        verify(providerConfigurationService, times(1))
                .getProviderConfigurations(TEST_PROVIDER_TYPE);
    }

    // Helper methods
    private List<Map<String, Object>> createTestConfigurationMaps() {
        List<Map<String, Object>> configurations = new ArrayList<>();
        
        Map<String, Object> config1 = new HashMap<>();
        config1.put("configKey", "key1");
        config1.put("configValue", "value1");
        config1.put("providerId", 101);
        
        Map<String, Object> config2 = new HashMap<>();
        config2.put("configKey", "key2");
        config2.put("configValue", "value2");
        config2.put("providerId", 101);
        
        configurations.add(config1);
        configurations.add(config2);
        
        return configurations;
    }

    private List<Map<String, Object>> createLargeConfigurationList(int size) {
        List<Map<String, Object>> configurations = new ArrayList<>();
        for (int i = 0; i < size; i++) {
            Map<String, Object> config = new HashMap<>();
            config.put("configKey", "key" + i);
            config.put("configValue", "value" + i);
            config.put("providerId", 101);
            configurations.add(config);
        }
        return configurations;
    }
}

package com.inttra.mercury.providers.common.persistance;

import com.inttra.mercury.providers.common.model.ProviderConfiguration;
import com.inttra.mercury.providers.common.model.ProviderConfigurationAttributeType;
import com.inttra.mercury.providers.common.model.ProviderType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("ProviderConfigurationDao - Unit Tests")
class ProviderConfigurationDaoUnitTest {

    @Mock
    private ProviderConfigurationMapper mapper;

    @InjectMocks
    private ProviderConfigurationDao dao;

    private static final int TEST_PROVIDER_ID = 12345;
    private static final String TEST_PROVIDER_TYPE_NAME = "EBillOfLadingProvider";

    @BeforeEach
    void setUp() {
        // Common setup can be added here if needed
    }

    // ==================== getProviderConfigurations Tests ====================

    @Test
    @DisplayName("getProviderConfigurations - with valid provider type - should return configurations")
    void getProviderConfigurations_withValidProviderType_shouldReturnConfigurations() {
        // Given
        ProviderConfiguration config1 = createTestConfiguration(1, "attr1", "value1");
        ProviderConfiguration config2 = createTestConfiguration(2, "attr2", "value2");
        List<ProviderConfiguration> expectedConfigs = Arrays.asList(config1, config2);

        when(mapper.getProviderConfigurations(eq(TEST_PROVIDER_TYPE_NAME)))
                .thenReturn(expectedConfigs);

        // When
        List<ProviderConfiguration> result = dao.getProviderConfigurations(ProviderType.EBillOfLadingProvider);

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals(config1, result.get(0));
        assertEquals(config2, result.get(1));
        verify(mapper, times(1)).getProviderConfigurations(eq(TEST_PROVIDER_TYPE_NAME));
    }

    @Test
    @DisplayName("getProviderConfigurations - with empty result - should return empty list")
    void getProviderConfigurations_withEmptyResult_shouldReturnEmptyList() {
        // Given
        when(mapper.getProviderConfigurations(eq(TEST_PROVIDER_TYPE_NAME)))
                .thenReturn(Collections.emptyList());

        // When
        List<ProviderConfiguration> result = dao.getProviderConfigurations(ProviderType.EBillOfLadingProvider);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        assertEquals(0, result.size());
        verify(mapper, times(1)).getProviderConfigurations(eq(TEST_PROVIDER_TYPE_NAME));
    }

    @Test
    @DisplayName("getProviderConfigurations - with single configuration - should return single item list")
    void getProviderConfigurations_withSingleConfiguration_shouldReturnSingleItemList() {
        // Given
        ProviderConfiguration config = createTestConfiguration(1, "testAttr", "testValue");
        List<ProviderConfiguration> expectedConfigs = Collections.singletonList(config);

        when(mapper.getProviderConfigurations(eq(TEST_PROVIDER_TYPE_NAME)))
                .thenReturn(expectedConfigs);

        // When
        List<ProviderConfiguration> result = dao.getProviderConfigurations(ProviderType.EBillOfLadingProvider);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(config, result.get(0));
        verify(mapper, times(1)).getProviderConfigurations(eq(TEST_PROVIDER_TYPE_NAME));
    }

    @Test
    @DisplayName("getProviderConfigurations - multiple calls - should call mapper each time")
    void getProviderConfigurations_multipleCalls_shouldCallMapperEachTime() {
        // Given
        List<ProviderConfiguration> expectedConfigs = Collections.singletonList(
                createTestConfiguration(1, "attr", "value")
        );

        when(mapper.getProviderConfigurations(eq(TEST_PROVIDER_TYPE_NAME)))
                .thenReturn(expectedConfigs);

        // When
        dao.getProviderConfigurations(ProviderType.EBillOfLadingProvider);
        dao.getProviderConfigurations(ProviderType.EBillOfLadingProvider);
        dao.getProviderConfigurations(ProviderType.EBillOfLadingProvider);

        // Then
        verify(mapper, times(3)).getProviderConfigurations(eq(TEST_PROVIDER_TYPE_NAME));
    }

    @Test
    @DisplayName("getProviderConfigurations - with multiple configurations - should return all")
    void getProviderConfigurations_withMultipleConfigurations_shouldReturnAll() {
        // Given
        List<ProviderConfiguration> expectedConfigs = Arrays.asList(
                createTestConfiguration(1, "attr1", "value1"),
                createTestConfiguration(2, "attr2", "value2"),
                createTestConfiguration(3, "attr3", "value3"),
                createTestConfiguration(4, "attr4", "value4"),
                createTestConfiguration(5, "attr5", "value5")
        );

        when(mapper.getProviderConfigurations(eq(TEST_PROVIDER_TYPE_NAME)))
                .thenReturn(expectedConfigs);

        // When
        List<ProviderConfiguration> result = dao.getProviderConfigurations(ProviderType.EBillOfLadingProvider);

        // Then
        assertNotNull(result);
        assertEquals(5, result.size());
        verify(mapper, times(1)).getProviderConfigurations(eq(TEST_PROVIDER_TYPE_NAME));
    }

    // ==================== getProviderConfigurationsByProviderId Tests ====================

    @Test
    @DisplayName("getProviderConfigurationsByProviderId - with valid provider type and id - should return configurations")
    void getProviderConfigurationsByProviderId_withValidProviderTypeAndId_shouldReturnConfigurations() {
        // Given
        ProviderConfiguration config1 = createTestConfiguration(TEST_PROVIDER_ID, "attr1", "value1");
        ProviderConfiguration config2 = createTestConfiguration(TEST_PROVIDER_ID, "attr2", "value2");
        List<ProviderConfiguration> expectedConfigs = Arrays.asList(config1, config2);

        when(mapper.getProviderConfigurationsByProviderId(
                eq(TEST_PROVIDER_TYPE_NAME), eq(TEST_PROVIDER_ID)))
                .thenReturn(expectedConfigs);

        // When
        List<ProviderConfiguration> result = dao.getProviderConfigurationsByProviderId(
                ProviderType.EBillOfLadingProvider, TEST_PROVIDER_ID);

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals(config1, result.get(0));
        assertEquals(config2, result.get(1));
        verify(mapper, times(1)).getProviderConfigurationsByProviderId(
                eq(TEST_PROVIDER_TYPE_NAME), eq(TEST_PROVIDER_ID));
    }

    @Test
    @DisplayName("getProviderConfigurationsByProviderId - with empty result - should return empty list")
    void getProviderConfigurationsByProviderId_withEmptyResult_shouldReturnEmptyList() {
        // Given
        when(mapper.getProviderConfigurationsByProviderId(
                eq(TEST_PROVIDER_TYPE_NAME), eq(TEST_PROVIDER_ID)))
                .thenReturn(Collections.emptyList());

        // When
        List<ProviderConfiguration> result = dao.getProviderConfigurationsByProviderId(
                ProviderType.EBillOfLadingProvider, TEST_PROVIDER_ID);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        assertEquals(0, result.size());
        verify(mapper, times(1)).getProviderConfigurationsByProviderId(
                eq(TEST_PROVIDER_TYPE_NAME), eq(TEST_PROVIDER_ID));
    }

    @Test
    @DisplayName("getProviderConfigurationsByProviderId - with single configuration - should return single item list")
    void getProviderConfigurationsByProviderId_withSingleConfiguration_shouldReturnSingleItemList() {
        // Given
        ProviderConfiguration config = createTestConfiguration(TEST_PROVIDER_ID, "testAttr", "testValue");
        List<ProviderConfiguration> expectedConfigs = Collections.singletonList(config);

        when(mapper.getProviderConfigurationsByProviderId(
                eq(TEST_PROVIDER_TYPE_NAME), eq(TEST_PROVIDER_ID)))
                .thenReturn(expectedConfigs);

        // When
        List<ProviderConfiguration> result = dao.getProviderConfigurationsByProviderId(
                ProviderType.EBillOfLadingProvider, TEST_PROVIDER_ID);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(config, result.get(0));
        verify(mapper, times(1)).getProviderConfigurationsByProviderId(
                eq(TEST_PROVIDER_TYPE_NAME), eq(TEST_PROVIDER_ID));
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 100, 999, 12345, 99999})
    @DisplayName("getProviderConfigurationsByProviderId - parameterized provider IDs - should handle various IDs")
    void getProviderConfigurationsByProviderId_parameterizedProviderIds_shouldHandleVariousIds(int providerId) {
        // Given
        List<ProviderConfiguration> expectedConfigs = Collections.singletonList(
                createTestConfiguration(providerId, "attr", "value")
        );

        when(mapper.getProviderConfigurationsByProviderId(
                eq(TEST_PROVIDER_TYPE_NAME), eq(providerId)))
                .thenReturn(expectedConfigs);

        // When
        List<ProviderConfiguration> result = dao.getProviderConfigurationsByProviderId(
                ProviderType.EBillOfLadingProvider, providerId);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(providerId, result.get(0).getNetworkParticipantId());
    }

    @Test
    @DisplayName("getProviderConfigurationsByProviderId - multiple calls with same ID - should call mapper each time")
    void getProviderConfigurationsByProviderId_multipleCallsWithSameId_shouldCallMapperEachTime() {
        // Given
        List<ProviderConfiguration> expectedConfigs = Collections.singletonList(
                createTestConfiguration(TEST_PROVIDER_ID, "attr", "value")
        );

        when(mapper.getProviderConfigurationsByProviderId(
                eq(TEST_PROVIDER_TYPE_NAME), eq(TEST_PROVIDER_ID)))
                .thenReturn(expectedConfigs);

        // When
        dao.getProviderConfigurationsByProviderId(ProviderType.EBillOfLadingProvider, TEST_PROVIDER_ID);
        dao.getProviderConfigurationsByProviderId(ProviderType.EBillOfLadingProvider, TEST_PROVIDER_ID);
        dao.getProviderConfigurationsByProviderId(ProviderType.EBillOfLadingProvider, TEST_PROVIDER_ID);

        // Then
        verify(mapper, times(3)).getProviderConfigurationsByProviderId(
                eq(TEST_PROVIDER_TYPE_NAME), eq(TEST_PROVIDER_ID));
    }

    @Test
    @DisplayName("getProviderConfigurationsByProviderId - multiple calls with different IDs - should call mapper with correct IDs")
    void getProviderConfigurationsByProviderId_multipleCallsWithDifferentIds_shouldCallMapperWithCorrectIds() {
        // Given
        int providerId1 = 100;
        int providerId2 = 200;
        int providerId3 = 300;

        when(mapper.getProviderConfigurationsByProviderId(anyString(), anyInt()))
                .thenReturn(Collections.emptyList());

        // When
        dao.getProviderConfigurationsByProviderId(ProviderType.EBillOfLadingProvider, providerId1);
        dao.getProviderConfigurationsByProviderId(ProviderType.EBillOfLadingProvider, providerId2);
        dao.getProviderConfigurationsByProviderId(ProviderType.EBillOfLadingProvider, providerId3);

        // Then
        verify(mapper, times(1)).getProviderConfigurationsByProviderId(eq(TEST_PROVIDER_TYPE_NAME), eq(providerId1));
        verify(mapper, times(1)).getProviderConfigurationsByProviderId(eq(TEST_PROVIDER_TYPE_NAME), eq(providerId2));
        verify(mapper, times(1)).getProviderConfigurationsByProviderId(eq(TEST_PROVIDER_TYPE_NAME), eq(providerId3));
    }

    @Test
    @DisplayName("getProviderConfigurationsByProviderId - with multiple configurations for same provider - should return all")
    void getProviderConfigurationsByProviderId_withMultipleConfigurationsForSameProvider_shouldReturnAll() {
        // Given
        List<ProviderConfiguration> expectedConfigs = Arrays.asList(
                createTestConfiguration(TEST_PROVIDER_ID, "username", "testuser"),
                createTestConfiguration(TEST_PROVIDER_ID, "password", "testpass"),
                createTestConfiguration(TEST_PROVIDER_ID, "url", "http://test.com"),
                createTestConfiguration(TEST_PROVIDER_ID, "timeout", "5000")
        );

        when(mapper.getProviderConfigurationsByProviderId(
                eq(TEST_PROVIDER_TYPE_NAME), eq(TEST_PROVIDER_ID)))
                .thenReturn(expectedConfigs);

        // When
        List<ProviderConfiguration> result = dao.getProviderConfigurationsByProviderId(
                ProviderType.EBillOfLadingProvider, TEST_PROVIDER_ID);

        // Then
        assertNotNull(result);
        assertEquals(4, result.size());
        verify(mapper, times(1)).getProviderConfigurationsByProviderId(
                eq(TEST_PROVIDER_TYPE_NAME), eq(TEST_PROVIDER_ID));
    }

    @Test
    @DisplayName("getProviderConfigurationsByProviderId - with zero provider ID - should call mapper with zero")
    void getProviderConfigurationsByProviderId_withZeroProviderId_shouldCallMapperWithZero() {
        // Given
        int zeroId = 0;
        when(mapper.getProviderConfigurationsByProviderId(
                eq(TEST_PROVIDER_TYPE_NAME), eq(zeroId)))
                .thenReturn(Collections.emptyList());

        // When
        List<ProviderConfiguration> result = dao.getProviderConfigurationsByProviderId(
                ProviderType.EBillOfLadingProvider, zeroId);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(mapper, times(1)).getProviderConfigurationsByProviderId(
                eq(TEST_PROVIDER_TYPE_NAME), eq(zeroId));
    }

    // ==================== Helper Methods ====================

    private ProviderConfiguration createTestConfiguration(int participantId, String attrName, String attrValue) {
        return ProviderConfiguration.builder()
                .networkParticipantId(participantId)
                .attributeType(ProviderConfigurationAttributeType.TEXT)
                .attributeName(attrName)
                .attributeValue(attrValue)
                .multiValued(false)
                .build();
    }
}

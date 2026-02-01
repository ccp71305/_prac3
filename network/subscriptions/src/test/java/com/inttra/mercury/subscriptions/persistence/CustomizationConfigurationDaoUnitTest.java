package com.inttra.mercury.subscriptions.persistence;

import com.inttra.mercury.subscriptions.model.CustomizationConfiguration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("CustomizationConfigurationDao - Unit Tests")
class CustomizationConfigurationDaoUnitTest {

    @Mock
    private CustomizationConfigurationMapper mockMapper;

    private CustomizationConfigurationDao dao;

    @BeforeEach
    void setUp() {
        dao = new CustomizationConfigurationDao(mockMapper);
    }

    // Constructor Tests

    @Test
    @DisplayName("constructor - with valid mapper - should create instance successfully")
    void constructor_withValidMapper_shouldCreateInstanceSuccessfully() {
        CustomizationConfigurationDao newDao = assertDoesNotThrow(() ->
                new CustomizationConfigurationDao(mockMapper)
        );

        assertNotNull(newDao);
    }

    @Test
    @DisplayName("constructor - with null mapper - should create instance")
    void constructor_withNullMapper_shouldCreateInstance() {
        CustomizationConfigurationDao newDao = assertDoesNotThrow(() ->
                new CustomizationConfigurationDao(null)
        );

        assertNotNull(newDao);
    }

    @Test
    @DisplayName("constructor - multiple instances - should create different instances")
    void constructor_multipleInstances_shouldCreateDifferentInstances() {
        CustomizationConfigurationDao dao1 = new CustomizationConfigurationDao(mockMapper);
        CustomizationConfigurationDao dao2 = new CustomizationConfigurationDao(mockMapper);

        assertNotNull(dao1);
        assertNotNull(dao2);
    }

    // findCustomizations Tests - Happy Path

    @Test
    @DisplayName("findCustomizations - with valid parameters - should return customization list")
    void findCustomizations_withValidParameters_shouldReturnCustomizationList() {
        String subscriptionIdentifier = "INTTRACompanyId";
        String module = "Booking";
        String context = "confirmBooking";

        List<CustomizationConfiguration> expectedList = createTestCustomizationList();
        when(mockMapper.findCustomizations(eq(subscriptionIdentifier), eq(module), eq(context)))
                .thenReturn(expectedList);

        List<CustomizationConfiguration> result = dao.findCustomizations(subscriptionIdentifier, module, context);

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("config1", result.get(0).getName());
        verify(mockMapper, times(1)).findCustomizations(subscriptionIdentifier, module, context);
    }

    @Test
    @DisplayName("findCustomizations - with valid parameters - should return empty list")
    void findCustomizations_withValidParameters_shouldReturnEmptyList() {
        String subscriptionIdentifier = "INTTRACompanyId";
        String module = "Booking";
        String context = "confirmBooking";

        when(mockMapper.findCustomizations(eq(subscriptionIdentifier), eq(module), eq(context)))
                .thenReturn(Collections.emptyList());

        List<CustomizationConfiguration> result = dao.findCustomizations(subscriptionIdentifier, module, context);

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(mockMapper, times(1)).findCustomizations(subscriptionIdentifier, module, context);
    }

    // findCustomizations Tests - Null/Empty Parameters

    @Test
    @DisplayName("findCustomizations - with null subscription identifier - should delegate to mapper")
    void findCustomizations_withNullSubscriptionIdentifier_shouldDelegateToMapper() {
        when(mockMapper.findCustomizations(eq(null), anyString(), anyString()))
                .thenReturn(Collections.emptyList());

        List<CustomizationConfiguration> result = dao.findCustomizations(null, "Booking", "context");

        assertNotNull(result);
        verify(mockMapper, times(1)).findCustomizations(null, "Booking", "context");
    }

    @Test
    @DisplayName("findCustomizations - with null module - should delegate to mapper")
    void findCustomizations_withNullModule_shouldDelegateToMapper() {
        when(mockMapper.findCustomizations(anyString(), eq(null), anyString()))
                .thenReturn(Collections.emptyList());

        List<CustomizationConfiguration> result = dao.findCustomizations("INTTRACompanyId", null, "context");

        assertNotNull(result);
        verify(mockMapper, times(1)).findCustomizations("INTTRACompanyId", null, "context");
    }

    @Test
    @DisplayName("findCustomizations - with null context - should delegate to mapper")
    void findCustomizations_withNullContext_shouldDelegateToMapper() {
        when(mockMapper.findCustomizations(anyString(), anyString(), eq(null)))
                .thenReturn(Collections.emptyList());

        List<CustomizationConfiguration> result = dao.findCustomizations("INTTRACompanyId", "Booking", null);

        assertNotNull(result);
        verify(mockMapper, times(1)).findCustomizations("INTTRACompanyId", "Booking", null);
    }

    @Test
    @DisplayName("findCustomizations - with all null parameters - should delegate to mapper")
    void findCustomizations_withAllNullParameters_shouldDelegateToMapper() {
        when(mockMapper.findCustomizations(eq(null), eq(null), eq(null)))
                .thenReturn(Collections.emptyList());

        List<CustomizationConfiguration> result = dao.findCustomizations(null, null, null);

        assertNotNull(result);
        verify(mockMapper, times(1)).findCustomizations(null, null, null);
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " ", "  ", "\t", "\n"})
    @DisplayName("findCustomizations - with empty/whitespace subscription identifier - should delegate to mapper")
    void findCustomizations_withEmptySubscriptionIdentifier_shouldDelegateToMapper(String subscriptionIdentifier) {
        when(mockMapper.findCustomizations(eq(subscriptionIdentifier), anyString(), anyString()))
                .thenReturn(Collections.emptyList());

        List<CustomizationConfiguration> result = dao.findCustomizations(subscriptionIdentifier, "Booking", "context");

        assertNotNull(result);
        verify(mockMapper, times(1)).findCustomizations(subscriptionIdentifier, "Booking", "context");
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " ", "  ", "\t", "\n"})
    @DisplayName("findCustomizations - with empty/whitespace module - should delegate to mapper")
    void findCustomizations_withEmptyModule_shouldDelegateToMapper(String module) {
        when(mockMapper.findCustomizations(anyString(), eq(module), anyString()))
                .thenReturn(Collections.emptyList());

        List<CustomizationConfiguration> result = dao.findCustomizations("INTTRACompanyId", module, "context");

        assertNotNull(result);
        verify(mockMapper, times(1)).findCustomizations("INTTRACompanyId", module, "context");
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " ", "  ", "\t", "\n"})
    @DisplayName("findCustomizations - with empty/whitespace context - should delegate to mapper")
    void findCustomizations_withEmptyContext_shouldDelegateToMapper(String context) {
        when(mockMapper.findCustomizations(anyString(), anyString(), eq(context)))
                .thenReturn(Collections.emptyList());

        List<CustomizationConfiguration> result = dao.findCustomizations("INTTRACompanyId", "Booking", context);

        assertNotNull(result);
        verify(mockMapper, times(1)).findCustomizations("INTTRACompanyId", "Booking", context);
    }

    // findCustomizations Tests - Different Parameter Combinations

    @ParameterizedTest
    @CsvSource({
            "INTTRACompanyId, Booking, confirmBooking",
            "CompanyName, Shipping, createShipment",
            "PartnerId, Tracking, updateTracking",
            "CustomId, Invoice, generateInvoice",
            "TestId, Module1, Context1"
    })
    @DisplayName("findCustomizations - with various valid parameter combinations - should delegate to mapper")
    void findCustomizations_withVariousValidParameters_shouldDelegateToMapper(
            String subscriptionIdentifier, String module, String context) {

        List<CustomizationConfiguration> expectedList = createTestCustomizationList();
        when(mockMapper.findCustomizations(eq(subscriptionIdentifier), eq(module), eq(context)))
                .thenReturn(expectedList);

        List<CustomizationConfiguration> result = dao.findCustomizations(subscriptionIdentifier, module, context);

        assertNotNull(result);
        assertEquals(2, result.size());
        verify(mockMapper, times(1)).findCustomizations(subscriptionIdentifier, module, context);
    }

    @Test
    @DisplayName("findCustomizations - with special characters in parameters - should delegate to mapper")
    void findCustomizations_withSpecialCharacters_shouldDelegateToMapper() {
        String subscriptionIdentifier = "ID@#$%";
        String module = "Module-Name_123";
        String context = "context.test/value";

        when(mockMapper.findCustomizations(eq(subscriptionIdentifier), eq(module), eq(context)))
                .thenReturn(Collections.emptyList());

        List<CustomizationConfiguration> result = dao.findCustomizations(subscriptionIdentifier, module, context);

        assertNotNull(result);
        verify(mockMapper, times(1)).findCustomizations(subscriptionIdentifier, module, context);
    }

    @Test
    @DisplayName("findCustomizations - with very long strings - should delegate to mapper")
    void findCustomizations_withVeryLongStrings_shouldDelegateToMapper() {
        String longString = "a".repeat(1000);

        when(mockMapper.findCustomizations(eq(longString), eq(longString), eq(longString)))
                .thenReturn(Collections.emptyList());

        List<CustomizationConfiguration> result = dao.findCustomizations(longString, longString, longString);

        assertNotNull(result);
        verify(mockMapper, times(1)).findCustomizations(longString, longString, longString);
    }

    @Test
    @DisplayName("findCustomizations - called multiple times - should invoke mapper each time")
    void findCustomizations_calledMultipleTimes_shouldInvokeMapperEachTime() {
        String subscriptionIdentifier = "INTTRACompanyId";
        String module = "Booking";
        String context = "confirmBooking";

        when(mockMapper.findCustomizations(eq(subscriptionIdentifier), eq(module), eq(context)))
                .thenReturn(Collections.emptyList());

        dao.findCustomizations(subscriptionIdentifier, module, context);
        dao.findCustomizations(subscriptionIdentifier, module, context);
        dao.findCustomizations(subscriptionIdentifier, module, context);

        verify(mockMapper, times(3)).findCustomizations(subscriptionIdentifier, module, context);
    }

    @Test
    @DisplayName("findCustomizations - with large result set - should return all items")
    void findCustomizations_withLargeResultSet_shouldReturnAllItems() {
        String subscriptionIdentifier = "INTTRACompanyId";
        String module = "Booking";
        String context = "confirmBooking";

        List<CustomizationConfiguration> largeList = createLargeCustomizationList(100);
        when(mockMapper.findCustomizations(eq(subscriptionIdentifier), eq(module), eq(context)))
                .thenReturn(largeList);

        List<CustomizationConfiguration> result = dao.findCustomizations(subscriptionIdentifier, module, context);

        assertNotNull(result);
        assertEquals(100, result.size());
        verify(mockMapper, times(1)).findCustomizations(subscriptionIdentifier, module, context);
    }

    @Test
    @DisplayName("findCustomizations - with single item result - should return single item list")
    void findCustomizations_withSingleItemResult_shouldReturnSingleItemList() {
        String subscriptionIdentifier = "INTTRACompanyId";
        String module = "Booking";
        String context = "confirmBooking";

        CustomizationConfiguration config = createCustomizationConfiguration("singleConfig");
        when(mockMapper.findCustomizations(eq(subscriptionIdentifier), eq(module), eq(context)))
                .thenReturn(Collections.singletonList(config));

        List<CustomizationConfiguration> result = dao.findCustomizations(subscriptionIdentifier, module, context);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("singleConfig", result.get(0).getName());
        verify(mockMapper, times(1)).findCustomizations(subscriptionIdentifier, module, context);
    }

    // Helper methods

    private List<CustomizationConfiguration> createTestCustomizationList() {
        List<CustomizationConfiguration> list = new ArrayList<>();
        list.add(createCustomizationConfiguration("config1"));
        list.add(createCustomizationConfiguration("config2"));
        return list;
    }

    private List<CustomizationConfiguration> createLargeCustomizationList(int size) {
        List<CustomizationConfiguration> list = new ArrayList<>();
        for (int i = 0; i < size; i++) {
            list.add(createCustomizationConfiguration("config" + i));
        }
        return list;
    }

    private CustomizationConfiguration createCustomizationConfiguration(String name) {
        CustomizationConfiguration config = new CustomizationConfiguration();
        config.setName(name);
        return config;
    }
}

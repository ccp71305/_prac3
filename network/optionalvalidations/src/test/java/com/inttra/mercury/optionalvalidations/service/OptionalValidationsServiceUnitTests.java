package com.inttra.mercury.optionalvalidations.service;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.optionalvalidations.model.ModuleType;
import com.inttra.mercury.optionalvalidations.model.OptionalValidation;
import com.inttra.mercury.optionalvalidations.persistance.OptionalValidationDefinitionDao;
import com.inttra.mercury.optionalvalidations.persistance.OptionalValidationsDao;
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
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("OptionalValidationsService - Unit Tests")
class OptionalValidationsServiceUnitTests {

    @Mock
    private OptionalValidationsDao optionalValidationsDao;

    @Mock
    private OptionalValidationDefinitionDao optionalValidationDefinitionDao;

    @InjectMocks
    private OptionalValidationsService service;

    private InttraPrincipal testActor;
    private static final String TEST_HASH_KEY = "test-hash-key-123";
    private static final int TEST_COMPANY_ID = 888999;

    @BeforeEach
    void setUp() {
        testActor = createTestActor();
    }

    // ==================== updateActiveFlag Tests ====================

    @Test
    @DisplayName("updateActiveFlag - with existing validation and true flag - should update and return validation")
    void updateActiveFlag_withExistingValidationAndTrueFlag_shouldUpdateAndReturnValidation() {
        // Given
        OptionalValidation existingValidation = createTestOptionalValidation(TEST_HASH_KEY, true);
        OptionalValidation updatedValidation = createTestOptionalValidation(TEST_HASH_KEY, true);
        updatedValidation.setActiveFlag(true);

        when(optionalValidationsDao.findByHashKey(eq(TEST_HASH_KEY))).thenReturn(existingValidation);
        when(optionalValidationsDao.update(any(OptionalValidation.class))).thenReturn(updatedValidation);

        // When
        OptionalValidation result = service.updateActiveFlag(testActor, TEST_HASH_KEY, true);

        // Then
        assertNotNull(result);
        assertTrue(result.getActiveFlag());
        verify(optionalValidationsDao, times(1)).findByHashKey(eq(TEST_HASH_KEY));
        verify(optionalValidationsDao, times(1)).update(any(OptionalValidation.class));
    }

    @Test
    @DisplayName("updateActiveFlag - with existing validation and false flag - should update and return validation")
    void updateActiveFlag_withExistingValidationAndFalseFlag_shouldUpdateAndReturnValidation() {
        // Given
        OptionalValidation existingValidation = createTestOptionalValidation(TEST_HASH_KEY, true);
        OptionalValidation updatedValidation = createTestOptionalValidation(TEST_HASH_KEY, false);

        when(optionalValidationsDao.findByHashKey(eq(TEST_HASH_KEY))).thenReturn(existingValidation);
        when(optionalValidationsDao.update(any(OptionalValidation.class))).thenReturn(updatedValidation);

        // When
        OptionalValidation result = service.updateActiveFlag(testActor, TEST_HASH_KEY, false);

        // Then
        assertNotNull(result);
        assertEquals(false, result.getActiveFlag());
        verify(optionalValidationsDao, times(1)).findByHashKey(eq(TEST_HASH_KEY));
        verify(optionalValidationsDao, times(1)).update(any(OptionalValidation.class));
    }

    @Test
    @DisplayName("updateActiveFlag - with non-existing hash key - should throw IllegalArgumentException")
    void updateActiveFlag_withNonExistingHashKey_shouldThrowIllegalArgumentException() {
        // Given
        when(optionalValidationsDao.findByHashKey(eq(TEST_HASH_KEY))).thenReturn(null);

        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
                service.updateActiveFlag(testActor, TEST_HASH_KEY, true)
        );

        assertTrue(exception.getMessage().contains("No OptionalValidation found for hashkey"));
        assertTrue(exception.getMessage().contains(TEST_HASH_KEY));
        verify(optionalValidationsDao, times(1)).findByHashKey(eq(TEST_HASH_KEY));
    }

    @Test
    @DisplayName("updateActiveFlag - with null hash key - should throw IllegalArgumentException")
    void updateActiveFlag_withNullHashKey_shouldThrowIllegalArgumentException() {
        // Given
        when(optionalValidationsDao.findByHashKey(null)).thenReturn(null);

        // When & Then
        assertThrows(IllegalArgumentException.class, () ->
                service.updateActiveFlag(testActor, null, true)
        );

        verify(optionalValidationsDao, times(1)).findByHashKey(null);
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    @DisplayName("updateActiveFlag - parameterized activeFlag values - should handle both")
    void updateActiveFlag_parameterizedActiveFlagValues_shouldHandleBoth(boolean activeFlag) {
        // Given
        OptionalValidation existingValidation = createTestOptionalValidation(TEST_HASH_KEY, !activeFlag);
        OptionalValidation updatedValidation = createTestOptionalValidation(TEST_HASH_KEY, activeFlag);

        when(optionalValidationsDao.findByHashKey(eq(TEST_HASH_KEY))).thenReturn(existingValidation);
        when(optionalValidationsDao.update(any(OptionalValidation.class))).thenReturn(updatedValidation);

        // When
        OptionalValidation result = service.updateActiveFlag(testActor, TEST_HASH_KEY, activeFlag);

        // Then
        assertNotNull(result);
        assertEquals(activeFlag, result.getActiveFlag());
    }

    @Test
    @DisplayName("updateActiveFlag - flipping flag from true to false - should update correctly")
    void updateActiveFlag_flippingFlagFromTrueToFalse_shouldUpdateCorrectly() {
        // Given
        OptionalValidation existingValidation = createTestOptionalValidation(TEST_HASH_KEY, true);
        OptionalValidation updatedValidation = createTestOptionalValidation(TEST_HASH_KEY, false);

        when(optionalValidationsDao.findByHashKey(eq(TEST_HASH_KEY))).thenReturn(existingValidation);
        when(optionalValidationsDao.update(any(OptionalValidation.class))).thenReturn(updatedValidation);

        // When
        OptionalValidation result = service.updateActiveFlag(testActor, TEST_HASH_KEY, false);

        // Then
        assertNotNull(result);
        assertEquals(false, result.getActiveFlag());
    }

    @Test
    @DisplayName("updateActiveFlag - flipping flag from false to true - should update correctly")
    void updateActiveFlag_flippingFlagFromFalseToTrue_shouldUpdateCorrectly() {
        // Given
        OptionalValidation existingValidation = createTestOptionalValidation(TEST_HASH_KEY, false);
        OptionalValidation updatedValidation = createTestOptionalValidation(TEST_HASH_KEY, true);

        when(optionalValidationsDao.findByHashKey(eq(TEST_HASH_KEY))).thenReturn(existingValidation);
        when(optionalValidationsDao.update(any(OptionalValidation.class))).thenReturn(updatedValidation);

        // When
        OptionalValidation result = service.updateActiveFlag(testActor, TEST_HASH_KEY, true);

        // Then
        assertNotNull(result);
        assertTrue(result.getActiveFlag());
    }

    // ==================== listRules Tests ====================

    @Test
    @DisplayName("listRules - with active validations only - should return rule names")
    void listRules_withActiveValidationsOnly_shouldReturnRuleNames() {
        // Given
        OptionalValidation validation1 = createTestOptionalValidation("hash1", true, "RuleOne");
        OptionalValidation validation2 = createTestOptionalValidation("hash2", true, "RuleTwo");
        List<OptionalValidation> validations = Arrays.asList(validation1, validation2);

        when(optionalValidationsDao.findByModuleAndCompanyId(
                eq(ModuleType.Booking), eq(TEST_COMPANY_ID), eq(false)))
                .thenReturn(validations);

        // When
        List<String> result = service.listRules(ModuleType.Booking, TEST_COMPANY_ID, false);

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        assertTrue(result.contains("RuleOne"));
        assertTrue(result.contains("RuleTwo"));
        verify(optionalValidationsDao, times(1))
                .findByModuleAndCompanyId(eq(ModuleType.Booking), eq(TEST_COMPANY_ID), eq(false));
    }

    @Test
    @DisplayName("listRules - with includeInactive true - should return all rule names")
    void listRules_withIncludeInactiveTrue_shouldReturnAllRuleNames() {
        // Given
        OptionalValidation activeValidation = createTestOptionalValidation("hash1", true, "ActiveRule");
        OptionalValidation inactiveValidation = createTestOptionalValidation("hash2", false, "InactiveRule");
        List<OptionalValidation> validations = Arrays.asList(activeValidation, inactiveValidation);

        when(optionalValidationsDao.findByModuleAndCompanyId(
                eq(ModuleType.Booking), eq(TEST_COMPANY_ID), eq(true)))
                .thenReturn(validations);

        // When
        List<String> result = service.listRules(ModuleType.Booking, TEST_COMPANY_ID, true);

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        assertTrue(result.contains("ActiveRule"));
        assertTrue(result.contains("InactiveRule"));
        verify(optionalValidationsDao, times(1))
                .findByModuleAndCompanyId(eq(ModuleType.Booking), eq(TEST_COMPANY_ID), eq(true));
    }

    @Test
    @DisplayName("listRules - with empty validation list - should return empty list")
    void listRules_withEmptyValidationList_shouldReturnEmptyList() {
        // Given
        when(optionalValidationsDao.findByModuleAndCompanyId(
                eq(ModuleType.Booking), eq(TEST_COMPANY_ID), anyBoolean()))
                .thenReturn(Collections.emptyList());

        // When
        List<String> result = service.listRules(ModuleType.Booking, TEST_COMPANY_ID, false);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        assertEquals(0, result.size());
    }

    @Test
    @DisplayName("listRules - with single validation - should return single rule name")
    void listRules_withSingleValidation_shouldReturnSingleRuleName() {
        // Given
        OptionalValidation validation = createTestOptionalValidation("hash1", true, "SingleRule");
        List<OptionalValidation> validations = Collections.singletonList(validation);

        when(optionalValidationsDao.findByModuleAndCompanyId(
                eq(ModuleType.Booking), eq(TEST_COMPANY_ID), eq(false)))
                .thenReturn(validations);

        // When
        List<String> result = service.listRules(ModuleType.Booking, TEST_COMPANY_ID, false);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("SingleRule", result.get(0));
    }

    @Test
    @DisplayName("listRules - with multiple module types - should filter by module type")
    void listRules_withMultipleModuleTypes_shouldFilterByModuleType() {
        // Given
        OptionalValidation validation1 = createTestOptionalValidation("hash1", true, "BookingRule");
        List<OptionalValidation> bookingValidations = Collections.singletonList(validation1);

        when(optionalValidationsDao.findByModuleAndCompanyId(
                eq(ModuleType.Booking), eq(TEST_COMPANY_ID), eq(false)))
                .thenReturn(bookingValidations);

        // When
        List<String> result = service.listRules(ModuleType.Booking, TEST_COMPANY_ID, false);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("BookingRule", result.get(0));
        verify(optionalValidationsDao, times(1))
                .findByModuleAndCompanyId(eq(ModuleType.Booking), eq(TEST_COMPANY_ID), eq(false));
    }

    @Test
    @DisplayName("listRules - with different company IDs - should filter by company ID")
    void listRules_withDifferentCompanyIds_shouldFilterByCompanyId() {
        // Given
        int companyId1 = 111;
        int companyId2 = 222;

        OptionalValidation validation1 = createTestOptionalValidationWithCompanyId("hash1", true, "Rule1", companyId1);
        OptionalValidation validation2 = createTestOptionalValidationWithCompanyId("hash2", true, "Rule2", companyId2);

        when(optionalValidationsDao.findByModuleAndCompanyId(
                eq(ModuleType.Booking), eq(companyId1), eq(false)))
                .thenReturn(Collections.singletonList(validation1));

        when(optionalValidationsDao.findByModuleAndCompanyId(
                eq(ModuleType.Booking), eq(companyId2), eq(false)))
                .thenReturn(Collections.singletonList(validation2));

        // When
        List<String> result1 = service.listRules(ModuleType.Booking, companyId1, false);
        List<String> result2 = service.listRules(ModuleType.Booking, companyId2, false);

        // Then
        assertNotNull(result1);
        assertEquals(1, result1.size());
        assertEquals("Rule1", result1.get(0));

        assertNotNull(result2);
        assertEquals(1, result2.size());
        assertEquals("Rule2", result2.get(0));
    }

    @Test
    @DisplayName("listRules - with multiple validations having same rule name - should include duplicates")
    void listRules_withMultipleValidationsHavingSameRuleName_shouldIncludeDuplicates() {
        // Given
        OptionalValidation validation1 = createTestOptionalValidation("hash1", true, "DuplicateRule");
        OptionalValidation validation2 = createTestOptionalValidation("hash2", true, "DuplicateRule");
        List<OptionalValidation> validations = Arrays.asList(validation1, validation2);

        when(optionalValidationsDao.findByModuleAndCompanyId(
                eq(ModuleType.Booking), eq(TEST_COMPANY_ID), eq(false)))
                .thenReturn(validations);

        // When
        List<String> result = service.listRules(ModuleType.Booking, TEST_COMPANY_ID, false);

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("DuplicateRule", result.get(0));
        assertEquals("DuplicateRule", result.get(1));
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    @DisplayName("listRules - parameterized includeInactive values - should handle both")
    void listRules_parameterizedIncludeInactiveValues_shouldHandleBoth(boolean includeInactive) {
        // Given
        OptionalValidation validation = createTestOptionalValidation("hash1", true, "TestRule");
        List<OptionalValidation> validations = Collections.singletonList(validation);

        when(optionalValidationsDao.findByModuleAndCompanyId(
                eq(ModuleType.Booking), eq(TEST_COMPANY_ID), eq(includeInactive)))
                .thenReturn(validations);

        // When
        List<String> result = service.listRules(ModuleType.Booking, TEST_COMPANY_ID, includeInactive);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("TestRule", result.get(0));
    }

    // ==================== Helper Methods ====================

    private InttraPrincipal createTestActor() {
        InttraPrincipal actor = new InttraPrincipal();
        actor.setId("12345");
        actor.setCompanyId(TEST_COMPANY_ID);
        return actor;
    }

    private OptionalValidation createTestOptionalValidation(String hashKey, boolean activeFlag) {
        return OptionalValidation.builder()
                .hashKey(hashKey)
                .inttraCompanyId(TEST_COMPANY_ID)
                .moduleType(ModuleType.Booking)
                .activeFlag(activeFlag)
                .ruleName("TestRule")
                .validationType("error")
                .build();
    }

    private OptionalValidation createTestOptionalValidation(String hashKey, boolean activeFlag, String ruleName) {
        return OptionalValidation.builder()
                .hashKey(hashKey)
                .inttraCompanyId(TEST_COMPANY_ID)
                .moduleType(ModuleType.Booking)
                .activeFlag(activeFlag)
                .ruleName(ruleName)
                .validationType("error")
                .build();
    }

    private OptionalValidation createTestOptionalValidationWithCompanyId(
            String hashKey, boolean activeFlag, String ruleName, int companyId) {
        return OptionalValidation.builder()
                .hashKey(hashKey)
                .inttraCompanyId(companyId)
                .moduleType(ModuleType.Booking)
                .activeFlag(activeFlag)
                .ruleName(ruleName)
                .validationType("error")
                .build();
    }
}

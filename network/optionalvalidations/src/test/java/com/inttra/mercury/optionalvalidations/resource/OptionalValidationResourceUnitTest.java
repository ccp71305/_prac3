package com.inttra.mercury.optionalvalidations.resource;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.optionalvalidations.model.ModuleType;
import com.inttra.mercury.optionalvalidations.model.OptionalValidation;
import com.inttra.mercury.optionalvalidations.model.OptionalValidationDefinition;
import com.inttra.mercury.optionalvalidations.service.OptionalValidationsService;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.SecurityContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("OptionalValidationResource - Unit Tests")
class OptionalValidationResourceUnitTest {

    @Mock
    private OptionalValidationsService optionalValidationsService;

    @Mock
    private SecurityContext securityContext;

    @Mock
    private InttraPrincipal principal;

    private OptionalValidationResource resource;

    private static final Integer INTTRA_COMPANY_ID = 100;
    private static final String HASH_KEY = "test-hash-key-123";
    private static final String MODULE_CODE = "booking";

    @BeforeEach
    void setUp() {
        resource = new OptionalValidationResource(optionalValidationsService);
        when(securityContext.getUserPrincipal()).thenReturn(principal);
    }

    // ==================== createOrUpdate Tests ====================

    @Test
    @DisplayName("createOrUpdate - with valid optional validation - should create or update successfully")
    void createOrUpdate_withValidOptionalValidation_shouldCreateOrUpdateSuccessfully() {
        // Given
        OptionalValidation inputValidation = createTestOptionalValidation(HASH_KEY, INTTRA_COMPANY_ID);
        OptionalValidation expectedValidation = createTestOptionalValidation(HASH_KEY, INTTRA_COMPANY_ID);
        when(optionalValidationsService.createOrUpdate(any(InttraPrincipal.class), any(OptionalValidation.class)))
                .thenReturn(expectedValidation);

        // When
        OptionalValidation result = resource.createOrUpdate(securityContext, inputValidation);

        // Then
        assertNotNull(result);
        assertEquals(HASH_KEY, result.getHashKey());
        assertEquals(INTTRA_COMPANY_ID, result.getInttraCompanyId());
        verify(optionalValidationsService, times(1)).createOrUpdate(any(InttraPrincipal.class), eq(inputValidation));
    }

    @Test
    @DisplayName("createOrUpdate - verifies principal extraction - should extract principal from security context")
    void createOrUpdate_verifiesPrincipalExtraction_shouldExtractPrincipalFromSecurityContext() {
        // Given
        OptionalValidation inputValidation = createTestOptionalValidation(HASH_KEY, INTTRA_COMPANY_ID);
        OptionalValidation expectedValidation = createTestOptionalValidation(HASH_KEY, INTTRA_COMPANY_ID);
        when(optionalValidationsService.createOrUpdate(any(InttraPrincipal.class), any(OptionalValidation.class)))
                .thenReturn(expectedValidation);

        // When
        resource.createOrUpdate(securityContext, inputValidation);

        // Then
        verify(securityContext, times(1)).getUserPrincipal();
        verify(optionalValidationsService, times(1)).createOrUpdate(eq(principal), any(OptionalValidation.class));
    }

    // ==================== getOptionalValidations Tests ====================

    @Test
    @DisplayName("getOptionalValidations - with valid parameters - should return list of validations")
    void getOptionalValidations_withValidParameters_shouldReturnListOfValidations() {
        // Given
        List<OptionalValidation> expectedValidations = createTestValidationList();
        when(optionalValidationsService.findOptionalValidation(any(ModuleType.class), anyInt(), anyBoolean()))
                .thenReturn(expectedValidations);

        // When
        List<OptionalValidation> result = resource.getOptionalValidations(MODULE_CODE, INTTRA_COMPANY_ID, false);

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        verify(optionalValidationsService, times(1)).findOptionalValidation(
                eq(ModuleType.Booking), eq(INTTRA_COMPANY_ID), eq(false));
    }

    @Test
    @DisplayName("getOptionalValidations - with null includeInactive - should default to false")
    void getOptionalValidations_withNullIncludeInactive_shouldDefaultToFalse() {
        // Given
        List<OptionalValidation> expectedValidations = createTestValidationList();
        when(optionalValidationsService.findOptionalValidation(any(ModuleType.class), anyInt(), anyBoolean()))
                .thenReturn(expectedValidations);

        // When
        List<OptionalValidation> result = resource.getOptionalValidations(MODULE_CODE, INTTRA_COMPANY_ID, null);

        // Then
        assertNotNull(result);
        verify(optionalValidationsService, times(1)).findOptionalValidation(
                eq(ModuleType.Booking), eq(INTTRA_COMPANY_ID), eq(false));
    }

    @Test
    @DisplayName("getOptionalValidations - with includeInactive true - should pass true to service")
    void getOptionalValidations_withIncludeInactiveTrue_shouldPassTrueToService() {
        // Given
        List<OptionalValidation> expectedValidations = createTestValidationList();
        when(optionalValidationsService.findOptionalValidation(any(ModuleType.class), anyInt(), anyBoolean()))
                .thenReturn(expectedValidations);

        // When
        List<OptionalValidation> result = resource.getOptionalValidations(MODULE_CODE, INTTRA_COMPANY_ID, true);

        // Then
        assertNotNull(result);
        verify(optionalValidationsService, times(1)).findOptionalValidation(
                eq(ModuleType.Booking), eq(INTTRA_COMPANY_ID), eq(true));
    }

    @Test
    @DisplayName("getOptionalValidations - with empty result - should return empty list")
    void getOptionalValidations_withEmptyResult_shouldReturnEmptyList() {
        // Given
        when(optionalValidationsService.findOptionalValidation(any(ModuleType.class), anyInt(), anyBoolean()))
                .thenReturn(Collections.emptyList());

        // When
        List<OptionalValidation> result = resource.getOptionalValidations(MODULE_CODE, INTTRA_COMPANY_ID, false);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @ParameterizedTest
    @ValueSource(strings = {"booking", "bill-of-lading", "shipping-instruction", "container-event"})
    @DisplayName("getOptionalValidations - with different module types - should handle all module types")
    void getOptionalValidations_withDifferentModuleTypes_shouldHandleAllModuleTypes(String moduleCode) {
        // Given
        List<OptionalValidation> expectedValidations = createTestValidationList();
        when(optionalValidationsService.findOptionalValidation(any(ModuleType.class), anyInt(), anyBoolean()))
                .thenReturn(expectedValidations);

        // When
        List<OptionalValidation> result = resource.getOptionalValidations(moduleCode, INTTRA_COMPANY_ID, false);

        // Then
        assertNotNull(result);
        assertFalse(result.isEmpty());
    }

    // ==================== listRules Tests ====================

    @Test
    @DisplayName("listRules - with valid parameters - should return list of rule names")
    void listRules_withValidParameters_shouldReturnListOfRuleNames() {
        // Given
        List<String> expectedRules = List.of("rule1", "rule2", "rule3");
        when(optionalValidationsService.listRules(any(ModuleType.class), anyInt(), anyBoolean()))
                .thenReturn(expectedRules);

        // When
        List<String> result = resource.listRules(MODULE_CODE, INTTRA_COMPANY_ID, false);

        // Then
        assertNotNull(result);
        assertEquals(3, result.size());
        assertTrue(result.contains("rule1"));
        verify(optionalValidationsService, times(1)).listRules(
                eq(ModuleType.Booking), eq(INTTRA_COMPANY_ID), eq(false));
    }

    @Test
    @DisplayName("listRules - with null includeInactive - should default to false")
    void listRules_withNullIncludeInactive_shouldDefaultToFalse() {
        // Given
        List<String> expectedRules = List.of("rule1");
        when(optionalValidationsService.listRules(any(ModuleType.class), anyInt(), anyBoolean()))
                .thenReturn(expectedRules);

        // When
        List<String> result = resource.listRules(MODULE_CODE, INTTRA_COMPANY_ID, null);

        // Then
        assertNotNull(result);
        verify(optionalValidationsService, times(1)).listRules(
                eq(ModuleType.Booking), eq(INTTRA_COMPANY_ID), eq(false));
    }

    @Test
    @DisplayName("listRules - with includeInactive true - should pass true to service")
    void listRules_withIncludeInactiveTrue_shouldPassTrueToService() {
        // Given
        List<String> expectedRules = List.of("rule1", "rule2");
        when(optionalValidationsService.listRules(any(ModuleType.class), anyInt(), anyBoolean()))
                .thenReturn(expectedRules);

        // When
        List<String> result = resource.listRules(MODULE_CODE, INTTRA_COMPANY_ID, true);

        // Then
        assertNotNull(result);
        verify(optionalValidationsService, times(1)).listRules(
                eq(ModuleType.Booking), eq(INTTRA_COMPANY_ID), eq(true));
    }

    @Test
    @DisplayName("listRules - with empty result - should return empty list")
    void listRules_withEmptyResult_shouldReturnEmptyList() {
        // Given
        when(optionalValidationsService.listRules(any(ModuleType.class), anyInt(), anyBoolean()))
                .thenReturn(Collections.emptyList());

        // When
        List<String> result = resource.listRules(MODULE_CODE, INTTRA_COMPANY_ID, false);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    // ==================== findOptionalValidationByHashKey Tests ====================

    @Test
    @DisplayName("findOptionalValidationByHashKey - with existing hash key - should return validation")
    void findOptionalValidationByHashKey_withExistingHashKey_shouldReturnValidation() {
        // Given
        OptionalValidation expectedValidation = createTestOptionalValidation(HASH_KEY, INTTRA_COMPANY_ID);
        when(optionalValidationsService.findByHashKey(HASH_KEY))
                .thenReturn(Optional.of(expectedValidation));

        // When
        OptionalValidation result = resource.findOptionalValidationByHashKey(HASH_KEY);

        // Then
        assertNotNull(result);
        assertEquals(HASH_KEY, result.getHashKey());
        assertEquals(INTTRA_COMPANY_ID, result.getInttraCompanyId());
        verify(optionalValidationsService, times(1)).findByHashKey(HASH_KEY);
    }

    @Test
    @DisplayName("findOptionalValidationByHashKey - with non-existing hash key - should throw NotFoundException")
    void findOptionalValidationByHashKey_withNonExistingHashKey_shouldThrowNotFoundException() {
        // Given
        when(optionalValidationsService.findByHashKey(HASH_KEY))
                .thenReturn(Optional.empty());

        // When & Then
        NotFoundException exception = assertThrows(NotFoundException.class, () ->
                resource.findOptionalValidationByHashKey(HASH_KEY)
        );

        assertNotNull(exception);
        verify(optionalValidationsService, times(1)).findByHashKey(HASH_KEY);
    }

    @Test
    @DisplayName("findOptionalValidationByHashKey - with different hash keys - should handle multiple lookups")
    void findOptionalValidationByHashKey_withDifferentHashKeys_shouldHandleMultipleLookups() {
        // Given
        String hashKey1 = "hash-key-1";
        String hashKey2 = "hash-key-2";
        OptionalValidation validation1 = createTestOptionalValidation(hashKey1, INTTRA_COMPANY_ID);
        OptionalValidation validation2 = createTestOptionalValidation(hashKey2, INTTRA_COMPANY_ID + 1);

        when(optionalValidationsService.findByHashKey(hashKey1)).thenReturn(Optional.of(validation1));
        when(optionalValidationsService.findByHashKey(hashKey2)).thenReturn(Optional.of(validation2));

        // When
        OptionalValidation result1 = resource.findOptionalValidationByHashKey(hashKey1);
        OptionalValidation result2 = resource.findOptionalValidationByHashKey(hashKey2);

        // Then
        assertNotNull(result1);
        assertNotNull(result2);
        assertEquals(hashKey1, result1.getHashKey());
        assertEquals(hashKey2, result2.getHashKey());
        verify(optionalValidationsService, times(1)).findByHashKey(hashKey1);
        verify(optionalValidationsService, times(1)).findByHashKey(hashKey2);
    }

    // ==================== deleteOptionalValidation Tests ====================

    @Test
    @DisplayName("deleteOptionalValidation - with valid hash key - should delete successfully")
    void deleteOptionalValidation_withValidHashKey_shouldDeleteSuccessfully() {
        // Given
        doNothing().when(optionalValidationsService).deleteOptionalValidation(HASH_KEY);

        // When
        resource.deleteOptionalValidation(HASH_KEY);

        // Then
        verify(optionalValidationsService, times(1)).deleteOptionalValidation(HASH_KEY);
    }

    @Test
    @DisplayName("deleteOptionalValidation - multiple calls - should delegate to service each time")
    void deleteOptionalValidation_multipleCalls_shouldDelegateToServiceEachTime() {
        // Given
        String hashKey1 = "hash-1";
        String hashKey2 = "hash-2";
        doNothing().when(optionalValidationsService).deleteOptionalValidation(hashKey1);
        doNothing().when(optionalValidationsService).deleteOptionalValidation(hashKey2);

        // When
        resource.deleteOptionalValidation(hashKey1);
        resource.deleteOptionalValidation(hashKey2);

        // Then
        verify(optionalValidationsService, times(1)).deleteOptionalValidation(hashKey1);
        verify(optionalValidationsService, times(1)).deleteOptionalValidation(hashKey2);
    }

    // ==================== updateStatus Tests ====================

    @Test
    @DisplayName("updateStatus - with valid parameters and true flag - should update successfully")
    void updateStatus_withValidParametersAndTrueFlag_shouldUpdateSuccessfully() {
        // Given
        OptionalValidation expectedValidation = createTestOptionalValidation(HASH_KEY, INTTRA_COMPANY_ID);
        when(optionalValidationsService.updateActiveFlag(any(InttraPrincipal.class), eq(HASH_KEY), eq(true)))
                .thenReturn(expectedValidation);

        // When
        OptionalValidation result = resource.updateStatus(securityContext, HASH_KEY, "true");

        // Then
        assertNotNull(result);
        assertEquals(HASH_KEY, result.getHashKey());
        verify(optionalValidationsService, times(1)).updateActiveFlag(eq(principal), eq(HASH_KEY), eq(true));
    }

    @Test
    @DisplayName("updateStatus - with valid parameters and false flag - should update successfully")
    void updateStatus_withValidParametersAndFalseFlag_shouldUpdateSuccessfully() {
        // Given
        OptionalValidation expectedValidation = createTestOptionalValidation(HASH_KEY, INTTRA_COMPANY_ID);
        when(optionalValidationsService.updateActiveFlag(any(InttraPrincipal.class), eq(HASH_KEY), eq(false)))
                .thenReturn(expectedValidation);

        // When
        OptionalValidation result = resource.updateStatus(securityContext, HASH_KEY, "false");

        // Then
        assertNotNull(result);
        assertEquals(HASH_KEY, result.getHashKey());
        verify(optionalValidationsService, times(1)).updateActiveFlag(eq(principal), eq(HASH_KEY), eq(false));
    }

    @Test
    @DisplayName("updateStatus - with IllegalArgumentException from service - should throw NotFoundException")
    void updateStatus_withIllegalArgumentExceptionFromService_shouldThrowNotFoundException() {
        // Given
        when(optionalValidationsService.updateActiveFlag(any(InttraPrincipal.class), eq(HASH_KEY), anyBoolean()))
                .thenThrow(new IllegalArgumentException("Invalid hash key"));

        // When & Then
        assertThrows(NotFoundException.class, () ->
                resource.updateStatus(securityContext, HASH_KEY, "true")
        );

        verify(optionalValidationsService, times(1)).updateActiveFlag(any(InttraPrincipal.class), eq(HASH_KEY), eq(true));
    }

    @ParameterizedTest
    @ValueSource(strings = {"true", "false", "TRUE", "FALSE", "True", "False"})
    @DisplayName("updateStatus - with different boolean string values - should parse correctly")
    void updateStatus_withDifferentBooleanStringValues_shouldParseCorrectly(String activeFlagValue) {
        // Given
        OptionalValidation expectedValidation = createTestOptionalValidation(HASH_KEY, INTTRA_COMPANY_ID);
        when(optionalValidationsService.updateActiveFlag(any(InttraPrincipal.class), eq(HASH_KEY), anyBoolean()))
                .thenReturn(expectedValidation);

        // When
        OptionalValidation result = resource.updateStatus(securityContext, HASH_KEY, activeFlagValue);

        // Then
        assertNotNull(result);
        verify(optionalValidationsService, times(1)).updateActiveFlag(
                eq(principal), eq(HASH_KEY), eq(Boolean.valueOf(activeFlagValue)));
    }

    @Test
    @DisplayName("updateStatus - verifies principal extraction - should extract principal from security context")
    void updateStatus_verifiesPrincipalExtraction_shouldExtractPrincipalFromSecurityContext() {
        // Given
        OptionalValidation expectedValidation = createTestOptionalValidation(HASH_KEY, INTTRA_COMPANY_ID);
        when(optionalValidationsService.updateActiveFlag(any(InttraPrincipal.class), eq(HASH_KEY), anyBoolean()))
                .thenReturn(expectedValidation);

        // When
        resource.updateStatus(securityContext, HASH_KEY, "true");

        // Then
        verify(securityContext, times(1)).getUserPrincipal();
        verify(optionalValidationsService, times(1)).updateActiveFlag(eq(principal), eq(HASH_KEY), eq(true));
    }

    // ==================== getOptionalValidationDefinitions Tests ====================

    @Test
    @DisplayName("getOptionalValidationDefinitions - with definitions available - should return list")
    void getOptionalValidationDefinitions_withDefinitionsAvailable_shouldReturnList() {
        // Given
        List<OptionalValidationDefinition> expectedDefinitions = createTestDefinitions();
        when(optionalValidationsService.getOptionalValidationDefinitions())
                .thenReturn(expectedDefinitions);

        // When
        List<OptionalValidationDefinition> result = resource.getOptionalValidationDefinitions();

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        verify(optionalValidationsService, times(1)).getOptionalValidationDefinitions();
    }

    @Test
    @DisplayName("getOptionalValidationDefinitions - with empty list - should return empty list")
    void getOptionalValidationDefinitions_withEmptyList_shouldReturnEmptyList() {
        // Given
        when(optionalValidationsService.getOptionalValidationDefinitions())
                .thenReturn(Collections.emptyList());

        // When
        List<OptionalValidationDefinition> result = resource.getOptionalValidationDefinitions();

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(optionalValidationsService, times(1)).getOptionalValidationDefinitions();
    }

    @Test
    @DisplayName("getOptionalValidationDefinitions - multiple calls - should delegate each time")
    void getOptionalValidationDefinitions_multipleCalls_shouldDelegateEachTime() {
        // Given
        List<OptionalValidationDefinition> expectedDefinitions = createTestDefinitions();
        when(optionalValidationsService.getOptionalValidationDefinitions())
                .thenReturn(expectedDefinitions);

        // When
        List<OptionalValidationDefinition> result1 = resource.getOptionalValidationDefinitions();
        List<OptionalValidationDefinition> result2 = resource.getOptionalValidationDefinitions();

        // Then
        assertNotNull(result1);
        assertNotNull(result2);
        assertEquals(2, result1.size());
        assertEquals(2, result2.size());
        verify(optionalValidationsService, times(2)).getOptionalValidationDefinitions();
    }

    // ==================== Helper Methods ====================

    private OptionalValidation createTestOptionalValidation(String hashKey, Integer inttraCompanyId) {
        return OptionalValidation.builder()
                .hashKey(hashKey)
                .inttraCompanyId(inttraCompanyId)
                .build();
    }

    private List<OptionalValidation> createTestValidationList() {
        List<OptionalValidation> validations = new ArrayList<>();
        validations.add(createTestOptionalValidation("hash-1", INTTRA_COMPANY_ID));
        validations.add(createTestOptionalValidation("hash-2", INTTRA_COMPANY_ID));
        return validations;
    }

    private List<OptionalValidationDefinition> createTestDefinitions() {
        List<OptionalValidationDefinition> definitions = new ArrayList<>();
        definitions.add(OptionalValidationDefinition.builder()
                .id(1L)
                .module("Booking")
                .build());
        definitions.add(OptionalValidationDefinition.builder()
                .id(2L)
                .module("Rates")
                .build());
        return definitions;
    }
}

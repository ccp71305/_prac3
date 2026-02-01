package com.inttra.mercury.optionalvalidations.service;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.optionalvalidations.model.Audit;
import com.inttra.mercury.optionalvalidations.model.ModuleType;
import com.inttra.mercury.optionalvalidations.model.OptionalValidation;
import com.inttra.mercury.optionalvalidations.model.OptionalValidationDefinition;
import com.inttra.mercury.optionalvalidations.persistance.OptionalValidationDefinitionDao;
import com.inttra.mercury.optionalvalidations.persistance.OptionalValidationsDao;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("OptionalValidationsService - Unit Tests")
class OptionalValidationsServiceUnitTest {

    private static final String TEST_HASH_KEY = "test-hash-key-123";
    private static final Integer TEST_COMPANY_ID = 888999;
    private static final String TEST_RULE_NAME = "TestRuleOne";
    private static final Integer TEST_USER_ID = 12345;

    @Mock
    private OptionalValidationsDao optionalValidationsDao;

    @Mock
    private OptionalValidationDefinitionDao optionalValidationDefinitionDao;

    @InjectMocks
    private OptionalValidationsService service;

    private InttraPrincipal testPrincipal;
    private OptionalValidation testValidation;

    @BeforeEach
    void setUp() {
        testPrincipal = createTestPrincipal();
        testValidation = createTestValidation();
    }

    // ========== createOrUpdate Tests ==========

    @Test
    @DisplayName("createOrUpdate - with null input - should return null")
    void createOrUpdate_withNullInput_shouldReturnNull() {
        OptionalValidation result = service.createOrUpdate(testPrincipal, null);
        
        assertNull(result);
        verify(optionalValidationsDao, never()).save(any());
        verify(optionalValidationsDao, never()).update(any());
    }

    @Test
    @DisplayName("createOrUpdate - with invalid validation type - should throw BadRequestException")
    void createOrUpdate_withInvalidValidationType_shouldThrowBadRequestException() {
        testValidation.setValidationType("INVALID_TYPE");
        
        assertThrows(BadRequestException.class, () -> 
            service.createOrUpdate(testPrincipal, testValidation)
        );
    }

    @Test
    @DisplayName("createOrUpdate - with new validation without hash key - should create")
    void createOrUpdate_withNewValidationWithoutHashKey_shouldCreate() {
        testValidation.setHashKey(null);
        OptionalValidation savedValidation = createTestValidation();
        when(optionalValidationsDao.save(any(OptionalValidation.class))).thenReturn(savedValidation);
        
        OptionalValidation result = service.createOrUpdate(testPrincipal, testValidation);
        
        assertNotNull(result);
        assertEquals(savedValidation, result);
        verify(optionalValidationsDao, times(1)).save(any(OptionalValidation.class));
        verify(optionalValidationsDao, never()).update(any());
    }

    @Test
    @DisplayName("createOrUpdate - with new validation with empty hash key - should create")
    void createOrUpdate_withNewValidationWithEmptyHashKey_shouldCreate() {
        testValidation.setHashKey("");
        OptionalValidation savedValidation = createTestValidation();
        when(optionalValidationsDao.save(any(OptionalValidation.class))).thenReturn(savedValidation);
        
        OptionalValidation result = service.createOrUpdate(testPrincipal, testValidation);
        
        assertNotNull(result);
        assertEquals(savedValidation, result);
        verify(optionalValidationsDao, times(1)).save(any(OptionalValidation.class));
        verify(optionalValidationsDao, never()).update(any());
    }

    @Test
    @DisplayName("createOrUpdate - with existing validation - should update")
    void createOrUpdate_withExistingValidation_shouldUpdate() {
        testValidation.setHashKey(TEST_HASH_KEY);
        OptionalValidation existingValidation = createTestValidation();
        existingValidation.setVersion(1);
        existingValidation.setAudit(new Audit(testPrincipal));
        
        when(optionalValidationsDao.findByHashKey(TEST_HASH_KEY)).thenReturn(existingValidation);
        when(optionalValidationsDao.update(any(OptionalValidation.class))).thenReturn(testValidation);
        
        OptionalValidation result = service.createOrUpdate(testPrincipal, testValidation);
        
        assertNotNull(result);
        assertEquals(testValidation, result);
        assertEquals(1, testValidation.getVersion());
        verify(optionalValidationsDao, times(1)).findByHashKey(TEST_HASH_KEY);
        verify(optionalValidationsDao, times(1)).update(any(OptionalValidation.class));
        verify(optionalValidationsDao, never()).save(any());
    }

    @Test
    @DisplayName("createOrUpdate - with hash key but no existing record - should create")
    void createOrUpdate_withHashKeyButNoExistingRecord_shouldCreate() {
        testValidation.setHashKey(TEST_HASH_KEY);
        when(optionalValidationsDao.findByHashKey(TEST_HASH_KEY)).thenReturn(null);
        when(optionalValidationsDao.save(any(OptionalValidation.class))).thenReturn(testValidation);
        
        OptionalValidation result = service.createOrUpdate(testPrincipal, testValidation);
        
        assertNotNull(result);
        assertEquals(testValidation, result);
        verify(optionalValidationsDao, times(1)).findByHashKey(TEST_HASH_KEY);
        verify(optionalValidationsDao, times(1)).save(any(OptionalValidation.class));
        verify(optionalValidationsDao, never()).update(any());
    }

    // ========== create Tests (via createOrUpdate) ==========

    @Test
    @DisplayName("create - with valid validation without audit - should set audit and save")
    void create_withValidValidationWithoutAudit_shouldSetAuditAndSave() {
        testValidation.setHashKey(null);
        testValidation.setAudit(null);
        when(optionalValidationsDao.save(any(OptionalValidation.class))).thenReturn(testValidation);
        
        OptionalValidation result = service.createOrUpdate(testPrincipal, testValidation);
        
        assertNotNull(result);
        assertNotNull(testValidation.getAudit());
        verify(optionalValidationsDao, times(1)).save(any(OptionalValidation.class));
    }

    @Test
    @DisplayName("create - with valid validation with existing audit - should preserve audit and save")
    void create_withValidValidationWithExistingAudit_shouldPreserveAuditAndSave() {
        testValidation.setHashKey(null);
        Audit existingAudit = new Audit(testPrincipal);
        testValidation.setAudit(existingAudit);
        when(optionalValidationsDao.save(any(OptionalValidation.class))).thenReturn(testValidation);
        
        OptionalValidation result = service.createOrUpdate(testPrincipal, testValidation);
        
        assertNotNull(result);
        assertEquals(existingAudit, testValidation.getAudit());
        verify(optionalValidationsDao, times(1)).save(any(OptionalValidation.class));
    }

    // ========== update Tests (via updateActiveFlag) ==========

    @Test
    @DisplayName("update - with validation without audit - should create audit and update")
    void update_withValidationWithoutAudit_shouldCreateAuditAndUpdate() {
        testValidation.setAudit(null);
        when(optionalValidationsDao.findByHashKey(TEST_HASH_KEY)).thenReturn(testValidation);
        when(optionalValidationsDao.update(any(OptionalValidation.class))).thenReturn(testValidation);
        
        OptionalValidation result = service.updateActiveFlag(testPrincipal, TEST_HASH_KEY, false);
        
        assertNotNull(result);
        assertNotNull(testValidation.getAudit());
        verify(optionalValidationsDao, times(1)).update(any(OptionalValidation.class));
    }

    @Test
    @DisplayName("update - with validation with existing audit - should update lastModified")
    void update_withValidationWithExistingAudit_shouldUpdateLastModified() {
        Audit existingAudit = new Audit(testPrincipal);
        testValidation.setAudit(existingAudit);
        when(optionalValidationsDao.findByHashKey(TEST_HASH_KEY)).thenReturn(testValidation);
        when(optionalValidationsDao.update(any(OptionalValidation.class))).thenReturn(testValidation);
        
        OptionalValidation result = service.updateActiveFlag(testPrincipal, TEST_HASH_KEY, true);
        
        assertNotNull(result);
        assertEquals(existingAudit, testValidation.getAudit());
        verify(optionalValidationsDao, times(1)).update(any(OptionalValidation.class));
    }

    // ========== findByHashKey Tests ==========

    @Test
    @DisplayName("findByHashKey - with existing hash key - should return Optional with validation")
    void findByHashKey_withExistingHashKey_shouldReturnOptionalWithValidation() {
        when(optionalValidationsDao.findByHashKey(TEST_HASH_KEY)).thenReturn(testValidation);
        
        Optional<OptionalValidation> result = service.findByHashKey(TEST_HASH_KEY);
        
        assertTrue(result.isPresent());
        assertEquals(testValidation, result.get());
        verify(optionalValidationsDao, times(1)).findByHashKey(TEST_HASH_KEY);
    }

    @Test
    @DisplayName("findByHashKey - with non-existing hash key - should return empty Optional")
    void findByHashKey_withNonExistingHashKey_shouldReturnEmptyOptional() {
        when(optionalValidationsDao.findByHashKey(TEST_HASH_KEY)).thenReturn(null);
        
        Optional<OptionalValidation> result = service.findByHashKey(TEST_HASH_KEY);
        
        assertFalse(result.isPresent());
        verify(optionalValidationsDao, times(1)).findByHashKey(TEST_HASH_KEY);
    }

    // ========== findOptionalValidation Tests ==========

    @Test
    @DisplayName("findOptionalValidation - with valid parameters - should return list")
    void findOptionalValidation_withValidParameters_shouldReturnList() {
        List<OptionalValidation> expectedList = Arrays.asList(testValidation);
        when(optionalValidationsDao.findByModuleAndCompanyId(eq(ModuleType.Booking), eq(TEST_COMPANY_ID), eq(false)))
            .thenReturn(expectedList);
        
        List<OptionalValidation> result = service.findOptionalValidation(ModuleType.Booking, TEST_COMPANY_ID, false);
        
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(testValidation, result.get(0));
        verify(optionalValidationsDao, times(1)).findByModuleAndCompanyId(ModuleType.Booking, TEST_COMPANY_ID, false);
    }

    @Test
    @DisplayName("findOptionalValidation - including inactive - should return all validations")
    void findOptionalValidation_includingInactive_shouldReturnAllValidations() {
        OptionalValidation inactiveValidation = createTestValidation();
        inactiveValidation.setActiveFlag(false);
        List<OptionalValidation> expectedList = Arrays.asList(testValidation, inactiveValidation);
        when(optionalValidationsDao.findByModuleAndCompanyId(eq(ModuleType.Booking), eq(TEST_COMPANY_ID), eq(true)))
            .thenReturn(expectedList);
        
        List<OptionalValidation> result = service.findOptionalValidation(ModuleType.Booking, TEST_COMPANY_ID, true);
        
        assertNotNull(result);
        assertEquals(2, result.size());
        verify(optionalValidationsDao, times(1)).findByModuleAndCompanyId(ModuleType.Booking, TEST_COMPANY_ID, true);
    }

    @Test
    @DisplayName("findOptionalValidation - with no results - should return empty list")
    void findOptionalValidation_withNoResults_shouldReturnEmptyList() {
        when(optionalValidationsDao.findByModuleAndCompanyId(any(ModuleType.class), anyInt(), anyBoolean()))
            .thenReturn(Collections.emptyList());
        
        List<OptionalValidation> result = service.findOptionalValidation(ModuleType.Booking, TEST_COMPANY_ID, false);
        
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    // ========== deleteOptionalValidation Tests ==========

    @Test
    @DisplayName("deleteOptionalValidation - with existing hash key - should delete successfully")
    void deleteOptionalValidation_withExistingHashKey_shouldDeleteSuccessfully() {
        when(optionalValidationsDao.findByHashKey(TEST_HASH_KEY)).thenReturn(testValidation);
        
        service.deleteOptionalValidation(TEST_HASH_KEY);
        
        verify(optionalValidationsDao, times(1)).findByHashKey(TEST_HASH_KEY);
        verify(optionalValidationsDao, times(1)).deleteByHashKey(TEST_HASH_KEY);
    }

    @Test
    @DisplayName("deleteOptionalValidation - with non-existing hash key - should throw NotFoundException")
    void deleteOptionalValidation_withNonExistingHashKey_shouldThrowNotFoundException() {
        when(optionalValidationsDao.findByHashKey(TEST_HASH_KEY)).thenReturn(null);
        
        NotFoundException exception = assertThrows(NotFoundException.class, () ->
            service.deleteOptionalValidation(TEST_HASH_KEY)
        );
        
        assertTrue(exception.getMessage().contains(TEST_HASH_KEY));
        verify(optionalValidationsDao, times(1)).findByHashKey(TEST_HASH_KEY);
        verify(optionalValidationsDao, never()).deleteByHashKey(anyString());
    }

    @Test
    @DisplayName("deleteOptionalValidation - with empty Optional - should throw NotFoundException")
    void deleteOptionalValidation_withEmptyOptional_shouldThrowNotFoundException() {
        when(optionalValidationsDao.findByHashKey(TEST_HASH_KEY)).thenReturn(null);
        
        assertThrows(NotFoundException.class, () ->
            service.deleteOptionalValidation(TEST_HASH_KEY)
        );
        
        verify(optionalValidationsDao, never()).deleteByHashKey(anyString());
    }

    // ========== updateActiveFlag Tests ==========

    @Test
    @DisplayName("updateActiveFlag - with existing validation - should update active flag to true")
    void updateActiveFlag_withExistingValidation_shouldUpdateActiveFlagToTrue() {
        testValidation.setActiveFlag(false);
        when(optionalValidationsDao.findByHashKey(TEST_HASH_KEY)).thenReturn(testValidation);
        when(optionalValidationsDao.update(any(OptionalValidation.class))).thenReturn(testValidation);
        
        OptionalValidation result = service.updateActiveFlag(testPrincipal, TEST_HASH_KEY, true);
        
        assertNotNull(result);
        assertTrue(result.getActiveFlag());
        verify(optionalValidationsDao, times(1)).findByHashKey(TEST_HASH_KEY);
        verify(optionalValidationsDao, times(1)).update(any(OptionalValidation.class));
    }

    @Test
    @DisplayName("updateActiveFlag - with existing validation - should update active flag to false")
    void updateActiveFlag_withExistingValidation_shouldUpdateActiveFlagToFalse() {
        testValidation.setActiveFlag(true);
        when(optionalValidationsDao.findByHashKey(TEST_HASH_KEY)).thenReturn(testValidation);
        when(optionalValidationsDao.update(any(OptionalValidation.class))).thenReturn(testValidation);
        
        OptionalValidation result = service.updateActiveFlag(testPrincipal, TEST_HASH_KEY, false);
        
        assertNotNull(result);
        assertFalse(result.getActiveFlag());
        verify(optionalValidationsDao, times(1)).findByHashKey(TEST_HASH_KEY);
        verify(optionalValidationsDao, times(1)).update(any(OptionalValidation.class));
    }

    @Test
    @DisplayName("updateActiveFlag - with non-existing validation - should throw IllegalArgumentException")
    void updateActiveFlag_withNonExistingValidation_shouldThrowIllegalArgumentException() {
        when(optionalValidationsDao.findByHashKey(TEST_HASH_KEY)).thenReturn(null);
        
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
            service.updateActiveFlag(testPrincipal, TEST_HASH_KEY, true)
        );
        
        assertTrue(exception.getMessage().contains(TEST_HASH_KEY));
        verify(optionalValidationsDao, times(1)).findByHashKey(TEST_HASH_KEY);
        verify(optionalValidationsDao, never()).update(any());
    }

    // ========== listRules Tests ==========

    @Test
    @DisplayName("listRules - with multiple validations - should return list of rule names")
    void listRules_withMultipleValidations_shouldReturnListOfRuleNames() {
        OptionalValidation validation1 = createTestValidation();
        validation1.setRuleName("Rule1");
        OptionalValidation validation2 = createTestValidation();
        validation2.setRuleName("Rule2");
        OptionalValidation validation3 = createTestValidation();
        validation3.setRuleName("Rule3");
        
        List<OptionalValidation> validations = Arrays.asList(validation1, validation2, validation3);
        when(optionalValidationsDao.findByModuleAndCompanyId(eq(ModuleType.Booking), eq(TEST_COMPANY_ID), eq(false)))
            .thenReturn(validations);
        
        List<String> result = service.listRules(ModuleType.Booking, TEST_COMPANY_ID, false);
        
        assertNotNull(result);
        assertEquals(3, result.size());
        assertTrue(result.contains("Rule1"));
        assertTrue(result.contains("Rule2"));
        assertTrue(result.contains("Rule3"));
        verify(optionalValidationsDao, times(1)).findByModuleAndCompanyId(ModuleType.Booking, TEST_COMPANY_ID, false);
    }

    @Test
    @DisplayName("listRules - including inactive - should return all rule names")
    void listRules_includingInactive_shouldReturnAllRuleNames() {
        OptionalValidation activeValidation = createTestValidation();
        activeValidation.setRuleName("ActiveRule");
        activeValidation.setActiveFlag(true);
        
        OptionalValidation inactiveValidation = createTestValidation();
        inactiveValidation.setRuleName("InactiveRule");
        inactiveValidation.setActiveFlag(false);
        
        List<OptionalValidation> validations = Arrays.asList(activeValidation, inactiveValidation);
        when(optionalValidationsDao.findByModuleAndCompanyId(eq(ModuleType.Booking), eq(TEST_COMPANY_ID), eq(true)))
            .thenReturn(validations);
        
        List<String> result = service.listRules(ModuleType.Booking, TEST_COMPANY_ID, true);
        
        assertNotNull(result);
        assertEquals(2, result.size());
        assertTrue(result.contains("ActiveRule"));
        assertTrue(result.contains("InactiveRule"));
    }

    @Test
    @DisplayName("listRules - with no validations - should return empty list")
    void listRules_withNoValidations_shouldReturnEmptyList() {
        when(optionalValidationsDao.findByModuleAndCompanyId(any(ModuleType.class), anyInt(), anyBoolean()))
            .thenReturn(Collections.emptyList());
        
        List<String> result = service.listRules(ModuleType.Booking, TEST_COMPANY_ID, false);
        
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    // ========== getOptionalValidationDefinitions Tests ==========

    @Test
    @DisplayName("getOptionalValidationDefinitions - should return all definitions")
    void getOptionalValidationDefinitions_shouldReturnAllDefinitions() {
        OptionalValidationDefinition def1 = OptionalValidationDefinition.builder().id(1).module("Booking").build();
        OptionalValidationDefinition def2 = OptionalValidationDefinition.builder().id(2).module("Booking").build();
        List<OptionalValidationDefinition> expectedDefinitions = Arrays.asList(def1, def2);
        
        when(optionalValidationDefinitionDao.getOptionalValidationDefinitions()).thenReturn(expectedDefinitions);
        
        List<OptionalValidationDefinition> result = service.getOptionalValidationDefinitions();
        
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals(def1, result.get(0));
        assertEquals(def2, result.get(1));
        verify(optionalValidationDefinitionDao, times(1)).getOptionalValidationDefinitions();
    }

    @Test
    @DisplayName("getOptionalValidationDefinitions - with empty list - should return empty list")
    void getOptionalValidationDefinitions_withEmptyList_shouldReturnEmptyList() {
        when(optionalValidationDefinitionDao.getOptionalValidationDefinitions()).thenReturn(Collections.emptyList());
        
        List<OptionalValidationDefinition> result = service.getOptionalValidationDefinitions();
        
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    // ========== Helper Methods ==========

    private InttraPrincipal createTestPrincipal() {
        InttraPrincipal principal = new InttraPrincipal();
        principal.setId(String.valueOf(TEST_USER_ID));
        principal.setCompanyId(TEST_COMPANY_ID);
        return principal;
    }

    private OptionalValidation createTestValidation() {
        return OptionalValidation.builder()
                .hashKey(TEST_HASH_KEY)
                .inttraCompanyId(TEST_COMPANY_ID)
                .moduleType(ModuleType.Booking)
                .activeFlag(true)
                .ruleName(TEST_RULE_NAME)
                .validationType("error")
                .build();
    }
}

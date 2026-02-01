package com.inttra.mercury.optionalvalidations.persistance;

import com.inttra.mercury.cloudsdk.database.api.DatabaseRepository;
import com.inttra.mercury.cloudsdk.database.api.QuerySpec;
import com.inttra.mercury.cloudsdk.database.api.id.DefaultPartitionKey;
import com.inttra.mercury.cloudsdk.database.model.CloudAttributeValue;
import com.inttra.mercury.optionalvalidations.model.Audit;
import com.inttra.mercury.optionalvalidations.model.ModuleType;
import com.inttra.mercury.optionalvalidations.model.OptionalValidation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.ArrayList;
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
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("OptionalValidationsDao - Unit Tests")
class OptionalValidationsDaoUnitTest {

    @Mock
    private DatabaseRepository<OptionalValidation, DefaultPartitionKey<String>> repository;

    private OptionalValidationsDao dao;

    @BeforeEach
    void setUp() {
        dao = new OptionalValidationsDao(repository);
    }

    // Constructor Tests

    @Test
    @DisplayName("constructor - with valid repository - should initialize successfully")
    void constructor_withValidRepository_shouldInitializeSuccessfully() {
        // When
        OptionalValidationsDao newDao = new OptionalValidationsDao(repository);

        // Then
        assertNotNull(newDao);
        assertNotNull(newDao.repository);
    }

    @Test
    @DisplayName("constructor - with null repository - should throw IllegalArgumentException")
    void constructor_withNullRepository_shouldThrowIllegalArgumentException() {
        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> 
            new OptionalValidationsDao(null)
        );

        assertEquals("repository must not be null", exception.getMessage());
    }

    // findByModuleAndCompanyId Tests

    @Test
    @DisplayName("findByModuleAndCompanyId - with null moduleType - should throw IllegalArgumentException")
    void findByModuleAndCompanyId_withNullModuleType_shouldThrowIllegalArgumentException() {
        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> 
            dao.findByModuleAndCompanyId(null, 123, false)
        );

        assertEquals("moduleType must not be null", exception.getMessage());
    }

    @Test
    @DisplayName("findByModuleAndCompanyId - with valid parameters and includeInActive false - should return only active validations")
    void findByModuleAndCompanyId_withValidParametersAndIncludeInActiveFalse_shouldReturnOnlyActiveValidations() {
        // Given
        ModuleType moduleType = ModuleType.Booking;
        int companyId = 100;

        OptionalValidation gsiResult1 = OptionalValidation.builder()
                .hashKey("key1")
                .moduleType(moduleType)
                .inttraCompanyId(companyId)
                .build();

        OptionalValidation gsiResult2 = OptionalValidation.builder()
                .hashKey("key2")
                .moduleType(moduleType)
                .inttraCompanyId(companyId)
                .build();

        OptionalValidation fullItem1 = OptionalValidation.builder()
                .hashKey("key1")
                .moduleType(moduleType)
                .inttraCompanyId(companyId)
                .activeFlag(true)
                .ruleName("Rule1")
                .build();

        OptionalValidation fullItem2 = OptionalValidation.builder()
                .hashKey("key2")
                .moduleType(moduleType)
                .inttraCompanyId(companyId)
                .activeFlag(false)
                .ruleName("Rule2")
                .build();

        when(repository.query(any(QuerySpec.class))).thenReturn(Arrays.asList(gsiResult1, gsiResult2));
        when(repository.batchGetByIds(any(List.class))).thenReturn(Arrays.asList(fullItem1, fullItem2));

        // When
        List<OptionalValidation> result = dao.findByModuleAndCompanyId(moduleType, companyId, false);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertTrue(result.get(0).getActiveFlag());
        assertEquals("Rule1", result.get(0).getRuleName());

        verify(repository, times(1)).query(any(QuerySpec.class));
        verify(repository, times(1)).batchGetByIds(any(List.class));
    }

    @Test
    @DisplayName("findByModuleAndCompanyId - with valid parameters and includeInActive true - should return all validations")
    void findByModuleAndCompanyId_withValidParametersAndIncludeInActiveTrue_shouldReturnAllValidations() {
        // Given
        ModuleType moduleType = ModuleType.BillOfLading;
        int companyId = 200;

        OptionalValidation gsiResult = OptionalValidation.builder()
                .hashKey("key1")
                .build();

        OptionalValidation fullItem1 = OptionalValidation.builder()
                .hashKey("key1")
                .moduleType(moduleType)
                .inttraCompanyId(companyId)
                .activeFlag(true)
                .build();

        OptionalValidation fullItem2 = OptionalValidation.builder()
                .hashKey("key2")
                .moduleType(moduleType)
                .inttraCompanyId(companyId)
                .activeFlag(false)
                .build();

        when(repository.query(any(QuerySpec.class))).thenReturn(Collections.singletonList(gsiResult));
        when(repository.batchGetByIds(any(List.class))).thenReturn(Arrays.asList(fullItem1, fullItem2));

        // When
        List<OptionalValidation> result = dao.findByModuleAndCompanyId(moduleType, companyId, true);

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
    }

    @Test
    @DisplayName("findByModuleAndCompanyId - with empty GSI results - should return empty list")
    void findByModuleAndCompanyId_withEmptyGsiResults_shouldReturnEmptyList() {
        // Given
        ModuleType moduleType = ModuleType.OceanSchedule;
        int companyId = 300;

        when(repository.query(any(QuerySpec.class))).thenReturn(Collections.emptyList());

        // When
        List<OptionalValidation> result = dao.findByModuleAndCompanyId(moduleType, companyId, false);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());

        verify(repository, times(1)).query(any(QuerySpec.class));
        verify(repository, times(0)).batchGetByIds(any(List.class));
    }

    @Test
    @DisplayName("findByModuleAndCompanyId - with null GSI results - should return empty list")
    void findByModuleAndCompanyId_withNullGsiResults_shouldReturnEmptyList() {
        // Given
        ModuleType moduleType = ModuleType.ShippingInstruction;
        int companyId = 400;

        when(repository.query(any(QuerySpec.class))).thenReturn(null);

        // When
        List<OptionalValidation> result = dao.findByModuleAndCompanyId(moduleType, companyId, true);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("findByModuleAndCompanyId - with null elements in GSI results - should filter them out")
    void findByModuleAndCompanyId_withNullElementsInGsiResults_shouldFilterThemOut() {
        // Given
        ModuleType moduleType = ModuleType.Booking;
        int companyId = 500;

        OptionalValidation gsiResult1 = OptionalValidation.builder()
                .hashKey("key1")
                .build();

        OptionalValidation fullItem1 = OptionalValidation.builder()
                .hashKey("key1")
                .moduleType(moduleType)
                .inttraCompanyId(companyId)
                .activeFlag(true)
                .build();

        when(repository.query(any(QuerySpec.class))).thenReturn(Arrays.asList(gsiResult1, null));
        when(repository.batchGetByIds(any(List.class))).thenReturn(Collections.singletonList(fullItem1));

        // When
        List<OptionalValidation> result = dao.findByModuleAndCompanyId(moduleType, companyId, false);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    @DisplayName("findByModuleAndCompanyId - with null hashKey in GSI results - should filter them out")
    void findByModuleAndCompanyId_withNullHashKeyInGsiResults_shouldFilterThemOut() {
        // Given
        ModuleType moduleType = ModuleType.ContainerEvent;
        int companyId = 600;

        OptionalValidation gsiResult1 = OptionalValidation.builder()
                .hashKey("key1")
                .build();

        OptionalValidation gsiResult2 = OptionalValidation.builder()
                .hashKey(null)
                .build();

        OptionalValidation fullItem1 = OptionalValidation.builder()
                .hashKey("key1")
                .moduleType(moduleType)
                .inttraCompanyId(companyId)
                .activeFlag(true)
                .build();

        when(repository.query(any(QuerySpec.class))).thenReturn(Arrays.asList(gsiResult1, gsiResult2));
        when(repository.batchGetByIds(any(List.class))).thenReturn(Collections.singletonList(fullItem1));

        // When
        List<OptionalValidation> result = dao.findByModuleAndCompanyId(moduleType, companyId, true);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    @DisplayName("findByModuleAndCompanyId - verifies QuerySpec construction")
    void findByModuleAndCompanyId_verifiesQuerySpecConstruction() {
        // Given
        ModuleType moduleType = ModuleType.eInvoice;
        int companyId = 700;

        when(repository.query(any(QuerySpec.class))).thenReturn(Collections.emptyList());

        // When
        dao.findByModuleAndCompanyId(moduleType, companyId, false);

        // Then
        ArgumentCaptor<QuerySpec> querySpecCaptor = ArgumentCaptor.forClass(QuerySpec.class);
        verify(repository).query(querySpecCaptor.capture());

        QuerySpec capturedSpec = querySpecCaptor.getValue();
        assertNotNull(capturedSpec);
    }

    @Test
    @DisplayName("findByModuleAndCompanyId - with all active validations - should return all")
    void findByModuleAndCompanyId_withAllActiveValidations_shouldReturnAll() {
        // Given
        ModuleType moduleType = ModuleType.ShippingOrder;
        int companyId = 800;

        OptionalValidation gsiResult = OptionalValidation.builder()
                .hashKey("key1")
                .build();

        OptionalValidation fullItem1 = OptionalValidation.builder()
                .hashKey("key1")
                .moduleType(moduleType)
                .inttraCompanyId(companyId)
                .activeFlag(true)
                .build();

        OptionalValidation fullItem2 = OptionalValidation.builder()
                .hashKey("key2")
                .moduleType(moduleType)
                .inttraCompanyId(companyId)
                .activeFlag(true)
                .build();

        when(repository.query(any(QuerySpec.class))).thenReturn(Collections.singletonList(gsiResult));
        when(repository.batchGetByIds(any(List.class))).thenReturn(Arrays.asList(fullItem1, fullItem2));

        // When
        List<OptionalValidation> result = dao.findByModuleAndCompanyId(moduleType, companyId, false);

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        assertTrue(result.stream().allMatch(OptionalValidation::getActiveFlag));
    }

    // save Tests

    @Test
    @DisplayName("save - with null optionalValidation - should throw IllegalArgumentException")
    void save_withNullOptionalValidation_shouldThrowIllegalArgumentException() {
        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> 
            dao.save(null)
        );

        assertEquals("optionalValidation must not be null", exception.getMessage());
    }

    @Test
    @DisplayName("save - with valid optionalValidation with hashKey - should save successfully")
    void save_withValidOptionalValidationWithHashKey_shouldSaveSuccessfully() {
        // Given
        OptionalValidation validation = OptionalValidation.builder()
                .hashKey("existing-key-123")
                .moduleType(ModuleType.Booking)
                .inttraCompanyId(100)
                .activeFlag(true)
                .build();

        when(repository.save(validation)).thenReturn(validation);

        // When
        OptionalValidation result = dao.save(validation);

        // Then
        assertNotNull(result);
        assertEquals("existing-key-123", result.getHashKey());

        verify(repository, times(1)).save(validation);
    }

    @Test
    @DisplayName("save - with valid optionalValidation without hashKey - should generate UUID and save")
    void save_withValidOptionalValidationWithoutHashKey_shouldGenerateUuidAndSave() {
        // Given
        OptionalValidation validation = OptionalValidation.builder()
                .hashKey(null)
                .moduleType(ModuleType.BillOfLading)
                .inttraCompanyId(200)
                .activeFlag(true)
                .build();

        OptionalValidation savedValidation = OptionalValidation.builder()
                .hashKey("generated-uuid-456")
                .moduleType(ModuleType.BillOfLading)
                .inttraCompanyId(200)
                .activeFlag(true)
                .build();

        when(repository.save(any(OptionalValidation.class))).thenReturn(savedValidation);

        // When
        OptionalValidation result = dao.save(validation);

        // Then
        assertNotNull(result);
        assertNotNull(validation.getHashKey()); // UUID should be set
        assertNotNull(result.getHashKey());

        verify(repository, times(1)).save(any(OptionalValidation.class));
    }

    @Test
    @DisplayName("save - with empty hashKey - should generate UUID and save")
    void save_withEmptyHashKey_shouldGenerateUuidAndSave() {
        // Given
        OptionalValidation validation = OptionalValidation.builder()
                .hashKey("")
                .moduleType(ModuleType.OceanSchedule)
                .inttraCompanyId(300)
                .activeFlag(false)
                .build();

        when(repository.save(any(OptionalValidation.class))).thenReturn(validation);

        // When
        OptionalValidation result = dao.save(validation);

        // Then
        assertNotNull(result);
        assertFalse(validation.getHashKey().isEmpty()); // UUID should be generated

        verify(repository, times(1)).save(validation);
    }

    @Test
    @DisplayName("save - with complete optionalValidation - should save all fields")
    void save_withCompleteOptionalValidation_shouldSaveAllFields() {
        // Given
        Audit audit = Audit.builder()
                .createdBy("user123")
                .createdDateUtc(java.time.OffsetDateTime.now())
                .build();

        OptionalValidation validation = OptionalValidation.builder()
                .hashKey("complete-key")
                .moduleType(ModuleType.ShippingInstruction)
                .inttraCompanyId(400)
                .activeFlag(true)
                .ruleName("CompleteRule")
                .version(1)
                .audit(audit)
                .build();

        when(repository.save(validation)).thenReturn(validation);

        // When
        OptionalValidation result = dao.save(validation);

        // Then
        assertNotNull(result);
        assertEquals("complete-key", result.getHashKey());
        assertEquals("CompleteRule", result.getRuleName());
        assertEquals(1, result.getVersion());
        assertNotNull(result.getAudit());

        verify(repository, times(1)).save(validation);
    }

    // update Tests

    @Test
    @DisplayName("update - with null optionalValidation - should throw IllegalArgumentException")
    void update_withNullOptionalValidation_shouldThrowIllegalArgumentException() {
        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> 
            dao.update(null)
        );

        assertEquals("optionalValidation must not be null", exception.getMessage());
    }

    @Test
    @DisplayName("update - with valid optionalValidation - should update successfully")
    void update_withValidOptionalValidation_shouldUpdateSuccessfully() {
        // Given
        OptionalValidation validation = OptionalValidation.builder()
                .hashKey("update-key-123")
                .moduleType(ModuleType.Booking)
                .inttraCompanyId(500)
                .activeFlag(false)
                .ruleName("UpdatedRule")
                .build();

        when(repository.update(validation)).thenReturn(validation);

        // When
        OptionalValidation result = dao.update(validation);

        // Then
        assertNotNull(result);
        assertEquals("update-key-123", result.getHashKey());
        assertEquals("UpdatedRule", result.getRuleName());
        assertFalse(result.getActiveFlag());

        verify(repository, times(1)).update(validation);
    }

    @Test
    @DisplayName("update - with modified fields - should persist changes")
    void update_withModifiedFields_shouldPersistChanges() {
        // Given
        OptionalValidation validation = OptionalValidation.builder()
                .hashKey("modify-key-456")
                .moduleType(ModuleType.ContainerAllocationManagement)
                .inttraCompanyId(600)
                .activeFlag(true)
                .ruleName("ModifiedRule")
                .version(2)
                .build();

        when(repository.update(validation)).thenReturn(validation);

        // When
        OptionalValidation result = dao.update(validation);

        // Then
        assertNotNull(result);
        assertEquals(2, result.getVersion());

        verify(repository, times(1)).update(validation);
    }

    // findByHashKey Tests

    @Test
    @DisplayName("findByHashKey - with null hashKey - should throw IllegalArgumentException")
    void findByHashKey_withNullHashKey_shouldThrowIllegalArgumentException() {
        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> 
            dao.findByHashKey(null)
        );

        assertEquals("hashKey must not be null", exception.getMessage());
    }

    @Test
    @DisplayName("findByHashKey - with existing hashKey - should return optionalValidation")
    void findByHashKey_withExistingHashKey_shouldReturnOptionalValidation() {
        // Given
        String hashKey = "find-key-123";
        OptionalValidation validation = OptionalValidation.builder()
                .hashKey(hashKey)
                .moduleType(ModuleType.Booking)
                .inttraCompanyId(700)
                .activeFlag(true)
                .build();

        when(repository.findById(any(DefaultPartitionKey.class))).thenReturn(Optional.of(validation));

        // When
        OptionalValidation result = dao.findByHashKey(hashKey);

        // Then
        assertNotNull(result);
        assertEquals(hashKey, result.getHashKey());

        verify(repository, times(1)).findById(any(DefaultPartitionKey.class));
    }

    @Test
    @DisplayName("findByHashKey - with non-existing hashKey - should return null")
    void findByHashKey_withNonExistingHashKey_shouldReturnNull() {
        // Given
        String hashKey = "non-existing-key";

        when(repository.findById(any(DefaultPartitionKey.class))).thenReturn(Optional.empty());

        // When
        OptionalValidation result = dao.findByHashKey(hashKey);

        // Then
        assertNull(result);

        verify(repository, times(1)).findById(any(DefaultPartitionKey.class));
    }

    @Test
    @DisplayName("findByHashKey - with valid hashKey - should call repository with correct key")
    void findByHashKey_withValidHashKey_shouldCallRepositoryWithCorrectKey() {
        // Given
        String hashKey = "test-key-789";

        when(repository.findById(any(DefaultPartitionKey.class))).thenReturn(Optional.empty());

        // When
        dao.findByHashKey(hashKey);

        // Then
        ArgumentCaptor<DefaultPartitionKey> keyCaptor = ArgumentCaptor.forClass(DefaultPartitionKey.class);
        verify(repository).findById(keyCaptor.capture());

        DefaultPartitionKey capturedKey = keyCaptor.getValue();
        assertNotNull(capturedKey);
    }

    // deleteByHashKey Tests

    @Test
    @DisplayName("deleteByHashKey - with null hashKey - should throw IllegalArgumentException")
    void deleteByHashKey_withNullHashKey_shouldThrowIllegalArgumentException() {
        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> 
            dao.deleteByHashKey(null)
        );

        assertEquals("hashKey must not be null", exception.getMessage());
    }

    @Test
    @DisplayName("deleteByHashKey - with valid hashKey - should delete successfully")
    void deleteByHashKey_withValidHashKey_shouldDeleteSuccessfully() {
        // Given
        String hashKey = "delete-key-123";

        // When
        dao.deleteByHashKey(hashKey);

        // Then
        verify(repository, times(1)).deleteById(any(DefaultPartitionKey.class));
    }

    @Test
    @DisplayName("deleteByHashKey - with existing hashKey - should call repository deleteById")
    void deleteByHashKey_withExistingHashKey_shouldCallRepositoryDeleteById() {
        // Given
        String hashKey = "existing-delete-key";

        // When
        dao.deleteByHashKey(hashKey);

        // Then
        ArgumentCaptor<DefaultPartitionKey> keyCaptor = ArgumentCaptor.forClass(DefaultPartitionKey.class);
        verify(repository).deleteById(keyCaptor.capture());

        DefaultPartitionKey capturedKey = keyCaptor.getValue();
        assertNotNull(capturedKey);
    }

    @Test
    @DisplayName("deleteByHashKey - with different hashKeys - should delete each one")
    void deleteByHashKey_withDifferentHashKeys_shouldDeleteEachOne() {
        // Given
        String hashKey1 = "delete-key-1";
        String hashKey2 = "delete-key-2";

        // When
        dao.deleteByHashKey(hashKey1);
        dao.deleteByHashKey(hashKey2);

        // Then
        verify(repository, times(2)).deleteById(any(DefaultPartitionKey.class));
    }

    // Integration Tests - Multiple Methods

    @Test
    @DisplayName("save then findByHashKey - should retrieve saved validation")
    void saveThenFindByHashKey_shouldRetrieveSavedValidation() {
        // Given
        OptionalValidation validation = OptionalValidation.builder()
                .hashKey("integration-key-1")
                .moduleType(ModuleType.Booking)
                .inttraCompanyId(800)
                .activeFlag(true)
                .build();

        when(repository.save(validation)).thenReturn(validation);
        when(repository.findById(any(DefaultPartitionKey.class))).thenReturn(Optional.of(validation));

        // When
        dao.save(validation);
        OptionalValidation result = dao.findByHashKey("integration-key-1");

        // Then
        assertNotNull(result);
        assertEquals("integration-key-1", result.getHashKey());
    }

    @Test
    @DisplayName("update then findByHashKey - should retrieve updated validation")
    void updateThenFindByHashKey_shouldRetrieveUpdatedValidation() {
        // Given
        OptionalValidation validation = OptionalValidation.builder()
                .hashKey("integration-key-2")
                .moduleType(ModuleType.BillOfLading)
                .inttraCompanyId(900)
                .activeFlag(false)
                .ruleName("IntegrationRule")
                .build();

        when(repository.update(validation)).thenReturn(validation);
        when(repository.findById(any(DefaultPartitionKey.class))).thenReturn(Optional.of(validation));

        // When
        dao.update(validation);
        OptionalValidation result = dao.findByHashKey("integration-key-2");

        // Then
        assertNotNull(result);
        assertEquals("IntegrationRule", result.getRuleName());
    }
}

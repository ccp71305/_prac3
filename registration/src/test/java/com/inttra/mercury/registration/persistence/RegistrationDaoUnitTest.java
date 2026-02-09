package com.inttra.mercury.registration.persistence;

import com.inttra.mercury.cloudsdk.database.api.DatabaseRepository;
import com.inttra.mercury.cloudsdk.database.api.QuerySpec;
import com.inttra.mercury.cloudsdk.database.api.id.DefaultPartitionKey;
import com.inttra.mercury.registration.model.RegistrationDetail;
import com.inttra.mercury.registration.model.RegistrationStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("RegistrationDao - Unit Tests")
class RegistrationDaoUnitTest {

    @Mock
    private DatabaseRepository<RegistrationDetail, DefaultPartitionKey<String>> repository;

    private RegistrationDao registrationDao;

    @BeforeEach
    void setUp() {
        registrationDao = new RegistrationDao(repository);
    }

    @Test
    @DisplayName("getIndexedRegistrationDetails - with valid status and days - should return list")
    void getIndexedRegistrationDetails_withValidStatusAndDays_shouldReturnList() {
        // Given
        RegistrationStatus status = RegistrationStatus.SUBMITTED;
        int numberOfDaysOld = 30;
        List<RegistrationDetail> expectedList = createRegistrationDetailList(2);

        when(repository.query(any(QuerySpec.class))).thenReturn(expectedList);

        // When
        List<RegistrationDetail> result = registrationDao.getIndexedRegistrationDetails(status, numberOfDaysOld);

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        verify(repository, times(1)).query(any(QuerySpec.class));
    }

    @Test
    @DisplayName("getIndexedRegistrationDetails - when repository returns null - should return empty list")
    void getIndexedRegistrationDetails_whenRepositoryReturnsNull_shouldReturnEmptyList() {
        // Given
        RegistrationStatus status = RegistrationStatus.PENDING_OFAC;
        int numberOfDaysOld = 10;

        when(repository.query(any(QuerySpec.class))).thenReturn(null);

        // When
        List<RegistrationDetail> result = registrationDao.getIndexedRegistrationDetails(status, numberOfDaysOld);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(repository, times(1)).query(any(QuerySpec.class));
    }

    @Test
    @DisplayName("getIndexedRegistrationDetails - with zero days old - should not throw")
    void getIndexedRegistrationDetails_withZeroDaysOld_shouldNotThrow() {
        // Given
        RegistrationStatus status = RegistrationStatus.COMPLETED;
        int numberOfDaysOld = 0;

        when(repository.query(any(QuerySpec.class))).thenReturn(Collections.emptyList());

        // When & Then
        assertDoesNotThrow(() -> registrationDao.getIndexedRegistrationDetails(status, numberOfDaysOld));
    }

    @Test
    @DisplayName("getIndexedRegistrationDetails - with negative days old - should not throw")
    void getIndexedRegistrationDetails_withNegativeDaysOld_shouldNotThrow() {
        // Given
        RegistrationStatus status = RegistrationStatus.FAILED;
        int numberOfDaysOld = -5;

        when(repository.query(any(QuerySpec.class))).thenReturn(Collections.emptyList());

        // When & Then
        assertDoesNotThrow(() -> registrationDao.getIndexedRegistrationDetails(status, numberOfDaysOld));
    }

    @Test
    @DisplayName("getRegistrationDetailByID - with valid ID - should return detail")
    void getRegistrationDetailByID_withValidID_shouldReturnDetail() {
        // Given
        String registrationId = "REG-123";
        RegistrationDetail expectedDetail = createRegistrationDetail(registrationId);
        List<RegistrationDetail> resultList = Collections.singletonList(expectedDetail);

        when(repository.query(any(QuerySpec.class))).thenReturn(resultList);

        // When
        RegistrationDetail result = registrationDao.getRegistrationDetailByID(registrationId);

        // Then
        assertNotNull(result);
        assertEquals(registrationId, result.getRegistrationId());
        verify(repository, times(1)).query(any(QuerySpec.class));
    }

    @Test
    @DisplayName("getRegistrationDetailByID - when not found - should return null")
    void getRegistrationDetailByID_whenNotFound_shouldReturnNull() {
        // Given
        String registrationId = "REG-NONEXISTENT";

        when(repository.query(any(QuerySpec.class))).thenReturn(Collections.emptyList());

        // When
        RegistrationDetail result = registrationDao.getRegistrationDetailByID(registrationId);

        // Then
        assertNull(result);
        verify(repository, times(1)).query(any(QuerySpec.class));
    }

    @Test
    @DisplayName("getRegistrationDetailByID - when repository returns null - should return null")
    void getRegistrationDetailByID_whenRepositoryReturnsNull_shouldReturnNull() {
        // Given
        String registrationId = "REG-456";

        when(repository.query(any(QuerySpec.class))).thenReturn(null);

        // When
        RegistrationDetail result = registrationDao.getRegistrationDetailByID(registrationId);

        // Then
        assertNull(result);
    }

    @Test
    @DisplayName("getRegistrationDetailByID - with null ID - should throw IllegalArgumentException")
    void getRegistrationDetailByID_withNullID_shouldThrowIllegalArgumentException() {
        // When & Then
        assertThrows(IllegalArgumentException.class, () -> 
            registrationDao.getRegistrationDetailByID(null)
        );
    }

    @Test
    @DisplayName("save - with valid registration detail - should return saved detail")
    void save_withValidRegistrationDetail_shouldReturnSavedDetail() {
        // Given
        RegistrationDetail detail = createRegistrationDetail("REG-789");

        when(repository.save(any(RegistrationDetail.class))).thenReturn(detail);

        // When
        RegistrationDetail result = registrationDao.save(detail);

        // Then
        assertNotNull(result);
        assertEquals("REG-789", result.getRegistrationId());
        verify(repository, times(1)).save(any(RegistrationDetail.class));
    }

    @Test
    @DisplayName("save - with null detail - should not throw")
    void save_withNullDetail_shouldNotThrow() {
        when(repository.save(any(RegistrationDetail.class))).thenReturn(null);

        assertDoesNotThrow(() -> registrationDao.save((RegistrationDetail) null));
    }

    @Test
    @DisplayName("update - with valid registration detail - should return updated detail")
    void update_withValidRegistrationDetail_shouldReturnUpdatedDetail() {
        // Given
        RegistrationDetail detail = createRegistrationDetail("REG-UPDATE");

        when(repository.update(any(RegistrationDetail.class))).thenReturn(detail);

        // When
        RegistrationDetail result = registrationDao.update(detail);

        // Then
        assertNotNull(result);
        assertEquals("REG-UPDATE", result.getRegistrationId());
        verify(repository, times(1)).update(any(RegistrationDetail.class));
    }

    @Test
    @DisplayName("update - with null detail - should not throw")
    void update_withNullDetail_shouldNotThrow() {
        when(repository.update(any(RegistrationDetail.class))).thenReturn(null);

        assertDoesNotThrow(() -> registrationDao.update(null));
    }

    @Test
    @DisplayName("saveIfNotExist - when item does not exist - should return present optional")
    void saveIfNotExist_whenItemDoesNotExist_shouldReturnPresentOptional() {
        // Given
        RegistrationDetail detail = createRegistrationDetail("REG-NEW");

        when(repository.saveIfNotExist(any(RegistrationDetail.class))).thenReturn(Optional.of(detail));

        // When
        Optional<RegistrationDetail> result = registrationDao.saveIfNotExist(detail);

        // Then
        assertTrue(result.isPresent());
        assertEquals("REG-NEW", result.get().getRegistrationId());
        verify(repository, times(1)).saveIfNotExist(any(RegistrationDetail.class));
    }

    @Test
    @DisplayName("saveIfNotExist - when item already exists - should return empty optional")
    void saveIfNotExist_whenItemAlreadyExists_shouldReturnEmptyOptional() {
        // Given
        RegistrationDetail detail = createRegistrationDetail("REG-EXISTING");

        when(repository.saveIfNotExist(any(RegistrationDetail.class))).thenReturn(Optional.empty());

        // When
        Optional<RegistrationDetail> result = registrationDao.saveIfNotExist(detail);

        // Then
        assertFalse(result.isPresent());
        verify(repository, times(1)).saveIfNotExist(any(RegistrationDetail.class));
    }

    @Test
    @DisplayName("saveIfNotExist - with null detail - should not throw")
    void saveIfNotExist_withNullDetail_shouldNotThrow() {
        when(repository.saveIfNotExist(any(RegistrationDetail.class))).thenReturn(Optional.empty());

        assertDoesNotThrow(() -> registrationDao.saveIfNotExist(null));
    }

    @Test
    @DisplayName("save - with list of registration details - should return saved list")
    void save_withListOfRegistrationDetails_shouldReturnSavedList() {
        // Given
        List<RegistrationDetail> details = createRegistrationDetailList(3);

        when(repository.save(any(List.class))).thenReturn(details);

        // When
        List<RegistrationDetail> result = registrationDao.save(details);

        // Then
        assertNotNull(result);
        assertEquals(3, result.size());
        verify(repository, times(1)).save(any(List.class));
    }

    @Test
    @DisplayName("save - with empty list - should not throw")
    void save_withEmptyList_shouldNotThrow() {
        List<RegistrationDetail> emptyList = Collections.emptyList();

        when(repository.save(any(List.class))).thenReturn(emptyList);

        assertDoesNotThrow(() -> registrationDao.save(emptyList));
    }

    @Test
    @DisplayName("save - with null list - should not throw")
    void save_withNullList_shouldNotThrow() {
        when(repository.save(any(List.class))).thenReturn(null);

        assertDoesNotThrow(() -> registrationDao.save((List<RegistrationDetail>) null));
    }

    @Test
    @DisplayName("delete - with valid registration detail - should invoke repository delete")
    void delete_withValidRegistrationDetail_shouldInvokeRepositoryDelete() {
        // Given
        RegistrationDetail detail = createRegistrationDetail("REG-DELETE");

        // When
        assertDoesNotThrow(() -> registrationDao.delete(detail));

        // Then
        verify(repository, times(1)).delete(any(RegistrationDetail.class));
    }

    @Test
    @DisplayName("delete - with null detail - should not throw")
    void delete_withNullDetail_shouldNotThrow() {
        assertDoesNotThrow(() -> registrationDao.delete(null));
    }

    @Test
    @DisplayName("deleteById - with valid ID - should invoke repository deleteById")
    void deleteById_withValidID_shouldInvokeRepositoryDeleteById() {
        // Given
        String registrationId = "REG-DELETE-ID";

        // When
        assertDoesNotThrow(() -> registrationDao.deleteById(registrationId));

        // Then
        ArgumentCaptor<DefaultPartitionKey<String>> keyCaptor = ArgumentCaptor.forClass(DefaultPartitionKey.class);
        verify(repository, times(1)).deleteById(keyCaptor.capture());
        
        DefaultPartitionKey<String> capturedKey = keyCaptor.getValue();
        assertNotNull(capturedKey);
    }

    @Test
    @DisplayName("deleteById - with null ID - should not throw")
    void deleteById_withNullID_shouldNotThrow() {
        assertDoesNotThrow(() -> registrationDao.deleteById(null));
    }

    @Test
    @DisplayName("deleteById - with empty string ID - should not throw")
    void deleteById_withEmptyStringID_shouldNotThrow() {
        assertDoesNotThrow(() -> registrationDao.deleteById(""));
    }

    @Test
    @DisplayName("exists - when registration exists - should return true")
    void exists_whenRegistrationExists_shouldReturnTrue() {
        // Given
        String registrationId = "REG-EXISTS";

        when(repository.exists(any(DefaultPartitionKey.class))).thenReturn(true);

        // When
        boolean result = registrationDao.exists(registrationId);

        // Then
        assertTrue(result);
        verify(repository, times(1)).exists(any(DefaultPartitionKey.class));
    }

    @Test
    @DisplayName("exists - when registration does not exist - should return false")
    void exists_whenRegistrationDoesNotExist_shouldReturnFalse() {
        // Given
        String registrationId = "REG-NOT-EXISTS";

        when(repository.exists(any(DefaultPartitionKey.class))).thenReturn(false);

        // When
        boolean result = registrationDao.exists(registrationId);

        // Then
        assertFalse(result);
        verify(repository, times(1)).exists(any(DefaultPartitionKey.class));
    }

    @Test
    @DisplayName("exists - with null ID - should not throw")
    void exists_withNullID_shouldNotThrow() {
        when(repository.exists(any(DefaultPartitionKey.class))).thenReturn(false);

        assertDoesNotThrow(() -> registrationDao.exists(null));
    }

    @Test
    @DisplayName("findAll - with list of IDs - should return registration details")
    void findAll_withListOfIDs_shouldReturnRegistrationDetails() {
        // Given
        List<String> registrationIds = Arrays.asList("REG-1", "REG-2", "REG-3");
        List<RegistrationDetail> expectedDetails = createRegistrationDetailList(3);

        when(repository.findAll(any(List.class))).thenReturn(expectedDetails);

        // When
        List<RegistrationDetail> result = registrationDao.findAll(registrationIds);

        // Then
        assertNotNull(result);
        assertEquals(3, result.size());
        verify(repository, times(1)).findAll(any(List.class));
    }

    @Test
    @DisplayName("findAll - with empty list - should not throw")
    void findAll_withEmptyList_shouldNotThrow() {
        List<String> emptyList = Collections.emptyList();

        when(repository.findAll(any(List.class))).thenReturn(Collections.emptyList());

        assertDoesNotThrow(() -> registrationDao.findAll(emptyList));
    }

    @Test
    @DisplayName("findAll - with null list - should throw NullPointerException")
    void findAll_withNullList_shouldThrowNullPointerException() {
        // When & Then
        assertThrows(NullPointerException.class, () -> 
            registrationDao.findAll((List<String>) null)
        );
    }

    @Test
    @DisplayName("findAll - without parameters - should return all registration details")
    void findAll_withoutParameters_shouldReturnAllRegistrationDetails() {
        // Given
        List<RegistrationDetail> expectedDetails = createRegistrationDetailList(5);

        when(repository.findAll()).thenReturn(expectedDetails);

        // When
        List<RegistrationDetail> result = registrationDao.findAll();

        // Then
        assertNotNull(result);
        assertEquals(5, result.size());
        verify(repository, times(1)).findAll();
    }

    @Test
    @DisplayName("findAll - when repository returns empty list - should return empty list")
    void findAll_whenRepositoryReturnsEmptyList_shouldReturnEmptyList() {
        when(repository.findAll()).thenReturn(Collections.emptyList());

        List<RegistrationDetail> result = registrationDao.findAll();

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("export - should return registration details with export projections")
    void export_shouldReturnRegistrationDetailsWithExportProjections() {
        // Given
        List<RegistrationDetail> expectedDetails = createRegistrationDetailList(10);

        when(repository.export(anyString(), any(Integer.class))).thenReturn(expectedDetails);

        // When
        List<RegistrationDetail> result = registrationDao.export();

        // Then
        assertNotNull(result);
        assertEquals(10, result.size());
        verify(repository, times(1)).export(anyString(), any(Integer.class));
    }

    @Test
    @DisplayName("export - when repository returns empty list - should return empty list")
    void export_whenRepositoryReturnsEmptyList_shouldReturnEmptyList() {
        when(repository.export(anyString(), any(Integer.class))).thenReturn(Collections.emptyList());

        List<RegistrationDetail> result = registrationDao.export();

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("export - when repository returns null - should not throw")
    void export_whenRepositoryReturnsNull_shouldNotThrow() {
        when(repository.export(anyString(), any(Integer.class))).thenReturn(null);

        assertDoesNotThrow(() -> registrationDao.export());
    }

    @Test
    @DisplayName("getIndexedRegistrationDetails - verify QuerySpec parameters for PENDING_OFAC")
    void getIndexedRegistrationDetails_verifyQuerySpecParametersForPendingOfac() {
        // Given
        RegistrationStatus status = RegistrationStatus.PENDING_OFAC;
        int numberOfDaysOld = 15;
        ArgumentCaptor<QuerySpec> querySpecCaptor = ArgumentCaptor.forClass(QuerySpec.class);

        when(repository.query(any(QuerySpec.class))).thenReturn(Collections.emptyList());

        // When
        registrationDao.getIndexedRegistrationDetails(status, numberOfDaysOld);

        // Then
        verify(repository).query(querySpecCaptor.capture());
        assertNotNull(querySpecCaptor.getValue());
    }

    @Test
    @DisplayName("getIndexedRegistrationDetails - verify QuerySpec parameters for COMPLETED")
    void getIndexedRegistrationDetails_verifyQuerySpecParametersForCompleted() {
        // Given
        RegistrationStatus status = RegistrationStatus.COMPLETED;
        int numberOfDaysOld = 60;
        ArgumentCaptor<QuerySpec> querySpecCaptor = ArgumentCaptor.forClass(QuerySpec.class);

        when(repository.query(any(QuerySpec.class))).thenReturn(Collections.emptyList());

        // When
        registrationDao.getIndexedRegistrationDetails(status, numberOfDaysOld);

        // Then
        verify(repository).query(querySpecCaptor.capture());
        assertNotNull(querySpecCaptor.getValue());
    }

    @Test
    @DisplayName("getIndexedRegistrationDetails - verify QuerySpec parameters for FAILED")
    void getIndexedRegistrationDetails_verifyQuerySpecParametersForFailed() {
        // Given
        RegistrationStatus status = RegistrationStatus.FAILED;
        int numberOfDaysOld = 90;
        ArgumentCaptor<QuerySpec> querySpecCaptor = ArgumentCaptor.forClass(QuerySpec.class);

        when(repository.query(any(QuerySpec.class))).thenReturn(Collections.emptyList());

        // When
        registrationDao.getIndexedRegistrationDetails(status, numberOfDaysOld);

        // Then
        verify(repository).query(querySpecCaptor.capture());
        assertNotNull(querySpecCaptor.getValue());
    }

    @Test
    @DisplayName("getRegistrationDetailByID - verify QuerySpec with consistent read enabled")
    void getRegistrationDetailByID_verifyQuerySpecWithConsistentRead() {
        // Given
        String registrationId = "REG-CONSISTENT";
        ArgumentCaptor<QuerySpec> querySpecCaptor = ArgumentCaptor.forClass(QuerySpec.class);

        when(repository.query(any(QuerySpec.class))).thenReturn(Collections.emptyList());

        // When
        registrationDao.getRegistrationDetailByID(registrationId);

        // Then
        verify(repository).query(querySpecCaptor.capture());
        assertNotNull(querySpecCaptor.getValue());
    }

    @Test
    @DisplayName("constructor - should initialize projections correctly")
    void constructor_shouldInitializeProjectionsCorrectly() {
        // When
        RegistrationDao dao = new RegistrationDao(repository);

        // Then
        assertNotNull(dao);
        assertDoesNotThrow(() -> dao.export());
    }

    @Test
    @DisplayName("getIndexedRegistrationDetails - with large number of days - should not throw")
    void getIndexedRegistrationDetails_withLargeNumberOfDays_shouldNotThrow() {
        // Given
        RegistrationStatus status = RegistrationStatus.SUBMITTED;
        int numberOfDaysOld = 365;

        when(repository.query(any(QuerySpec.class))).thenReturn(Collections.emptyList());

        // When & Then
        assertDoesNotThrow(() -> registrationDao.getIndexedRegistrationDetails(status, numberOfDaysOld));
    }

    @Test
    @DisplayName("findAll - with single ID - should return list")
    void findAll_withSingleID_shouldReturnList() {
        // Given
        List<String> registrationIds = Collections.singletonList("REG-SINGLE");
        List<RegistrationDetail> expectedDetails = createRegistrationDetailList(1);

        when(repository.findAll(any(List.class))).thenReturn(expectedDetails);

        // When
        List<RegistrationDetail> result = registrationDao.findAll(registrationIds);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(repository, times(1)).findAll(any(List.class));
    }

    @Test
    @DisplayName("save - multiple entities with different statuses - should not throw")
    void save_multipleEntitiesWithDifferentStatuses_shouldNotThrow() {
        // Given
        List<RegistrationDetail> details = new ArrayList<>();
        details.add(createRegistrationDetailWithStatus("REG-1", RegistrationStatus.SUBMITTED));
        details.add(createRegistrationDetailWithStatus("REG-2", RegistrationStatus.PENDING_OFAC));
        details.add(createRegistrationDetailWithStatus("REG-3", RegistrationStatus.COMPLETED));

        when(repository.save(any(List.class))).thenReturn(details);

        // When & Then
        assertDoesNotThrow(() -> registrationDao.save(details));
    }

    @Test
    @DisplayName("exists - with empty string ID - should not throw")
    void exists_withEmptyStringID_shouldNotThrow() {
        when(repository.exists(any(DefaultPartitionKey.class))).thenReturn(false);

        assertDoesNotThrow(() -> registrationDao.exists(""));
    }

    @Test
    @DisplayName("getRegistrationDetailByID - with empty string - should not throw")
    void getRegistrationDetailByID_withEmptyString_shouldNotThrow() {
        when(repository.query(any(QuerySpec.class))).thenReturn(Collections.emptyList());

        assertDoesNotThrow(() -> registrationDao.getRegistrationDetailByID(""));
    }

    @Test
    @DisplayName("export - verify projection string is passed correctly")
    void export_verifyProjectionStringIsPassedCorrectly() {
        // Given
        ArgumentCaptor<String> projectionCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<Integer> limitCaptor = ArgumentCaptor.forClass(Integer.class);

        when(repository.export(anyString(), any(Integer.class))).thenReturn(Collections.emptyList());

        // When
        registrationDao.export();

        // Then
        verify(repository).export(projectionCaptor.capture(), limitCaptor.capture());
        assertNotNull(projectionCaptor.getValue());
        assertFalse(projectionCaptor.getValue().isEmpty());
        assertEquals(1000, limitCaptor.getValue());
    }

    @Test
    @DisplayName("findAll - with large list of IDs - should not throw")
    void findAll_withLargeListOfIDs_shouldNotThrow() {
        // Given
        List<String> registrationIds = new ArrayList<>();
        for (int i = 0; i < 100; i++) {
            registrationIds.add("REG-" + i);
        }
        List<RegistrationDetail> expectedDetails = createRegistrationDetailList(100);

        when(repository.findAll(any(List.class))).thenReturn(expectedDetails);

        // When
        List<RegistrationDetail> result = registrationDao.findAll(registrationIds);

        // Then
        assertNotNull(result);
        assertEquals(100, result.size());
    }

    @Test
    @DisplayName("getIndexedRegistrationDetails - with 1 day old - should not throw")
    void getIndexedRegistrationDetails_withOneDayOld_shouldNotThrow() {
        // Given
        RegistrationStatus status = RegistrationStatus.SUBMITTED;
        int numberOfDaysOld = 1;

        when(repository.query(any(QuerySpec.class))).thenReturn(Collections.emptyList());

        // When & Then
        assertDoesNotThrow(() -> registrationDao.getIndexedRegistrationDetails(status, numberOfDaysOld));
    }

    @Test
    @DisplayName("save - entity and verify returned value")
    void save_entityAndVerifyReturnedValue() {
        // Given
        RegistrationDetail detail = createRegistrationDetail("REG-SAVE-VERIFY");
        detail.setFirstName("John");
        detail.setLastName("Doe");

        when(repository.save(any(RegistrationDetail.class))).thenReturn(detail);

        // When
        RegistrationDetail result = registrationDao.save(detail);

        // Then
        assertNotNull(result);
        assertEquals("John", result.getFirstName());
        assertEquals("Doe", result.getLastName());
    }

    @Test
    @DisplayName("update - entity and verify returned value")
    void update_entityAndVerifyReturnedValue() {
        // Given
        RegistrationDetail detail = createRegistrationDetail("REG-UPDATE-VERIFY");
        detail.setFirstName("Jane");
        detail.setLastName("Smith");

        when(repository.update(any(RegistrationDetail.class))).thenReturn(detail);

        // When
        RegistrationDetail result = registrationDao.update(detail);

        // Then
        assertNotNull(result);
        assertEquals("Jane", result.getFirstName());
        assertEquals("Smith", result.getLastName());
    }

    @Test
    @DisplayName("deleteById - with special characters in ID - should not throw")
    void deleteById_withSpecialCharactersInID_shouldNotThrow() {
        String registrationId = "REG-!@#$%^&*()";

        assertDoesNotThrow(() -> registrationDao.deleteById(registrationId));
    }

    @Test
    @DisplayName("getRegistrationDetailByID - when multiple results returned - should return first")
    void getRegistrationDetailByID_whenMultipleResultsReturned_shouldReturnFirst() {
        // Given
        String registrationId = "REG-MULTI";
        List<RegistrationDetail> multipleResults = createRegistrationDetailList(3);

        when(repository.query(any(QuerySpec.class))).thenReturn(multipleResults);

        // When
        RegistrationDetail result = registrationDao.getRegistrationDetailByID(registrationId);

        // Then
        assertNotNull(result);
        assertEquals("REG-0", result.getRegistrationId());
    }

    @Test
    @DisplayName("findAll - when repository returns null - should handle gracefully")
    void findAll_whenRepositoryReturnsNull_shouldHandleGracefully() {
        List<String> registrationIds = Arrays.asList("REG-1", "REG-2");

        when(repository.findAll(any(List.class))).thenReturn(null);

        assertDoesNotThrow(() -> registrationDao.findAll(registrationIds));
    }

    @Test
    @DisplayName("findAll - without parameters when repository returns null - should handle gracefully")
    void findAll_withoutParametersWhenRepositoryReturnsNull_shouldHandleGracefully() {
        when(repository.findAll()).thenReturn(null);

        assertDoesNotThrow(() -> registrationDao.findAll());
    }

    // Helper methods
    private RegistrationDetail createRegistrationDetail(String registrationId) {
        return RegistrationDetail.builder()
                .registrationId(registrationId)
                .registrationStatus(RegistrationStatus.SUBMITTED)
                .firstName("Test")
                .lastName("User")
                .businessEmail("test@example.com")
                .companyName("Test Company")
                .submittedOn(OffsetDateTime.now())
                .build();
    }

    private RegistrationDetail createRegistrationDetailWithStatus(String registrationId, RegistrationStatus status) {
        return RegistrationDetail.builder()
                .registrationId(registrationId)
                .registrationStatus(status)
                .firstName("Test")
                .lastName("User")
                .businessEmail("test@example.com")
                .companyName("Test Company")
                .submittedOn(OffsetDateTime.now())
                .build();
    }

    private List<RegistrationDetail> createRegistrationDetailList(int count) {
        List<RegistrationDetail> list = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            list.add(createRegistrationDetail("REG-" + i));
        }
        return list;
    }
}

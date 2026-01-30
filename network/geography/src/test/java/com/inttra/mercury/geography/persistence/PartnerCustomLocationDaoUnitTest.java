package com.inttra.mercury.geography.persistence;

import com.inttra.mercury.geography.model.CustomLocation;
import com.inttra.mercury.geography.model.PartnerCustomLocation;
import com.inttra.mercury.geography.model.PartnerCustomLocationRequest;
import com.inttra.mercury.geography.persistence.mapper.aurora.PartnerCustomLocationMapper;
import com.inttra.mercury.geography.persistence.mapper.aurora.PartnerCustomLocationMapperReadOnly;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.times;

@ExtendWith(MockitoExtension.class)
@DisplayName("PartnerCustomLocationDao - Unit Tests")
class PartnerCustomLocationDaoUnitTest {

    @Mock
    private PartnerCustomLocationMapper mapper;

    @Mock
    private PartnerCustomLocationMapperReadOnly readOnlyMapper;

    @InjectMocks
    private PartnerCustomLocationDao dao;

    private PartnerCustomLocationRequest testRequest;
    private PartnerCustomLocation testPartnerLocation;
    private CustomLocation testCustomLocation;

    @BeforeEach
    void setUp() {
        testRequest = new PartnerCustomLocationRequest();
        testRequest.setInttraCompanyId("12345");
        testRequest.setCustomLocationId(100);

        testPartnerLocation = new PartnerCustomLocation();
        testPartnerLocation.setId(1);
        testPartnerLocation.setInttraCompanyId("12345");
        testPartnerLocation.setCustomLocationId(100);

        testCustomLocation = new CustomLocation();
        testCustomLocation.setId(100);
        testCustomLocation.setUnlocCode("USNYC");
    }

    @Test
    @DisplayName("addPartnerCustomLocation - with valid request - should insert and return count")
    void addPartnerCustomLocation_withValidRequest_shouldInsertAndReturnCount() {
        // Given
        String createdBy = "testUser";
        when(mapper.insert(testRequest, createdBy)).thenReturn(1);

        // When
        int result = dao.addPartnerCustomLocation(testRequest, createdBy);

        // Then
        assertEquals(1, result);
        verify(mapper, times(1)).insert(testRequest, createdBy);
    }

    @Test
    @DisplayName("addPartnerCustomLocation - with null createdBy - should not throw")
    void addPartnerCustomLocation_withNullCreatedBy_shouldNotThrow() {
        // Given
        when(mapper.insert(testRequest, null)).thenReturn(1);

        // When
        int result = dao.addPartnerCustomLocation(testRequest, null);

        // Then
        assertEquals(1, result);
        verify(mapper, times(1)).insert(testRequest, null);
    }

    @Test
    @DisplayName("getPartnerLocationById - with existing id - should return location")
    void getPartnerLocationById_withExistingId_shouldReturnLocation() {
        // Given
        int id = 1;
        when(mapper.selectById(id)).thenReturn(testPartnerLocation);

        // When
        PartnerCustomLocation result = dao.getPartnerLocationById(id);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getId());
        assertEquals("12345", result.getInttraCompanyId());
        verify(mapper, times(1)).selectById(id);
    }

    @Test
    @DisplayName("getPartnerLocationById - with non-existing id - should return null")
    void getPartnerLocationById_withNonExistingId_shouldReturnNull() {
        // Given
        int id = 999;
        when(mapper.selectById(id)).thenReturn(null);

        // When
        PartnerCustomLocation result = dao.getPartnerLocationById(id);

        // Then
        assertEquals(null, result);
        verify(mapper, times(1)).selectById(id);
    }

    @Test
    @DisplayName("deletePartnerCustomLocation - with valid parameters - should delete and return count")
    void deletePartnerCustomLocation_withValidParameters_shouldDeleteAndReturnCount() {
        // Given
        int inttraCompanyId = 12345;
        int customLocationId = 100;
        String deletedBy = "testUser";
        when(mapper.delete(inttraCompanyId, customLocationId, deletedBy)).thenReturn(1);

        // When
        int result = dao.deletePartnerCustomLocation(inttraCompanyId, customLocationId, deletedBy);

        // Then
        assertEquals(1, result);
        verify(mapper, times(1)).delete(inttraCompanyId, customLocationId, deletedBy);
    }

    @Test
    @DisplayName("deletePartnerCustomLocation - when no records deleted - should return zero")
    void deletePartnerCustomLocation_whenNoRecordsDeleted_shouldReturnZero() {
        // Given
        int inttraCompanyId = 99999;
        int customLocationId = 999;
        String deletedBy = "testUser";
        when(mapper.delete(inttraCompanyId, customLocationId, deletedBy)).thenReturn(0);

        // When
        int result = dao.deletePartnerCustomLocation(inttraCompanyId, customLocationId, deletedBy);

        // Then
        assertEquals(0, result);
        verify(mapper, times(1)).delete(inttraCompanyId, customLocationId, deletedBy);
    }

    @Test
    @DisplayName("getAllCustomLocationsByInttraCompanyId - with valid company id - should return list")
    void getAllCustomLocationsByInttraCompanyId_withValidCompanyId_shouldReturnList() {
        // Given
        String inttraCompanyId = "12345";
        List<CustomLocation> expectedList = Arrays.asList(testCustomLocation);
        when(readOnlyMapper.getAllCustomLocationsByInttraCompanyId(inttraCompanyId)).thenReturn(expectedList);

        // When
        List<CustomLocation> result = dao.getAllCustomLocationsByInttraCompanyId(inttraCompanyId);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(100, result.get(0).getId());
        verify(readOnlyMapper, times(1)).getAllCustomLocationsByInttraCompanyId(inttraCompanyId);
    }

    @Test
    @DisplayName("getAllCustomLocationsByInttraCompanyId - with no locations - should return empty list")
    void getAllCustomLocationsByInttraCompanyId_withNoLocations_shouldReturnEmptyList() {
        // Given
        String inttraCompanyId = "99999";
        when(readOnlyMapper.getAllCustomLocationsByInttraCompanyId(inttraCompanyId)).thenReturn(Collections.emptyList());

        // When
        List<CustomLocation> result = dao.getAllCustomLocationsByInttraCompanyId(inttraCompanyId);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(readOnlyMapper, times(1)).getAllCustomLocationsByInttraCompanyId(inttraCompanyId);
    }

    @Test
    @DisplayName("checkIfPartnerCustomLocationExist - when exists - should return true")
    void checkIfPartnerCustomLocationExist_whenExists_shouldReturnTrue() {
        // Given
        List<String> inttraCompanyIdList = Arrays.asList("12345", "67890");
        int customLocationId = 100;
        when(mapper.getCountByInttraCompanyIdsAndCustomLocationId(inttraCompanyIdList, customLocationId)).thenReturn(1);

        // When
        boolean result = dao.checkIfPartnerCustomLocationExist(inttraCompanyIdList, customLocationId);

        // Then
        assertTrue(result);
        verify(mapper, times(1)).getCountByInttraCompanyIdsAndCustomLocationId(inttraCompanyIdList, customLocationId);
    }

    @Test
    @DisplayName("checkIfPartnerCustomLocationExist - when does not exist - should return false")
    void checkIfPartnerCustomLocationExist_whenDoesNotExist_shouldReturnFalse() {
        // Given
        List<String> inttraCompanyIdList = Arrays.asList("99999");
        int customLocationId = 100;
        when(mapper.getCountByInttraCompanyIdsAndCustomLocationId(inttraCompanyIdList, customLocationId)).thenReturn(0);

        // When
        boolean result = dao.checkIfPartnerCustomLocationExist(inttraCompanyIdList, customLocationId);

        // Then
        assertFalse(result);
        verify(mapper, times(1)).getCountByInttraCompanyIdsAndCustomLocationId(inttraCompanyIdList, customLocationId);
    }

    @Test
    @DisplayName("checkIfPartnerCustomLocationExist - with empty list - should return false")
    void checkIfPartnerCustomLocationExist_withEmptyList_shouldReturnFalse() {
        // Given
        List<String> inttraCompanyIdList = Collections.emptyList();
        int customLocationId = 100;
        when(mapper.getCountByInttraCompanyIdsAndCustomLocationId(inttraCompanyIdList, customLocationId)).thenReturn(0);

        // When
        boolean result = dao.checkIfPartnerCustomLocationExist(inttraCompanyIdList, customLocationId);

        // Then
        assertFalse(result);
        verify(mapper, times(1)).getCountByInttraCompanyIdsAndCustomLocationId(inttraCompanyIdList, customLocationId);
    }

    @Test
    @DisplayName("checkIfActivePartnerCustomLocationExist - when active exists - should return true")
    void checkIfActivePartnerCustomLocationExist_whenActiveExists_shouldReturnTrue() {
        // Given
        List<String> inttraCompanyIdList = Arrays.asList("12345", "67890");
        int customLocationId = 100;
        when(mapper.getCountByActiveInttraCompanyIdsAndCustomLocationId(inttraCompanyIdList, customLocationId)).thenReturn(2);

        // When
        boolean result = dao.checkIfActivePartnerCustomLocationExist(inttraCompanyIdList, customLocationId);

        // Then
        assertTrue(result);
        verify(mapper, times(1)).getCountByActiveInttraCompanyIdsAndCustomLocationId(inttraCompanyIdList, customLocationId);
    }

    @Test
    @DisplayName("checkIfActivePartnerCustomLocationExist - when no active exists - should return false")
    void checkIfActivePartnerCustomLocationExist_whenNoActiveExists_shouldReturnFalse() {
        // Given
        List<String> inttraCompanyIdList = Arrays.asList("12345");
        int customLocationId = 100;
        when(mapper.getCountByActiveInttraCompanyIdsAndCustomLocationId(inttraCompanyIdList, customLocationId)).thenReturn(0);

        // When
        boolean result = dao.checkIfActivePartnerCustomLocationExist(inttraCompanyIdList, customLocationId);

        // Then
        assertFalse(result);
        verify(mapper, times(1)).getCountByActiveInttraCompanyIdsAndCustomLocationId(inttraCompanyIdList, customLocationId);
    }

    @Test
    @DisplayName("checkIfPartnerCustomLocationMappingExist - when mapping exists - should return true")
    void checkIfPartnerCustomLocationMappingExist_whenMappingExists_shouldReturnTrue() {
        // Given
        when(mapper.getCountByInttraCompanyIdAndCustomLocationId(testRequest.getInttraCompanyId(), testRequest.getCustomLocationId())).thenReturn(1);

        // When
        boolean result = dao.checkIfPartnerCustomLocationMappingExist(testRequest);

        // Then
        assertTrue(result);
        verify(mapper, times(1)).getCountByInttraCompanyIdAndCustomLocationId(testRequest.getInttraCompanyId(), testRequest.getCustomLocationId());
    }

    @Test
    @DisplayName("checkIfPartnerCustomLocationMappingExist - when mapping does not exist - should return false")
    void checkIfPartnerCustomLocationMappingExist_whenMappingDoesNotExist_shouldReturnFalse() {
        // Given
        when(mapper.getCountByInttraCompanyIdAndCustomLocationId(testRequest.getInttraCompanyId(), testRequest.getCustomLocationId())).thenReturn(0);

        // When
        boolean result = dao.checkIfPartnerCustomLocationMappingExist(testRequest);

        // Then
        assertFalse(result);
        verify(mapper, times(1)).getCountByInttraCompanyIdAndCustomLocationId(testRequest.getInttraCompanyId(), testRequest.getCustomLocationId());
    }

    @Test
    @DisplayName("getDistinctCompanies - should return list of company IDs")
    void getDistinctCompanies_shouldReturnListOfCompanyIds() {
        // Given
        List<String> expectedCompanies = Arrays.asList("12345", "67890", "11111");
        when(readOnlyMapper.getDistinctCompanyIds()).thenReturn(expectedCompanies);

        // When
        List<String> result = dao.getDistinctCompanies();

        // Then
        assertNotNull(result);
        assertEquals(3, result.size());
        assertTrue(result.contains("12345"));
        assertTrue(result.contains("67890"));
        verify(readOnlyMapper, times(1)).getDistinctCompanyIds();
    }

    @Test
    @DisplayName("getDistinctCompanies - when no companies - should return empty list")
    void getDistinctCompanies_whenNoCompanies_shouldReturnEmptyList() {
        // Given
        when(readOnlyMapper.getDistinctCompanyIds()).thenReturn(Collections.emptyList());

        // When
        List<String> result = dao.getDistinctCompanies();

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(readOnlyMapper, times(1)).getDistinctCompanyIds();
    }

    @Test
    @DisplayName("getParentCompanyIds - with valid company ids - should return parent ids")
    void getParentCompanyIds_withValidCompanyIds_shouldReturnParentIds() {
        // Given
        List<String> inttraCompanyIds = Arrays.asList("12345", "67890");
        List<String> expectedParentIds = Arrays.asList("10000", "20000");
        when(readOnlyMapper.getParentCompanyIds(inttraCompanyIds)).thenReturn(expectedParentIds);

        // When
        List<String> result = dao.getParentCompanyIds(inttraCompanyIds);

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        assertTrue(result.contains("10000"));
        assertTrue(result.contains("20000"));
        verify(readOnlyMapper, times(1)).getParentCompanyIds(inttraCompanyIds);
    }

    @Test
    @DisplayName("getParentCompanyIds - with null list - should return empty list")
    void getParentCompanyIds_withNullList_shouldReturnEmptyList() {
        // When
        List<String> result = dao.getParentCompanyIds(null);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(readOnlyMapper, times(0)).getParentCompanyIds(null);
    }

    @Test
    @DisplayName("getParentCompanyIds - with empty list - should return empty list")
    void getParentCompanyIds_withEmptyList_shouldReturnEmptyList() {
        // Given
        List<String> inttraCompanyIds = Collections.emptyList();

        // When
        List<String> result = dao.getParentCompanyIds(inttraCompanyIds);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(readOnlyMapper, times(0)).getParentCompanyIds(inttraCompanyIds);
    }

    @Test
    @DisplayName("getPartnerLocationByCustomLocationId - with valid id - should return list")
    void getPartnerLocationByCustomLocationId_withValidId_shouldReturnList() {
        // Given
        Integer customLocationId = 100;
        List<PartnerCustomLocation> expectedList = Arrays.asList(testPartnerLocation);
        when(readOnlyMapper.getPartnerLocations(customLocationId)).thenReturn(expectedList);

        // When
        List<PartnerCustomLocation> result = dao.getPartnerLocationByCustomLocationId(customLocationId);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(100, result.get(0).getCustomLocationId());
        verify(readOnlyMapper, times(1)).getPartnerLocations(customLocationId);
    }

    @Test
    @DisplayName("getPartnerLocationByCustomLocationId - with null id - should handle gracefully")
    void getPartnerLocationByCustomLocationId_withNullId_shouldHandleGracefully() {
        // Given
        Integer customLocationId = null;
        when(readOnlyMapper.getPartnerLocations(customLocationId)).thenReturn(Collections.emptyList());

        // When
        List<PartnerCustomLocation> result = dao.getPartnerLocationByCustomLocationId(customLocationId);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(readOnlyMapper, times(1)).getPartnerLocations(customLocationId);
    }

    @Test
    @DisplayName("getPartnerLocationByCustomLocationId - with no results - should return empty list")
    void getPartnerLocationByCustomLocationId_withNoResults_shouldReturnEmptyList() {
        // Given
        Integer customLocationId = 999;
        when(readOnlyMapper.getPartnerLocations(customLocationId)).thenReturn(Collections.emptyList());

        // When
        List<PartnerCustomLocation> result = dao.getPartnerLocationByCustomLocationId(customLocationId);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(readOnlyMapper, times(1)).getPartnerLocations(customLocationId);
    }

    @Test
    @DisplayName("deletePartnerCustomLocations - with valid id - should delete and return count")
    void deletePartnerCustomLocations_withValidId_shouldDeleteAndReturnCount() {
        // Given
        int id = 1;
        when(mapper.deletePartnerCustomLocations(id)).thenReturn(1);

        // When
        int result = dao.deletePartnerCustomLocations(id);

        // Then
        assertEquals(1, result);
        verify(mapper, times(1)).deletePartnerCustomLocations(id);
    }

    @Test
    @DisplayName("deletePartnerCustomLocations - when no records deleted - should return zero")
    void deletePartnerCustomLocations_whenNoRecordsDeleted_shouldReturnZero() {
        // Given
        int id = 999;
        when(mapper.deletePartnerCustomLocations(id)).thenReturn(0);

        // When
        int result = dao.deletePartnerCustomLocations(id);

        // Then
        assertEquals(0, result);
        verify(mapper, times(1)).deletePartnerCustomLocations(id);
    }

    @Test
    @DisplayName("deletePartnerCustomLocations - with multiple records deleted - should return count")
    void deletePartnerCustomLocations_withMultipleRecordsDeleted_shouldReturnCount() {
        // Given
        int id = 100;
        when(mapper.deletePartnerCustomLocations(id)).thenReturn(5);

        // When
        int result = dao.deletePartnerCustomLocations(id);

        // Then
        assertEquals(5, result);
        verify(mapper, times(1)).deletePartnerCustomLocations(id);
    }
}

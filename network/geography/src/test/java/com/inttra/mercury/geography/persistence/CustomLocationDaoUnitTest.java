package com.inttra.mercury.geography.persistence;

import com.inttra.mercury.geography.model.CustomLocation;
import com.inttra.mercury.geography.persistence.mapper.aurora.CustomLocationMapper;
import com.inttra.mercury.geography.persistence.mapper.aurora.CustomLocationMapperReadOnly;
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
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.times;

@ExtendWith(MockitoExtension.class)
@DisplayName("CustomLocationDao - Unit Tests")
class CustomLocationDaoUnitTest {

    @Mock
    private CustomLocationMapper mapper;

    @Mock
    private CustomLocationMapperReadOnly readOnlyMapper;

    @InjectMocks
    private CustomLocationDao dao;

    private CustomLocation testLocation;

    @BeforeEach
    void setUp() {
        testLocation = new CustomLocation();
        testLocation.setId(1);
        testLocation.setUnlocCode("USNYC");
        testLocation.setStandardName("New York");
        testLocation.setCountryReference(1);
        testLocation.setSubdivisionReference(10);
    }

    @Test
    @DisplayName("addCustomLocation - with valid location - should insert and return count")
    void addCustomLocation_withValidLocation_shouldInsertAndReturnCount() {
        // Given
        when(mapper.insert(testLocation)).thenReturn(1);

        // When
        int result = dao.addCustomLocation(testLocation);

        // Then
        assertEquals(1, result);
        verify(mapper, times(1)).insert(testLocation);
    }

    @Test
    @DisplayName("addCustomLocation - with null location - should delegate to mapper")
    void addCustomLocation_withNullLocation_shouldDelegateToMapper() {
        // Given
        when(mapper.insert(null)).thenReturn(0);

        // When
        int result = dao.addCustomLocation(null);

        // Then
        assertEquals(0, result);
        verify(mapper, times(1)).insert(null);
    }

    @Test
    @DisplayName("getCustomLocationById - with existing id - should return location")
    void getCustomLocationById_withExistingId_shouldReturnLocation() {
        // Given
        int id = 1;
        when(mapper.selectById(id)).thenReturn(testLocation);

        // When
        CustomLocation result = dao.getCustomLocationById(id);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getId());
        assertEquals("USNYC", result.getUnlocCode());
        verify(mapper, times(1)).selectById(id);
    }

    @Test
    @DisplayName("getCustomLocationById - with non-existing id - should return null")
    void getCustomLocationById_withNonExistingId_shouldReturnNull() {
        // Given
        int id = 999;
        when(mapper.selectById(id)).thenReturn(null);

        // When
        CustomLocation result = dao.getCustomLocationById(id);

        // Then
        assertNull(result);
        verify(mapper, times(1)).selectById(id);
    }

    @Test
    @DisplayName("getCustomLocationById - with zero id - should return null")
    void getCustomLocationById_withZeroId_shouldReturnNull() {
        // Given
        int id = 0;
        when(mapper.selectById(id)).thenReturn(null);

        // When
        CustomLocation result = dao.getCustomLocationById(id);

        // Then
        assertNull(result);
        verify(mapper, times(1)).selectById(id);
    }

    @Test
    @DisplayName("updateCustomLocation - with valid location - should update and return count")
    void updateCustomLocation_withValidLocation_shouldUpdateAndReturnCount() {
        // Given
        when(mapper.update(testLocation)).thenReturn(1);

        // When
        int result = dao.updateCustomLocation(testLocation);

        // Then
        assertEquals(1, result);
        verify(mapper, times(1)).update(testLocation);
    }

    @Test
    @DisplayName("updateCustomLocation - when no rows updated - should return zero")
    void updateCustomLocation_whenNoRowsUpdated_shouldReturnZero() {
        // Given
        when(mapper.update(testLocation)).thenReturn(0);

        // When
        int result = dao.updateCustomLocation(testLocation);

        // Then
        assertEquals(0, result);
        verify(mapper, times(1)).update(testLocation);
    }

    @Test
    @DisplayName("deleteCustomLocation - with valid id and user - should delete and return count")
    void deleteCustomLocation_withValidIdAndUser_shouldDeleteAndReturnCount() {
        // Given
        int id = 1;
        String lastModifiedBy = "testUser";
        when(mapper.delete(id, lastModifiedBy)).thenReturn(1);

        // When
        int result = dao.deleteCustomLocation(id, lastModifiedBy);

        // Then
        assertEquals(1, result);
        verify(mapper, times(1)).delete(id, lastModifiedBy);
    }

    @Test
    @DisplayName("deleteCustomLocation - with null user - should delegate to mapper")
    void deleteCustomLocation_withNullUser_shouldDelegateToMapper() {
        // Given
        int id = 1;
        when(mapper.delete(id, null)).thenReturn(1);

        // When
        int result = dao.deleteCustomLocation(id, null);

        // Then
        assertEquals(1, result);
        verify(mapper, times(1)).delete(id, null);
    }

    @Test
    @DisplayName("deleteCustomLocation - when no records deleted - should return zero")
    void deleteCustomLocation_whenNoRecordsDeleted_shouldReturnZero() {
        // Given
        int id = 999;
        String lastModifiedBy = "testUser";
        when(mapper.delete(id, lastModifiedBy)).thenReturn(0);

        // When
        int result = dao.deleteCustomLocation(id, lastModifiedBy);

        // Then
        assertEquals(0, result);
        verify(mapper, times(1)).delete(id, lastModifiedBy);
    }

    @Test
    @DisplayName("selectCustomLocation - with valid unlocCode - should return location")
    void selectCustomLocation_withValidUnlocCode_shouldReturnLocation() {
        // Given
        String unlocCode = "USNYC";
        when(readOnlyMapper.select(unlocCode)).thenReturn(testLocation);

        // When
        CustomLocation result = dao.selectCustomLocation(unlocCode);

        // Then
        assertNotNull(result);
        assertEquals("USNYC", result.getUnlocCode());
        verify(readOnlyMapper, times(1)).select(unlocCode);
    }

    @Test
    @DisplayName("selectCustomLocation - with non-existing unlocCode - should return null")
    void selectCustomLocation_withNonExistingUnlocCode_shouldReturnNull() {
        // Given
        String unlocCode = "INVALID";
        when(readOnlyMapper.select(unlocCode)).thenReturn(null);

        // When
        CustomLocation result = dao.selectCustomLocation(unlocCode);

        // Then
        assertNull(result);
        verify(readOnlyMapper, times(1)).select(unlocCode);
    }

    @Test
    @DisplayName("selectCustomLocation - with null unlocCode - should delegate to mapper")
    void selectCustomLocation_withNullUnlocCode_shouldDelegateToMapper() {
        // Given
        when(readOnlyMapper.select(null)).thenReturn(null);

        // When
        CustomLocation result = dao.selectCustomLocation(null);

        // Then
        assertNull(result);
        verify(readOnlyMapper, times(1)).select(null);
    }

    @Test
    @DisplayName("getCustomLocationIgnoreStatus - with valid unlocCode - should return location")
    void getCustomLocationIgnoreStatus_withValidUnlocCode_shouldReturnLocation() {
        // Given
        String unlocCode = "USNYC";
        when(readOnlyMapper.selectIgnoreStatus(unlocCode)).thenReturn(testLocation);

        // When
        CustomLocation result = dao.getCustomLocationIgnoreStatus(unlocCode);

        // Then
        assertNotNull(result);
        assertEquals("USNYC", result.getUnlocCode());
        verify(readOnlyMapper, times(1)).selectIgnoreStatus(unlocCode);
    }

    @Test
    @DisplayName("getCustomLocationIgnoreStatus - with non-existing unlocCode - should return null")
    void getCustomLocationIgnoreStatus_withNonExistingUnlocCode_shouldReturnNull() {
        // Given
        String unlocCode = "INVALID";
        when(readOnlyMapper.selectIgnoreStatus(unlocCode)).thenReturn(null);

        // When
        CustomLocation result = dao.getCustomLocationIgnoreStatus(unlocCode);

        // Then
        assertNull(result);
        verify(readOnlyMapper, times(1)).selectIgnoreStatus(unlocCode);
    }

    @Test
    @DisplayName("selectAllCustomLocations - should return list of locations")
    void selectAllCustomLocations_shouldReturnListOfLocations() {
        // Given
        CustomLocation location2 = new CustomLocation();
        location2.setId(2);
        location2.setUnlocCode("GBLON");
        List<CustomLocation> expectedList = Arrays.asList(testLocation, location2);
        when(readOnlyMapper.selectAll()).thenReturn(expectedList);

        // When
        List<CustomLocation> result = dao.selectAllCustomLocations();

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("USNYC", result.get(0).getUnlocCode());
        assertEquals("GBLON", result.get(1).getUnlocCode());
        verify(readOnlyMapper, times(1)).selectAll();
    }

    @Test
    @DisplayName("selectAllCustomLocations - when no locations - should return empty list")
    void selectAllCustomLocations_whenNoLocations_shouldReturnEmptyList() {
        // Given
        when(readOnlyMapper.selectAll()).thenReturn(Collections.emptyList());

        // When
        List<CustomLocation> result = dao.selectAllCustomLocations();

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(readOnlyMapper, times(1)).selectAll();
    }

    @Test
    @DisplayName("selectCustomLocationsByName - with valid name - should return list")
    void selectCustomLocationsByName_withValidName_shouldReturnList() {
        // Given
        String standardName = "New York";
        List<CustomLocation> expectedList = Arrays.asList(testLocation);
        when(readOnlyMapper.selectCustomLocationsByName(standardName)).thenReturn(expectedList);

        // When
        List<CustomLocation> result = dao.selectCustomLocationsByName(standardName);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("New York", result.get(0).getStandardName());
        verify(readOnlyMapper, times(1)).selectCustomLocationsByName(standardName);
    }

    @Test
    @DisplayName("selectCustomLocationsByName - with partial match - should return matching locations")
    void selectCustomLocationsByName_withPartialMatch_shouldReturnMatchingLocations() {
        // Given
        String standardName = "York";
        List<CustomLocation> expectedList = Arrays.asList(testLocation);
        when(readOnlyMapper.selectCustomLocationsByName(standardName)).thenReturn(expectedList);

        // When
        List<CustomLocation> result = dao.selectCustomLocationsByName(standardName);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(readOnlyMapper, times(1)).selectCustomLocationsByName(standardName);
    }

    @Test
    @DisplayName("selectCustomLocationsByName - with no matches - should return empty list")
    void selectCustomLocationsByName_withNoMatches_shouldReturnEmptyList() {
        // Given
        String standardName = "NonExistent";
        when(readOnlyMapper.selectCustomLocationsByName(standardName)).thenReturn(Collections.emptyList());

        // When
        List<CustomLocation> result = dao.selectCustomLocationsByName(standardName);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(readOnlyMapper, times(1)).selectCustomLocationsByName(standardName);
    }

    @Test
    @DisplayName("getLocIdentifierCount - with existing unLocCode - should return count")
    void getLocIdentifierCount_withExistingUnLocCode_shouldReturnCount() {
        // Given
        String unLocCode = "USNYC";
        when(mapper.getLocIdentifierCount(unLocCode)).thenReturn(5);

        // When
        int result = dao.getLocIdentifierCount(unLocCode);

        // Then
        assertEquals(5, result);
        verify(mapper, times(1)).getLocIdentifierCount(unLocCode);
    }

    @Test
    @DisplayName("getLocIdentifierCount - with non-existing unLocCode - should return zero")
    void getLocIdentifierCount_withNonExistingUnLocCode_shouldReturnZero() {
        // Given
        String unLocCode = "INVALID";
        when(mapper.getLocIdentifierCount(unLocCode)).thenReturn(0);

        // When
        int result = dao.getLocIdentifierCount(unLocCode);

        // Then
        assertEquals(0, result);
        verify(mapper, times(1)).getLocIdentifierCount(unLocCode);
    }

    @Test
    @DisplayName("getCustomLocationCount - with existing unLocCode - should return count")
    void getCustomLocationCount_withExistingUnLocCode_shouldReturnCount() {
        // Given
        String unLocCode = "USNYC";
        when(mapper.getCustomLocationCount(unLocCode)).thenReturn(3);

        // When
        int result = dao.getCustomLocationCount(unLocCode);

        // Then
        assertEquals(3, result);
        verify(mapper, times(1)).getCustomLocationCount(unLocCode);
    }

    @Test
    @DisplayName("getCustomLocationCount - with non-existing unLocCode - should return zero")
    void getCustomLocationCount_withNonExistingUnLocCode_shouldReturnZero() {
        // Given
        String unLocCode = "INVALID";
        when(mapper.getCustomLocationCount(unLocCode)).thenReturn(0);

        // When
        int result = dao.getCustomLocationCount(unLocCode);

        // Then
        assertEquals(0, result);
        verify(mapper, times(1)).getCustomLocationCount(unLocCode);
    }

    @Test
    @DisplayName("getByCountryId - with valid country id - should return list")
    void getByCountryId_withValidCountryId_shouldReturnList() {
        // Given
        int countryId = 1;
        List<CustomLocation> expectedList = Arrays.asList(testLocation);
        when(readOnlyMapper.getByCountryId(countryId)).thenReturn(expectedList);

        // When
        List<CustomLocation> result = dao.getByCountryId(countryId);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(1, result.get(0).getCountryReference());
        verify(readOnlyMapper, times(1)).getByCountryId(countryId);
    }

    @Test
    @DisplayName("getByCountryId - with non-existing country id - should return empty list")
    void getByCountryId_withNonExistingCountryId_shouldReturnEmptyList() {
        // Given
        int countryId = 999;
        when(readOnlyMapper.getByCountryId(countryId)).thenReturn(Collections.emptyList());

        // When
        List<CustomLocation> result = dao.getByCountryId(countryId);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(readOnlyMapper, times(1)).getByCountryId(countryId);
    }

    @Test
    @DisplayName("getByCountryId - with zero country id - should return empty list")
    void getByCountryId_withZeroCountryId_shouldReturnEmptyList() {
        // Given
        int countryId = 0;
        when(readOnlyMapper.getByCountryId(countryId)).thenReturn(Collections.emptyList());

        // When
        List<CustomLocation> result = dao.getByCountryId(countryId);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(readOnlyMapper, times(1)).getByCountryId(countryId);
    }

    @Test
    @DisplayName("getBySubDivisionId - with valid subdivision id - should return list")
    void getBySubDivisionId_withValidSubdivisionId_shouldReturnList() {
        // Given
        int subDivisionId = 10;
        List<CustomLocation> expectedList = Arrays.asList(testLocation);
        when(readOnlyMapper.getBySubDivisionId(subDivisionId)).thenReturn(expectedList);

        // When
        List<CustomLocation> result = dao.getBySubDivisionId(subDivisionId);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(10, result.get(0).getSubdivisionReference());
        verify(readOnlyMapper, times(1)).getBySubDivisionId(subDivisionId);
    }

    @Test
    @DisplayName("getBySubDivisionId - with non-existing subdivision id - should return empty list")
    void getBySubDivisionId_withNonExistingSubdivisionId_shouldReturnEmptyList() {
        // Given
        int subDivisionId = 999;
        when(readOnlyMapper.getBySubDivisionId(subDivisionId)).thenReturn(Collections.emptyList());

        // When
        List<CustomLocation> result = dao.getBySubDivisionId(subDivisionId);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(readOnlyMapper, times(1)).getBySubDivisionId(subDivisionId);
    }

    @Test
    @DisplayName("getBySubDivisionId - with zero subdivision id - should return empty list")
    void getBySubDivisionId_withZeroSubdivisionId_shouldReturnEmptyList() {
        // Given
        int subDivisionId = 0;
        when(readOnlyMapper.getBySubDivisionId(subDivisionId)).thenReturn(Collections.emptyList());

        // When
        List<CustomLocation> result = dao.getBySubDivisionId(subDivisionId);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(readOnlyMapper, times(1)).getBySubDivisionId(subDivisionId);
    }

    @Test
    @DisplayName("deleteCustomLocations - with valid id - should delete and return count")
    void deleteCustomLocations_withValidId_shouldDeleteAndReturnCount() {
        // Given
        int id = 1;
        when(mapper.deleteCustomLocations(id)).thenReturn(1);

        // When
        int result = dao.deleteCustomLocations(id);

        // Then
        assertEquals(1, result);
        verify(mapper, times(1)).deleteCustomLocations(id);
    }

    @Test
    @DisplayName("deleteCustomLocations - with multiple records deleted - should return count")
    void deleteCustomLocations_withMultipleRecordsDeleted_shouldReturnCount() {
        // Given
        int id = 1;
        when(mapper.deleteCustomLocations(id)).thenReturn(5);

        // When
        int result = dao.deleteCustomLocations(id);

        // Then
        assertEquals(5, result);
        verify(mapper, times(1)).deleteCustomLocations(id);
    }

    @Test
    @DisplayName("deleteCustomLocations - when no records deleted - should return zero")
    void deleteCustomLocations_whenNoRecordsDeleted_shouldReturnZero() {
        // Given
        int id = 999;
        when(mapper.deleteCustomLocations(id)).thenReturn(0);

        // When
        int result = dao.deleteCustomLocations(id);

        // Then
        assertEquals(0, result);
        verify(mapper, times(1)).deleteCustomLocations(id);
    }
}

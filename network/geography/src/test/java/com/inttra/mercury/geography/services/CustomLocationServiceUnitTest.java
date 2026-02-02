package com.inttra.mercury.geography.services;

import com.inttra.mercury.geography.model.CustomLocation;
import com.inttra.mercury.geography.persistence.CustomLocationDao;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.anyInt;
import static org.mockito.Mockito.eq;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("CustomLocationService - Unit Tests")
class CustomLocationServiceUnitTest {

    @Mock
    private CustomLocationDao persistenceLayer;

    @InjectMocks
    private CustomLocationService service;

    private CustomLocation testLocation;

    @BeforeEach
    void setUp() {
        testLocation = createTestLocation(1, "USNYC", "New York", "ACTIVE");
    }

    // ==================== addCustomLocation Tests ====================

    @Test
    @DisplayName("addCustomLocation - with valid location - should add and return location")
    void addCustomLocation_withValidLocation_shouldAddAndReturnLocation() {
        // Given
        CustomLocation inputLocation = createTestLocation(0, "  USLAX  ", "  Los Angeles  ", "ACTIVE");
        CustomLocation savedLocation = createTestLocation(1, "USLAX", "Los Angeles", "ACTIVE");
        
        when(persistenceLayer.getLocIdentifierCount("USLAX")).thenReturn(0);
        when(persistenceLayer.getCustomLocationCount("USLAX")).thenReturn(0);
        when(persistenceLayer.getCustomLocationById(anyInt())).thenReturn(savedLocation);
        
        // When
        CustomLocation result = service.addCustomLocation(inputLocation);
        
        // Then
        assertNotNull(result);
        assertEquals("USLAX", result.getUnlocCode());
        assertEquals("Los Angeles", result.getStandardName());
        verify(persistenceLayer, times(1)).addCustomLocation(inputLocation);
        verify(persistenceLayer, times(1)).getLocIdentifierCount("USLAX");
        verify(persistenceLayer, times(1)).getCustomLocationCount("USLAX");
    }

    @Test
    @DisplayName("addCustomLocation - with whitespace in unlocCode - should trim and add")
    void addCustomLocation_withWhitespaceInUnlocCode_shouldTrimAndAdd() {
        // Given
        CustomLocation inputLocation = createTestLocation(0, "  USCHI  ", "Chicago", "ACTIVE");
        CustomLocation savedLocation = createTestLocation(2, "USCHI", "Chicago", "ACTIVE");
        
        when(persistenceLayer.getLocIdentifierCount("USCHI")).thenReturn(0);
        when(persistenceLayer.getCustomLocationCount("USCHI")).thenReturn(0);
        when(persistenceLayer.getCustomLocationById(anyInt())).thenReturn(savedLocation);
        
        // When
        CustomLocation result = service.addCustomLocation(inputLocation);
        
        // Then
        assertEquals("USCHI", result.getUnlocCode());
        assertEquals("Chicago", result.getStandardName());
    }

    @Test
    @DisplayName("addCustomLocation - with existing unlocCode in LocationIdentifier - should throw exception")
    void addCustomLocation_withExistingUnlocCodeInLocationIdentifier_shouldThrowException() {
        // Given
        CustomLocation inputLocation = createTestLocation(0, "USNYC", "New York", "ACTIVE");
        
        when(persistenceLayer.getLocIdentifierCount("USNYC")).thenReturn(1);
        
        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
            service.addCustomLocation(inputLocation)
        );
        
        assertEquals("UnlocCode exists in LocationIdentifier", exception.getMessage());
        verify(persistenceLayer, times(1)).getLocIdentifierCount("USNYC");
    }

    @Test
    @DisplayName("addCustomLocation - with existing unlocCode in CustomLocation - should throw exception")
    void addCustomLocation_withExistingUnlocCodeInCustomLocation_shouldThrowException() {
        // Given
        CustomLocation inputLocation = createTestLocation(0, "USLAX", "Los Angeles", "ACTIVE");
        
        when(persistenceLayer.getLocIdentifierCount("USLAX")).thenReturn(0);
        when(persistenceLayer.getCustomLocationCount("USLAX")).thenReturn(1);
        
        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
            service.addCustomLocation(inputLocation)
        );
        
        assertEquals("UnlocCode exists in CustomLocation", exception.getMessage());
        verify(persistenceLayer, times(1)).getLocIdentifierCount("USLAX");
        verify(persistenceLayer, times(1)).getCustomLocationCount("USLAX");
    }

    // ==================== updateCustomLocation Tests ====================

    @Test
    @DisplayName("updateCustomLocation - with valid location and id - should update and return location")
    void updateCustomLocation_withValidLocationAndId_shouldUpdateAndReturnLocation() {
        // Given
        int id = 1;
        CustomLocation inputLocation = createTestLocation(0, "USNYC", "New York City", "ACTIVE");
        CustomLocation existingLocation = createTestLocation(id, "USNYC", "New York", "ACTIVE");
        CustomLocation updatedLocation = createTestLocation(id, "USNYC", "New York City", "ACTIVE");
        
        when(persistenceLayer.getCustomLocationById(id)).thenReturn(existingLocation, updatedLocation);
        when(persistenceLayer.getCustomLocationIgnoreStatus("USNYC")).thenReturn(existingLocation);
        
        // When
        CustomLocation result = service.updateCustomLocation(inputLocation, id);
        
        // Then
        assertNotNull(result);
        assertEquals(id, result.getId());
        assertEquals("USNYC", result.getUnlocCode());
        verify(persistenceLayer, times(1)).updateCustomLocation(inputLocation);
        verify(persistenceLayer, times(2)).getCustomLocationById(id);
    }

    @Test
    @DisplayName("updateCustomLocation - with id zero - should throw exception")
    void updateCustomLocation_withIdZero_shouldThrowException() {
        // Given
        int id = 0;
        CustomLocation inputLocation = createTestLocation(0, "USNYC", "New York", "ACTIVE");
        
        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
            service.updateCustomLocation(inputLocation, id)
        );
        
        assertEquals("Custom location not found for id: 0", exception.getMessage());
    }

    @Test
    @DisplayName("updateCustomLocation - with non-existing id - should throw exception")
    void updateCustomLocation_withNonExistingId_shouldThrowException() {
        // Given
        int id = 999;
        CustomLocation inputLocation = createTestLocation(0, "USNYC", "New York", "ACTIVE");
        
        when(persistenceLayer.getCustomLocationById(id)).thenReturn(null);
        
        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
            service.updateCustomLocation(inputLocation, id)
        );
        
        assertEquals("Custom location not found for id: 999", exception.getMessage());
        verify(persistenceLayer, times(1)).getCustomLocationById(id);
    }

    @Test
    @DisplayName("updateCustomLocation - with unlocCode mapped to different id - should throw exception")
    void updateCustomLocation_withUnlocCodeMappedToDifferentId_shouldThrowException() {
        // Given
        int id = 1;
        CustomLocation inputLocation = createTestLocation(0, "USLAX", "Los Angeles", "ACTIVE");
        CustomLocation existingLocation = createTestLocation(id, "USNYC", "New York", "ACTIVE");
        CustomLocation existingLaxLocation = createTestLocation(2, "USLAX", "Los Angeles", "ACTIVE");
        
        when(persistenceLayer.getCustomLocationById(id)).thenReturn(existingLocation);
        when(persistenceLayer.getCustomLocationIgnoreStatus("USLAX")).thenReturn(existingLaxLocation);
        
        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
            service.updateCustomLocation(inputLocation, id)
        );
        
        assertEquals("UnlocCode is mapped to a different id.", exception.getMessage());
        verify(persistenceLayer, times(1)).getCustomLocationIgnoreStatus("USLAX");
    }

    @Test
    @DisplayName("updateCustomLocation - with same unlocCode and id - should update successfully")
    void updateCustomLocation_withSameUnlocCodeAndId_shouldUpdateSuccessfully() {
        // Given
        int id = 1;
        CustomLocation inputLocation = createTestLocation(0, "USNYC", "New York Updated", "ACTIVE");
        CustomLocation existingLocation = createTestLocation(id, "USNYC", "New York", "ACTIVE");
        CustomLocation updatedLocation = createTestLocation(id, "USNYC", "New York Updated", "ACTIVE");
        
        when(persistenceLayer.getCustomLocationById(id)).thenReturn(existingLocation, updatedLocation);
        when(persistenceLayer.getCustomLocationIgnoreStatus("USNYC")).thenReturn(existingLocation);
        
        // When
        CustomLocation result = service.updateCustomLocation(inputLocation, id);
        
        // Then
        assertNotNull(result);
        assertEquals(id, result.getId());
        verify(persistenceLayer, times(1)).updateCustomLocation(inputLocation);
    }

    @Test
    @DisplayName("updateCustomLocation - with no existing unlocCode - should update successfully")
    void updateCustomLocation_withNoExistingUnlocCode_shouldUpdateSuccessfully() {
        // Given
        int id = 1;
        CustomLocation inputLocation = createTestLocation(0, "USLAX", "Los Angeles", "ACTIVE");
        CustomLocation existingLocation = createTestLocation(id, "USNYC", "New York", "ACTIVE");
        CustomLocation updatedLocation = createTestLocation(id, "USLAX", "Los Angeles", "ACTIVE");
        
        when(persistenceLayer.getCustomLocationById(id)).thenReturn(existingLocation, updatedLocation);
        when(persistenceLayer.getCustomLocationIgnoreStatus("USLAX")).thenReturn(null);
        
        // When
        CustomLocation result = service.updateCustomLocation(inputLocation, id);
        
        // Then
        assertNotNull(result);
        assertEquals(id, result.getId());
        verify(persistenceLayer, times(1)).updateCustomLocation(inputLocation);
    }

    // ==================== getCustomLocationById Tests ====================

    @Test
    @DisplayName("getCustomLocationById - with existing id - should return location")
    void getCustomLocationById_withExistingId_shouldReturnLocation() {
        // Given
        int id = 1;
        when(persistenceLayer.getCustomLocationById(id)).thenReturn(testLocation);
        
        // When
        CustomLocation result = service.getCustomLocationById(id);
        
        // Then
        assertNotNull(result);
        assertEquals(id, result.getId());
        verify(persistenceLayer, times(1)).getCustomLocationById(id);
    }

    @Test
    @DisplayName("getCustomLocationById - with non-existing id - should return null")
    void getCustomLocationById_withNonExistingId_shouldReturnNull() {
        // Given
        int id = 999;
        when(persistenceLayer.getCustomLocationById(id)).thenReturn(null);
        
        // When
        CustomLocation result = service.getCustomLocationById(id);
        
        // Then
        assertEquals(null, result);
        verify(persistenceLayer, times(1)).getCustomLocationById(id);
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 1, 100, -1, Integer.MAX_VALUE, Integer.MIN_VALUE})
    @DisplayName("getCustomLocationById - parameterized id values")
    void getCustomLocationById_parameterizedIdValues(int id) {
        // Given
        when(persistenceLayer.getCustomLocationById(id)).thenReturn(null);
        
        // When
        CustomLocation result = service.getCustomLocationById(id);
        
        // Then
        verify(persistenceLayer, times(1)).getCustomLocationById(id);
    }

    // ==================== deleteCustomLocation Tests ====================

    @Test
    @DisplayName("deleteCustomLocation - with valid id - should delete and return count")
    void deleteCustomLocation_withValidId_shouldDeleteAndReturnCount() {
        // Given
        int id = 1;
        String lastModifiedBy = "testUser";
        
        when(persistenceLayer.deleteCustomLocation(id, lastModifiedBy)).thenReturn(1);
        
        // When
        int result = service.deleteCustomLocation(id, lastModifiedBy);
        
        // Then
        assertEquals(1, result);
        verify(persistenceLayer, times(1)).deleteCustomLocation(id, lastModifiedBy);
    }

    @Test
    @DisplayName("deleteCustomLocation - with non-existing id - should return zero")
    void deleteCustomLocation_withNonExistingId_shouldReturnZero() {
        // Given
        int id = 999;
        String lastModifiedBy = "testUser";
        
        when(persistenceLayer.deleteCustomLocation(id, lastModifiedBy)).thenReturn(0);
        
        // When
        int result = service.deleteCustomLocation(id, lastModifiedBy);
        
        // Then
        assertEquals(0, result);
        verify(persistenceLayer, times(1)).deleteCustomLocation(id, lastModifiedBy);
    }

    @ParameterizedTest
    @ValueSource(strings = {"user1", "admin", "", "test@user.com"})
    @DisplayName("deleteCustomLocation - parameterized lastModifiedBy values")
    void deleteCustomLocation_parameterizedLastModifiedBy(String lastModifiedBy) {
        // Given
        int id = 1;
        when(persistenceLayer.deleteCustomLocation(id, lastModifiedBy)).thenReturn(1);
        
        // When
        int result = service.deleteCustomLocation(id, lastModifiedBy);
        
        // Then
        assertEquals(1, result);
        verify(persistenceLayer, times(1)).deleteCustomLocation(id, lastModifiedBy);
    }

    // ==================== getCustomLocation Tests ====================

    @Test
    @DisplayName("getCustomLocation - with existing unlocCode - should return optional with location")
    void getCustomLocation_withExistingUnlocCode_shouldReturnOptionalWithLocation() {
        // Given
        String unlocCode = "USNYC";
        when(persistenceLayer.selectCustomLocation(unlocCode)).thenReturn(testLocation);
        
        // When
        Optional<CustomLocation> result = service.getCustomLocation(unlocCode);
        
        // Then
        assertTrue(result.isPresent());
        assertEquals(unlocCode, result.get().getUnlocCode());
        verify(persistenceLayer, times(1)).selectCustomLocation(unlocCode);
    }

    @Test
    @DisplayName("getCustomLocation - with non-existing unlocCode - should return empty optional")
    void getCustomLocation_withNonExistingUnlocCode_shouldReturnEmptyOptional() {
        // Given
        String unlocCode = "XXXXX";
        when(persistenceLayer.selectCustomLocation(unlocCode)).thenReturn(null);
        
        // When
        Optional<CustomLocation> result = service.getCustomLocation(unlocCode);
        
        // Then
        assertTrue(result.isEmpty());
        verify(persistenceLayer, times(1)).selectCustomLocation(unlocCode);
    }

    @ParameterizedTest
    @ValueSource(strings = {"USNYC", "USLAX", "GBLON", "", "TEST123"})
    @DisplayName("getCustomLocation - parameterized unlocCode values")
    void getCustomLocation_parameterizedUnlocCode(String unlocCode) {
        // Given
        when(persistenceLayer.selectCustomLocation(unlocCode)).thenReturn(null);
        
        // When
        Optional<CustomLocation> result = service.getCustomLocation(unlocCode);
        
        // Then
        assertTrue(result.isEmpty());
        verify(persistenceLayer, times(1)).selectCustomLocation(unlocCode);
    }

    // ==================== getAllCustomLocations Tests ====================

    @Test
    @DisplayName("getAllCustomLocations - with multiple locations - should return list")
    void getAllCustomLocations_withMultipleLocations_shouldReturnList() {
        // Given
        List<CustomLocation> locations = Arrays.asList(
            createTestLocation(1, "USNYC", "New York", "ACTIVE"),
            createTestLocation(2, "USLAX", "Los Angeles", "ACTIVE"),
            createTestLocation(3, "USCHI", "Chicago", "ACTIVE")
        );
        
        when(persistenceLayer.selectAllCustomLocations()).thenReturn(locations);
        
        // When
        List<CustomLocation> result = service.getAllCustomLocations();
        
        // Then
        assertNotNull(result);
        assertEquals(3, result.size());
        verify(persistenceLayer, times(1)).selectAllCustomLocations();
    }

    @Test
    @DisplayName("getAllCustomLocations - with no locations - should return empty list")
    void getAllCustomLocations_withNoLocations_shouldReturnEmptyList() {
        // Given
        when(persistenceLayer.selectAllCustomLocations()).thenReturn(Collections.emptyList());
        
        // When
        List<CustomLocation> result = service.getAllCustomLocations();
        
        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(persistenceLayer, times(1)).selectAllCustomLocations();
    }

    @Test
    @DisplayName("getAllCustomLocations - with single location - should return list with one element")
    void getAllCustomLocations_withSingleLocation_shouldReturnListWithOneElement() {
        // Given
        List<CustomLocation> locations = Collections.singletonList(testLocation);
        
        when(persistenceLayer.selectAllCustomLocations()).thenReturn(locations);
        
        // When
        List<CustomLocation> result = service.getAllCustomLocations();
        
        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("USNYC", result.get(0).getUnlocCode());
        verify(persistenceLayer, times(1)).selectAllCustomLocations();
    }

    // ==================== getCustomLocationsByName Tests ====================

    @Test
    @DisplayName("getCustomLocationsByName - with matching name - should return list")
    void getCustomLocationsByName_withMatchingName_shouldReturnList() {
        // Given
        String standardName = "New York";
        List<CustomLocation> locations = Arrays.asList(
            createTestLocation(1, "USNYC", "New York", "ACTIVE"),
            createTestLocation(2, "USNY1", "New York", "ACTIVE")
        );
        
        when(persistenceLayer.selectCustomLocationsByName(standardName)).thenReturn(locations);
        
        // When
        List<CustomLocation> result = service.getCustomLocationsByName(standardName);
        
        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        verify(persistenceLayer, times(1)).selectCustomLocationsByName(standardName);
    }

    @Test
    @DisplayName("getCustomLocationsByName - with no matching name - should return empty list")
    void getCustomLocationsByName_withNoMatchingName_shouldReturnEmptyList() {
        // Given
        String standardName = "NonExistentCity";
        
        when(persistenceLayer.selectCustomLocationsByName(standardName)).thenReturn(Collections.emptyList());
        
        // When
        List<CustomLocation> result = service.getCustomLocationsByName(standardName);
        
        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(persistenceLayer, times(1)).selectCustomLocationsByName(standardName);
    }

    @ParameterizedTest
    @ValueSource(strings = {"New York", "Los Angeles", "", "Test City", "Chicago"})
    @DisplayName("getCustomLocationsByName - parameterized standardName values")
    void getCustomLocationsByName_parameterizedStandardName(String standardName) {
        // Given
        when(persistenceLayer.selectCustomLocationsByName(standardName)).thenReturn(Collections.emptyList());
        
        // When
        List<CustomLocation> result = service.getCustomLocationsByName(standardName);
        
        // Then
        assertNotNull(result);
        verify(persistenceLayer, times(1)).selectCustomLocationsByName(standardName);
    }

    // ==================== Edge Cases and Additional Coverage ====================

    @Test
    @DisplayName("addCustomLocation - with zero counts - should validate successfully")
    void addCustomLocation_withZeroCounts_shouldValidateSuccessfully() {
        // Given
        CustomLocation inputLocation = createTestLocation(0, "USCHI", "Chicago", "ACTIVE");
        CustomLocation savedLocation = createTestLocation(3, "USCHI", "Chicago", "ACTIVE");
        
        when(persistenceLayer.getLocIdentifierCount("USCHI")).thenReturn(0);
        when(persistenceLayer.getCustomLocationCount("USCHI")).thenReturn(0);
        when(persistenceLayer.getCustomLocationById(anyInt())).thenReturn(savedLocation);
        
        // When
        CustomLocation result = assertDoesNotThrow(() -> service.addCustomLocation(inputLocation));
        
        // Then
        assertNotNull(result);
        verify(persistenceLayer, times(1)).addCustomLocation(inputLocation);
    }

    @Test
    @DisplayName("updateCustomLocation - with boundary id values - should handle gracefully")
    void updateCustomLocation_withBoundaryIdValues_shouldHandleGracefully() {
        // Given
        int id = 1;
        CustomLocation inputLocation = createTestLocation(0, "USNYC", "New York", "ACTIVE");
        
        when(persistenceLayer.getCustomLocationById(id)).thenReturn(testLocation);
        when(persistenceLayer.getCustomLocationIgnoreStatus("USNYC")).thenReturn(testLocation);
        
        // When
        CustomLocation result = assertDoesNotThrow(() -> service.updateCustomLocation(inputLocation, id));
        
        // Then
        assertNotNull(result);
        verify(persistenceLayer, times(1)).updateCustomLocation(inputLocation);
    }

    @Test
    @DisplayName("getCustomLocation - with null unlocCode handling - should call persistence layer")
    void getCustomLocation_withNullUnlocCodeHandling_shouldCallPersistenceLayer() {
        // Given
        String unlocCode = null;
        when(persistenceLayer.selectCustomLocation(unlocCode)).thenReturn(null);
        
        // When
        Optional<CustomLocation> result = service.getCustomLocation(unlocCode);
        
        // Then
        assertTrue(result.isEmpty());
        verify(persistenceLayer, times(1)).selectCustomLocation(unlocCode);
    }

    @Test
    @DisplayName("deleteCustomLocation - with negative id - should delegate to persistence layer")
    void deleteCustomLocation_withNegativeId_shouldDelegateToPersistenceLayer() {
        // Given
        int id = -1;
        String lastModifiedBy = "testUser";
        
        when(persistenceLayer.deleteCustomLocation(id, lastModifiedBy)).thenReturn(0);
        
        // When
        int result = service.deleteCustomLocation(id, lastModifiedBy);
        
        // Then
        assertEquals(0, result);
        verify(persistenceLayer, times(1)).deleteCustomLocation(id, lastModifiedBy);
    }

    // ==================== Helper Methods ====================

    private CustomLocation createTestLocation(int id, String unlocCode, String standardName, String status) {
        CustomLocation location = new CustomLocation();
        location.setId(id);
        location.setUnlocCode(unlocCode);
        location.setStandardName(standardName);
        location.setStatus(status);
        return location;
    }
}

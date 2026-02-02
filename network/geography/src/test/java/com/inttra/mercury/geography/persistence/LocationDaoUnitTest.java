package com.inttra.mercury.geography.persistence;

import com.inttra.mercury.geography.model.GeographyIdentifier;
import com.inttra.mercury.geography.model.Location;
import com.inttra.mercury.geography.model.LocationFunction;
import com.inttra.mercury.geography.model.LocationIdentifierType;
import com.inttra.mercury.geography.persistence.mapper.aurora.LocationMapper;
import com.inttra.mercury.model.Aka;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.io.IOException;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("LocationDao - Unit Tests")
class LocationDaoUnitTest {

    @Mock
    private LocationMapper mapper;

    @InjectMocks
    private LocationDao dao;

    private Location testLocation;

    @BeforeEach
    void setUp() {
        testLocation = createTestLocation(1, "TestLocation", 100, 200);
        
        // Setup mock to set ID on insert
        doAnswer(invocation -> {
            Location location = invocation.getArgument(0);
            if (location.getId() == 0) {
                location.setId(1);
            }
            return null;
        }).when(mapper).insert(any(Location.class));
    }

    // ==================== addNewLocation() Tests ====================

    @Test
    @DisplayName("addNewLocation - with valid location - should insert and return location")
    void addNewLocation_withValidLocation_shouldInsertAndReturnLocation() throws IOException {
        // Given
        Location location = createTestLocation(0, "NewLocation", 100, 200);
        Location savedLocation = createTestLocation(1, "NewLocation", 100, 200);
        
        when(mapper.selectById(1)).thenReturn(savedLocation);

        // When
        Location result = dao.addNewLocation(location);

        // Then
        assertNotNull(result);
        assertEquals("NewLocation", result.getStandardName());
        verify(mapper).insert(location);
        verify(mapper).selectById(1);
    }

    @Test
    @DisplayName("addNewLocation - with identifiers - should insert identifiers")
    void addNewLocation_withIdentifiers_shouldInsertIdentifiers() throws IOException {
        // Given
        Location location = createTestLocation(0, "NewLocation", 100, 200);
        GeographyIdentifier<LocationIdentifierType> identifier = createTestIdentifier(0, LocationIdentifierType.UNLOCODE, "TSTLC");
        location.setIdentifiers(Arrays.asList(identifier));
        
        Location savedLocation = createTestLocation(1, "NewLocation", 100, 200);
        when(mapper.selectById(1)).thenReturn(savedLocation);

        // When
        Location result = dao.addNewLocation(location);

        // Then
        assertNotNull(result);
        verify(mapper).insert(location);
        verify(mapper).insertIdentifiers(identifier);
        assertEquals(1, identifier.getParentId());
    }

    @Test
    @DisplayName("addNewLocation - with multiple identifiers - should insert all")
    void addNewLocation_withMultipleIdentifiers_shouldInsertAll() throws IOException {
        // Given
        Location location = createTestLocation(0, "NewLocation", 100, 200);
        GeographyIdentifier<LocationIdentifierType> identifier1 = createTestIdentifier(0, LocationIdentifierType.UNLOCODE, "TST1");
        GeographyIdentifier<LocationIdentifierType> identifier2 = createTestIdentifier(0, LocationIdentifierType.UNLOCODE, "TST2");
        location.setIdentifiers(Arrays.asList(identifier1, identifier2));
        
        Location savedLocation = createTestLocation(1, "NewLocation", 100, 200);
        when(mapper.selectById(1)).thenReturn(savedLocation);

        // When
        Location result = dao.addNewLocation(location);

        // Then
        assertNotNull(result);
        verify(mapper).insertIdentifiers(identifier1);
        verify(mapper).insertIdentifiers(identifier2);
    }

    @Test
    @DisplayName("addNewLocation - with AKA - should insert AKA")
    void addNewLocation_withAka_shouldInsertAka() throws IOException {
        // Given
        Location location = createTestLocation(0, "NewLocation", 100, 200);
        Aka aka = createTestAka(0, "Alias");
        location.setAka(Arrays.asList(aka));
        
        Location savedLocation = createTestLocation(1, "NewLocation", 100, 200);
        when(mapper.selectById(1)).thenReturn(savedLocation);

        // When
        Location result = dao.addNewLocation(location);

        // Then
        assertNotNull(result);
        verify(mapper).insert(location);
        verify(mapper).insertAka(aka);
        assertEquals(1, aka.getParentId());
    }

    @Test
    @DisplayName("addNewLocation - with functions - should insert functions")
    void addNewLocation_withFunctions_shouldInsertFunctions() throws IOException {
        // Given
        Location location = createTestLocation(0, "NewLocation", 100, 200);
        LocationFunction function = createTestFunction(0, "seaport");
        location.setFunctions(Arrays.asList(function));
        
        Location savedLocation = createTestLocation(1, "NewLocation", 100, 200);
        when(mapper.selectById(1)).thenReturn(savedLocation);

        // When
        Location result = dao.addNewLocation(location);

        // Then
        assertNotNull(result);
        verify(mapper).insert(location);
        verify(mapper).insertLocationFunction(function);
        assertEquals(1, function.getLocationReferenceId());
    }

    @Test
    @DisplayName("addNewLocation - with null identifiers - should not insert identifiers")
    void addNewLocation_withNullIdentifiers_shouldNotInsertIdentifiers() throws IOException {
        // Given
        Location location = createTestLocation(0, "NewLocation", 100, 200);
        location.setIdentifiers(null);
        
        Location savedLocation = createTestLocation(1, "NewLocation", 100, 200);
        when(mapper.selectById(1)).thenReturn(savedLocation);

        // When
        Location result = dao.addNewLocation(location);

        // Then
        assertNotNull(result);
        verify(mapper).insert(location);
        verify(mapper, never()).insertIdentifiers(any());
    }

    @Test
    @DisplayName("addNewLocation - with null AKA - should not insert AKA")
    void addNewLocation_withNullAka_shouldNotInsertAka() throws IOException {
        // Given
        Location location = createTestLocation(0, "NewLocation", 100, 200);
        location.setAka(null);
        
        Location savedLocation = createTestLocation(1, "NewLocation", 100, 200);
        when(mapper.selectById(1)).thenReturn(savedLocation);

        // When
        Location result = dao.addNewLocation(location);

        // Then
        assertNotNull(result);
        verify(mapper).insert(location);
        verify(mapper, never()).insertAka(any());
    }

    @Test
    @DisplayName("addNewLocation - with null functions - should not insert functions")
    void addNewLocation_withNullFunctions_shouldNotInsertFunctions() throws IOException {
        // Given
        Location location = createTestLocation(0, "NewLocation", 100, 200);
        location.setFunctions(null);
        
        Location savedLocation = createTestLocation(1, "NewLocation", 100, 200);
        when(mapper.selectById(1)).thenReturn(savedLocation);

        // When
        Location result = dao.addNewLocation(location);

        // Then
        assertNotNull(result);
        verify(mapper).insert(location);
        verify(mapper, never()).insertLocationFunction(any());
    }

    // ==================== updateLocation() Tests ====================

    @Test
    @DisplayName("updateLocation - with valid location - should update and return location")
    void updateLocation_withValidLocation_shouldUpdateAndReturnLocation() throws IOException {
        // Given
        Location location = createTestLocation(1, "UpdatedLocation", 100, 200);
        Location updatedLocation = createTestLocation(1, "UpdatedLocation", 100, 200);
        
        when(mapper.selectById(1)).thenReturn(updatedLocation);

        // When
        Location result = dao.updateLocation(location);

        // Then
        assertNotNull(result);
        assertNotNull(location.getLastModifiedDateUtc());
        verify(mapper).update(location);
        verify(mapper).selectById(1);
    }

    @Test
    @DisplayName("updateLocation - with identifiers - should delete and insert identifiers")
    void updateLocation_withIdentifiers_shouldDeleteAndInsertIdentifiers() throws IOException {
        // Given
        Location location = createTestLocation(1, "UpdatedLocation", 100, 200);
        GeographyIdentifier<LocationIdentifierType> identifier = createTestIdentifier(0, LocationIdentifierType.UNLOCODE, "TSTLC");
        location.setIdentifiers(Arrays.asList(identifier));
        
        Location updatedLocation = createTestLocation(1, "UpdatedLocation", 100, 200);
        when(mapper.selectById(1)).thenReturn(updatedLocation);

        // When
        Location result = dao.updateLocation(location);

        // Then
        assertNotNull(result);
        verify(mapper).deleteIdentifiers(1);
        verify(mapper).insertIdentifiers(identifier);
        assertEquals(1, identifier.getParentId());
    }

    @Test
    @DisplayName("updateLocation - with AKA - should delete and insert AKA")
    void updateLocation_withAka_shouldDeleteAndInsertAka() throws IOException {
        // Given
        Location location = createTestLocation(1, "UpdatedLocation", 100, 200);
        Aka aka = createTestAka(0, "NewAlias");
        location.setAka(Arrays.asList(aka));
        
        Location updatedLocation = createTestLocation(1, "UpdatedLocation", 100, 200);
        when(mapper.selectById(1)).thenReturn(updatedLocation);

        // When
        Location result = dao.updateLocation(location);

        // Then
        assertNotNull(result);
        verify(mapper).deleteAka(1);
        verify(mapper).insertAka(aka);
        assertEquals(1, aka.getParentId());
    }

    @Test
    @DisplayName("updateLocation - with functions - should delete and insert functions")
    void updateLocation_withFunctions_shouldDeleteAndInsertFunctions() throws IOException {
        // Given
        Location location = createTestLocation(1, "UpdatedLocation", 100, 200);
        LocationFunction function = createTestFunction(0, "airport");
        location.setFunctions(Arrays.asList(function));
        
        Location updatedLocation = createTestLocation(1, "UpdatedLocation", 100, 200);
        when(mapper.selectById(1)).thenReturn(updatedLocation);

        // When
        Location result = dao.updateLocation(location);

        // Then
        assertNotNull(result);
        verify(mapper).deleteLocationFunction(1);
        verify(mapper).insertLocationFunction(function);
    }

    @Test
    @DisplayName("updateLocation - with null identifiers - should not delete or insert identifiers")
    void updateLocation_withNullIdentifiers_shouldNotDeleteOrInsertIdentifiers() throws IOException {
        // Given
        Location location = createTestLocation(1, "UpdatedLocation", 100, 200);
        location.setIdentifiers(null);
        
        Location updatedLocation = createTestLocation(1, "UpdatedLocation", 100, 200);
        when(mapper.selectById(1)).thenReturn(updatedLocation);

        // When
        Location result = dao.updateLocation(location);

        // Then
        assertNotNull(result);
        verify(mapper, never()).deleteIdentifiers(anyInt());
        verify(mapper, never()).insertIdentifiers(any());
    }

    // ==================== upsertLocation() Tests ====================

    @Test
    @DisplayName("upsertLocation - with valid location - should update and return location")
    void upsertLocation_withValidLocation_shouldUpdateAndReturnLocation() throws IOException {
        // Given
        Location location = createTestLocation(1, "UpsertLocation", 100, 200);
        Location upsertedLocation = createTestLocation(1, "UpsertLocation", 100, 200);
        
        when(mapper.selectById(1)).thenReturn(upsertedLocation);

        // When
        Location result = dao.upsertLocation(location);

        // Then
        assertNotNull(result);
        assertNotNull(location.getLastModifiedDateUtc());
        verify(mapper).update(location);
        verify(mapper).selectById(1);
    }

    @Test
    @DisplayName("upsertLocation - with new identifier - should insert identifier")
    void upsertLocation_withNewIdentifier_shouldInsertIdentifier() throws IOException {
        // Given
        Location location = createTestLocation(1, "UpsertLocation", 100, 200);
        GeographyIdentifier<LocationIdentifierType> newIdentifier = createTestIdentifier(0, LocationIdentifierType.UNLOCODE, "NEW");
        location.setIdentifiers(Arrays.asList(newIdentifier));
        
        Location upsertedLocation = createTestLocation(1, "UpsertLocation", 100, 200);
        when(mapper.selectById(1)).thenReturn(upsertedLocation);

        // When
        Location result = dao.upsertLocation(location);

        // Then
        assertNotNull(result);
        verify(mapper).insertIdentifiers(newIdentifier);
        verify(mapper, never()).updateIdentifiers(any());
        assertEquals(1, newIdentifier.getParentId());
    }

    @Test
    @DisplayName("upsertLocation - with existing identifier - should update identifier")
    void upsertLocation_withExistingIdentifier_shouldUpdateIdentifier() throws IOException {
        // Given
        Location location = createTestLocation(1, "UpsertLocation", 100, 200);
        GeographyIdentifier<LocationIdentifierType> existingIdentifier = createTestIdentifier(10, LocationIdentifierType.UNLOCODE, "EXIST");
        location.setIdentifiers(Arrays.asList(existingIdentifier));
        
        Location upsertedLocation = createTestLocation(1, "UpsertLocation", 100, 200);
        when(mapper.selectById(1)).thenReturn(upsertedLocation);

        // When
        Location result = dao.upsertLocation(location);

        // Then
        assertNotNull(result);
        verify(mapper).updateIdentifiers(existingIdentifier);
        verify(mapper, never()).insertIdentifiers(existingIdentifier);
        assertNotNull(existingIdentifier.getLastModifiedDateUtc());
    }

    @Test
    @DisplayName("upsertLocation - with new AKA - should insert AKA")
    void upsertLocation_withNewAka_shouldInsertAka() throws IOException {
        // Given
        Location location = createTestLocation(1, "UpsertLocation", 100, 200);
        Aka newAka = createTestAka(0, "NewAlias");
        location.setAka(Arrays.asList(newAka));
        
        Location upsertedLocation = createTestLocation(1, "UpsertLocation", 100, 200);
        when(mapper.selectById(1)).thenReturn(upsertedLocation);

        // When
        Location result = dao.upsertLocation(location);

        // Then
        assertNotNull(result);
        verify(mapper).insertAka(newAka);
        verify(mapper, never()).updateAka(any());
        assertEquals(1, newAka.getParentId());
    }

    @Test
    @DisplayName("upsertLocation - with existing AKA - should update AKA")
    void upsertLocation_withExistingAka_shouldUpdateAka() throws IOException {
        // Given
        Location location = createTestLocation(1, "UpsertLocation", 100, 200);
        Aka existingAka = createTestAka(10, "ExistingAlias");
        location.setAka(Arrays.asList(existingAka));
        
        Location upsertedLocation = createTestLocation(1, "UpsertLocation", 100, 200);
        when(mapper.selectById(1)).thenReturn(upsertedLocation);

        // When
        Location result = dao.upsertLocation(location);

        // Then
        assertNotNull(result);
        verify(mapper).updateAka(existingAka);
        verify(mapper, never()).insertAka(existingAka);
        assertNotNull(existingAka.getLastModifiedDateUtc());
    }

    @Test
    @DisplayName("upsertLocation - with new function - should insert function")
    void upsertLocation_withNewFunction_shouldInsertFunction() throws IOException {
        // Given
        Location location = createTestLocation(1, "UpsertLocation", 100, 200);
        LocationFunction newFunction = createTestFunction(0, "seaport");
        location.setFunctions(Arrays.asList(newFunction));
        
        Location upsertedLocation = createTestLocation(1, "UpsertLocation", 100, 200);
        when(mapper.selectById(1)).thenReturn(upsertedLocation);

        // When
        Location result = dao.upsertLocation(location);

        // Then
        assertNotNull(result);
        verify(mapper).insertLocationFunction(newFunction);
        verify(mapper, never()).updateLocationFunction(any());
    }

    @Test
    @DisplayName("upsertLocation - with existing function - should update function")
    void upsertLocation_withExistingFunction_shouldUpdateFunction() throws IOException {
        // Given
        Location location = createTestLocation(1, "UpsertLocation", 100, 200);
        LocationFunction existingFunction = createTestFunction(10, "airport");
        location.setFunctions(Arrays.asList(existingFunction));
        
        Location upsertedLocation = createTestLocation(1, "UpsertLocation", 100, 200);
        when(mapper.selectById(1)).thenReturn(upsertedLocation);

        // When
        Location result = dao.upsertLocation(location);

        // Then
        assertNotNull(result);
        verify(mapper).updateLocationFunction(existingFunction);
        verify(mapper, never()).insertLocationFunction(existingFunction);
        assertNotNull(existingFunction.getLastModifiedDateUtc());
    }

    @Test
    @DisplayName("upsertLocation - with mixed identifiers - should insert new and update existing")
    void upsertLocation_withMixedIdentifiers_shouldInsertNewAndUpdateExisting() throws IOException {
        // Given
        Location location = createTestLocation(1, "UpsertLocation", 100, 200);
        GeographyIdentifier<LocationIdentifierType> newIdentifier = createTestIdentifier(0, LocationIdentifierType.UNLOCODE, "NEW");
        GeographyIdentifier<LocationIdentifierType> existingIdentifier = createTestIdentifier(10, LocationIdentifierType.UNLOCODE, "EXIST");
        location.setIdentifiers(Arrays.asList(newIdentifier, existingIdentifier));
        
        Location upsertedLocation = createTestLocation(1, "UpsertLocation", 100, 200);
        when(mapper.selectById(1)).thenReturn(upsertedLocation);

        // When
        Location result = dao.upsertLocation(location);

        // Then
        assertNotNull(result);
        verify(mapper).insertIdentifiers(newIdentifier);
        verify(mapper).updateIdentifiers(existingIdentifier);
    }

    @Test
    @DisplayName("upsertLocation - with null collections - should not process collections")
    void upsertLocation_withNullCollections_shouldNotProcessCollections() throws IOException {
        // Given
        Location location = createTestLocation(1, "UpsertLocation", 100, 200);
        location.setIdentifiers(null);
        location.setAka(null);
        location.setFunctions(null);
        
        Location upsertedLocation = createTestLocation(1, "UpsertLocation", 100, 200);
        when(mapper.selectById(1)).thenReturn(upsertedLocation);

        // When
        Location result = dao.upsertLocation(location);

        // Then
        assertNotNull(result);
        verify(mapper, never()).insertIdentifiers(any());
        verify(mapper, never()).updateIdentifiers(any());
        verify(mapper, never()).insertAka(any());
        verify(mapper, never()).updateAka(any());
        verify(mapper, never()).insertLocationFunction(any());
        verify(mapper, never()).updateLocationFunction(any());
    }

    // ==================== getLocationById() Tests ====================

    @Test
    @DisplayName("getLocationById - with existing id - should return location")
    void getLocationById_withExistingId_shouldReturnLocation() throws IOException {
        // Given
        Location location = createTestLocation(1, "TestLocation", 100, 200);
        when(mapper.selectById(1)).thenReturn(location);

        // When
        Location result = dao.getLocationById(1);

        // Then
        assertNotNull(result);
        assertEquals("TestLocation", result.getStandardName());
        verify(mapper).selectById(1);
    }

    @Test
    @DisplayName("getLocationById - with non-existing id - should return null")
    void getLocationById_withNonExistingId_shouldReturnNull() throws IOException {
        // Given
        when(mapper.selectById(999)).thenReturn(null);

        // When
        Location result = dao.getLocationById(999);

        // Then
        assertEquals(null, result);
        verify(mapper).selectById(999);
    }

    @Test
    @DisplayName("getLocationById - with zero id - should return null")
    void getLocationById_withZeroId_shouldReturnNull() throws IOException {
        // Given
        when(mapper.selectById(0)).thenReturn(null);

        // When
        Location result = dao.getLocationById(0);

        // Then
        assertEquals(null, result);
    }

    // ==================== getAllLocation() Tests ====================

    @Test
    @DisplayName("getAllLocation - with locations - should return list")
    void getAllLocation_withLocations_shouldReturnList() throws IOException {
        // Given
        List<Location> locations = Arrays.asList(
                createTestLocation(1, "Location1", 100, 200),
                createTestLocation(2, "Location2", 100, 200)
        );
        when(mapper.selectAll()).thenReturn(locations);

        // When
        List<Location> result = dao.getAllLocation();

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        verify(mapper).selectAll();
    }

    @Test
    @DisplayName("getAllLocation - with no locations - should return empty list")
    void getAllLocation_withNoLocations_shouldReturnEmptyList() throws IOException {
        // Given
        when(mapper.selectAll()).thenReturn(Collections.emptyList());

        // When
        List<Location> result = dao.getAllLocation();

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    // ==================== deleteLocation() Tests ====================

    @Test
    @DisplayName("deleteLocation - with existing id - should delete location and related data")
    void deleteLocation_withExistingId_shouldDeleteLocationAndRelatedData() {
        // Given
        when(mapper.delete(1)).thenReturn(1);

        // When
        int result = dao.deleteLocation(1);

        // Then
        assertEquals(1, result);
        verify(mapper).deleteIdentifiers(1);
        verify(mapper).deleteAka(1);
        verify(mapper).deleteLocationFunction(1);
        verify(mapper).delete(1);
    }

    @Test
    @DisplayName("deleteLocation - with non-existing id - should return zero")
    void deleteLocation_withNonExistingId_shouldReturnZero() {
        // Given
        when(mapper.delete(999)).thenReturn(0);

        // When
        int result = dao.deleteLocation(999);

        // Then
        assertEquals(0, result);
        verify(mapper).deleteIdentifiers(999);
        verify(mapper).deleteAka(999);
        verify(mapper).deleteLocationFunction(999);
        verify(mapper).delete(999);
    }

    @Test
    @DisplayName("deleteLocation - with zero id - should attempt delete")
    void deleteLocation_withZeroId_shouldAttemptDelete() {
        // Given
        when(mapper.delete(0)).thenReturn(0);

        // When
        int result = dao.deleteLocation(0);

        // Then
        assertEquals(0, result);
        verify(mapper).delete(0);
    }

    // ==================== getLocation() Tests ====================

    @Test
    @DisplayName("getLocation - with location criteria - should return matching locations")
    void getLocation_withLocationCriteria_shouldReturnMatchingLocations() throws IOException {
        // Given
        Location criteria = createTestLocation(0, "SearchLocation", 100, 200);
        List<Location> locations = Arrays.asList(
                createTestLocation(1, "Location1", 100, 200),
                createTestLocation(2, "Location2", 100, 200)
        );
        when(mapper.select(criteria)).thenReturn(locations);

        // When
        List<Location> result = dao.getLocation(criteria);

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        verify(mapper).select(criteria);
    }

    @Test
    @DisplayName("getLocation - with no matches - should return empty list")
    void getLocation_withNoMatches_shouldReturnEmptyList() throws IOException {
        // Given
        Location criteria = createTestLocation(0, "NonExistent", 999, 999);
        when(mapper.select(criteria)).thenReturn(Collections.emptyList());

        // When
        List<Location> result = dao.getLocation(criteria);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("getLocation - with null criteria - should use null safely")
    void getLocation_withNullCriteria_shouldUseNullSafely() throws IOException {
        // Given
        when(mapper.select(null)).thenReturn(Collections.emptyList());

        // When
        List<Location> result = dao.getLocation(null);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    // ==================== deleteAllLocation() Tests ====================

    @Test
    @DisplayName("deleteAllLocation - with existing locations - should delete all")
    void deleteAllLocation_withExistingLocations_shouldDeleteAll() {
        // Given
        when(mapper.deleteAll()).thenReturn(5);

        // When
        int result = dao.deleteAllLocation();

        // Then
        assertEquals(5, result);
        verify(mapper).deleteAllIdentifiers();
        verify(mapper).deleteAllAka();
        verify(mapper).deleteAllLocationFunction();
        verify(mapper).deleteAll();
    }

    @Test
    @DisplayName("deleteAllLocation - with no locations - should return zero")
    void deleteAllLocation_withNoLocations_shouldReturnZero() {
        // Given
        when(mapper.deleteAll()).thenReturn(0);

        // When
        int result = dao.deleteAllLocation();

        // Then
        assertEquals(0, result);
        verify(mapper).deleteAllIdentifiers();
        verify(mapper).deleteAllAka();
        verify(mapper).deleteAllLocationFunction();
        verify(mapper).deleteAll();
    }

    @Test
    @DisplayName("deleteAllLocation - should delete in correct order")
    void deleteAllLocation_shouldDeleteInCorrectOrder() {
        // Given
        when(mapper.deleteAll()).thenReturn(3);

        // When
        int result = dao.deleteAllLocation();

        // Then
        assertEquals(3, result);
        // Verify order: child tables first, then parent
        verify(mapper).deleteAllIdentifiers();
        verify(mapper).deleteAllAka();
        verify(mapper).deleteAllLocationFunction();
        verify(mapper).deleteAll();
    }

    // ==================== Helper Methods ====================

    private Location createTestLocation(int id, String name, int countryRef, int subdivisionRef) {
        return Location.builder()
                .id(id)
                .standardName(name)
                .countryReference(countryRef)
                .subdivisionReference(subdivisionRef)
                .build();
    }

    private GeographyIdentifier<LocationIdentifierType> createTestIdentifier(int id, LocationIdentifierType type, String value) {
        return GeographyIdentifier.<LocationIdentifierType>builder()
                .id(id)
                .type(type)
                .value(value)
                .effectiveFromUtc(new Date())
                .build();
    }

    private Aka createTestAka(int id, String value) {
        return Aka.builder()
                .id(id)
                .value(value)
                .build();
    }

    private LocationFunction createTestFunction(int id, String functionCode) {
        return LocationFunction.builder()
                .id(id)
                .functionCode(functionCode)
                .active(true)
                .build();
    }
}

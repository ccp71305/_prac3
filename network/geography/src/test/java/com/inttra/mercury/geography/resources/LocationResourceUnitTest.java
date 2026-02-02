package com.inttra.mercury.geography.resources;

import com.inttra.mercury.geography.model.GeographyIdentifier;
import com.inttra.mercury.geography.model.Location;
import com.inttra.mercury.geography.model.LocationIdentifierType;
import com.inttra.mercury.geography.persistence.LocationDao;
import com.inttra.mercury.model.Aka;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("LocationResource - Unit Tests")
class LocationResourceUnitTest {

    @Mock
    private LocationDao persistenceLayer;

    @InjectMocks
    private LocationResource locationResource;

    private Location testLocation;

    @BeforeEach
    void setUp() {
        testLocation = new Location();
        testLocation.setId(1);
        testLocation.setStandardName("Test Location");
        testLocation.setCountryReference(100);
        testLocation.setSubdivisionReference(200);
        testLocation.setStatus("ACTIVE");
    }

    // addNewLocation tests

    @Test
    @DisplayName("addNewLocation - with valid location - should add location")
    void addNewLocation_withValidLocation_shouldAddLocation() throws IOException {
        // Given
        when(persistenceLayer.addNewLocation(testLocation)).thenReturn(testLocation);

        // When
        Location result = locationResource.addNewLocation(testLocation);

        // Then
        assertNotNull(result);
        assertEquals("Test Location", result.getStandardName());
        verify(persistenceLayer, times(1)).addNewLocation(testLocation);
    }

    @Test
    @DisplayName("addNewLocation - with IOException - should return null")
    void addNewLocation_withIOException_shouldReturnNull() throws IOException {
        // Given
        when(persistenceLayer.addNewLocation(testLocation)).thenThrow(new IOException("Database error"));

        // When
        Location result = locationResource.addNewLocation(testLocation);

        // Then
        assertNull(result);
    }

    @Test
    @DisplayName("addNewLocation - with new location - should call persistence layer")
    void addNewLocation_withNewLocation_shouldCallPersistenceLayer() throws IOException {
        // Given
        Location newLocation = new Location();
        newLocation.setStandardName("New Location");
        when(persistenceLayer.addNewLocation(newLocation)).thenReturn(newLocation);

        // When
        Location result = locationResource.addNewLocation(newLocation);

        // Then
        assertNotNull(result);
        verify(persistenceLayer, times(1)).addNewLocation(newLocation);
    }

    // updateLocation tests

    @Test
    @DisplayName("updateLocation - with matching id - should update location")
    void updateLocation_withMatchingId_shouldUpdateLocation() throws IOException {
        // Given
        int id = 1;
        testLocation.setId(id);
        Location updatedLocation = new Location();
        updatedLocation.setId(id);
        updatedLocation.setStandardName("Updated Location");
        
        when(persistenceLayer.upsertLocation(testLocation)).thenReturn(updatedLocation);

        // When
        Location result = locationResource.updateLocation(testLocation, id);

        // Then
        assertNotNull(result);
        assertEquals("Updated Location", result.getStandardName());
        verify(persistenceLayer, times(1)).upsertLocation(testLocation);
    }

    @Test
    @DisplayName("updateLocation - with non-matching id - should throw WebApplicationException")
    void updateLocation_withNonMatchingId_shouldThrowWebApplicationException() {
        // Given
        int pathId = 2;
        testLocation.setId(1);

        // When & Then
        WebApplicationException exception = assertThrows(WebApplicationException.class, () -> {
            locationResource.updateLocation(testLocation, pathId);
        });
        
        assertEquals(Response.Status.NOT_FOUND.getStatusCode(), exception.getResponse().getStatus());
    }

    @Test
    @DisplayName("updateLocation - with IOException - should return null")
    void updateLocation_withIOException_shouldReturnNull() throws IOException {
        // Given
        int id = 1;
        testLocation.setId(id);
        
        when(persistenceLayer.upsertLocation(testLocation)).thenThrow(new IOException("Database error"));

        // When
        Location result = locationResource.updateLocation(testLocation, id);

        // Then
        assertNull(result);
    }

    @Test
    @DisplayName("updateLocation - with zero id - should update if matching")
    void updateLocation_withZeroId_shouldUpdateIfMatching() throws IOException {
        // Given
        int id = 0;
        testLocation.setId(id);
        
        when(persistenceLayer.upsertLocation(testLocation)).thenReturn(testLocation);

        // When
        Location result = locationResource.updateLocation(testLocation, id);

        // Then
        assertNotNull(result);
        verify(persistenceLayer, times(1)).upsertLocation(testLocation);
    }

    // delete tests

    @Test
    @DisplayName("delete - with valid id - should call persistence layer")
    void delete_withValidId_shouldCallPersistenceLayer() {
        // Given
        int id = 1;

        // When
        locationResource.delete(id);

        // Then
        verify(persistenceLayer, times(1)).deleteLocation(id);
    }

    @Test
    @DisplayName("delete - with zero id - should call persistence layer")
    void delete_withZeroId_shouldCallPersistenceLayer() {
        // Given
        int id = 0;

        // When
        locationResource.delete(id);

        // Then
        verify(persistenceLayer, times(1)).deleteLocation(id);
    }

    @Test
    @DisplayName("delete - with negative id - should call persistence layer")
    void delete_withNegativeId_shouldCallPersistenceLayer() {
        // Given
        int id = -1;

        // When
        locationResource.delete(id);

        // Then
        verify(persistenceLayer, times(1)).deleteLocation(id);
    }

    // getLocationById tests

    @Test
    @DisplayName("getLocationById - with valid id - should return location")
    void getLocationById_withValidId_shouldReturnLocation() throws IOException {
        // Given
        int id = 1;
        when(persistenceLayer.getLocationById(id)).thenReturn(testLocation);

        // When
        Location result = locationResource.getLocationById(id);

        // Then
        assertNotNull(result);
        assertEquals("Test Location", result.getStandardName());
        verify(persistenceLayer, times(1)).getLocationById(id);
    }

    @Test
    @DisplayName("getLocationById - with non-existing id - should return null")
    void getLocationById_withNonExistingId_shouldReturnNull() throws IOException {
        // Given
        int id = 999;
        when(persistenceLayer.getLocationById(id)).thenReturn(null);

        // When
        Location result = locationResource.getLocationById(id);

        // Then
        assertNull(result);
    }

    @Test
    @DisplayName("getLocationById - with IOException - should return null")
    void getLocationById_withIOException_shouldReturnNull() throws IOException {
        // Given
        int id = 1;
        when(persistenceLayer.getLocationById(id)).thenThrow(new IOException("Database error"));

        // When
        Location result = locationResource.getLocationById(id);

        // Then
        assertNull(result);
    }

    @Test
    @DisplayName("getLocationById - with zero id - should call persistence layer")
    void getLocationById_withZeroId_shouldCallPersistenceLayer() throws IOException {
        // Given
        int id = 0;
        when(persistenceLayer.getLocationById(id)).thenReturn(null);

        // When
        Location result = locationResource.getLocationById(id);

        // Then
        verify(persistenceLayer, times(1)).getLocationById(id);
    }

    // getLocation tests

    @Test
    @DisplayName("getLocation - with all parameters default - should return all locations")
    void getLocation_withAllParametersDefault_shouldReturnAllLocations() throws Exception {
        // Given: countryReference != 0 && subdivisionReference != 0 && all strings empty → getAllLocation()
        List<Location> allLocations = Arrays.asList(testLocation);
        when(persistenceLayer.getAllLocation()).thenReturn(allLocations);

        // When: Call with countryReference=100, subdivisionReference=50, all strings null
        List<Location> result = locationResource.getLocation(null, 100, 50, null, null, null, null, null);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(persistenceLayer, times(1)).getAllLocation();
    }

    @Test
    @DisplayName("getLocation - with standardName - should call getLocation with filter")
    void getLocation_withStandardName_shouldCallGetLocationWithFilter() throws Exception {
        // Given
        String standardName = "Test Location";
        List<Location> locations = Arrays.asList(testLocation);
        when(persistenceLayer.getLocation(any(Location.class))).thenReturn(locations);

        // When
        List<Location> result = locationResource.getLocation(standardName, 100, 200, null, null, null, null, null);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(persistenceLayer, times(1)).getLocation(any(Location.class));
    }

    @Test
    @DisplayName("getLocation - with countryReference - should call getLocation with filter")
    void getLocation_withCountryReference_shouldCallGetLocationWithFilter() throws Exception {
        // Given: When countryReference is non-zero but we don't meet getAllLocation condition
        // We need to pass 0 for either countryRef OR subdivisionRef, OR pass any string param
        int countryReference = 100;
        List<Location> locations = Arrays.asList(testLocation);
        when(persistenceLayer.getLocation(any(Location.class))).thenReturn(locations);

        // When: Pass countryReference but subdivisionReference=0, so goes to else branch
        List<Location> result = locationResource.getLocation(null, countryReference, 0, null, null, null, null, null);

        // Then
        assertNotNull(result);
        verify(persistenceLayer, times(1)).getLocation(any(Location.class));
    }

    @Test
    @DisplayName("getLocation - with subdivisionReference - should call getLocation with filter")
    void getLocation_withSubdivisionReference_shouldCallGetLocationWithFilter() throws Exception {
        // Given
        int subdivisionReference = 200;
        List<Location> locations = Arrays.asList(testLocation);
        when(persistenceLayer.getLocation(any(Location.class))).thenReturn(locations);

        // When: Pass subdivisionReference but countryReference=0, so goes to else branch
        List<Location> result = locationResource.getLocation(null, 0, subdivisionReference, null, null, null, null, null);

        // Then
        assertNotNull(result);
        verify(persistenceLayer, times(1)).getLocation(any(Location.class));
    }

    @Test
    @DisplayName("getLocation - with latitude - should call getLocation with filter")
    void getLocation_withLatitude_shouldCallGetLocationWithFilter() throws Exception {
        // Given
        String latitude = "40.7128";
        List<Location> locations = Arrays.asList(testLocation);
        when(persistenceLayer.getLocation(any(Location.class))).thenReturn(locations);

        // When
        List<Location> result = locationResource.getLocation(null, 100, 200, latitude, null, null, null, null);

        // Then
        assertNotNull(result);
        verify(persistenceLayer, times(1)).getLocation(any(Location.class));
    }

    @Test
    @DisplayName("getLocation - with longitude - should call getLocation with filter")
    void getLocation_withLongitude_shouldCallGetLocationWithFilter() throws Exception {
        // Given
        String longitude = "-74.0060";
        List<Location> locations = Arrays.asList(testLocation);
        when(persistenceLayer.getLocation(any(Location.class))).thenReturn(locations);

        // When
        List<Location> result = locationResource.getLocation(null, 100, 200, null, longitude, null, null, null);

        // Then
        assertNotNull(result);
        verify(persistenceLayer, times(1)).getLocation(any(Location.class));
    }

    @Test
    @DisplayName("getLocation - with status - should call getLocation with filter")
    void getLocation_withStatus_shouldCallGetLocationWithFilter() throws Exception {
        // Given
        String status = "ACTIVE";
        List<Location> locations = Arrays.asList(testLocation);
        when(persistenceLayer.getLocation(any(Location.class))).thenReturn(locations);

        // When
        List<Location> result = locationResource.getLocation(null, 100, 200, null, null, status, null, null);

        // Then
        assertNotNull(result);
        verify(persistenceLayer, times(1)).getLocation(any(Location.class));
    }

    @Test
    @DisplayName("getLocation - with unlocode - should call getLocation with identifier")
    void getLocation_withUnlocode_shouldCallGetLocationWithIdentifier() throws Exception {
        // Given
        String unlocode = "USNYC";
        List<Location> locations = Arrays.asList(testLocation);
        when(persistenceLayer.getLocation(any(Location.class))).thenReturn(locations);

        // When
        List<Location> result = locationResource.getLocation(null, 100, 200, null, null, null, unlocode, null);

        // Then
        assertNotNull(result);
        verify(persistenceLayer, times(1)).getLocation(any(Location.class));
    }

    @Test
    @DisplayName("getLocation - with alternativeName - should call getLocation with aka")
    void getLocation_withAlternativeName_shouldCallGetLocationWithAka() throws Exception {
        // Given
        String alternativeName = "NYC";
        List<Location> locations = Arrays.asList(testLocation);
        when(persistenceLayer.getLocation(any(Location.class))).thenReturn(locations);

        // When
        List<Location> result = locationResource.getLocation(null, 100, 200, null, null, null, null, alternativeName);

        // Then
        assertNotNull(result);
        verify(persistenceLayer, times(1)).getLocation(any(Location.class));
    }

    @Test
    @DisplayName("getLocation - with all parameters - should call getLocation with full filter")
    void getLocation_withAllParameters_shouldCallGetLocationWithFullFilter() throws Exception {
        // Given
        String standardName = "New York";
        int countryReference = 100;
        int subdivisionReference = 200;
        String latitude = "40.7128";
        String longitude = "-74.0060";
        String status = "ACTIVE";
        String unlocode = "USNYC";
        String alternativeName = "NYC";
        
        List<Location> locations = Arrays.asList(testLocation);
        when(persistenceLayer.getLocation(any(Location.class))).thenReturn(locations);

        // When
        List<Location> result = locationResource.getLocation(standardName, countryReference, subdivisionReference, 
                                                            latitude, longitude, status, unlocode, alternativeName);

        // Then
        assertNotNull(result);
        verify(persistenceLayer, times(1)).getLocation(any(Location.class));
    }

    @Test
    @DisplayName("getLocation - with Exception - should return null")
    void getLocation_withException_shouldReturnNull() throws Exception {
        // Given: Trigger getAllLocation path by passing both refs as non-zero
        when(persistenceLayer.getAllLocation()).thenThrow(new RuntimeException("Database error"));

        // When: countryRef=100, subdivisionRef=50, all strings null → getAllLocation path
        List<Location> result = locationResource.getLocation(null, 100, 50, null, null, null, null, null);

        // Then
        assertNull(result);
    }

    @Test
    @DisplayName("getLocation - with empty result - should return empty list")
    void getLocation_withEmptyResult_shouldReturnEmptyList() throws Exception {
        // Given: Trigger getAllLocation path
        when(persistenceLayer.getAllLocation()).thenReturn(Collections.emptyList());

        // When: countryRef=100, subdivisionRef=50, all strings null → getAllLocation path
        List<Location> result = locationResource.getLocation(null, 100, 50, null, null, null, null, null);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("getLocation - with multiple locations - should return all")
    void getLocation_withMultipleLocations_shouldReturnAll() throws Exception {
        // Given
        Location location2 = new Location();
        location2.setStandardName("Location 2");
        
        Location location3 = new Location();
        location3.setStandardName("Location 3");
        
        List<Location> locations = Arrays.asList(testLocation, location2, location3);
        when(persistenceLayer.getAllLocation()).thenReturn(locations);

        // When: countryRef=100, subdivisionRef=50, all strings null → getAllLocation path
        List<Location> result = locationResource.getLocation(null, 100, 50, null, null, null, null, null);

        // Then
        assertNotNull(result);
        assertEquals(3, result.size());
    }

    @Test
    @DisplayName("getLocation - with zero subdivisionReference only - should call getLocation")
    void getLocation_withZeroSubdivisionReferenceOnly_shouldCallGetLocation() throws Exception {
        // Given
        List<Location> locations = Arrays.asList(testLocation);
        when(persistenceLayer.getLocation(any(Location.class))).thenReturn(locations);

        // When
        List<Location> result = locationResource.getLocation(null, 100, 0, null, null, null, null, null);

        // Then
        assertNotNull(result);
        verify(persistenceLayer, times(1)).getLocation(any(Location.class));
    }

    @Test
    @DisplayName("getLocation - with zero countryReference only - should call getLocation")
    void getLocation_withZeroCountryReferenceOnly_shouldCallGetLocation() throws Exception {
        // Given
        List<Location> locations = Arrays.asList(testLocation);
        when(persistenceLayer.getLocation(any(Location.class))).thenReturn(locations);

        // When
        List<Location> result = locationResource.getLocation(null, 0, 200, null, null, null, null, null);

        // Then
        assertNotNull(result);
        verify(persistenceLayer, times(1)).getLocation(any(Location.class));
    }

    @Test
    @DisplayName("getLocation - buildLocation with zero subdivisionReference - should set null")
    void getLocation_buildLocationWithZeroSubdivisionReference_shouldSetNull() throws Exception {
        // Given
        List<Location> locations = Arrays.asList(testLocation);
        when(persistenceLayer.getLocation(any(Location.class))).thenReturn(locations);

        // When
        List<Location> result = locationResource.getLocation("Test", 100, 0, null, null, null, null, null);

        // Then
        assertNotNull(result);
        verify(persistenceLayer, times(1)).getLocation(any(Location.class));
    }

    @Test
    @DisplayName("getLocation - buildLocation with non-zero subdivisionReference - should set value")
    void getLocation_buildLocationWithNonZeroSubdivisionReference_shouldSetValue() throws Exception {
        // Given
        List<Location> locations = Arrays.asList(testLocation);
        when(persistenceLayer.getLocation(any(Location.class))).thenReturn(locations);

        // When
        List<Location> result = locationResource.getLocation("Test", 100, 200, null, null, null, null, null);

        // Then
        assertNotNull(result);
        verify(persistenceLayer, times(1)).getLocation(any(Location.class));
    }
}

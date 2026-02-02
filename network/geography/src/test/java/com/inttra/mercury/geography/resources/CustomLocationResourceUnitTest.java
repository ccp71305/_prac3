package com.inttra.mercury.geography.resources;

import com.inttra.mercury.geography.model.CustomLocation;
import com.inttra.mercury.geography.services.CustomLocationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("CustomLocationResource - Unit Tests")
class CustomLocationResourceUnitTest {

    @Mock
    private CustomLocationService customLocationService;

    @InjectMocks
    private CustomLocationResource customLocationResource;

    private CustomLocation testLocation;

    @BeforeEach
    void setUp() {
        testLocation = new CustomLocation();
        testLocation.setId(1);
        testLocation.setStandardName("Test Location");
        testLocation.setUnlocCode("TESTLOC");
        testLocation.setStatus("ACTIVE");
    }

    // getAllCustomLocations tests

    @Test
    @DisplayName("getAllCustomLocations - with valid data - should return all locations")
    void getAllCustomLocations_withValidData_shouldReturnAllLocations() {
        // Given
        List<CustomLocation> expectedLocations = Arrays.asList(testLocation);
        when(customLocationService.getAllCustomLocations()).thenReturn(expectedLocations);

        // When
        List<CustomLocation> result = customLocationResource.getAllCustomLocations();

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Test Location", result.get(0).getStandardName());
        verify(customLocationService, times(1)).getAllCustomLocations();
    }

    @Test
    @DisplayName("getAllCustomLocations - with empty list - should return empty list")
    void getAllCustomLocations_withEmptyList_shouldReturnEmptyList() {
        // Given
        when(customLocationService.getAllCustomLocations()).thenReturn(Collections.emptyList());

        // When
        List<CustomLocation> result = customLocationResource.getAllCustomLocations();

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("getAllCustomLocations - with multiple locations - should return all")
    void getAllCustomLocations_withMultipleLocations_shouldReturnAll() {
        // Given
        CustomLocation location2 = new CustomLocation();
        location2.setId(2);
        location2.setStandardName("Second Location");
        
        CustomLocation location3 = new CustomLocation();
        location3.setId(3);
        location3.setStandardName("Third Location");
        
        List<CustomLocation> expectedLocations = Arrays.asList(testLocation, location2, location3);
        when(customLocationService.getAllCustomLocations()).thenReturn(expectedLocations);

        // When
        List<CustomLocation> result = customLocationResource.getAllCustomLocations();

        // Then
        assertNotNull(result);
        assertEquals(3, result.size());
    }

    @Test
    @DisplayName("getAllCustomLocations - with IllegalArgumentException - should throw WebApplicationException with BAD_REQUEST")
    void getAllCustomLocations_withIllegalArgumentException_shouldThrowWebApplicationException() {
        // Given
        String errorMessage = "Invalid request";
        when(customLocationService.getAllCustomLocations()).thenThrow(new IllegalArgumentException(errorMessage));

        // When & Then
        WebApplicationException exception = assertThrows(WebApplicationException.class, () -> {
            customLocationResource.getAllCustomLocations();
        });
        
        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        assertEquals(errorMessage, exception.getMessage());
    }

    @Test
    @DisplayName("getAllCustomLocations - with service throwing IllegalArgumentException - should wrap exception")
    void getAllCustomLocations_withServiceException_shouldWrapException() {
        // Given
        when(customLocationService.getAllCustomLocations()).thenThrow(new IllegalArgumentException("Service error"));

        // When & Then
        WebApplicationException exception = assertThrows(WebApplicationException.class, () -> {
            customLocationResource.getAllCustomLocations();
        });
        
        assertEquals("Service error", exception.getMessage());
    }

    // getCustomLocationByName tests

    @Test
    @DisplayName("getCustomLocationByName - with valid name - should return matching locations")
    void getCustomLocationByName_withValidName_shouldReturnMatchingLocations() {
        // Given
        String standardName = "Test Location";
        List<CustomLocation> expectedLocations = Arrays.asList(testLocation);
        when(customLocationService.getCustomLocationsByName(standardName)).thenReturn(expectedLocations);

        // When
        List<CustomLocation> result = customLocationResource.getCustomLocationByName(standardName);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Test Location", result.get(0).getStandardName());
        verify(customLocationService, times(1)).getCustomLocationsByName(standardName);
    }

    @Test
    @DisplayName("getCustomLocationByName - with null name - should throw WebApplicationException")
    void getCustomLocationByName_withNullName_shouldThrowWebApplicationException() {
        // Given
        String standardName = null;

        // When & Then
        WebApplicationException exception = assertThrows(WebApplicationException.class, () -> {
            customLocationResource.getCustomLocationByName(standardName);
        });
        
        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        assertEquals("Standard Name required", exception.getMessage());
    }

    @Test
    @DisplayName("getCustomLocationByName - with empty name - should throw WebApplicationException")
    void getCustomLocationByName_withEmptyName_shouldThrowWebApplicationException() {
        // Given
        String standardName = "";

        // When & Then
        WebApplicationException exception = assertThrows(WebApplicationException.class, () -> {
            customLocationResource.getCustomLocationByName(standardName);
        });
        
        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        assertEquals("Standard Name required", exception.getMessage());
    }

    @Test
    @DisplayName("getCustomLocationByName - with no matches - should return empty list")
    void getCustomLocationByName_withNoMatches_shouldReturnEmptyList() {
        // Given
        String standardName = "NonExistent";
        when(customLocationService.getCustomLocationsByName(standardName)).thenReturn(Collections.emptyList());

        // When
        List<CustomLocation> result = customLocationResource.getCustomLocationByName(standardName);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("getCustomLocationByName - with multiple matches - should return all")
    void getCustomLocationByName_withMultipleMatches_shouldReturnAll() {
        // Given
        String standardName = "Test";
        
        CustomLocation location2 = new CustomLocation();
        location2.setId(2);
        location2.setStandardName("Test Location 2");
        
        List<CustomLocation> expectedLocations = Arrays.asList(testLocation, location2);
        when(customLocationService.getCustomLocationsByName(standardName)).thenReturn(expectedLocations);

        // When
        List<CustomLocation> result = customLocationResource.getCustomLocationByName(standardName);

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
    }

    @Test
    @DisplayName("getCustomLocationByName - with IllegalArgumentException - should throw WebApplicationException with BAD_REQUEST")
    void getCustomLocationByName_withIllegalArgumentException_shouldThrowWebApplicationException() {
        // Given
        String standardName = "Test";
        String errorMessage = "Invalid search criteria";
        when(customLocationService.getCustomLocationsByName(standardName)).thenThrow(new IllegalArgumentException(errorMessage));

        // When & Then
        WebApplicationException exception = assertThrows(WebApplicationException.class, () -> {
            customLocationResource.getCustomLocationByName(standardName);
        });
        
        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        assertEquals(errorMessage, exception.getMessage());
    }

    @Test
    @DisplayName("getCustomLocationByName - with service throwing IllegalArgumentException - should wrap exception")
    void getCustomLocationByName_withServiceException_shouldWrapException() {
        // Given
        String standardName = "Test";
        when(customLocationService.getCustomLocationsByName(standardName)).thenThrow(new IllegalArgumentException("Service error"));

        // When & Then
        WebApplicationException exception = assertThrows(WebApplicationException.class, () -> {
            customLocationResource.getCustomLocationByName(standardName);
        });
        
        assertEquals("Service error", exception.getMessage());
    }

    @Test
    @DisplayName("getCustomLocationByName - with whitespace name - should call service")
    void getCustomLocationByName_withWhitespaceName_shouldCallService() {
        // Given
        String standardName = "   ";
        when(customLocationService.getCustomLocationsByName(standardName)).thenReturn(Collections.emptyList());

        // When
        List<CustomLocation> result = customLocationResource.getCustomLocationByName(standardName);

        // Then
        assertNotNull(result);
        verify(customLocationService, times(1)).getCustomLocationsByName(standardName);
    }

    @Test
    @DisplayName("getCustomLocationByName - with special characters - should call service")
    void getCustomLocationByName_withSpecialCharacters_shouldCallService() {
        // Given
        String standardName = "Test@Location#123";
        when(customLocationService.getCustomLocationsByName(standardName)).thenReturn(Collections.emptyList());

        // When
        List<CustomLocation> result = customLocationResource.getCustomLocationByName(standardName);

        // Then
        assertNotNull(result);
        verify(customLocationService, times(1)).getCustomLocationsByName(standardName);
    }

    @Test
    @DisplayName("getCustomLocationByName - with very long name - should call service")
    void getCustomLocationByName_withVeryLongName_shouldCallService() {
        // Given
        String standardName = "This is a very long location name that might test the boundaries of the system";
        when(customLocationService.getCustomLocationsByName(standardName)).thenReturn(Collections.emptyList());

        // When
        List<CustomLocation> result = customLocationResource.getCustomLocationByName(standardName);

        // Then
        assertNotNull(result);
        verify(customLocationService, times(1)).getCustomLocationsByName(standardName);
    }

    @Test
    @DisplayName("getCustomLocationByName - with single character name - should call service")
    void getCustomLocationByName_withSingleCharacterName_shouldCallService() {
        // Given
        String standardName = "T";
        when(customLocationService.getCustomLocationsByName(standardName)).thenReturn(Collections.emptyList());

        // When
        List<CustomLocation> result = customLocationResource.getCustomLocationByName(standardName);

        // Then
        assertNotNull(result);
        verify(customLocationService, times(1)).getCustomLocationsByName(standardName);
    }

    @Test
    @DisplayName("getCustomLocationByName - with case sensitive name - should pass to service as-is")
    void getCustomLocationByName_withCaseSensitiveName_shouldPassToServiceAsIs() {
        // Given
        String standardName = "TeSt LoCaTiOn";
        when(customLocationService.getCustomLocationsByName(standardName)).thenReturn(Collections.emptyList());

        // When
        List<CustomLocation> result = customLocationResource.getCustomLocationByName(standardName);

        // Then
        assertNotNull(result);
        verify(customLocationService, times(1)).getCustomLocationsByName(standardName);
    }
}

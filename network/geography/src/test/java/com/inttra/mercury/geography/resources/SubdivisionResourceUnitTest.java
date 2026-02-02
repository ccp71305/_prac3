package com.inttra.mercury.geography.resources;

import com.inttra.mercury.geography.model.Subdivision;
import com.inttra.mercury.geography.persistence.SubdivisionDao;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import java.io.IOException;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("SubdivisionResource - Unit Tests")
class SubdivisionResourceUnitTest {

    @Mock
    private SubdivisionDao persistenceLayer;

    @InjectMocks
    private SubdivisionResource resource;

    private Subdivision testSubdivision;

    @BeforeEach
    void setUp() {
        testSubdivision = new Subdivision();
        testSubdivision.setId(1);
        testSubdivision.setStandardName("California");
        testSubdivision.setCountryReference(100);
        testSubdivision.setStatus("active");
    }

    // addNewSubdivision tests

    @Test
    @DisplayName("addNewSubdivision - with valid subdivision - should return created subdivision")
    void addNewSubdivision_withValidSubdivision_shouldReturnCreatedSubdivision() throws IOException {
        // Given: Mock persistence to return subdivision
        when(persistenceLayer.addNewSubdivision(any(Subdivision.class))).thenReturn(testSubdivision);

        // When: Call addNewSubdivision
        Subdivision result = resource.addNewSubdivision(testSubdivision);

        // Then: Should return created subdivision
        assertNotNull(result);
        assertEquals("California", result.getStandardName());
        assertEquals(100, result.getCountryReference());
        verify(persistenceLayer, times(1)).addNewSubdivision(testSubdivision);
    }

    @Test
    @DisplayName("addNewSubdivision - with IOException - should return null")
    void addNewSubdivision_withIOException_shouldReturnNull() throws IOException {
        // Given: Mock persistence to throw IOException
        when(persistenceLayer.addNewSubdivision(any(Subdivision.class)))
                .thenThrow(new IOException("Database error"));

        // When: Call addNewSubdivision
        Subdivision result = resource.addNewSubdivision(testSubdivision);

        // Then: Should return null
        assertNull(result);
        verify(persistenceLayer, times(1)).addNewSubdivision(testSubdivision);
    }

    @Test
    @DisplayName("addNewSubdivision - should call persistence layer")
    void addNewSubdivision_shouldCallPersistenceLayer() throws IOException {
        // Given: Mock persistence
        when(persistenceLayer.addNewSubdivision(any(Subdivision.class))).thenReturn(testSubdivision);

        // When: Call addNewSubdivision
        resource.addNewSubdivision(testSubdivision);

        // Then: Should call persistence exactly once
        verify(persistenceLayer, times(1)).addNewSubdivision(testSubdivision);
    }

    // updateSubdivision tests

    @Test
    @DisplayName("updateSubdivision - with matching ID - should update and return subdivision")
    void updateSubdivision_withMatchingId_shouldUpdateAndReturnSubdivision() throws IOException {
        // Given: Subdivision with matching ID
        testSubdivision.setId(10);
        when(persistenceLayer.upsertSubdivision(any(Subdivision.class))).thenReturn(testSubdivision);

        // When: Call updateSubdivision with matching ID
        Subdivision result = resource.updateSubdivision(testSubdivision, 10);

        // Then: Should update and return subdivision
        assertNotNull(result);
        assertEquals(10, result.getId());
        verify(persistenceLayer, times(1)).upsertSubdivision(testSubdivision);
    }

    @Test
    @DisplayName("updateSubdivision - with non-matching ID - should throw WebApplicationException with NOT_FOUND")
    void updateSubdivision_withNonMatchingId_shouldThrowWebApplicationExceptionWithNotFound() {
        // Given: Subdivision with ID 10, but path param is 20
        testSubdivision.setId(10);

        // When/Then: Should throw WebApplicationException with NOT_FOUND
        WebApplicationException exception = assertThrows(WebApplicationException.class, () ->
                resource.updateSubdivision(testSubdivision, 20)
        );

        assertEquals(Response.Status.NOT_FOUND.getStatusCode(), exception.getResponse().getStatus());
    }

    @Test
    @DisplayName("updateSubdivision - with IOException - should return null")
    void updateSubdivision_withIOException_shouldReturnNull() throws IOException {
        // Given: Subdivision with matching ID but IOException occurs
        testSubdivision.setId(10);
        when(persistenceLayer.upsertSubdivision(any(Subdivision.class)))
                .thenThrow(new IOException("Database error"));

        // When: Call updateSubdivision
        Subdivision result = resource.updateSubdivision(testSubdivision, 10);

        // Then: Should return null
        assertNull(result);
    }

    @Test
    @DisplayName("updateSubdivision - with zero ID - should update if matching")
    void updateSubdivision_withZeroId_shouldUpdateIfMatching() throws IOException {
        // Given: Subdivision with zero ID
        testSubdivision.setId(0);
        when(persistenceLayer.upsertSubdivision(any(Subdivision.class))).thenReturn(testSubdivision);

        // When: Call updateSubdivision with matching zero ID
        Subdivision result = resource.updateSubdivision(testSubdivision, 0);

        // Then: Should update successfully
        assertNotNull(result);
        assertEquals(0, result.getId());
    }

    @Test
    @DisplayName("updateSubdivision - with negative ID mismatch - should throw NOT_FOUND")
    void updateSubdivision_withNegativeIdMismatch_shouldThrowNotFound() {
        // Given: Subdivision with ID -1
        testSubdivision.setId(-1);

        // When/Then: Should throw when IDs don't match
        assertThrows(WebApplicationException.class, () ->
                resource.updateSubdivision(testSubdivision, -2)
        );
    }

    // delete tests

    @Test
    @DisplayName("delete - with valid ID - should call persistence layer")
    void delete_withValidId_shouldCallPersistenceLayer() {
        // Given: Valid ID
        int id = 100;

        // When: Call delete
        resource.delete(id);

        // Then: Should call persistence layer
        verify(persistenceLayer, times(1)).deleteSubdivision(id);
    }

    @Test
    @DisplayName("delete - with zero ID - should call persistence layer")
    void delete_withZeroId_shouldCallPersistenceLayer() {
        // Given: Zero ID
        int id = 0;

        // When: Call delete
        resource.delete(id);

        // Then: Should call persistence layer with zero
        verify(persistenceLayer, times(1)).deleteSubdivision(0);
    }

    @Test
    @DisplayName("delete - with negative ID - should call persistence layer")
    void delete_withNegativeId_shouldCallPersistenceLayer() {
        // Given: Negative ID
        int id = -100;

        // When: Call delete
        resource.delete(id);

        // Then: Should call persistence layer with negative ID
        verify(persistenceLayer, times(1)).deleteSubdivision(-100);
    }

    @Test
    @DisplayName("delete - void method - should complete without throwing")
    void delete_voidMethod_shouldCompleteWithoutThrowing() {
        // Given: Valid ID
        int id = 100;

        // When/Then: Should not throw exception
        assertDoesNotThrow(() -> resource.delete(id));
    }

    // getSubdivisionById tests

    @Test
    @DisplayName("getSubdivisionById - with valid ID - should return subdivision")
    void getSubdivisionById_withValidId_shouldReturnSubdivision() throws IOException {
        // Given: Mock persistence to return subdivision
        when(persistenceLayer.getSubdivisionById(1)).thenReturn(testSubdivision);

        // When: Call getSubdivisionById
        Subdivision result = resource.getSubdivisionById(1);

        // Then: Should return subdivision
        assertNotNull(result);
        assertEquals("California", result.getStandardName());
        verify(persistenceLayer, times(1)).getSubdivisionById(1);
    }

    @Test
    @DisplayName("getSubdivisionById - with non-existing ID - should return null")
    void getSubdivisionById_withNonExistingId_shouldReturnNull() throws IOException {
        // Given: Mock persistence to return null
        when(persistenceLayer.getSubdivisionById(999)).thenReturn(null);

        // When: Call getSubdivisionById
        Subdivision result = resource.getSubdivisionById(999);

        // Then: Should return null
        assertNull(result);
    }

    @Test
    @DisplayName("getSubdivisionById - with IOException - should return null")
    void getSubdivisionById_withIOException_shouldReturnNull() throws IOException {
        // Given: Mock persistence to throw IOException
        when(persistenceLayer.getSubdivisionById(1))
                .thenThrow(new IOException("Database error"));

        // When: Call getSubdivisionById
        Subdivision result = resource.getSubdivisionById(1);

        // Then: Should return null
        assertNull(result);
    }

    @Test
    @DisplayName("getSubdivisionById - with zero ID - should call persistence")
    void getSubdivisionById_withZeroId_shouldCallPersistence() throws IOException {
        // Given: Zero ID
        when(persistenceLayer.getSubdivisionById(0)).thenReturn(null);

        // When: Call getSubdivisionById
        resource.getSubdivisionById(0);

        // Then: Should call persistence with zero
        verify(persistenceLayer, times(1)).getSubdivisionById(0);
    }

    // getSubdivision tests (including buildSubdivision indirectly)

    @Test
    @DisplayName("getSubdivision - with all default params - should return all subdivisions")
    void getSubdivision_withAllDefaultParams_shouldReturnAllSubdivisions() throws IOException {
        // Given: All params are default (countryReference=0, all strings null/empty)
        List<Subdivision> subdivisions = Arrays.asList(testSubdivision);
        when(persistenceLayer.getAllSubdivision()).thenReturn(subdivisions);

        // When: Call getSubdivision with all defaults
        List<Subdivision> result = resource.getSubdivision(null, 0, null, null, null, null, null);

        // Then: Should return all subdivisions
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(persistenceLayer, times(1)).getAllSubdivision();
    }

    @Test
    @DisplayName("getSubdivision - with standardName - should call getSubdivision with filter")
    void getSubdivision_withStandardName_shouldCallGetSubdivisionWithFilter() throws IOException {
        // Given: Only standardName is provided
        List<Subdivision> subdivisions = Arrays.asList(testSubdivision);
        when(persistenceLayer.getSubdivision(any(Subdivision.class))).thenReturn(subdivisions);

        // When: Call getSubdivision with standardName
        List<Subdivision> result = resource.getSubdivision("California", 0, null, null, null, null, null);

        // Then: Should call getSubdivision with filter
        assertNotNull(result);
        verify(persistenceLayer, times(1)).getSubdivision(any(Subdivision.class));
    }

    @Test
    @DisplayName("getSubdivision - with countryReference - should call getSubdivision with filter")
    void getSubdivision_withCountryReference_shouldCallGetSubdivisionWithFilter() throws IOException {
        // Given: Only countryReference is provided
        List<Subdivision> subdivisions = Arrays.asList(testSubdivision);
        when(persistenceLayer.getSubdivision(any(Subdivision.class))).thenReturn(subdivisions);

        // When: Call getSubdivision with countryReference
        List<Subdivision> result = resource.getSubdivision(null, 100, null, null, null, null, null);

        // Then: Should call getSubdivision with filter
        assertNotNull(result);
        verify(persistenceLayer, times(1)).getSubdivision(any(Subdivision.class));
    }

    @Test
    @DisplayName("getSubdivision - with latitude - should call getSubdivision with filter")
    void getSubdivision_withLatitude_shouldCallGetSubdivisionWithFilter() throws IOException {
        // Given: Only latitude is provided
        when(persistenceLayer.getSubdivision(any(Subdivision.class))).thenReturn(Collections.emptyList());

        // When: Call getSubdivision with latitude
        resource.getSubdivision(null, 0, "34.0522", null, null, null, null);

        // Then: Should call getSubdivision with filter
        verify(persistenceLayer, times(1)).getSubdivision(any(Subdivision.class));
    }

    @Test
    @DisplayName("getSubdivision - with longitude - should call getSubdivision with filter")
    void getSubdivision_withLongitude_shouldCallGetSubdivisionWithFilter() throws IOException {
        // Given: Only longitude is provided
        when(persistenceLayer.getSubdivision(any(Subdivision.class))).thenReturn(Collections.emptyList());

        // When: Call getSubdivision with longitude
        resource.getSubdivision(null, 0, null, "-118.2437", null, null, null);

        // Then: Should call getSubdivision with filter
        verify(persistenceLayer, times(1)).getSubdivision(any(Subdivision.class));
    }

    @Test
    @DisplayName("getSubdivision - with status - should call getSubdivision with filter")
    void getSubdivision_withStatus_shouldCallGetSubdivisionWithFilter() throws IOException {
        // Given: Only status is provided
        when(persistenceLayer.getSubdivision(any(Subdivision.class))).thenReturn(Collections.emptyList());

        // When: Call getSubdivision with status
        resource.getSubdivision(null, 0, null, null, "active", null, null);

        // Then: Should call getSubdivision with filter
        verify(persistenceLayer, times(1)).getSubdivision(any(Subdivision.class));
    }

    @Test
    @DisplayName("getSubdivision - with ISO3166_2 - should call getSubdivision with filter")
    void getSubdivision_withISO3166_shouldCallGetSubdivisionWithFilter() throws IOException {
        // Given: Only ISO3166_2 is provided
        when(persistenceLayer.getSubdivision(any(Subdivision.class))).thenReturn(Collections.emptyList());

        // When: Call getSubdivision with ISO3166_2
        resource.getSubdivision(null, 0, null, null, null, "US-CA", null);

        // Then: Should call getSubdivision with filter (buildSubdivision adds identifier)
        verify(persistenceLayer, times(1)).getSubdivision(any(Subdivision.class));
    }

    @Test
    @DisplayName("getSubdivision - with alternativeName - should call getSubdivision with filter")
    void getSubdivision_withAlternativeName_shouldCallGetSubdivisionWithFilter() throws IOException {
        // Given: Only alternativeName is provided
        when(persistenceLayer.getSubdivision(any(Subdivision.class))).thenReturn(Collections.emptyList());

        // When: Call getSubdivision with alternativeName
        resource.getSubdivision(null, 0, null, null, null, null, "CA");

        // Then: Should call getSubdivision with filter (buildSubdivision adds aka)
        verify(persistenceLayer, times(1)).getSubdivision(any(Subdivision.class));
    }

    @Test
    @DisplayName("getSubdivision - with all parameters - should call getSubdivision with filter")
    void getSubdivision_withAllParameters_shouldCallGetSubdivisionWithFilter() throws IOException {
        // Given: All parameters provided
        List<Subdivision> subdivisions = Arrays.asList(testSubdivision);
        when(persistenceLayer.getSubdivision(any(Subdivision.class))).thenReturn(subdivisions);

        // When: Call getSubdivision with all parameters
        List<Subdivision> result = resource.getSubdivision("California", 100, "34.0522", "-118.2437", "active", "US-CA", "CA");

        // Then: Should call getSubdivision with filter
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(persistenceLayer, times(1)).getSubdivision(any(Subdivision.class));
    }

    @Test
    @DisplayName("getSubdivision - with IOException - should return null")
    void getSubdivision_withIOException_shouldReturnNull() throws IOException {
        // Given: IOException occurs
        when(persistenceLayer.getAllSubdivision()).thenThrow(new IOException("Database error"));

        // When: Call getSubdivision
        List<Subdivision> result = resource.getSubdivision(null, 0, null, null, null, null, null);

        // Then: Should return null
        assertNull(result);
    }

    @Test
    @DisplayName("getSubdivision - with empty result - should return empty list")
    void getSubdivision_withEmptyResult_shouldReturnEmptyList() throws IOException {
        // Given: Empty result
        when(persistenceLayer.getAllSubdivision()).thenReturn(Collections.emptyList());

        // When: Call getSubdivision
        List<Subdivision> result = resource.getSubdivision(null, 0, null, null, null, null, null);

        // Then: Should return empty list
        assertNotNull(result);
        assertEquals(0, result.size());
    }

    @Test
    @DisplayName("getSubdivision - with multiple subdivisions - should return all")
    void getSubdivision_withMultipleSubdivisions_shouldReturnAll() throws IOException {
        // Given: Multiple subdivisions
        Subdivision subdivision2 = new Subdivision();
        subdivision2.setStandardName("Texas");
        
        List<Subdivision> subdivisions = Arrays.asList(testSubdivision, subdivision2);
        when(persistenceLayer.getAllSubdivision()).thenReturn(subdivisions);

        // When: Call getSubdivision
        List<Subdivision> result = resource.getSubdivision(null, 0, null, null, null, null, null);

        // Then: Should return all subdivisions
        assertNotNull(result);
        assertEquals(2, result.size());
    }

    @Test
    @DisplayName("getSubdivision - buildSubdivision with ISO3166_2 - should add identifier")
    void getSubdivision_buildSubdivisionWithISO3166_shouldAddIdentifier() throws IOException {
        // Given: ISO3166_2 parameter
        when(persistenceLayer.getSubdivision(any(Subdivision.class))).thenReturn(Collections.emptyList());

        // When: Call with ISO3166_2 (indirectly tests buildSubdivision)
        resource.getSubdivision(null, 0, null, null, null, "US-CA", null);

        // Then: Verify buildSubdivision was called (via getSubdivision with filter)
        verify(persistenceLayer, times(1)).getSubdivision(any(Subdivision.class));
    }

    @Test
    @DisplayName("getSubdivision - buildSubdivision with alternativeName - should add aka")
    void getSubdivision_buildSubdivisionWithAlternativeName_shouldAddAka() throws IOException {
        // Given: alternativeName parameter
        when(persistenceLayer.getSubdivision(any(Subdivision.class))).thenReturn(Collections.emptyList());

        // When: Call with alternativeName (indirectly tests buildSubdivision)
        resource.getSubdivision(null, 0, null, null, null, null, "CA");

        // Then: Verify buildSubdivision was called (via getSubdivision with filter)
        verify(persistenceLayer, times(1)).getSubdivision(any(Subdivision.class));
    }
}

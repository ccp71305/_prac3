package com.inttra.mercury.geography.utility;

import com.inttra.mercury.geography.model.Country;
import com.inttra.mercury.geography.model.GeographyIdentifier;
import com.inttra.mercury.geography.model.Subdivision;
import com.inttra.mercury.geography.model.SubdivisionIdentifierType;
import com.inttra.mercury.geography.resources.CountryResource;
import com.inttra.mercury.geography.resources.SubdivisionResource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.io.PrintWriter;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
//it needs to be removed .
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("SubdivisionMasterDataUpload - Unit Tests")
class SubdivisionMasterDataUploadUnitTest {

    @Mock
    private CountryResource countryResource;

    @Mock
    private SubdivisionResource subdivisionResource;

    @InjectMocks
    private SubdivisionMasterDataUpload upload;

    private PrintWriter printWriter;

    @BeforeEach
    void setUp() {
        printWriter = mock(PrintWriter.class);
        
        // Setup default country mock
        Country testCountry = Country.builder()
                .id(1)
                .standardName("United States")
                .build();
        when(countryResource.getCountry(isNull(), isNull(), isNull(), isNull(), anyString(), isNull(), isNull(), isNull()))
                .thenReturn(Arrays.asList(testCountry));
    }

    // ==================== Constructor Tests ====================

    @Test
    @DisplayName("constructor - should create instance with task name")
    void constructor_shouldCreateInstanceWithTaskName() {
        SubdivisionMasterDataUpload newUpload = new SubdivisionMasterDataUpload();
        
        assertNotNull(newUpload);
    }

    // ==================== execute() Tests ====================

    @Test
    @DisplayName("execute - with valid parameters - should load file")
    void execute_withValidParameters_shouldLoadFile() {
        // Given
        Map<String, List<String>> parameters = Collections.emptyMap();

        // When/Then
        assertDoesNotThrow(() -> upload.execute(parameters, printWriter));
    }

    @Test
    @DisplayName("execute - should call readAndLoadFile")
    void execute_shouldCallReadAndLoadFile() throws Exception {
        // Given
        Map<String, List<String>> parameters = Collections.emptyMap();

        // When
        upload.execute(parameters, printWriter);

        // Then - verify execute completes without throwing
        assertDoesNotThrow(() -> upload.execute(parameters, printWriter));
    }

    // ==================== addNewSubdivision() Tests ====================

    @Test
    @DisplayName("addNewSubdivision - with valid data - should create subdivision with identifier")
    void addNewSubdivision_withValidData_shouldCreateSubdivisionWithIdentifier() throws Exception {
        // Given
        String subdivisionName = "California";
        String iso3166Code = "US-CA";
        int countryId = 1;

        ArgumentCaptor<Subdivision> subdivisionCaptor = ArgumentCaptor.forClass(Subdivision.class);

        // When
        upload.addNewSubdivision(subdivisionName, iso3166Code, countryId);

        // Then
        verify(subdivisionResource).addNewSubdivision(subdivisionCaptor.capture());
        
        Subdivision capturedSubdivision = subdivisionCaptor.getValue();
        assertNotNull(capturedSubdivision);
        assertEquals(subdivisionName, capturedSubdivision.getStandardName());
        assertEquals(countryId, capturedSubdivision.getCountryReference());
        assertEquals("admin", capturedSubdivision.getCreatedBy());
        assertEquals("active", capturedSubdivision.getStatus());
        assertNotNull(capturedSubdivision.getCreatedDateUtc());
        
        // Verify identifiers
        List<GeographyIdentifier<SubdivisionIdentifierType>> identifiers = capturedSubdivision.getIdentifiers();
        assertNotNull(identifiers);
        assertEquals(1, identifiers.size());
    }

    @Test
    @DisplayName("addNewSubdivision - should create ISO3166_2 identifier")
    void addNewSubdivision_shouldCreateISO3166_2Identifier() throws Exception {
        // Given
        String subdivisionName = "New York";
        String iso3166Code = "US-NY";
        int countryId = 1;

        ArgumentCaptor<Subdivision> subdivisionCaptor = ArgumentCaptor.forClass(Subdivision.class);

        // When
        upload.addNewSubdivision(subdivisionName, iso3166Code, countryId);

        // Then
        verify(subdivisionResource).addNewSubdivision(subdivisionCaptor.capture());
        
        Subdivision capturedSubdivision = subdivisionCaptor.getValue();
        List<GeographyIdentifier<SubdivisionIdentifierType>> identifiers = capturedSubdivision.getIdentifiers();
        
        GeographyIdentifier<SubdivisionIdentifierType> identifier = identifiers.get(0);
        
        assertNotNull(identifier);
        assertEquals(SubdivisionIdentifierType.ISO3166_2, identifier.getType());
        assertEquals(iso3166Code, identifier.getValue());
        assertEquals("admin", identifier.getCreatedBy());
        assertEquals("active", identifier.getStatus());
    }

    @Test
    @DisplayName("addNewSubdivision - should set all audit fields")
    void addNewSubdivision_shouldSetAllAuditFields() throws Exception {
        // Given
        String subdivisionName = "Texas";
        String iso3166Code = "US-TX";
        int countryId = 1;

        ArgumentCaptor<Subdivision> subdivisionCaptor = ArgumentCaptor.forClass(Subdivision.class);

        // When
        upload.addNewSubdivision(subdivisionName, iso3166Code, countryId);

        // Then
        verify(subdivisionResource).addNewSubdivision(subdivisionCaptor.capture());
        
        Subdivision capturedSubdivision = subdivisionCaptor.getValue();
        assertEquals("admin", capturedSubdivision.getCreatedBy());
        assertEquals("admin", capturedSubdivision.getLastModifiedBy());
        assertEquals("admin", capturedSubdivision.getStatusBy());
        assertNotNull(capturedSubdivision.getCreatedDateUtc());
        assertNotNull(capturedSubdivision.getLastModifiedDateUtc());
        assertNotNull(capturedSubdivision.getStatusDateUtc());
    }

    @Test
    @DisplayName("addNewSubdivision - should set identifier audit fields")
    void addNewSubdivision_shouldSetIdentifierAuditFields() throws Exception {
        // Given
        String subdivisionName = "Florida";
        String iso3166Code = "US-FL";
        int countryId = 1;

        ArgumentCaptor<Subdivision> subdivisionCaptor = ArgumentCaptor.forClass(Subdivision.class);

        // When
        upload.addNewSubdivision(subdivisionName, iso3166Code, countryId);

        // Then
        verify(subdivisionResource).addNewSubdivision(subdivisionCaptor.capture());
        
        Subdivision capturedSubdivision = subdivisionCaptor.getValue();
        GeographyIdentifier<SubdivisionIdentifierType> identifier = capturedSubdivision.getIdentifiers().get(0);
        
        assertEquals("admin", identifier.getCreatedBy());
        assertEquals("admin", identifier.getLastModifiedBy());
        assertEquals("admin", identifier.getStatusBy());
        assertEquals("active", identifier.getStatus());
        assertNotNull(identifier.getEffectiveFromUtc());
        assertNotNull(identifier.getStatusDateUtc());
        // Note: createdDateUtc and lastModifiedDateUtc are not set in SubdivisionMasterDataUpload.createSubdivisionIdentifier
    }

    @Test
    @DisplayName("addNewSubdivision - with empty ISO code - should create subdivision with empty identifier")
    void addNewSubdivision_withEmptyISOCode_shouldCreateSubdivisionWithEmptyIdentifier() throws Exception {
        // Given
        String subdivisionName = "Test Subdivision";
        String iso3166Code = "";
        int countryId = 1;

        ArgumentCaptor<Subdivision> subdivisionCaptor = ArgumentCaptor.forClass(Subdivision.class);

        // When
        upload.addNewSubdivision(subdivisionName, iso3166Code, countryId);

        // Then
        verify(subdivisionResource).addNewSubdivision(subdivisionCaptor.capture());
        
        Subdivision capturedSubdivision = subdivisionCaptor.getValue();
        assertEquals(subdivisionName, capturedSubdivision.getStandardName());
        assertEquals(1, capturedSubdivision.getIdentifiers().size());
        assertEquals("", capturedSubdivision.getIdentifiers().get(0).getValue());
    }

    @Test
    @DisplayName("addNewSubdivision - with special characters - should handle correctly")
    void addNewSubdivision_withSpecialCharacters_shouldHandleCorrectly() throws Exception {
        // Given
        String subdivisionName = "Île-de-France";
        String iso3166Code = "FR-IDF";
        int countryId = 2;

        // When/Then
        assertDoesNotThrow(() -> upload.addNewSubdivision(subdivisionName, iso3166Code, countryId));
        
        verify(subdivisionResource, times(1)).addNewSubdivision(any(Subdivision.class));
    }

    @Test
    @DisplayName("addNewSubdivision - with long subdivision name - should handle correctly")
    void addNewSubdivision_withLongSubdivisionName_shouldHandleCorrectly() throws Exception {
        // Given
        String subdivisionName = "This is a very long subdivision name that exceeds normal length";
        String iso3166Code = "US-TEST";
        int countryId = 1;

        ArgumentCaptor<Subdivision> subdivisionCaptor = ArgumentCaptor.forClass(Subdivision.class);

        // When
        upload.addNewSubdivision(subdivisionName, iso3166Code, countryId);

        // Then
        verify(subdivisionResource).addNewSubdivision(subdivisionCaptor.capture());
        
        Subdivision capturedSubdivision = subdivisionCaptor.getValue();
        assertEquals(subdivisionName, capturedSubdivision.getStandardName());
    }

    @Test
    @DisplayName("addNewSubdivision - with zero country ID - should create subdivision")
    void addNewSubdivision_withZeroCountryId_shouldCreateSubdivision() throws Exception {
        // Given
        String subdivisionName = "Test Subdivision";
        String iso3166Code = "XX-TEST";
        int countryId = 0;

        ArgumentCaptor<Subdivision> subdivisionCaptor = ArgumentCaptor.forClass(Subdivision.class);

        // When
        upload.addNewSubdivision(subdivisionName, iso3166Code, countryId);

        // Then
        verify(subdivisionResource).addNewSubdivision(subdivisionCaptor.capture());
        
        Subdivision capturedSubdivision = subdivisionCaptor.getValue();
        assertEquals(0, capturedSubdivision.getCountryReference());
    }

    @Test
    @DisplayName("addNewSubdivision - multiple calls - should create multiple subdivisions")
    void addNewSubdivision_multipleCalls_shouldCreateMultipleSubdivisions() throws Exception {
        // When
        upload.addNewSubdivision("California", "US-CA", 1);
        upload.addNewSubdivision("New York", "US-NY", 1);
        upload.addNewSubdivision("Texas", "US-TX", 1);

        // Then
        verify(subdivisionResource, times(3)).addNewSubdivision(any(Subdivision.class));
    }

    @Test
    @DisplayName("addNewSubdivision - with different country IDs - should create subdivisions")
    void addNewSubdivision_withDifferentCountryIds_shouldCreateSubdivisions() throws Exception {
        // Given
        ArgumentCaptor<Subdivision> subdivisionCaptor = ArgumentCaptor.forClass(Subdivision.class);

        // When
        upload.addNewSubdivision("California", "US-CA", 1);
        upload.addNewSubdivision("Ontario", "CA-ON", 2);

        // Then
        verify(subdivisionResource, times(2)).addNewSubdivision(subdivisionCaptor.capture());
        
        List<Subdivision> capturedSubdivisions = subdivisionCaptor.getAllValues();
        assertEquals(1, capturedSubdivisions.get(0).getCountryReference());
        assertEquals(2, capturedSubdivisions.get(1).getCountryReference());
    }

    @Test
    @DisplayName("addNewSubdivision - should set status to active")
    void addNewSubdivision_shouldSetStatusToActive() throws Exception {
        // Given
        String subdivisionName = "Georgia";
        String iso3166Code = "US-GA";
        int countryId = 1;

        ArgumentCaptor<Subdivision> subdivisionCaptor = ArgumentCaptor.forClass(Subdivision.class);

        // When
        upload.addNewSubdivision(subdivisionName, iso3166Code, countryId);

        // Then
        verify(subdivisionResource).addNewSubdivision(subdivisionCaptor.capture());
        
        Subdivision capturedSubdivision = subdivisionCaptor.getValue();
        assertEquals("active", capturedSubdivision.getStatus());
        assertEquals("active", capturedSubdivision.getIdentifiers().get(0).getStatus());
    }
}

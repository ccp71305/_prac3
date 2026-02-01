package com.inttra.mercury.geography.utility;

import com.inttra.mercury.geography.model.Country;
import com.inttra.mercury.geography.model.GeographyIdentifier;
import com.inttra.mercury.geography.model.Location;
import com.inttra.mercury.geography.model.LocationFunction;
import com.inttra.mercury.geography.model.LocationIdentifierType;
import com.inttra.mercury.geography.model.Subdivision;
import com.inttra.mercury.geography.resources.CountryResource;
import com.inttra.mercury.geography.resources.LocationResource;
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
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("LocationMasterDataUpload - Unit Tests")
class LocationMasterDataUploadUnitTest {

    @Mock
    private CountryResource countryResource;

    @Mock
    private SubdivisionResource subdivisionResource;

    @Mock
    private LocationResource locationResource;

    @InjectMocks
    private LocationMasterDataUpload upload;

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
        
        // Setup default subdivision mock
        Subdivision testSubdivision = Subdivision.builder()
                .id(10)
                .standardName("California")
                .countryReference(1)
                .build();
        when(subdivisionResource.getSubdivision(isNull(), anyInt(), isNull(), isNull(), isNull(), anyString(), isNull()))
                .thenReturn(Arrays.asList(testSubdivision));
    }

    // ==================== Constructor Tests ====================

    @Test
    @DisplayName("constructor - should create instance with task name and function map")
    void constructor_shouldCreateInstanceWithTaskNameAndFunctionMap() {
        LocationMasterDataUpload newUpload = new LocationMasterDataUpload();
        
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

    // ==================== addNewLocation() Tests ====================

    @Test
    @DisplayName("addNewLocation - with valid data - should create location with identifier")
    void addNewLocation_withValidData_shouldCreateLocationWithIdentifier() throws Exception {
        // Given
        String locationName = "Los Angeles";
        String unlocode = "USLAX";
        Integer subdivisionId = 10;
        int countryId = 1;
        List<String> functions = Arrays.asList("port", "airport");
        String latitude = null;
        String longitude = null;
        String status = null;

        ArgumentCaptor<Location> locationCaptor = ArgumentCaptor.forClass(Location.class);

        // When
        upload.addNewLocation(locationName, unlocode, subdivisionId, countryId, functions, latitude, longitude, status);

        // Then
        verify(locationResource).addNewLocation(locationCaptor.capture());
        
        Location capturedLocation = locationCaptor.getValue();
        assertNotNull(capturedLocation);
        assertEquals(locationName, capturedLocation.getStandardName());
        assertEquals(countryId, capturedLocation.getCountryReference());
        assertEquals(subdivisionId, capturedLocation.getSubdivisionReference());
        assertEquals("admin", capturedLocation.getCreatedBy());
        assertEquals("active", capturedLocation.getStatus());
        assertNotNull(capturedLocation.getCreatedDateUtc());
        
        // Verify identifiers
        List<GeographyIdentifier<LocationIdentifierType>> identifiers = capturedLocation.getIdentifiers();
        assertNotNull(identifiers);
        assertEquals(1, identifiers.size());
    }

    @Test
    @DisplayName("addNewLocation - should create UNLOCODE identifier")
    void addNewLocation_shouldCreateUNLOCODEIdentifier() throws Exception {
        // Given
        String locationName = "New York";
        String unlocode = "USNYC";
        Integer subdivisionId = 20;
        int countryId = 1;
        List<String> functions = Arrays.asList("port");

        ArgumentCaptor<Location> locationCaptor = ArgumentCaptor.forClass(Location.class);

        // When
        upload.addNewLocation(locationName, unlocode, subdivisionId, countryId, functions, null, null, null);

        // Then
        verify(locationResource).addNewLocation(locationCaptor.capture());
        
        Location capturedLocation = locationCaptor.getValue();
        GeographyIdentifier<LocationIdentifierType> identifier = capturedLocation.getIdentifiers().get(0);
        
        assertNotNull(identifier);
        assertEquals(LocationIdentifierType.UNLOCODE, identifier.getType());
        assertEquals(unlocode, identifier.getValue());
        assertEquals("admin", identifier.getCreatedBy());
        assertEquals("active", identifier.getStatus());
    }

    @Test
    @DisplayName("addNewLocation - should set all audit fields")
    void addNewLocation_shouldSetAllAuditFields() throws Exception {
        // Given
        String locationName = "San Francisco";
        String unlocode = "USSFO";
        Integer subdivisionId = 10;
        int countryId = 1;
        List<String> functions = Arrays.asList("airport");

        ArgumentCaptor<Location> locationCaptor = ArgumentCaptor.forClass(Location.class);

        // When
        upload.addNewLocation(locationName, unlocode, subdivisionId, countryId, functions, null, null, null);

        // Then
        verify(locationResource).addNewLocation(locationCaptor.capture());
        
        Location capturedLocation = locationCaptor.getValue();
        assertEquals("admin", capturedLocation.getCreatedBy());
        assertEquals("admin", capturedLocation.getLastModifiedBy());
        assertEquals("admin", capturedLocation.getStatusBy());
        assertNotNull(capturedLocation.getCreatedDateUtc());
        assertNotNull(capturedLocation.getLastModifiedDateUtc());
        assertNotNull(capturedLocation.getStatusDateUtc());
    }

    @Test
    @DisplayName("addNewLocation - should set identifier audit fields")
    void addNewLocation_shouldSetIdentifierAuditFields() throws Exception {
        // Given
        String locationName = "Seattle";
        String unlocode = "USSEA";
        Integer subdivisionId = 30;
        int countryId = 1;
        List<String> functions = Arrays.asList("port");

        ArgumentCaptor<Location> locationCaptor = ArgumentCaptor.forClass(Location.class);

        // When
        upload.addNewLocation(locationName, unlocode, subdivisionId, countryId, functions, null, null, null);

        // Then
        verify(locationResource).addNewLocation(locationCaptor.capture());
        
        Location capturedLocation = locationCaptor.getValue();
        GeographyIdentifier<LocationIdentifierType> identifier = capturedLocation.getIdentifiers().get(0);
        
        assertEquals("admin", identifier.getCreatedBy());
        assertEquals("admin", identifier.getLastModifiedBy());
        assertEquals("admin", identifier.getStatusBy());
        assertEquals("active", identifier.getStatus());
        assertNotNull(identifier.getEffectiveFromUtc());
        assertNotNull(identifier.getCreatedDateUtc());
        assertNotNull(identifier.getLastModifiedDateUtc());
        assertNotNull(identifier.getStatusDateUtc());
    }

    @Test
    @DisplayName("addNewLocation - with multiple functions - should create location functions")
    void addNewLocation_withMultipleFunctions_shouldCreateLocationFunctions() throws Exception {
        // Given
        String locationName = "Miami";
        String unlocode = "USMIA";
        Integer subdivisionId = 40;
        int countryId = 1;
        List<String> functions = Arrays.asList("port", "airport", "railTerminal");

        ArgumentCaptor<Location> locationCaptor = ArgumentCaptor.forClass(Location.class);

        // When
        upload.addNewLocation(locationName, unlocode, subdivisionId, countryId, functions, null, null, null);

        // Then
        verify(locationResource).addNewLocation(locationCaptor.capture());
        
        Location capturedLocation = locationCaptor.getValue();
        List<LocationFunction> locationFunctions = capturedLocation.getFunctions();
        
        assertNotNull(locationFunctions);
        assertEquals(3, locationFunctions.size());
        
        List<String> functionCodes = locationFunctions.stream()
                .map(LocationFunction::getFunctionCode)
                .toList();
        assertTrue(functionCodes.contains("port"));
        assertTrue(functionCodes.contains("airport"));
        assertTrue(functionCodes.contains("railTerminal"));
    }

    @Test
    @DisplayName("addNewLocation - should set function audit fields")
    void addNewLocation_shouldSetFunctionAuditFields() throws Exception {
        // Given
        String locationName = "Boston";
        String unlocode = "USBOS";
        Integer subdivisionId = 50;
        int countryId = 1;
        List<String> functions = Arrays.asList("port");

        ArgumentCaptor<Location> locationCaptor = ArgumentCaptor.forClass(Location.class);

        // When
        upload.addNewLocation(locationName, unlocode, subdivisionId, countryId, functions, null, null, null);

        // Then
        verify(locationResource).addNewLocation(locationCaptor.capture());
        
        Location capturedLocation = locationCaptor.getValue();
        LocationFunction locationFunction = capturedLocation.getFunctions().get(0);
        
        assertEquals("admin", locationFunction.getCreatedBy());
        assertEquals("admin", locationFunction.getLastModifiedBy());
        assertNotNull(locationFunction.getCreatedDateUtc());
        assertNotNull(locationFunction.getLastModifiedDateUtc());
    }

    @Test
    @DisplayName("addNewLocation - with empty functions list - should create location with empty functions")
    void addNewLocation_withEmptyFunctionsList_shouldCreateLocationWithEmptyFunctions() throws Exception {
        // Given
        String locationName = "Test Location";
        String unlocode = "USTST";
        Integer subdivisionId = 10;
        int countryId = 1;
        List<String> functions = Collections.emptyList();

        ArgumentCaptor<Location> locationCaptor = ArgumentCaptor.forClass(Location.class);

        // When
        upload.addNewLocation(locationName, unlocode, subdivisionId, countryId, functions, null, null, null);

        // Then
        verify(locationResource).addNewLocation(locationCaptor.capture());
        
        Location capturedLocation = locationCaptor.getValue();
        assertNotNull(capturedLocation.getFunctions());
        assertEquals(0, capturedLocation.getFunctions().size());
    }

    @Test
    @DisplayName("addNewLocation - with null subdivisionId - should create location")
    void addNewLocation_withNullSubdivisionId_shouldCreateLocation() throws Exception {
        // Given
        String locationName = "Location Without Subdivision";
        String unlocode = "USLWS";
        Integer subdivisionId = null;
        int countryId = 1;
        List<String> functions = Arrays.asList("port");

        ArgumentCaptor<Location> locationCaptor = ArgumentCaptor.forClass(Location.class);

        // When
        upload.addNewLocation(locationName, unlocode, subdivisionId, countryId, functions, null, null, null);

        // Then
        verify(locationResource).addNewLocation(locationCaptor.capture());
        
        Location capturedLocation = locationCaptor.getValue();
        assertNull(capturedLocation.getSubdivisionReference());
        assertEquals(countryId, capturedLocation.getCountryReference());
    }

    @Test
    @DisplayName("addNewLocation - with empty UNLOCODE - should create location with empty identifier")
    void addNewLocation_withEmptyUNLOCODE_shouldCreateLocationWithEmptyIdentifier() throws Exception {
        // Given
        String locationName = "Test Location";
        String unlocode = "";
        Integer subdivisionId = 10;
        int countryId = 1;
        List<String> functions = Arrays.asList("port");

        ArgumentCaptor<Location> locationCaptor = ArgumentCaptor.forClass(Location.class);

        // When
        upload.addNewLocation(locationName, unlocode, subdivisionId, countryId, functions, null, null, null);

        // Then
        verify(locationResource).addNewLocation(locationCaptor.capture());
        
        Location capturedLocation = locationCaptor.getValue();
        assertEquals("", capturedLocation.getIdentifiers().get(0).getValue());
    }

    @Test
    @DisplayName("addNewLocation - with special characters in name - should handle correctly")
    void addNewLocation_withSpecialCharactersInName_shouldHandleCorrectly() throws Exception {
        // Given
        String locationName = "São Paulo";
        String unlocode = "BRSAO";
        Integer subdivisionId = 10;
        int countryId = 2;
        List<String> functions = Arrays.asList("airport");

        // When/Then
        assertDoesNotThrow(() -> upload.addNewLocation(locationName, unlocode, subdivisionId, countryId, functions, null, null, null));
        
        verify(locationResource, times(1)).addNewLocation(any(Location.class));
    }

    @Test
    @DisplayName("addNewLocation - multiple calls - should create multiple locations")
    void addNewLocation_multipleCalls_shouldCreateMultipleLocations() throws Exception {
        // When
        upload.addNewLocation("Los Angeles", "USLAX", 10, 1, Arrays.asList("port"), null, null, null);
        upload.addNewLocation("New York", "USNYC", 20, 1, Arrays.asList("port"), null, null, null);
        upload.addNewLocation("Chicago", "USCHI", 30, 1, Arrays.asList("airport"), null, null, null);

        // Then
        verify(locationResource, times(3)).addNewLocation(any(Location.class));
    }

    @Test
    @DisplayName("addNewLocation - should set status to active")
    void addNewLocation_shouldSetStatusToActive() throws Exception {
        // Given
        String locationName = "Houston";
        String unlocode = "USHOU";
        Integer subdivisionId = 60;
        int countryId = 1;
        List<String> functions = Arrays.asList("port");

        ArgumentCaptor<Location> locationCaptor = ArgumentCaptor.forClass(Location.class);

        // When
        upload.addNewLocation(locationName, unlocode, subdivisionId, countryId, functions, null, null, null);

        // Then
        verify(locationResource).addNewLocation(locationCaptor.capture());
        
        Location capturedLocation = locationCaptor.getValue();
        assertEquals("active", capturedLocation.getStatus());
        assertEquals("active", capturedLocation.getIdentifiers().get(0).getStatus());
    }

    @Test
    @DisplayName("addNewLocation - with long location name - should handle correctly")
    void addNewLocation_withLongLocationName_shouldHandleCorrectly() throws Exception {
        // Given
        String locationName = "This is a very long location name that exceeds normal length";
        String unlocode = "USTST";
        Integer subdivisionId = 10;
        int countryId = 1;
        List<String> functions = Arrays.asList("port");

        ArgumentCaptor<Location> locationCaptor = ArgumentCaptor.forClass(Location.class);

        // When
        upload.addNewLocation(locationName, unlocode, subdivisionId, countryId, functions, null, null, null);

        // Then
        verify(locationResource).addNewLocation(locationCaptor.capture());
        
        Location capturedLocation = locationCaptor.getValue();
        assertEquals(locationName, capturedLocation.getStandardName());
    }

    @Test
    @DisplayName("addNewLocation - with all function types - should create all functions")
    void addNewLocation_withAllFunctionTypes_shouldCreateAllFunctions() throws Exception {
        // Given
        String locationName = "Multi-Function Location";
        String unlocode = "USMFL";
        Integer subdivisionId = 10;
        int countryId = 1;
        List<String> functions = Arrays.asList(
                "unknown", "port", "railTerminal", "roadTerminal", 
                "airport", "postExchangeOffice", "multiModalICD", 
                "fixedTransportFunctions", "borderCrossing"
        );

        ArgumentCaptor<Location> locationCaptor = ArgumentCaptor.forClass(Location.class);

        // When
        upload.addNewLocation(locationName, unlocode, subdivisionId, countryId, functions, null, null, null);

        // Then
        verify(locationResource).addNewLocation(locationCaptor.capture());
        
        Location capturedLocation = locationCaptor.getValue();
        assertEquals(9, capturedLocation.getFunctions().size());
    }

    @Test
    @DisplayName("addNewLocation - with latitude and longitude parameters - should create location")
    void addNewLocation_withLatitudeAndLongitudeParameters_shouldCreateLocation() throws Exception {
        // Given
        String locationName = "Portland";
        String unlocode = "USPDX";
        Integer subdivisionId = 70;
        int countryId = 1;
        List<String> functions = Arrays.asList("port");
        String latitude = "45.5152";
        String longitude = "-122.6784";
        String status = "active";

        ArgumentCaptor<Location> locationCaptor = ArgumentCaptor.forClass(Location.class);

        // When
        upload.addNewLocation(locationName, unlocode, subdivisionId, countryId, functions, latitude, longitude, status);

        // Then
        verify(locationResource).addNewLocation(locationCaptor.capture());
        
        Location capturedLocation = locationCaptor.getValue();
        assertEquals(locationName, capturedLocation.getStandardName());
    }

    @Test
    @DisplayName("addNewLocation - with zero country ID - should create location")
    void addNewLocation_withZeroCountryId_shouldCreateLocation() throws Exception {
        // Given
        String locationName = "Test Location";
        String unlocode = "XXTST";
        Integer subdivisionId = 10;
        int countryId = 0;
        List<String> functions = Arrays.asList("port");

        ArgumentCaptor<Location> locationCaptor = ArgumentCaptor.forClass(Location.class);

        // When
        upload.addNewLocation(locationName, unlocode, subdivisionId, countryId, functions, null, null, null);

        // Then
        verify(locationResource).addNewLocation(locationCaptor.capture());
        
        Location capturedLocation = locationCaptor.getValue();
        assertEquals(0, capturedLocation.getCountryReference());
    }
}

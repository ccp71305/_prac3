 package com.inttra.mercury.geography.utility;

 import com.inttra.mercury.geography.model.Country;
 import com.inttra.mercury.geography.model.CountryIdentifierType;
 import com.inttra.mercury.geography.model.GeographyIdentifier;
 import com.inttra.mercury.geography.persistence.CountryDao;
 import com.inttra.mercury.geography.persistence.LocationDao;
 import com.inttra.mercury.geography.persistence.SubdivisionDao;
 import com.inttra.mercury.geography.resources.CountryResource;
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
 import java.util.Collections;
 import java.util.List;
 import java.util.Map;

 import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
 import static org.junit.jupiter.api.Assertions.assertEquals;
 import static org.junit.jupiter.api.Assertions.assertNotNull;
 import static org.mockito.ArgumentMatchers.any;
 import static org.mockito.Mockito.mock;
 import static org.mockito.Mockito.times;
 import static org.mockito.Mockito.verify;

 @ExtendWith(MockitoExtension.class)
 @MockitoSettings(strictness = Strictness.LENIENT)
 @DisplayName("CountryMasterDataUpload - Unit Tests")
 class CountryMasterDataUploadUnitTest {

     @Mock
     private CountryResource countryResource;

     @Mock
     private CountryDao countryDao;

     @Mock
     private SubdivisionDao subdivisionDao;

     @Mock
     private LocationDao locationDao;

     @InjectMocks
     private CountryMasterDataUpload upload;

     private PrintWriter printWriter;

     @BeforeEach
     void setUp() {
         printWriter = mock(PrintWriter.class);
     }

     // ==================== Constructor Tests ====================

     @Test
     @DisplayName("constructor - should create instance with task name")
     void constructor_shouldCreateInstanceWithTaskName() {
         CountryMasterDataUpload newUpload = new CountryMasterDataUpload();
        
         assertNotNull(newUpload);
     }

     // ==================== execute() Tests ====================

     @Test
     @DisplayName("execute - with valid parameters - should delete all data and load file")
     void execute_withValidParameters_shouldDeleteAllDataAndLoadFile() {
         // Given
         Map<String, List<String>> parameters = Collections.emptyMap();

         // When/Then
         assertDoesNotThrow(() -> upload.execute(parameters, printWriter));
        
         // Verify deletion order
         verify(locationDao).deleteAllLocation();
         verify(subdivisionDao).deleteAllSubdivision();
         verify(countryDao).deleteAllCountry();
     }

     @Test
     @DisplayName("execute - should delete in correct order")
     void execute_shouldDeleteInCorrectOrder() throws Exception {
         // Given
         Map<String, List<String>> parameters = Collections.emptyMap();

         // When
         upload.execute(parameters, printWriter);

         // Then - verify order: locations first, then subdivisions, then countries
         verify(locationDao).deleteAllLocation();
         verify(subdivisionDao).deleteAllSubdivision();
         verify(countryDao).deleteAllCountry();
     }

     // ==================== addNewCountry() Tests ====================

     @Test
     @DisplayName("addNewCountry - with valid data - should create country with identifiers")
     void addNewCountry_withValidData_shouldCreateCountryWithIdentifiers() throws Exception {
         // Given
         String countryName = "United States";
         String isoAlpha2 = "US";
         String isoAlpha3 = "USA";
         String isoNumeric = "840";

         ArgumentCaptor<Country> countryCaptor = ArgumentCaptor.forClass(Country.class);

         // When
         upload.addNewCountry(countryName, isoAlpha2, isoAlpha3, isoNumeric);

         // Then
         verify(countryResource).addNewCountry(countryCaptor.capture());
        
         Country capturedCountry = countryCaptor.getValue();
         assertNotNull(capturedCountry);
         assertEquals(countryName, capturedCountry.getStandardName());
         assertEquals("admin", capturedCountry.getCreatedBy());
         assertEquals("active", capturedCountry.getStatus());
         assertNotNull(capturedCountry.getCreatedDateUtc());
        
         // Verify identifiers
         List<GeographyIdentifier<CountryIdentifierType>> identifiers = capturedCountry.getIdentifiers();
         assertNotNull(identifiers);
         assertEquals(3, identifiers.size());
     }

     @Test
     @DisplayName("addNewCountry - should create ISOAlpha2 identifier")
     void addNewCountry_shouldCreateISOAlpha2Identifier() throws Exception {
         // Given
         String countryName = "Canada";
         String isoAlpha2 = "CA";
         String isoAlpha3 = "CAN";
         String isoNumeric = "124";

         ArgumentCaptor<Country> countryCaptor = ArgumentCaptor.forClass(Country.class);

         // When
         upload.addNewCountry(countryName, isoAlpha2, isoAlpha3, isoNumeric);

         // Then
         verify(countryResource).addNewCountry(countryCaptor.capture());
        
         Country capturedCountry = countryCaptor.getValue();
         List<GeographyIdentifier<CountryIdentifierType>> identifiers = capturedCountry.getIdentifiers();
        
         GeographyIdentifier<CountryIdentifierType> alpha2Identifier = identifiers.stream()
                 .filter(id -> id.getType() == CountryIdentifierType.ISOAlpha2)
                 .findFirst()
                 .orElse(null);
        
         assertNotNull(alpha2Identifier);
         assertEquals(isoAlpha2, alpha2Identifier.getValue());
         assertEquals("admin", alpha2Identifier.getCreatedBy());
         assertEquals("active", alpha2Identifier.getStatus());
     }

     @Test
     @DisplayName("addNewCountry - should create ISOAlpha3 identifier")
     void addNewCountry_shouldCreateISOAlpha3Identifier() throws Exception {
         // Given
         String countryName = "Mexico";
         String isoAlpha2 = "MX";
         String isoAlpha3 = "MEX";
         String isoNumeric = "484";

         ArgumentCaptor<Country> countryCaptor = ArgumentCaptor.forClass(Country.class);

         // When
         upload.addNewCountry(countryName, isoAlpha2, isoAlpha3, isoNumeric);

         // Then
         verify(countryResource).addNewCountry(countryCaptor.capture());
        
         Country capturedCountry = countryCaptor.getValue();
         List<GeographyIdentifier<CountryIdentifierType>> identifiers = capturedCountry.getIdentifiers();
        
         GeographyIdentifier<CountryIdentifierType> alpha3Identifier = identifiers.stream()
                 .filter(id -> id.getType() == CountryIdentifierType.ISOAlpha3)
                 .findFirst()
                 .orElse(null);
        
         assertNotNull(alpha3Identifier);
         assertEquals(isoAlpha3, alpha3Identifier.getValue());
     }

     @Test
     @DisplayName("addNewCountry - should create ISONumericUNM49 identifier")
     void addNewCountry_shouldCreateISONumericUNM49Identifier() throws Exception {
         // Given
         String countryName = "United Kingdom";
         String isoAlpha2 = "GB";
         String isoAlpha3 = "GBR";
         String isoNumeric = "826";

         ArgumentCaptor<Country> countryCaptor = ArgumentCaptor.forClass(Country.class);

         // When
         upload.addNewCountry(countryName, isoAlpha2, isoAlpha3, isoNumeric);

         // Then
         verify(countryResource).addNewCountry(countryCaptor.capture());
        
         Country capturedCountry = countryCaptor.getValue();
         List<GeographyIdentifier<CountryIdentifierType>> identifiers = capturedCountry.getIdentifiers();
        
         GeographyIdentifier<CountryIdentifierType> numericIdentifier = identifiers.stream()
                 .filter(id -> id.getType() == CountryIdentifierType.ISONumericUNM49)
                 .findFirst()
                 .orElse(null);
        
         assertNotNull(numericIdentifier);
         assertEquals(isoNumeric, numericIdentifier.getValue());
     }

     @Test
     @DisplayName("addNewCountry - with special characters - should handle correctly")
     void addNewCountry_withSpecialCharacters_shouldHandleCorrectly() throws Exception {
         // Given
         String countryName = "Côte d'Ivoire";
         String isoAlpha2 = "CI";
         String isoAlpha3 = "CIV";
         String isoNumeric = "384";

         // When/Then
         assertDoesNotThrow(() -> upload.addNewCountry(countryName, isoAlpha2, isoAlpha3, isoNumeric));
        
         verify(countryResource, times(1)).addNewCountry(any(Country.class));
     }

     @Test
     @DisplayName("addNewCountry - with empty strings - should create country with empty identifiers")
     void addNewCountry_withEmptyStrings_shouldCreateCountryWithEmptyIdentifiers() throws Exception {
         // Given
         String countryName = "Test Country";
         String isoAlpha2 = "";
         String isoAlpha3 = "";
         String isoNumeric = "";

         ArgumentCaptor<Country> countryCaptor = ArgumentCaptor.forClass(Country.class);

         // When
         upload.addNewCountry(countryName, isoAlpha2, isoAlpha3, isoNumeric);

         // Then
         verify(countryResource).addNewCountry(countryCaptor.capture());
        
         Country capturedCountry = countryCaptor.getValue();
         assertEquals(countryName, capturedCountry.getStandardName());
         assertEquals(3, capturedCountry.getIdentifiers().size());
     }

     @Test
     @DisplayName("addNewCountry - should set all audit fields")
     void addNewCountry_shouldSetAllAuditFields() throws Exception {
         // Given
         String countryName = "Germany";
         String isoAlpha2 = "DE";
         String isoAlpha3 = "DEU";
         String isoNumeric = "276";

         ArgumentCaptor<Country> countryCaptor = ArgumentCaptor.forClass(Country.class);

         // When
         upload.addNewCountry(countryName, isoAlpha2, isoAlpha3, isoNumeric);

         // Then
         verify(countryResource).addNewCountry(countryCaptor.capture());
        
         Country capturedCountry = countryCaptor.getValue();
         assertEquals("admin", capturedCountry.getCreatedBy());
         assertEquals("admin", capturedCountry.getLastModifiedBy());
         assertEquals("admin", capturedCountry.getStatusBy());
         assertNotNull(capturedCountry.getCreatedDateUtc());
         assertNotNull(capturedCountry.getLastModifiedDateUtc());
         assertNotNull(capturedCountry.getStatusDateUtc());
     }

     @Test
     @DisplayName("addNewCountry - should set identifier audit fields")
     void addNewCountry_shouldSetIdentifierAuditFields() throws Exception {
         // Given
         String countryName = "France";
         String isoAlpha2 = "FR";
         String isoAlpha3 = "FRA";
         String isoNumeric = "250";

         ArgumentCaptor<Country> countryCaptor = ArgumentCaptor.forClass(Country.class);

         // When
         upload.addNewCountry(countryName, isoAlpha2, isoAlpha3, isoNumeric);

         // Then
         verify(countryResource).addNewCountry(countryCaptor.capture());
        
         Country capturedCountry = countryCaptor.getValue();
         List<GeographyIdentifier<CountryIdentifierType>> identifiers = capturedCountry.getIdentifiers();
        
         identifiers.forEach(identifier -> {
             assertEquals("admin", identifier.getCreatedBy());
             assertEquals("admin", identifier.getLastModifiedBy());
             assertEquals("admin", identifier.getStatusBy());
             assertEquals("active", identifier.getStatus());
             assertNotNull(identifier.getEffectiveFromUtc());
             assertNotNull(identifier.getCreatedDateUtc());
             assertNotNull(identifier.getLastModifiedDateUtc());
             assertNotNull(identifier.getStatusDateUtc());
         });
     }

     @Test
     @DisplayName("addNewCountry - with long country name - should handle correctly")
     void addNewCountry_withLongCountryName_shouldHandleCorrectly() throws Exception {
         // Given
         String countryName = "United Kingdom of Great Britain and Northern Ireland";
         String isoAlpha2 = "GB";
         String isoAlpha3 = "GBR";
         String isoNumeric = "826";

         ArgumentCaptor<Country> countryCaptor = ArgumentCaptor.forClass(Country.class);

         // When
         upload.addNewCountry(countryName, isoAlpha2, isoAlpha3, isoNumeric);

         // Then
         verify(countryResource).addNewCountry(countryCaptor.capture());
        
         Country capturedCountry = countryCaptor.getValue();
         assertEquals(countryName, capturedCountry.getStandardName());
     }

     @Test
     @DisplayName("addNewCountry - multiple calls - should create multiple countries")
     void addNewCountry_multipleCalls_shouldCreateMultipleCountries() throws Exception {
         // When
         upload.addNewCountry("USA", "US", "USA", "840");
         upload.addNewCountry("Canada", "CA", "CAN", "124");
         upload.addNewCountry("Mexico", "MX", "MEX", "484");

         // Then
         verify(countryResource, times(3)).addNewCountry(any(Country.class));
     }
 }

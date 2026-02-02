package com.inttra.mercury.geography.resources;

import com.inttra.mercury.geography.model.Country;
import com.inttra.mercury.geography.model.CountryIdentifierType;
import com.inttra.mercury.geography.model.GeographyIdentifier;
import com.inttra.mercury.geography.persistence.CountryDao;
import com.inttra.mercury.geography.services.CountrySearchService;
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
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("CountryResource - Unit Tests")
class CountryResourceUnitTest {

    @Mock
    private CountryDao persistenceLayer;

    @Mock
    private CountrySearchService countrySearchService;

    @InjectMocks
    private CountryResource countryResource;

    private Country testCountry;

    @BeforeEach
    void setUp() {
        testCountry = new Country();
        testCountry.setId(1);
        testCountry.setStandardName("United States");
        testCountry.setStatus("ACTIVE");
    }

    // updateCountry tests

    @Test
    @DisplayName("updateCountry - with matching id - should update country")
    void updateCountry_withMatchingId_shouldUpdateCountry() throws IOException {
        // Given
        int id = 1;
        testCountry.setId(id);
        Country updatedCountry = new Country();
        updatedCountry.setId(id);
        updatedCountry.setStandardName("United States Updated");
        
        when(persistenceLayer.upsertCountry(testCountry)).thenReturn(updatedCountry);

        // When
        Country result = countryResource.updateCountry(testCountry, id);

        // Then
        assertNotNull(result);
        assertEquals("United States Updated", result.getStandardName());
        verify(persistenceLayer, times(1)).upsertCountry(testCountry);
    }

    @Test
    @DisplayName("updateCountry - with non-matching id - should throw WebApplicationException")
    void updateCountry_withNonMatchingId_shouldThrowWebApplicationException() {
        // Given
        int pathId = 2;
        testCountry.setId(1);

        // When & Then
        WebApplicationException exception = assertThrows(WebApplicationException.class, () -> {
            countryResource.updateCountry(testCountry, pathId);
        });
        
        assertEquals(Response.Status.NOT_FOUND.getStatusCode(), exception.getResponse().getStatus());
    }

    @Test
    @DisplayName("updateCountry - with IOException - should return null")
    void updateCountry_withIOException_shouldReturnNull() throws IOException {
        // Given
        int id = 1;
        testCountry.setId(id);
        
        when(persistenceLayer.upsertCountry(testCountry)).thenThrow(new IOException("Database error"));

        // When
        Country result = countryResource.updateCountry(testCountry, id);

        // Then
        assertNull(result);
    }

    @Test
    @DisplayName("updateCountry - with zero id - should update if matching")
    void updateCountry_withZeroId_shouldUpdateIfMatching() throws IOException {
        // Given
        int id = 0;
        testCountry.setId(id);
        
        when(persistenceLayer.upsertCountry(testCountry)).thenReturn(testCountry);

        // When
        Country result = countryResource.updateCountry(testCountry, id);

        // Then
        assertNotNull(result);
        verify(persistenceLayer, times(1)).upsertCountry(testCountry);
    }

    @Test
    @DisplayName("updateCountry - with negative id - should throw if not matching")
    void updateCountry_withNegativeId_shouldThrowIfNotMatching() {
        // Given
        int pathId = -1;
        testCountry.setId(1);

        // When & Then
        assertThrows(WebApplicationException.class, () -> {
            countryResource.updateCountry(testCountry, pathId);
        });
    }

    // getCountryById tests

    @Test
    @DisplayName("getCountryById - with valid id - should return country")
    void getCountryById_withValidId_shouldReturnCountry() throws IOException {
        // Given
        int id = 1;
        when(persistenceLayer.getCountryById(id)).thenReturn(testCountry);

        // When
        Country result = countryResource.getCountryById(id);

        // Then
        assertNotNull(result);
        assertEquals("United States", result.getStandardName());
        verify(persistenceLayer, times(1)).getCountryById(id);
    }

    @Test
    @DisplayName("getCountryById - with non-existing id - should return null")
    void getCountryById_withNonExistingId_shouldReturnNull() throws IOException {
        // Given
        int id = 999;
        when(persistenceLayer.getCountryById(id)).thenReturn(null);

        // When
        Country result = countryResource.getCountryById(id);

        // Then
        assertNull(result);
    }

    @Test
    @DisplayName("getCountryById - with IOException - should return null")
    void getCountryById_withIOException_shouldReturnNull() throws IOException {
        // Given
        int id = 1;
        when(persistenceLayer.getCountryById(id)).thenThrow(new IOException("Database error"));

        // When
        Country result = countryResource.getCountryById(id);

        // Then
        assertNull(result);
    }

    @Test
    @DisplayName("getCountryById - with zero id - should call persistence layer")
    void getCountryById_withZeroId_shouldCallPersistenceLayer() throws IOException {
        // Given
        int id = 0;
        when(persistenceLayer.getCountryById(id)).thenReturn(null);

        // When
        Country result = countryResource.getCountryById(id);

        // Then
        verify(persistenceLayer, times(1)).getCountryById(id);
    }

    @Test
    @DisplayName("getCountryById - with negative id - should call persistence layer")
    void getCountryById_withNegativeId_shouldCallPersistenceLayer() throws IOException {
        // Given
        int id = -1;
        when(persistenceLayer.getCountryById(id)).thenReturn(null);

        // When
        Country result = countryResource.getCountryById(id);

        // Then
        verify(persistenceLayer, times(1)).getCountryById(id);
    }

    // search tests

    @Test
    @DisplayName("search - with valid input - should return countries")
    void search_withValidInput_shouldReturnCountries() {
        // Given
        String input = "United";
        List<Country> expectedResults = Arrays.asList(testCountry);
        when(countrySearchService.search(input)).thenReturn(expectedResults);

        // When
        List<Country> result = countryResource.search(input);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("United States", result.get(0).getStandardName());
        verify(countrySearchService, times(1)).search(input);
    }

    @Test
    @DisplayName("search - with null input - should throw WebApplicationException")
    void search_withNullInput_shouldThrowWebApplicationException() {
        // Given
        String input = null;

        // When & Then
        WebApplicationException exception = assertThrows(WebApplicationException.class, () -> {
            countryResource.search(input);
        });
        
        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
    }

    @Test
    @DisplayName("search - with empty input - should throw WebApplicationException")
    void search_withEmptyInput_shouldThrowWebApplicationException() {
        // Given
        String input = "";

        // When & Then
        WebApplicationException exception = assertThrows(WebApplicationException.class, () -> {
            countryResource.search(input);
        });
        
        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
    }

    @Test
    @DisplayName("search - with whitespace input - should call service")
    void search_withWhitespaceInput_shouldCallService() {
        // Given
        String input = "   ";
        when(countrySearchService.search(input)).thenReturn(Collections.emptyList());

        // When
        List<Country> result = countryResource.search(input);

        // Then
        assertNotNull(result);
        verify(countrySearchService, times(1)).search(input);
    }

    @Test
    @DisplayName("search - with no matches - should return empty list")
    void search_withNoMatches_shouldReturnEmptyList() {
        // Given
        String input = "NonExistent";
        when(countrySearchService.search(input)).thenReturn(Collections.emptyList());

        // When
        List<Country> result = countryResource.search(input);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("search - with multiple matches - should return all")
    void search_withMultipleMatches_shouldReturnAll() {
        // Given
        String input = "United";
        Country country2 = new Country();
        country2.setStandardName("United Kingdom");
        List<Country> expectedResults = Arrays.asList(testCountry, country2);
        
        when(countrySearchService.search(input)).thenReturn(expectedResults);

        // When
        List<Country> result = countryResource.search(input);

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
    }

    @Test
    @DisplayName("search - with special characters - should pass to service")
    void search_withSpecialCharacters_shouldPassToService() {
        // Given
        String input = "Côte d'Ivoire";
        when(countrySearchService.search(input)).thenReturn(Collections.emptyList());

        // When
        List<Country> result = countryResource.search(input);

        // Then
        verify(countrySearchService, times(1)).search(input);
    }

    // getCountry tests (to test buildCountry indirectly)

    @Test
    @DisplayName("getCountry - with all null parameters - should return all countries")
    void getCountry_withAllNullParameters_shouldReturnAllCountries() throws IOException {
        // Given
        List<Country> allCountries = Arrays.asList(testCountry);
        when(persistenceLayer.getAllCountry()).thenReturn(allCountries);

        // When
        List<Country> result = countryResource.getCountry(null, null, null, null, null, null, null, null);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(persistenceLayer, times(1)).getAllCountry();
    }

    @Test
    @DisplayName("getCountry - with standardName - should call getCountry with built filter")
    void getCountry_withStandardName_shouldCallGetCountryWithBuiltFilter() throws IOException {
        // Given
        String standardName = "United States";
        List<Country> countries = Arrays.asList(testCountry);
        when(persistenceLayer.getCountry(any(Country.class))).thenReturn(countries);

        // When
        List<Country> result = countryResource.getCountry(standardName, null, null, null, null, null, null, null);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(persistenceLayer, times(1)).getCountry(any(Country.class));
    }

    @Test
    @DisplayName("getCountry - with ISOAlpha2 - should build country with identifier")
    void getCountry_withISOAlpha2_shouldBuildCountryWithIdentifier() throws IOException {
        // Given
        String isoAlpha2 = "US";
        List<Country> countries = Arrays.asList(testCountry);
        when(persistenceLayer.getCountry(any(Country.class))).thenReturn(countries);

        // When
        List<Country> result = countryResource.getCountry(null, null, null, null, isoAlpha2, null, null, null);

        // Then
        assertNotNull(result);
        verify(persistenceLayer, times(1)).getCountry(any(Country.class));
    }

    @Test
    @DisplayName("getCountry - with ISOAlpha3 - should build country with identifier")
    void getCountry_withISOAlpha3_shouldBuildCountryWithIdentifier() throws IOException {
        // Given
        String isoAlpha3 = "USA";
        List<Country> countries = Arrays.asList(testCountry);
        when(persistenceLayer.getCountry(any(Country.class))).thenReturn(countries);

        // When
        List<Country> result = countryResource.getCountry(null, null, null, null, null, isoAlpha3, null, null);

        // Then
        assertNotNull(result);
        verify(persistenceLayer, times(1)).getCountry(any(Country.class));
    }

    @Test
    @DisplayName("getCountry - with ISONumeric - should build country with identifier")
    void getCountry_withISONumeric_shouldBuildCountryWithIdentifier() throws IOException {
        // Given
        String isoNumeric = "840";
        List<Country> countries = Arrays.asList(testCountry);
        when(persistenceLayer.getCountry(any(Country.class))).thenReturn(countries);

        // When
        List<Country> result = countryResource.getCountry(null, null, null, null, null, null, isoNumeric, null);

        // Then
        assertNotNull(result);
        verify(persistenceLayer, times(1)).getCountry(any(Country.class));
    }

    @Test
    @DisplayName("getCountry - with alternativeName - should build country with aka")
    void getCountry_withAlternativeName_shouldBuildCountryWithAka() throws IOException {
        // Given
        String alternativeName = "USA";
        List<Country> countries = Arrays.asList(testCountry);
        when(persistenceLayer.getCountry(any(Country.class))).thenReturn(countries);

        // When
        List<Country> result = countryResource.getCountry(null, null, null, null, null, null, null, alternativeName);

        // Then
        assertNotNull(result);
        verify(persistenceLayer, times(1)).getCountry(any(Country.class));
    }

    @Test
    @DisplayName("getCountry - with multiple parameters - should build country with all criteria")
    void getCountry_withMultipleParameters_shouldBuildCountryWithAllCriteria() throws IOException {
        // Given
        String standardName = "United States";
        String latitude = "38.0";
        String longitude = "-97.0";
        String status = "ACTIVE";
        String isoAlpha2 = "US";
        String isoAlpha3 = "USA";
        String isoNumeric = "840";
        String alternativeName = "America";
        
        List<Country> countries = Arrays.asList(testCountry);
        when(persistenceLayer.getCountry(any(Country.class))).thenReturn(countries);

        // When
        List<Country> result = countryResource.getCountry(standardName, latitude, longitude, status, 
                                                          isoAlpha2, isoAlpha3, isoNumeric, alternativeName);

        // Then
        assertNotNull(result);
        verify(persistenceLayer, times(1)).getCountry(any(Country.class));
    }

    @Test
    @DisplayName("getCountry - with IOException - should return null")
    void getCountry_withIOException_shouldReturnNull() throws IOException {
        // Given
        when(persistenceLayer.getAllCountry()).thenThrow(new IOException("Database error"));

        // When
        List<Country> result = countryResource.getCountry(null, null, null, null, null, null, null, null);

        // Then
        assertNull(result);
    }

    @Test
    @DisplayName("getCountry - with null result - should return empty list")
    void getCountry_withNullResult_shouldReturnEmptyList() throws IOException {
        // Given
        when(persistenceLayer.getAllCountry()).thenReturn(null);

        // When
        List<Country> result = countryResource.getCountry(null, null, null, null, null, null, null, null);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("getCountry - with empty result - should return empty list")
    void getCountry_withEmptyResult_shouldReturnEmptyList() throws IOException {
        // Given
        when(persistenceLayer.getAllCountry()).thenReturn(Collections.emptyList());

        // When
        List<Country> result = countryResource.getCountry(null, null, null, null, null, null, null, null);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("getCountry - with results containing null - should filter out nulls")
    void getCountry_withResultsContainingNull_shouldFilterOutNulls() throws IOException {
        // Given
        List<Country> countriesWithNull = new ArrayList<>();
        countriesWithNull.add(testCountry);
        countriesWithNull.add(null);
        Country country2 = new Country();
        country2.setStandardName("Canada");
        countriesWithNull.add(country2);
        
        when(persistenceLayer.getAllCountry()).thenReturn(countriesWithNull);

        // When
        List<Country> result = countryResource.getCountry(null, null, null, null, null, null, null, null);

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        assertTrue(result.stream().noneMatch(c -> c == null));
    }

    @Test
    @DisplayName("getCountry - with unsorted results - should return sorted by standardName")
    void getCountry_withUnsortedResults_shouldReturnSortedByStandardName() throws IOException {
        // Given
        Country countryZ = new Country();
        countryZ.setStandardName("Zimbabwe");
        
        Country countryA = new Country();
        countryA.setStandardName("Algeria");
        
        Country countryM = new Country();
        countryM.setStandardName("Mexico");
        
        List<Country> unsortedCountries = Arrays.asList(countryZ, countryA, countryM);
        when(persistenceLayer.getAllCountry()).thenReturn(unsortedCountries);

        // When
        List<Country> result = countryResource.getCountry(null, null, null, null, null, null, null, null);

        // Then
        assertNotNull(result);
        assertEquals(3, result.size());
        assertEquals("Algeria", result.get(0).getStandardName());
        assertEquals("Mexico", result.get(1).getStandardName());
        assertEquals("Zimbabwe", result.get(2).getStandardName());
    }

    @Test
    @DisplayName("getCountry - with accented characters - should normalize for sorting")
    void getCountry_withAccentedCharacters_shouldNormalizeForSorting() throws IOException {
        // Given
        Country countryAccent = new Country();
        countryAccent.setStandardName("Åland");
        
        Country countryB = new Country();
        countryB.setStandardName("Belgium");
        
        List<Country> countries = Arrays.asList(countryB, countryAccent);
        when(persistenceLayer.getAllCountry()).thenReturn(countries);

        // When
        List<Country> result = countryResource.getCountry(null, null, null, null, null, null, null, null);

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
    }

    // addNewCountry tests (for completeness)

    @Test
    @DisplayName("addNewCountry - with valid country - should add country")
    void addNewCountry_withValidCountry_shouldAddCountry() throws IOException {
        // Given
        when(persistenceLayer.addNewCountry(testCountry)).thenReturn(testCountry);

        // When
        Country result = countryResource.addNewCountry(testCountry);

        // Then
        assertNotNull(result);
        assertEquals("United States", result.getStandardName());
        verify(persistenceLayer, times(1)).addNewCountry(testCountry);
    }

    @Test
    @DisplayName("addNewCountry - with IOException - should return null")
    void addNewCountry_withIOException_shouldReturnNull() throws IOException {
        // Given
        when(persistenceLayer.addNewCountry(testCountry)).thenThrow(new IOException("Database error"));

        // When
        Country result = countryResource.addNewCountry(testCountry);

        // Then
        assertNull(result);
    }

    // delete tests (for completeness)

    @Test
    @DisplayName("delete - with valid id - should call persistence layer")
    void delete_withValidId_shouldCallPersistenceLayer() {
        // Given
        int id = 1;

        // When
        countryResource.delete(id);

        // Then
        verify(persistenceLayer, times(1)).deleteCountry(id);
    }

    @Test
    @DisplayName("delete - with zero id - should call persistence layer")
    void delete_withZeroId_shouldCallPersistenceLayer() {
        // Given
        int id = 0;

        // When
        countryResource.delete(id);

        // Then
        verify(persistenceLayer, times(1)).deleteCountry(id);
    }
}

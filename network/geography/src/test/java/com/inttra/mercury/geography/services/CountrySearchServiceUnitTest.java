package com.inttra.mercury.geography.services;

import com.inttra.mercury.geography.model.Country;
import com.inttra.mercury.geography.persistence.CountryDao;
import com.inttra.mercury.search.SearchIndex;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("CountrySearchService - Unit Tests")
class CountrySearchServiceUnitTest {

    @Mock
    private CountryDao countryDao;

    @Mock
    private SearchIndex<Country> allCountryIndex;

    @InjectMocks
    private CountrySearchService service;

    private Country testCountry1;
    private Country testCountry2;
    private Country testCountry3;

    @BeforeEach
    void setUp() throws Exception {
        testCountry1 = new Country();
        testCountry1.setId(1);
        testCountry1.setStandardName("United States");

        testCountry2 = new Country();
        testCountry2.setId(2);
        testCountry2.setStandardName("United Kingdom");

        testCountry3 = new Country();
        testCountry3.setId(3);
        testCountry3.setStandardName("Canada");

        // Use reflection to inject the mock SearchIndex
        Field allCountryIndexField = CountrySearchService.class.getDeclaredField("allCountryIndex");
        allCountryIndexField.setAccessible(true);
        allCountryIndexField.set(service, allCountryIndex);
    }

    @Test
    @DisplayName("search - with valid input - should return matching countries")
    void search_withValidInput_shouldReturnMatchingCountries() {
        // Given
        String input = "United";
        List<Country> expectedResults = Arrays.asList(testCountry1, testCountry2);
        when(allCountryIndex.search("|UNITED", 20)).thenReturn(expectedResults);

        // When
        List<Country> result = service.search(input);

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("United States", result.get(0).getStandardName());
        assertEquals("United Kingdom", result.get(1).getStandardName());
    }

    @Test
    @DisplayName("search - with lowercase input - should convert to uppercase")
    void search_withLowercaseInput_shouldConvertToUppercase() {
        // Given
        String input = "canada";
        List<Country> expectedResults = Arrays.asList(testCountry3);
        when(allCountryIndex.search("|CANADA", 20)).thenReturn(expectedResults);

        // When
        List<Country> result = service.search(input);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Canada", result.get(0).getStandardName());
    }

    @Test
    @DisplayName("search - with mixed case input - should convert to uppercase")
    void search_withMixedCaseInput_shouldConvertToUppercase() {
        // Given
        String input = "UnItEd StAtEs";
        List<Country> expectedResults = Arrays.asList(testCountry1);
        when(allCountryIndex.search("|UNITED STATES", 20)).thenReturn(expectedResults);

        // When
        List<Country> result = service.search(input);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("United States", result.get(0).getStandardName());
    }

    @Test
    @DisplayName("search - with no matches - should return empty list")
    void search_withNoMatches_shouldReturnEmptyList() {
        // Given
        String input = "Nonexistent";
        when(allCountryIndex.search("|NONEXISTENT", 20)).thenReturn(Collections.emptyList());

        // When
        List<Country> result = service.search(input);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("search - with single character - should search correctly")
    void search_withSingleCharacter_shouldSearchCorrectly() {
        // Given
        String input = "C";
        List<Country> expectedResults = Arrays.asList(testCountry3);
        when(allCountryIndex.search("|C", 20)).thenReturn(expectedResults);

        // When
        List<Country> result = service.search(input);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Canada", result.get(0).getStandardName());
    }

    @Test
    @DisplayName("search - with country code - should return matching country")
    void search_withCountryCode_shouldReturnMatchingCountry() {
        // Given
        String input = "US";
        List<Country> expectedResults = Arrays.asList(testCountry1);
        when(allCountryIndex.search("|US", 20)).thenReturn(expectedResults);

        // When
        List<Country> result = service.search(input);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("United States", result.get(0).getStandardName());
    }

    @Test
    @DisplayName("search - with partial name - should return matching countries")
    void search_withPartialName_shouldReturnMatchingCountries() {
        // Given
        String input = "Unit";
        List<Country> expectedResults = Arrays.asList(testCountry1, testCountry2);
        when(allCountryIndex.search("|UNIT", 20)).thenReturn(expectedResults);

        // When
        List<Country> result = service.search(input);

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
    }

    @Test
    @DisplayName("search - respects max results limit - should return max 20 results")
    void search_respectsMaxResultsLimit_shouldReturnMax20Results() {
        // Given
        String input = "A";
        List<Country> manyCountries = Arrays.asList(
            testCountry1, testCountry2, testCountry3,
            testCountry1, testCountry2, testCountry3,
            testCountry1, testCountry2, testCountry3,
            testCountry1, testCountry2, testCountry3,
            testCountry1, testCountry2, testCountry3,
            testCountry1, testCountry2, testCountry3,
            testCountry1, testCountry2
        );
        when(allCountryIndex.search("|A", 20)).thenReturn(manyCountries);

        // When
        List<Country> result = service.search(input);

        // Then
        assertNotNull(result);
        assertEquals(20, result.size());
    }

    @Test
    @DisplayName("search - with empty string - should prefix with pipe")
    void search_withEmptyString_shouldPrefixWithPipe() {
        // Given
        String input = "";
        when(allCountryIndex.search("|", 20)).thenReturn(Arrays.asList(testCountry1, testCountry2, testCountry3));

        // When
        List<Country> result = service.search(input);

        // Then
        assertNotNull(result);
        assertEquals(3, result.size());
    }

    @Test
    @DisplayName("search - with spaces in input - should preserve spaces")
    void search_withSpacesInInput_shouldPreserveSpaces() {
        // Given
        String input = "United States";
        List<Country> expectedResults = Arrays.asList(testCountry1);
        when(allCountryIndex.search("|UNITED STATES", 20)).thenReturn(expectedResults);

        // When
        List<Country> result = service.search(input);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("United States", result.get(0).getStandardName());
    }

    @Test
    @DisplayName("search - with special characters - should convert to uppercase")
    void search_withSpecialCharacters_shouldConvertToUppercase() {
        // Given
        String input = "café";
        List<Country> expectedResults = Collections.emptyList();
        when(allCountryIndex.search("|CAFÉ", 20)).thenReturn(expectedResults);

        // When
        List<Country> result = service.search(input);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("search - with numbers in input - should handle correctly")
    void search_withNumbersInInput_shouldHandleCorrectly() {
        // Given
        String input = "Country123";
        when(allCountryIndex.search("|COUNTRY123", 20)).thenReturn(Collections.emptyList());

        // When
        List<Country> result = service.search(input);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }
}

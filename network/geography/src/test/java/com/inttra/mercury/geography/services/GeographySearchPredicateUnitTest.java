package com.inttra.mercury.geography.services;

import com.inttra.mercury.geography.model.Continent;
import com.inttra.mercury.geography.model.Geography;
import com.inttra.mercury.geography.model.LocationFunction;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("GeographySearchPredicate - Unit Tests")
class GeographySearchPredicateUnitTest {

    private Geography testGeography;
    private LocationFunction seaportFunction;
    private LocationFunction airportFunction;

    @BeforeEach
    void setUp() {
        testGeography = new Geography();
        testGeography.setContinent(Continent.NA);

        seaportFunction = new LocationFunction();
        seaportFunction.setFunctionCode("seaport");

        airportFunction = new LocationFunction();
        airportFunction.setFunctionCode("airport");
    }

    @Test
    @DisplayName("test - with seaportsOnly false and null continent - should return true")
    void test_withSeaportsOnlyFalseAndNullContinent_shouldReturnTrue() {
        // Given
        GeographySearchPredicate predicate = new GeographySearchPredicate(false, null);
        testGeography.setFunctions(Arrays.asList(airportFunction));

        // When
        boolean result = predicate.test(testGeography);

        // Then
        assertTrue(result);
    }

    @Test
    @DisplayName("test - with seaportsOnly true and geography is seaport - should return true")
    void test_withSeaportsOnlyTrueAndGeographyIsSeaport_shouldReturnTrue() {
        // Given
        GeographySearchPredicate predicate = new GeographySearchPredicate(true, null);
        testGeography.setFunctions(Arrays.asList(seaportFunction));

        // When
        boolean result = predicate.test(testGeography);

        // Then
        assertTrue(result);
    }

    @Test
    @DisplayName("test - with seaportsOnly true and geography is not seaport - should return false")
    void test_withSeaportsOnlyTrueAndGeographyIsNotSeaport_shouldReturnFalse() {
        // Given
        GeographySearchPredicate predicate = new GeographySearchPredicate(true, null);
        testGeography.setFunctions(Arrays.asList(airportFunction));

        // When
        boolean result = predicate.test(testGeography);

        // Then
        assertFalse(result);
    }

    @Test
    @DisplayName("test - with matching continent and seaportsOnly false - should return true")
    void test_withMatchingContinentAndSeaportsOnlyFalse_shouldReturnTrue() {
        // Given
        GeographySearchPredicate predicate = new GeographySearchPredicate(false, Continent.NA);
        testGeography.setFunctions(Arrays.asList(airportFunction));

        // When
        boolean result = predicate.test(testGeography);

        // Then
        assertTrue(result);
    }

    @Test
    @DisplayName("test - with non-matching continent - should return false")
    void test_withNonMatchingContinent_shouldReturnFalse() {
        // Given
        GeographySearchPredicate predicate = new GeographySearchPredicate(false, Continent.EU);
        testGeography.setFunctions(Arrays.asList(airportFunction));

        // When
        boolean result = predicate.test(testGeography);

        // Then
        assertFalse(result);
    }

    @Test
    @DisplayName("test - with seaportsOnly true matching continent and is seaport - should return true")
    void test_withSeaportsOnlyTrueMatchingContinentAndIsSeaport_shouldReturnTrue() {
        // Given
        GeographySearchPredicate predicate = new GeographySearchPredicate(true, Continent.NA);
        testGeography.setFunctions(Arrays.asList(seaportFunction));

        // When
        boolean result = predicate.test(testGeography);

        // Then
        assertTrue(result);
    }

    @Test
    @DisplayName("test - with seaportsOnly true matching continent but not seaport - should return false")
    void test_withSeaportsOnlyTrueMatchingContinentButNotSeaport_shouldReturnFalse() {
        // Given
        GeographySearchPredicate predicate = new GeographySearchPredicate(true, Continent.NA);
        testGeography.setFunctions(Arrays.asList(airportFunction));

        // When
        boolean result = predicate.test(testGeography);

        // Then
        assertFalse(result);
    }

    @Test
    @DisplayName("test - with seaportsOnly true non-matching continent and is seaport - should return false")
    void test_withSeaportsOnlyTrueNonMatchingContinentAndIsSeaport_shouldReturnFalse() {
        // Given
        GeographySearchPredicate predicate = new GeographySearchPredicate(true, Continent.EU);
        testGeography.setFunctions(Arrays.asList(seaportFunction));

        // When
        boolean result = predicate.test(testGeography);

        // Then
        assertFalse(result);
    }

    @Test
    @DisplayName("test - with null functions - should return false when seaportsOnly true")
    void test_withNullFunctions_shouldReturnFalseWhenSeaportsOnlyTrue() {
        // Given
        GeographySearchPredicate predicate = new GeographySearchPredicate(true, null);
        testGeography.setFunctions(null);

        // When
        boolean result = predicate.test(testGeography);

        // Then
        assertFalse(result);
    }

    @Test
    @DisplayName("test - with null functions - should return true when seaportsOnly false")
    void test_withNullFunctions_shouldReturnTrueWhenSeaportsOnlyFalse() {
        // Given
        GeographySearchPredicate predicate = new GeographySearchPredicate(false, null);
        testGeography.setFunctions(null);

        // When
        boolean result = predicate.test(testGeography);

        // Then
        assertTrue(result);
    }

    @Test
    @DisplayName("test - with empty functions list - should return false when seaportsOnly true")
    void test_withEmptyFunctionsList_shouldReturnFalseWhenSeaportsOnlyTrue() {
        // Given
        GeographySearchPredicate predicate = new GeographySearchPredicate(true, null);
        testGeography.setFunctions(Collections.emptyList());

        // When
        boolean result = predicate.test(testGeography);

        // Then
        assertFalse(result);
    }

    @Test
    @DisplayName("test - with empty functions list - should return true when seaportsOnly false")
    void test_withEmptyFunctionsList_shouldReturnTrueWhenSeaportsOnlyFalse() {
        // Given
        GeographySearchPredicate predicate = new GeographySearchPredicate(false, null);
        testGeography.setFunctions(Collections.emptyList());

        // When
        boolean result = predicate.test(testGeography);

        // Then
        assertTrue(result);
    }

    @Test
    @DisplayName("test - with multiple functions including seaport - should return true when seaportsOnly true")
    void test_withMultipleFunctionsIncludingSeaport_shouldReturnTrueWhenSeaportsOnlyTrue() {
        // Given
        GeographySearchPredicate predicate = new GeographySearchPredicate(true, null);
        testGeography.setFunctions(Arrays.asList(airportFunction, seaportFunction));

        // When
        boolean result = predicate.test(testGeography);

        // Then
        assertTrue(result);
    }

    @Test
    @DisplayName("test - with multiple functions not including seaport - should return false when seaportsOnly true")
    void test_withMultipleFunctionsNotIncludingSeaport_shouldReturnFalseWhenSeaportsOnlyTrue() {
        // Given
        GeographySearchPredicate predicate = new GeographySearchPredicate(true, null);
        LocationFunction railwayFunction = new LocationFunction();
        railwayFunction.setFunctionCode("5");
        testGeography.setFunctions(Arrays.asList(airportFunction, railwayFunction));

        // When
        boolean result = predicate.test(testGeography);

        // Then
        assertFalse(result);
    }

    @Test
    @DisplayName("test - with null continent in geography - should return true when predicate continent is null")
    void test_withNullContinentInGeography_shouldReturnTrueWhenPredicateContinentIsNull() {
        // Given
        GeographySearchPredicate predicate = new GeographySearchPredicate(false, null);
        testGeography.setContinent(null);
        testGeography.setFunctions(Arrays.asList(airportFunction));

        // When
        boolean result = predicate.test(testGeography);

        // Then
        assertTrue(result);
    }

    @Test
    @DisplayName("test - with null continent in geography - should return false when predicate continent is not null")
    void test_withNullContinentInGeography_shouldReturnFalseWhenPredicateContinentIsNotNull() {
        // Given
        GeographySearchPredicate predicate = new GeographySearchPredicate(false, Continent.AS);
        testGeography.setContinent(null);
        testGeography.setFunctions(Arrays.asList(airportFunction));

        // When
        boolean result = predicate.test(testGeography);

        // Then
        assertFalse(result);
    }

    @Test
    @DisplayName("test - with all continents - should match correctly")
    void test_withAllContinents_shouldMatchCorrectly() {
        // Given
        testGeography.setFunctions(Arrays.asList(airportFunction));

        // When & Then - Test each continent
        for (Continent c : Continent.values()) {
            testGeography.setContinent(c);
            GeographySearchPredicate predicate = new GeographySearchPredicate(false, c);
            assertTrue(predicate.test(testGeography));

            // Test non-matching continent
            Continent differentContinent = c == Continent.AF ? Continent.AS : Continent.AF;
            GeographySearchPredicate nonMatchingPredicate = new GeographySearchPredicate(false, differentContinent);
            assertFalse(nonMatchingPredicate.test(testGeography));
        }
    }
}

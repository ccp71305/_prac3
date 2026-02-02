package com.inttra.mercury.carrierservice.resources;

import com.inttra.mercury.carrierservice.model.CountryToContinent;
import com.inttra.mercury.carrierservice.persistence.CountryToContinentMapper;
import com.inttra.mercury.geography.model.Continent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("CountryContinentResource - Unit Tests")
class CountryContinentResourceUnitTest {

    @Mock
    private CountryToContinentMapper countryToContinentMapper;

    @InjectMocks
    private CountryContinentResource resource;

    private List<CountryToContinent> testMappings;

    @BeforeEach
    void setUp() {
        testMappings = createTestMappings();
    }

    // ==================== Constructor Tests ====================

    @Test
    @DisplayName("Constructor - with valid mapper - should initialize successfully")
    void constructor_withValidMapper_shouldInitializeSuccessfully() {
        // Act
        CountryContinentResource newResource = new CountryContinentResource(countryToContinentMapper);

        // Assert
        assertNotNull(newResource);
    }

    // ==================== getCountriesToContinentMapping Tests ====================

    @Test
    @DisplayName("getCountriesToContinentMapping - with valid mappings - should return list")
    void getCountriesToContinentMapping_withValidMappings_shouldReturnList() {
        // Given
        when(countryToContinentMapper.getCountryToContinentMapping()).thenReturn(testMappings);

        // When
        List<CountryToContinent> result = resource.getCountriesToContinentMapping();

        // Then
        assertNotNull(result);
        assertEquals(6, result.size());
        verify(countryToContinentMapper, times(1)).getCountryToContinentMapping();
    }

    @Test
    @DisplayName("getCountriesToContinentMapping - should delegate to mapper")
    void getCountriesToContinentMapping_shouldDelegateToMapper() {
        // Given
        when(countryToContinentMapper.getCountryToContinentMapping()).thenReturn(testMappings);

        // When
        List<CountryToContinent> result = resource.getCountriesToContinentMapping();

        // Then
        assertNotNull(result);
        verify(countryToContinentMapper, times(1)).getCountryToContinentMapping();
    }

    @Test
    @DisplayName("getCountriesToContinentMapping - with empty list - should return empty list")
    void getCountriesToContinentMapping_withEmptyList_shouldReturnEmptyList() {
        // Given
        when(countryToContinentMapper.getCountryToContinentMapping()).thenReturn(Collections.emptyList());

        // When
        List<CountryToContinent> result = resource.getCountriesToContinentMapping();

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(countryToContinentMapper, times(1)).getCountryToContinentMapping();
    }

    @Test
    @DisplayName("getCountriesToContinentMapping - should return all continents")
    void getCountriesToContinentMapping_shouldReturnAllContinents() {
        // Given
        when(countryToContinentMapper.getCountryToContinentMapping()).thenReturn(testMappings);

        // When
        List<CountryToContinent> result = resource.getCountriesToContinentMapping();

        // Then
        assertNotNull(result);
        assertEquals(Continent.AF, result.get(0).getContinentCode());
        assertEquals(Continent.AS, result.get(1).getContinentCode());
        assertEquals(Continent.NA, result.get(2).getContinentCode());
        assertEquals(Continent.SA, result.get(3).getContinentCode());
        assertEquals(Continent.OC, result.get(4).getContinentCode());
        assertEquals(Continent.EU, result.get(5).getContinentCode());
    }

    @Test
    @DisplayName("getCountriesToContinentMapping - should return correct country IDs")
    void getCountriesToContinentMapping_shouldReturnCorrectCountryIds() {
        // Given
        when(countryToContinentMapper.getCountryToContinentMapping()).thenReturn(testMappings);

        // When
        List<CountryToContinent> result = resource.getCountriesToContinentMapping();

        // Then
        assertNotNull(result);
        assertEquals(1000, result.get(0).getCountryId());
        assertEquals(2000, result.get(1).getCountryId());
        assertEquals(3000, result.get(2).getCountryId());
        assertEquals(4000, result.get(3).getCountryId());
        assertEquals(5000, result.get(4).getCountryId());
        assertEquals(6000, result.get(5).getCountryId());
    }

    @Test
    @DisplayName("getCountriesToContinentMapping - with single mapping - should return single element list")
    void getCountriesToContinentMapping_withSingleMapping_shouldReturnSingleElementList() {
        // Given
        List<CountryToContinent> singleMapping = Collections.singletonList(
            new CountryToContinent(1000, Continent.AF)
        );
        when(countryToContinentMapper.getCountryToContinentMapping()).thenReturn(singleMapping);

        // When
        List<CountryToContinent> result = resource.getCountriesToContinentMapping();

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(1000, result.get(0).getCountryId());
        assertEquals(Continent.AF, result.get(0).getContinentCode());
    }

    @Test
    @DisplayName("getCountriesToContinentMapping - with large list - should return complete list")
    void getCountriesToContinentMapping_withLargeList_shouldReturnCompleteList() {
        // Given
        List<CountryToContinent> largeMappings = new ArrayList<>();
        for (int i = 0; i < 1000; i++) {
            largeMappings.add(new CountryToContinent(i, Continent.AF));
        }
        when(countryToContinentMapper.getCountryToContinentMapping()).thenReturn(largeMappings);

        // When
        List<CountryToContinent> result = resource.getCountriesToContinentMapping();

        // Then
        assertNotNull(result);
        assertEquals(1000, result.size());
        verify(countryToContinentMapper, times(1)).getCountryToContinentMapping();
    }

    @Test
    @DisplayName("getCountriesToContinentMapping - should not throw exception")
    void getCountriesToContinentMapping_shouldNotThrowException() {
        // Given
        when(countryToContinentMapper.getCountryToContinentMapping()).thenReturn(testMappings);

        // When & Then
        assertDoesNotThrow(() -> resource.getCountriesToContinentMapping());
    }

    @Test
    @DisplayName("getCountriesToContinentMapping - multiple invocations - should call mapper each time")
    void getCountriesToContinentMapping_multipleInvocations_shouldCallMapperEachTime() {
        // Given
        when(countryToContinentMapper.getCountryToContinentMapping()).thenReturn(testMappings);

        // When
        resource.getCountriesToContinentMapping();
        resource.getCountriesToContinentMapping();
        resource.getCountriesToContinentMapping();

        // Then
        verify(countryToContinentMapper, times(3)).getCountryToContinentMapping();
    }

    @Test
    @DisplayName("getCountriesToContinentMapping - with all AF continent - should return all AF")
    void getCountriesToContinentMapping_withAllAFContinent_shouldReturnAllAF() {
        // Given
        List<CountryToContinent> allAFMappings = Arrays.asList(
            new CountryToContinent(1000, Continent.AF),
            new CountryToContinent(2000, Continent.AF),
            new CountryToContinent(3000, Continent.AF)
        );
        when(countryToContinentMapper.getCountryToContinentMapping()).thenReturn(allAFMappings);

        // When
        List<CountryToContinent> result = resource.getCountriesToContinentMapping();

        // Then
        assertNotNull(result);
        assertEquals(3, result.size());
        assertTrue(result.stream().allMatch(mapping -> mapping.getContinentCode() == Continent.AF));
    }

    // Helper methods
    private List<CountryToContinent> createTestMappings() {
        return Arrays.asList(
            new CountryToContinent(1000, Continent.AF),
            new CountryToContinent(2000, Continent.AS),
            new CountryToContinent(3000, Continent.NA),
            new CountryToContinent(4000, Continent.SA),
            new CountryToContinent(5000, Continent.OC),
            new CountryToContinent(6000, Continent.EU)
        );
    }
}

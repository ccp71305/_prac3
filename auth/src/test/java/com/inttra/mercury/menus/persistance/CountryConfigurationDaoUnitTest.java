package com.inttra.mercury.menus.persistance;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.Silent.class)
public class CountryConfigurationDaoUnitTest {

    @Mock
    private CountryConfigurationMapper mapper;

    @InjectMocks
    private CountryConfigurationDao dao;

    private static final int VALID_PROVIDER_NP_ID = 1000;
    private static final int ZERO_PROVIDER_NP_ID = 0;
    private static final int NEGATIVE_PROVIDER_NP_ID = -1;

    @Before
    public void setUp() {
        // Setup common mock behaviors if needed
    }

    @Test
    public void getCountryConfigurations_withValidProviderId_shouldReturnListOfCountries() {
        // Given
        List<String> expectedCountries = Arrays.asList("United States", "Canada", "Mexico");
        when(mapper.getCountriesConfigurations(VALID_PROVIDER_NP_ID)).thenReturn(expectedCountries);

        // When
        List<String> result = dao.getCountryConfigurations(VALID_PROVIDER_NP_ID);

        // Then
        assertNotNull(result);
        assertEquals(3, result.size());
        assertEquals("United States", result.get(0));
        assertEquals("Canada", result.get(1));
        assertEquals("Mexico", result.get(2));
        verify(mapper, times(1)).getCountriesConfigurations(VALID_PROVIDER_NP_ID);
    }

    @Test
    public void getCountryConfigurations_withValidProviderId_shouldReturnEmptyListWhenNoConfigurations() {
        // Given
        when(mapper.getCountriesConfigurations(VALID_PROVIDER_NP_ID)).thenReturn(Collections.emptyList());

        // When
        List<String> result = dao.getCountryConfigurations(VALID_PROVIDER_NP_ID);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(mapper, times(1)).getCountriesConfigurations(VALID_PROVIDER_NP_ID);
    }

    @Test
    public void getCountryConfigurations_withZeroProviderId_shouldNotThrow() {
        // Given
        when(mapper.getCountriesConfigurations(ZERO_PROVIDER_NP_ID)).thenReturn(Collections.emptyList());

        // When
        List<String> result = dao.getCountryConfigurations(ZERO_PROVIDER_NP_ID);

        // Then
        assertNotNull(result);
        verify(mapper, times(1)).getCountriesConfigurations(ZERO_PROVIDER_NP_ID);
    }

    @Test
    public void getCountryConfigurations_withNegativeProviderId_shouldNotThrow() {
        // Given
        when(mapper.getCountriesConfigurations(NEGATIVE_PROVIDER_NP_ID)).thenReturn(Collections.emptyList());

        // When
        List<String> result = dao.getCountryConfigurations(NEGATIVE_PROVIDER_NP_ID);

        // Then
        assertNotNull(result);
        verify(mapper, times(1)).getCountriesConfigurations(NEGATIVE_PROVIDER_NP_ID);
    }

    @Test
    public void getCountryConfigurations_withDifferentProviderIds_shouldCallMapper() {
        // Test with multiple provider IDs
        int[] providerIds = {1, 100, 1000, 9999, Integer.MAX_VALUE};
        
        for (int providerId : providerIds) {
            // Given
            List<String> mockCountries = Arrays.asList("Country1", "Country2");
            when(mapper.getCountriesConfigurations(providerId)).thenReturn(mockCountries);

            // When
            List<String> result = dao.getCountryConfigurations(providerId);

            // Then
            assertNotNull(result);
            assertEquals(2, result.size());
            verify(mapper, times(1)).getCountriesConfigurations(providerId);
        }
    }

    @Test
    public void getCountryConfigurations_withSingleCountry_shouldReturnSingleElementList() {
        // Given
        List<String> singleCountry = Collections.singletonList("United Kingdom");
        when(mapper.getCountriesConfigurations(VALID_PROVIDER_NP_ID)).thenReturn(singleCountry);

        // When
        List<String> result = dao.getCountryConfigurations(VALID_PROVIDER_NP_ID);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("United Kingdom", result.get(0));
        verify(mapper, times(1)).getCountriesConfigurations(VALID_PROVIDER_NP_ID);
    }

    @Test
    public void getCountryConfigurations_withLargeList_shouldReturnAllCountries() {
        // Given
        List<String> largeCountryList = Arrays.asList(
            "Country1", "Country2", "Country3", "Country4", "Country5",
            "Country6", "Country7", "Country8", "Country9", "Country10"
        );
        when(mapper.getCountriesConfigurations(VALID_PROVIDER_NP_ID)).thenReturn(largeCountryList);

        // When
        List<String> result = dao.getCountryConfigurations(VALID_PROVIDER_NP_ID);

        // Then
        assertNotNull(result);
        assertEquals(10, result.size());
        assertEquals("Country1", result.get(0));
        assertEquals("Country10", result.get(9));
        verify(mapper, times(1)).getCountriesConfigurations(VALID_PROVIDER_NP_ID);
    }

    @Test
    public void getCountryConfigurations_mapperInteraction_shouldDelegateToMapperCorrectly() {
        // Given
        int testProviderId = 5000;
        List<String> expectedCountries = Arrays.asList("Germany", "France");
        when(mapper.getCountriesConfigurations(testProviderId)).thenReturn(expectedCountries);

        // When
        List<String> result = dao.getCountryConfigurations(testProviderId);

        // Then
        assertNotNull(result);
        assertEquals(expectedCountries, result);
        verify(mapper, times(1)).getCountriesConfigurations(testProviderId);
    }
}

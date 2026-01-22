package com.inttra.mercury.menus.service;

import com.inttra.mercury.menus.persistance.CountryConfigurationDao;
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
public class CountryConfigurationServiceUnitTest {

    @Mock
    private CountryConfigurationDao countryConfigurationDao;

    @InjectMocks
    private CountryConfigurationService service;

    private static final int VALID_PROVIDER_NP_ID = 1000;
    private static final int ZERO_PROVIDER_NP_ID = 0;
    private static final int NEGATIVE_PROVIDER_NP_ID = -1;

    @Before
    public void setUp() {
        // Setup common mock behaviors if needed
    }

    @Test
    public void getCountryConfig_withValidProviderId_shouldReturnListOfCountries() {
        // Given
        List<String> expectedCountries = Arrays.asList("United States", "Canada", "Mexico");
        when(countryConfigurationDao.getCountryConfigurations(VALID_PROVIDER_NP_ID)).thenReturn(expectedCountries);

        // When
        List<String> result = service.getCountryConfig(VALID_PROVIDER_NP_ID);

        // Then
        assertNotNull(result);
        assertEquals(3, result.size());
        assertEquals("United States", result.get(0));
        assertEquals("Canada", result.get(1));
        assertEquals("Mexico", result.get(2));
        verify(countryConfigurationDao, times(1)).getCountryConfigurations(VALID_PROVIDER_NP_ID);
    }

    @Test
    public void getCountryConfig_withValidProviderId_shouldReturnEmptyListWhenNoConfigurations() {
        // Given
        when(countryConfigurationDao.getCountryConfigurations(VALID_PROVIDER_NP_ID)).thenReturn(Collections.emptyList());

        // When
        List<String> result = service.getCountryConfig(VALID_PROVIDER_NP_ID);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(countryConfigurationDao, times(1)).getCountryConfigurations(VALID_PROVIDER_NP_ID);
    }

    @Test
    public void getCountryConfig_withZeroProviderId_shouldDelegateToDao() {
        // Given
        when(countryConfigurationDao.getCountryConfigurations(ZERO_PROVIDER_NP_ID)).thenReturn(Collections.emptyList());

        // When
        List<String> result = service.getCountryConfig(ZERO_PROVIDER_NP_ID);

        // Then
        assertNotNull(result);
        verify(countryConfigurationDao, times(1)).getCountryConfigurations(ZERO_PROVIDER_NP_ID);
    }

    @Test
    public void getCountryConfig_withNegativeProviderId_shouldDelegateToDao() {
        // Given
        when(countryConfigurationDao.getCountryConfigurations(NEGATIVE_PROVIDER_NP_ID)).thenReturn(Collections.emptyList());

        // When
        List<String> result = service.getCountryConfig(NEGATIVE_PROVIDER_NP_ID);

        // Then
        assertNotNull(result);
        verify(countryConfigurationDao, times(1)).getCountryConfigurations(NEGATIVE_PROVIDER_NP_ID);
    }

    @Test
    public void getCountryConfig_withDifferentProviderIds_shouldCallDao() {
        // Test with multiple provider IDs
        int[] providerIds = {1, 100, 1000, 9999, Integer.MAX_VALUE};
        
        for (int providerId : providerIds) {
            // Given
            List<String> mockCountries = Arrays.asList("Country1", "Country2");
            when(countryConfigurationDao.getCountryConfigurations(providerId)).thenReturn(mockCountries);

            // When
            List<String> result = service.getCountryConfig(providerId);

            // Then
            assertNotNull(result);
            assertEquals(2, result.size());
            verify(countryConfigurationDao, times(1)).getCountryConfigurations(providerId);
        }
    }

    @Test
    public void getCountryConfig_withSingleCountry_shouldReturnSingleElementList() {
        // Given
        List<String> singleCountry = Collections.singletonList("United Kingdom");
        when(countryConfigurationDao.getCountryConfigurations(VALID_PROVIDER_NP_ID)).thenReturn(singleCountry);

        // When
        List<String> result = service.getCountryConfig(VALID_PROVIDER_NP_ID);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("United Kingdom", result.get(0));
        verify(countryConfigurationDao, times(1)).getCountryConfigurations(VALID_PROVIDER_NP_ID);
    }

    @Test
    public void getCountryConfig_withLargeList_shouldReturnAllCountries() {
        // Given
        List<String> largeCountryList = Arrays.asList(
            "Country1", "Country2", "Country3", "Country4", "Country5",
            "Country6", "Country7", "Country8", "Country9", "Country10"
        );
        when(countryConfigurationDao.getCountryConfigurations(VALID_PROVIDER_NP_ID)).thenReturn(largeCountryList);

        // When
        List<String> result = service.getCountryConfig(VALID_PROVIDER_NP_ID);

        // Then
        assertNotNull(result);
        assertEquals(10, result.size());
        assertEquals("Country1", result.get(0));
        assertEquals("Country10", result.get(9));
        verify(countryConfigurationDao, times(1)).getCountryConfigurations(VALID_PROVIDER_NP_ID);
    }

    @Test
    public void getCountryConfig_daoDelegation_shouldCallDaoExactlyOnce() {
        // Given
        int testProviderId = 5000;
        List<String> expectedCountries = Arrays.asList("Germany", "France", "Italy");
        when(countryConfigurationDao.getCountryConfigurations(testProviderId)).thenReturn(expectedCountries);

        // When
        List<String> result = service.getCountryConfig(testProviderId);

        // Then
        assertNotNull(result);
        assertEquals(expectedCountries, result);
        verify(countryConfigurationDao, times(1)).getCountryConfigurations(testProviderId);
    }

    @Test
    public void getCountryConfig_withCountriesContainingSpecialCharacters_shouldReturnCorrectly() {
        // Given
        List<String> countriesWithSpecialChars = Arrays.asList("Côte d'Ivoire", "São Tomé", "Curaçao");
        when(countryConfigurationDao.getCountryConfigurations(VALID_PROVIDER_NP_ID)).thenReturn(countriesWithSpecialChars);

        // When
        List<String> result = service.getCountryConfig(VALID_PROVIDER_NP_ID);

        // Then
        assertNotNull(result);
        assertEquals(3, result.size());
        assertEquals("Côte d'Ivoire", result.get(0));
        assertEquals("São Tomé", result.get(1));
        assertEquals("Curaçao", result.get(2));
        verify(countryConfigurationDao, times(1)).getCountryConfigurations(VALID_PROVIDER_NP_ID);
    }
}

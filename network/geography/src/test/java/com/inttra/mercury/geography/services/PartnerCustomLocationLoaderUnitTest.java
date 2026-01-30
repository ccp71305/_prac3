package com.inttra.mercury.geography.services;

import com.inttra.mercury.geography.model.CustomLocation;
import com.inttra.mercury.geography.persistence.PartnerCustomLocationDao;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.times;

@ExtendWith(MockitoExtension.class)
@DisplayName("PartnerCustomLocationLoader - Unit Tests")
class PartnerCustomLocationLoaderUnitTest {

    @Mock
    private PartnerCustomLocationDao partnerCustomLocationDao;

    @InjectMocks
    private PartnerCustomLocationLoader loader;

    private CustomLocation testLocation1;
    private CustomLocation testLocation2;

    @BeforeEach
    void setUp() {
        testLocation1 = new CustomLocation();
        testLocation1.setId(1);
        testLocation1.setUnlocCode("USNYC");
        testLocation1.setStandardName("New York");

        testLocation2 = new CustomLocation();
        testLocation2.setId(2);
        testLocation2.setUnlocCode("GBLON");
        testLocation2.setStandardName("London");
    }

    @Test
    @DisplayName("getCustomLocations - with valid company id - should return optional with list")
    void getCustomLocations_withValidCompanyId_shouldReturnOptionalWithList() {
        // Given
        String companyId = "12345";
        List<CustomLocation> expectedList = Arrays.asList(testLocation1, testLocation2);
        when(partnerCustomLocationDao.getAllCustomLocationsByInttraCompanyId(companyId)).thenReturn(expectedList);

        // When
        Optional<List<CustomLocation>> result = loader.getCustomLocations(companyId);

        // Then
        assertNotNull(result);
        assertTrue(result.isPresent());
        assertEquals(2, result.get().size());
        assertEquals("USNYC", result.get().get(0).getUnlocCode());
        assertEquals("GBLON", result.get().get(1).getUnlocCode());
        verify(partnerCustomLocationDao, times(1)).getAllCustomLocationsByInttraCompanyId(companyId);
    }

    @Test
    @DisplayName("getCustomLocations - with empty result - should return optional with empty list")
    void getCustomLocations_withEmptyResult_shouldReturnOptionalWithEmptyList() {
        // Given
        String companyId = "99999";
        when(partnerCustomLocationDao.getAllCustomLocationsByInttraCompanyId(companyId)).thenReturn(Collections.emptyList());

        // When
        Optional<List<CustomLocation>> result = loader.getCustomLocations(companyId);

        // Then
        assertNotNull(result);
        assertTrue(result.isPresent());
        assertTrue(result.get().isEmpty());
        verify(partnerCustomLocationDao, times(1)).getAllCustomLocationsByInttraCompanyId(companyId);
    }

    @Test
    @DisplayName("getCustomLocations - with null company id - should delegate to dao")
    void getCustomLocations_withNullCompanyId_shouldDelegateToDao() {
        // Given
        String companyId = null;
        when(partnerCustomLocationDao.getAllCustomLocationsByInttraCompanyId(companyId)).thenReturn(Collections.emptyList());

        // When
        Optional<List<CustomLocation>> result = loader.getCustomLocations(companyId);

        // Then
        assertNotNull(result);
        assertTrue(result.isPresent());
        verify(partnerCustomLocationDao, times(1)).getAllCustomLocationsByInttraCompanyId(companyId);
    }

    @Test
    @DisplayName("getCustomLocations - with single location - should return optional with single item list")
    void getCustomLocations_withSingleLocation_shouldReturnOptionalWithSingleItemList() {
        // Given
        String companyId = "54321";
        List<CustomLocation> expectedList = Arrays.asList(testLocation1);
        when(partnerCustomLocationDao.getAllCustomLocationsByInttraCompanyId(companyId)).thenReturn(expectedList);

        // When
        Optional<List<CustomLocation>> result = loader.getCustomLocations(companyId);

        // Then
        assertNotNull(result);
        assertTrue(result.isPresent());
        assertEquals(1, result.get().size());
        assertEquals("USNYC", result.get().get(0).getUnlocCode());
        verify(partnerCustomLocationDao, times(1)).getAllCustomLocationsByInttraCompanyId(companyId);
    }

    @Test
    @DisplayName("getCustomLocations - with empty string company id - should delegate to dao")
    void getCustomLocations_withEmptyStringCompanyId_shouldDelegateToDao() {
        // Given
        String companyId = "";
        when(partnerCustomLocationDao.getAllCustomLocationsByInttraCompanyId(companyId)).thenReturn(Collections.emptyList());

        // When
        Optional<List<CustomLocation>> result = loader.getCustomLocations(companyId);

        // Then
        assertNotNull(result);
        assertTrue(result.isPresent());
        assertTrue(result.get().isEmpty());
        verify(partnerCustomLocationDao, times(1)).getAllCustomLocationsByInttraCompanyId(companyId);
    }

    @Test
    @DisplayName("getCustomLocations - with large result set - should return optional with all items")
    void getCustomLocations_withLargeResultSet_shouldReturnOptionalWithAllItems() {
        // Given
        String companyId = "11111";
        List<CustomLocation> largeList = Arrays.asList(
            testLocation1, testLocation2, testLocation1, testLocation2, testLocation1
        );
        when(partnerCustomLocationDao.getAllCustomLocationsByInttraCompanyId(companyId)).thenReturn(largeList);

        // When
        Optional<List<CustomLocation>> result = loader.getCustomLocations(companyId);

        // Then
        assertNotNull(result);
        assertTrue(result.isPresent());
        assertEquals(5, result.get().size());
        verify(partnerCustomLocationDao, times(1)).getAllCustomLocationsByInttraCompanyId(companyId);
    }

    @Test
    @DisplayName("getCustomLocations - always returns present optional - should never return empty optional")
    void getCustomLocations_alwaysReturnsPresentOptional_shouldNeverReturnEmptyOptional() {
        // Given
        String companyId = "12345";
        when(partnerCustomLocationDao.getAllCustomLocationsByInttraCompanyId(companyId)).thenReturn(Collections.emptyList());

        // When
        Optional<List<CustomLocation>> result = loader.getCustomLocations(companyId);

        // Then
        assertNotNull(result);
        assertTrue(result.isPresent());
        verify(partnerCustomLocationDao, times(1)).getAllCustomLocationsByInttraCompanyId(companyId);
    }
}

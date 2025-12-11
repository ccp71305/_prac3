package com.inttra.mercury.selfservicereportsengine.engine.persistence;

import com.inttra.mercury.selfservicereportsengine.engine.model.LocationCode;
import com.inttra.mercury.selfservicereportsengine.engine.persistence.mapper.GeographyMapper;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class GeographyDaoTest {

    @Mock
    private GeographyMapper mockGeographyMapper;

    private GeographyDao geographyDao;

    @Before
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        geographyDao = new GeographyDao(mockGeographyMapper);
    }

    @Test
    public void testConstructor() {
        // Test constructor with valid mapper
        GeographyDao dao = new GeographyDao(mockGeographyMapper);
        assertNotNull(dao);
    }

    @Test
    public void testConstructorWithNullMapper() {
        // Test constructor with null mapper - should not throw exception during construction
        try {
            GeographyDao dao = new GeographyDao(null);
            assertNotNull(dao);
        } catch (Exception e) {
            fail("Constructor should not throw exception: " + e.getMessage());
        }
    }

    @Test
    public void testGetLocationCodesWithValidList() {
        // Test getLocationCodes with valid geography area code list
        List<String> geographyAreaCodeIdList = Arrays.asList("1001", "1002", "1003");
        List<LocationCode> expectedLocationCodes = Arrays.asList(
            LocationCode.builder()
                .geographyAreaId(1001L)
                .unlocCode("USNYC")
                .countryName("United States")
                .build(),
            LocationCode.builder()
                .geographyAreaId(1002L)
                .unlocCode("GBLON")
                .countryName("United Kingdom")
                .build()
        );

        when(mockGeographyMapper.getLocationCodes(geographyAreaCodeIdList)).thenReturn(expectedLocationCodes);

        List<LocationCode> result = geographyDao.getLocationCodes(geographyAreaCodeIdList);

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals(expectedLocationCodes, result);
        verify(mockGeographyMapper, times(1)).getLocationCodes(geographyAreaCodeIdList);
    }

    @Test
    public void testGetLocationCodesWithEmptyList() {
        // Test getLocationCodes with empty list
        List<String> emptyList = Collections.emptyList();
        List<LocationCode> expectedEmptyResult = Collections.emptyList();

        when(mockGeographyMapper.getLocationCodes(emptyList)).thenReturn(expectedEmptyResult);

        List<LocationCode> result = geographyDao.getLocationCodes(emptyList);

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(mockGeographyMapper, times(1)).getLocationCodes(emptyList);
    }

    @Test
    public void testGetLocationCodesWithNullList() {
        // Test getLocationCodes with null list
        when(mockGeographyMapper.getLocationCodes(null)).thenReturn(null);

        List<LocationCode> result = geographyDao.getLocationCodes(null);

        assertNull(result);
        verify(mockGeographyMapper, times(1)).getLocationCodes(null);
    }

    @Test
    public void testGetLocationCodesWithSingleItem() {
        // Test getLocationCodes with single item list
        List<String> singleItemList = Arrays.asList("2001");
        List<LocationCode> expectedSingleResult = Arrays.asList(
            LocationCode.builder()
                .geographyAreaId(2001L)
                .unlocCode("DEHAM")
                .countryName("Germany")
                .build()
        );

        when(mockGeographyMapper.getLocationCodes(singleItemList)).thenReturn(expectedSingleResult);

        List<LocationCode> result = geographyDao.getLocationCodes(singleItemList);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(expectedSingleResult.get(0).getGeographyAreaId(), result.get(0).getGeographyAreaId());
        assertEquals(expectedSingleResult.get(0).getUnlocCode(), result.get(0).getUnlocCode());
        assertEquals(expectedSingleResult.get(0).getCountryName(), result.get(0).getCountryName());
        verify(mockGeographyMapper, times(1)).getLocationCodes(singleItemList);
    }

    @Test
    public void testGetLocationCodesWithLargeList() {
        // Test getLocationCodes with large list (performance consideration)
        List<String> largeList = new ArrayList<>();
        for (int i = 1; i <= 1000; i++) {
            largeList.add(String.valueOf(i));
        }

        List<LocationCode> expectedLargeResult = new ArrayList<>();
        for (int i = 1; i <= 1000; i++) {
            expectedLargeResult.add(LocationCode.builder()
                .geographyAreaId((long) i)
                .unlocCode("CODE" + i)
                .countryName("Country" + i)
                .build());
        }

        when(mockGeographyMapper.getLocationCodes(largeList)).thenReturn(expectedLargeResult);

        List<LocationCode> result = geographyDao.getLocationCodes(largeList);

        assertNotNull(result);
        assertEquals(1000, result.size());
        verify(mockGeographyMapper, times(1)).getLocationCodes(largeList);
    }

    @Test
    public void testGetLocationCodesWhenMapperThrowsException() {
        // Test getLocationCodes when mapper throws exception
        List<String> geographyAreaCodeIdList = Arrays.asList("1001", "1002");
        RuntimeException expectedException = new RuntimeException("Database connection error");

        when(mockGeographyMapper.getLocationCodes(geographyAreaCodeIdList)).thenThrow(expectedException);

        try {
            geographyDao.getLocationCodes(geographyAreaCodeIdList);
            fail("Expected RuntimeException to be thrown");
        } catch (RuntimeException e) {
            assertEquals("Database connection error", e.getMessage());
            verify(mockGeographyMapper, times(1)).getLocationCodes(geographyAreaCodeIdList);
        }
    }

    @Test
    public void testGetLocationCodesWithMixedValidInvalidIds() {
        // Test getLocationCodes with mixed valid and invalid IDs
        List<String> mixedList = Arrays.asList("valid1", "invalid", "valid2", "", "null");
        List<LocationCode> expectedMixedResult = Arrays.asList(
            LocationCode.builder()
                .geographyAreaId(1L)
                .unlocCode("VALID1")
                .countryName("Country1")
                .build(),
            LocationCode.builder()
                .geographyAreaId(2L)
                .unlocCode("VALID2")
                .countryName("Country2")
                .build()
        );

        when(mockGeographyMapper.getLocationCodes(mixedList)).thenReturn(expectedMixedResult);

        List<LocationCode> result = geographyDao.getLocationCodes(mixedList);

        assertNotNull(result);
        assertEquals(2, result.size());
        verify(mockGeographyMapper, times(1)).getLocationCodes(mixedList);
    }

    @Test
    public void testGetLocationCodesWithNullMapper() {
        // Test getLocationCodes when mapper is null
        GeographyDao daoWithNullMapper = new GeographyDao(null);
        List<String> geographyAreaCodeIdList = Arrays.asList("1001", "1002");

        try {
            daoWithNullMapper.getLocationCodes(geographyAreaCodeIdList);
            fail("Expected NullPointerException to be thrown");
        } catch (NullPointerException e) {
            // Expected exception
        }
    }

    @Test
    public void testGetLocationCodesReturnsNullFromMapper() {
        // Test getLocationCodes when mapper returns null
        List<String> geographyAreaCodeIdList = Arrays.asList("1001", "1002");

        when(mockGeographyMapper.getLocationCodes(geographyAreaCodeIdList)).thenReturn(null);

        List<LocationCode> result = geographyDao.getLocationCodes(geographyAreaCodeIdList);

        assertNull(result);
        verify(mockGeographyMapper, times(1)).getLocationCodes(geographyAreaCodeIdList);
    }

    @Test
    public void testGetLocationCodesWithSpecialCharacters() {
        // Test getLocationCodes with special characters in IDs
        List<String> specialCharsList = Arrays.asList("id@123", "id#456", "id$789");
        List<LocationCode> expectedSpecialResult = Arrays.asList(
            LocationCode.builder()
                .geographyAreaId(123L)
                .unlocCode("SPECIAL1")
                .countryName("Special Country 1")
                .build()
        );

        when(mockGeographyMapper.getLocationCodes(specialCharsList)).thenReturn(expectedSpecialResult);

        List<LocationCode> result = geographyDao.getLocationCodes(specialCharsList);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(mockGeographyMapper, times(1)).getLocationCodes(specialCharsList);
    }

    @Test
    public void testGetLocationCodesMultipleCalls() {
        // Test multiple calls to getLocationCodes
        List<String> firstList = Arrays.asList("1001", "1002");
        List<String> secondList = Arrays.asList("2001", "2002");
        
        List<LocationCode> firstResult = Arrays.asList(
            LocationCode.builder().geographyAreaId(1001L).unlocCode("FIRST1").build()
        );
        List<LocationCode> secondResult = Arrays.asList(
            LocationCode.builder().geographyAreaId(2001L).unlocCode("SECOND1").build()
        );

        when(mockGeographyMapper.getLocationCodes(firstList)).thenReturn(firstResult);
        when(mockGeographyMapper.getLocationCodes(secondList)).thenReturn(secondResult);

        List<LocationCode> result1 = geographyDao.getLocationCodes(firstList);
        List<LocationCode> result2 = geographyDao.getLocationCodes(secondList);

        assertNotNull(result1);
        assertNotNull(result2);
        assertEquals(1, result1.size());
        assertEquals(1, result2.size());
        assertEquals("FIRST1", result1.get(0).getUnlocCode());
        assertEquals("SECOND1", result2.get(0).getUnlocCode());
        
        verify(mockGeographyMapper, times(1)).getLocationCodes(firstList);
        verify(mockGeographyMapper, times(1)).getLocationCodes(secondList);
    }
}
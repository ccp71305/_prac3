package com.inttra.mercury.common.networkservices.geography;

import com.codahale.metrics.MetricRegistry;
import com.inttra.mercury.common.networkservices.ServiceCache;
import com.inttra.mercury.common.networkservices.geography.model.Country;
import com.inttra.mercury.common.networkservices.geography.model.CountryCodeType;
import com.inttra.mercury.common.networkservices.geography.model.Geography;
import com.inttra.mercury.common.networkservices.geography.model.LocationIdentifierType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GeographyServiceCacheImplTest {

    @Mock
    private GeographyServiceImpl geographyServiceImpl;

    @Mock
    private MetricRegistry metricRegistry;

    @Mock
    private ServiceCache<GeographyCacheKey, Geography> geographyCache;

    @Mock
    private ServiceCache<CountryCacheKey, Country> countryCache;

    private GeographyServiceCacheImpl service;

    @BeforeEach
    void setUp() {
        service = new GeographyServiceCacheImpl(
                geographyServiceImpl,
                metricRegistry,
                geographyCache,
                countryCache
        );
    }

    @Test
    void testConstructor() {
        assertNotNull(service);
    }

    @Test
    void testGetByLocationCode_Success() {
        String locationCode = "USNYC";
        Geography geography = Geography.builder()
                .locationId(1)
                .locationName("New York")
                .unLocode("USNYC")
                .build();

        GeographyCacheKey expectedKey = GeographyCacheKey.builder()
                .identifierType(LocationIdentifierType.UNLOC)
                .identifierValue(locationCode)
                .build();

        when(geographyCache.getValue(expectedKey)).thenReturn(Optional.of(geography));

        Optional<Geography> result = service.getByLocationCode(locationCode);

        assertTrue(result.isPresent());
        assertEquals(1, result.get().getLocationId());
        assertEquals("New York", result.get().getLocationName());
        assertEquals("USNYC", result.get().getUnLocode());

        verify(geographyCache).getValue(expectedKey);
    }

    @Test
    void testGetByLocationCode_NotFound() {
        String locationCode = "XXXXX";

        GeographyCacheKey expectedKey = GeographyCacheKey.builder()
                .identifierType(LocationIdentifierType.UNLOC)
                .identifierValue(locationCode)
                .build();

        when(geographyCache.getValue(expectedKey)).thenReturn(Optional.empty());

        Optional<Geography> result = service.getByLocationCode(locationCode);

        assertFalse(result.isPresent());
        verify(geographyCache).getValue(expectedKey);
    }

    @Test
    void testGetByLocationCode_VerifiesKeyConstruction() {
        String locationCode = "GBLON";

        ArgumentCaptor<GeographyCacheKey> keyCaptor = ArgumentCaptor.forClass(GeographyCacheKey.class);
        when(geographyCache.getValue(any(GeographyCacheKey.class))).thenReturn(Optional.empty());

        service.getByLocationCode(locationCode);

        verify(geographyCache).getValue(keyCaptor.capture());
        GeographyCacheKey capturedKey = keyCaptor.getValue();

        assertEquals(LocationIdentifierType.UNLOC, capturedKey.getIdentifierType());
        assertEquals(locationCode, capturedKey.getIdentifierValue());
        assertNull(capturedKey.getGeographyId());
    }

    @Test
    void testGetByLocationCode_MultipleCalls() {
        Geography geo1 = Geography.builder().locationId(1).unLocode("USNYC").build();
        Geography geo2 = Geography.builder().locationId(2).unLocode("GBLON").build();
        Geography geo3 = Geography.builder().locationId(3).unLocode("CNSHA").build();

        when(geographyCache.getValue(any(GeographyCacheKey.class)))
                .thenReturn(Optional.of(geo1))
                .thenReturn(Optional.of(geo2))
                .thenReturn(Optional.of(geo3));

        assertEquals(1, service.getByLocationCode("USNYC").get().getLocationId());
        assertEquals(2, service.getByLocationCode("GBLON").get().getLocationId());
        assertEquals(3, service.getByLocationCode("CNSHA").get().getLocationId());

        verify(geographyCache, times(3)).getValue(any(GeographyCacheKey.class));
    }

    @Test
    void testGetByLocationCodes_Success() {
        List<String> codes = Arrays.asList("USNYC", "GBLON", "CNSHA");
        Geography geo1 = Geography.builder().locationId(1).unLocode("USNYC").build();
        Geography geo2 = Geography.builder().locationId(2).unLocode("GBLON").build();
        Geography geo3 = Geography.builder().locationId(3).unLocode("CNSHA").build();
        List<Geography> expectedGeographies = Arrays.asList(geo1, geo2, geo3);

        when(geographyServiceImpl.getByLocationCodes(codes)).thenReturn(expectedGeographies);

        List<Geography> result = service.getByLocationCodes(codes);

        assertNotNull(result);
        assertEquals(3, result.size());
        assertEquals(1, result.get(0).getLocationId());
        assertEquals(2, result.get(1).getLocationId());
        assertEquals(3, result.get(2).getLocationId());

        verify(geographyServiceImpl).getByLocationCodes(codes);
        verifyNoInteractions(geographyCache);
    }

    @Test
    void testGetByLocationCodes_EmptyList() {
        List<String> codes = Collections.emptyList();

        when(geographyServiceImpl.getByLocationCodes(codes)).thenReturn(Collections.emptyList());

        List<Geography> result = service.getByLocationCodes(codes);

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(geographyServiceImpl).getByLocationCodes(codes);
    }

    @Test
    void testGetByLocationCodes_SingleCode() {
        List<String> codes = Collections.singletonList("USNYC");
        Geography geography = Geography.builder().locationId(1).build();

        when(geographyServiceImpl.getByLocationCodes(codes)).thenReturn(Collections.singletonList(geography));

        List<Geography> result = service.getByLocationCodes(codes);

        assertEquals(1, result.size());
        verify(geographyServiceImpl).getByLocationCodes(codes);
    }

    @Test
    void testGetByLocationCodes_DelegatesToServiceImpl() {
        List<String> codes = Arrays.asList("TEST1", "TEST2");

        service.getByLocationCodes(codes);

        verify(geographyServiceImpl).getByLocationCodes(codes);
        verifyNoInteractions(geographyCache);
        verifyNoInteractions(countryCache);
    }

    @Test
    void testGetCountryById_Success() {
        Integer countryId = 100;
        Country country = Country.builder()
                .id(100)
                .standardName("United States")
                .build();

        CountryCacheKey expectedKey = CountryCacheKey.builder()
                .countryId(countryId)
                .build();

        when(countryCache.getValue(expectedKey)).thenReturn(Optional.of(country));

        Optional<Country> result = service.getCountryById(countryId);

        assertTrue(result.isPresent());
        assertEquals(100, result.get().getId());
        assertEquals("United States", result.get().getStandardName());

        verify(countryCache).getValue(expectedKey);
    }

    @Test
    void testGetCountryById_NotFound() {
        Integer countryId = 999;

        CountryCacheKey expectedKey = CountryCacheKey.builder()
                .countryId(countryId)
                .build();

        when(countryCache.getValue(expectedKey)).thenReturn(Optional.empty());

        Optional<Country> result = service.getCountryById(countryId);

        assertFalse(result.isPresent());
        verify(countryCache).getValue(expectedKey);
    }

    @Test
    void testGetCountryById_VerifiesKeyConstruction() {
        Integer countryId = 123;

        ArgumentCaptor<CountryCacheKey> keyCaptor = ArgumentCaptor.forClass(CountryCacheKey.class);
        when(countryCache.getValue(any(CountryCacheKey.class))).thenReturn(Optional.empty());

        service.getCountryById(countryId);

        verify(countryCache).getValue(keyCaptor.capture());
        CountryCacheKey capturedKey = keyCaptor.getValue();

        assertEquals(countryId, capturedKey.getCountryId());
        assertNull(capturedKey.getCountryCodeType());
        assertNull(capturedKey.getCountryCodeValue());
    }

    @Test
    void testGetGeographyById_Success() {
        Integer geographyId = 456;
        Geography geography = Geography.builder()
                .locationId(456)
                .locationName("Tokyo")
                .unLocode("JPTYO")
                .build();

        GeographyCacheKey expectedKey = GeographyCacheKey.builder()
                .geographyId(geographyId)
                .build();

        when(geographyCache.getValue(expectedKey)).thenReturn(Optional.of(geography));

        Optional<Geography> result = service.getGeographyById(geographyId);

        assertTrue(result.isPresent());
        assertEquals(456, result.get().getLocationId());
        assertEquals("Tokyo", result.get().getLocationName());
        assertEquals("JPTYO", result.get().getUnLocode());

        verify(geographyCache).getValue(expectedKey);
    }

    @Test
    void testGetGeographyById_NotFound() {
        Integer geographyId = 999;

        GeographyCacheKey expectedKey = GeographyCacheKey.builder()
                .geographyId(geographyId)
                .build();

        when(geographyCache.getValue(expectedKey)).thenReturn(Optional.empty());

        Optional<Geography> result = service.getGeographyById(geographyId);

        assertFalse(result.isPresent());
        verify(geographyCache).getValue(expectedKey);
    }

    @Test
    void testGetGeographyById_VerifiesKeyConstruction() {
        Integer geographyId = 789;

        ArgumentCaptor<GeographyCacheKey> keyCaptor = ArgumentCaptor.forClass(GeographyCacheKey.class);
        when(geographyCache.getValue(any(GeographyCacheKey.class))).thenReturn(Optional.empty());

        service.getGeographyById(geographyId);

        verify(geographyCache).getValue(keyCaptor.capture());
        GeographyCacheKey capturedKey = keyCaptor.getValue();

        assertEquals(geographyId, capturedKey.getGeographyId());
        assertNull(capturedKey.getIdentifierType());
        assertNull(capturedKey.getIdentifierValue());
    }

    @Test
    void testGetCountryByISOCode_Success() {
        String isoCode = "US";
        Country country = Country.builder()
                .id(1)
                .standardName("United States")
                .build();

        CountryCacheKey expectedKey = CountryCacheKey.builder()
                .countryCodeType(CountryCodeType.ISO)
                .countryCodeValue(isoCode)
                .build();

        when(countryCache.getValue(expectedKey)).thenReturn(Optional.of(country));

        Optional<Country> result = service.getCountryByISOCode(isoCode);

        assertTrue(result.isPresent());
        assertEquals(1, result.get().getId());
        assertEquals("United States", result.get().getStandardName());

        verify(countryCache).getValue(expectedKey);
    }

    @Test
    void testGetCountryByISOCode_NotFound() {
        String isoCode = "XX";

        CountryCacheKey expectedKey = CountryCacheKey.builder()
                .countryCodeType(CountryCodeType.ISO)
                .countryCodeValue(isoCode)
                .build();

        when(countryCache.getValue(expectedKey)).thenReturn(Optional.empty());

        Optional<Country> result = service.getCountryByISOCode(isoCode);

        assertFalse(result.isPresent());
        verify(countryCache).getValue(expectedKey);
    }

    @Test
    void testGetCountryByISOCode_VerifiesKeyConstruction() {
        String isoCode = "GB";

        ArgumentCaptor<CountryCacheKey> keyCaptor = ArgumentCaptor.forClass(CountryCacheKey.class);
        when(countryCache.getValue(any(CountryCacheKey.class))).thenReturn(Optional.empty());

        service.getCountryByISOCode(isoCode);

        verify(countryCache).getValue(keyCaptor.capture());
        CountryCacheKey capturedKey = keyCaptor.getValue();

        assertEquals(CountryCodeType.ISO, capturedKey.getCountryCodeType());
        assertEquals(isoCode, capturedKey.getCountryCodeValue());
        assertNull(capturedKey.getCountryId());
    }

    @Test
    void testGetCountryByISOCode_MultipleCalls() {
        Country country1 = Country.builder().id(1).standardName("United States").build();
        Country country2 = Country.builder().id(2).standardName("United Kingdom").build();
        Country country3 = Country.builder().id(3).standardName("China").build();

        when(countryCache.getValue(any(CountryCacheKey.class)))
                .thenReturn(Optional.of(country1))
                .thenReturn(Optional.of(country2))
                .thenReturn(Optional.of(country3));

        assertEquals("United States", service.getCountryByISOCode("US").get().getStandardName());
        assertEquals("United Kingdom", service.getCountryByISOCode("GB").get().getStandardName());
        assertEquals("China", service.getCountryByISOCode("CN").get().getStandardName());

        verify(countryCache, times(3)).getValue(any(CountryCacheKey.class));
    }

    @Test
    void testAllMethodsUseCorrectCaches() {
        // Test that geography methods use geographyCache
        service.getByLocationCode("TEST");
        verify(geographyCache).getValue(any(GeographyCacheKey.class));
        verifyNoInteractions(countryCache);

        reset(geographyCache);

        service.getGeographyById(123);
        verify(geographyCache).getValue(any(GeographyCacheKey.class));

        // Test that country methods use countryCache
        service.getCountryById(456);
        verify(countryCache).getValue(any(CountryCacheKey.class));

        reset(countryCache);

        service.getCountryByISOCode("US");
        verify(countryCache).getValue(any(CountryCacheKey.class));

        // Test that getByLocationCodes uses serviceImpl, not cache
        reset(geographyCache, countryCache);
        service.getByLocationCodes(Collections.singletonList("TEST"));
        verify(geographyServiceImpl).getByLocationCodes(anyList());
        verifyNoInteractions(geographyCache);
        verifyNoInteractions(countryCache);
    }

    @Test
    void testMetricRegistryInjectedButNotUsed() {
        // MetricRegistry is injected but not used in this class
        // This test ensures the constructor accepts it without issues
        GeographyServiceCacheImpl newService = new GeographyServiceCacheImpl(
                geographyServiceImpl,
                metricRegistry,
                geographyCache,
                countryCache
        );

        assertNotNull(newService);
        verifyNoInteractions(metricRegistry);
    }
}


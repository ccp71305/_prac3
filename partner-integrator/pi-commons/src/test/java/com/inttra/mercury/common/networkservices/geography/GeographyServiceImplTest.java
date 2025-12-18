package com.inttra.mercury.common.networkservices.geography;

import com.inttra.mercury.common.networkservices.NetworkServiceClient;
import com.inttra.mercury.common.networkservices.geography.model.Country;
import com.inttra.mercury.common.networkservices.geography.model.Geography;
import com.inttra.mercury.config.ServiceDefinition;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MultivaluedHashMap;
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
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GeographyServiceImplTest {

    @Mock
    private NetworkServiceClient client;

    @Mock
    private ServiceDefinition geoDefinition;

    @Mock
    private ServiceDefinition geoAliasDefinition;

    @Mock
    private ServiceDefinition countryDefinition;

    private GeographyServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new GeographyServiceImpl(geoDefinition, geoAliasDefinition, countryDefinition, client);
    }

    @Test
    void testGetByLocationCode_Success() {
        String code = "USNYC";
        Geography geography = Geography.builder()
                .locationId(1)
                .locationName("New York")
                .unLocode("USNYC")
                .build();

        when(geoDefinition.getUri()).thenReturn("http://geo-service/geography");
        when(client.get(eq("http://geo-service/geography/USNYC"), isNull(), any(GenericType.class)))
                .thenReturn(Optional.of(Arrays.asList(geography)));

        Optional<Geography> result = service.getByLocationCode(code);

        assertTrue(result.isPresent());
        assertEquals(1, result.get().getLocationId());
        assertEquals("New York", result.get().getLocationName());
        verify(client).get(eq("http://geo-service/geography/USNYC"), isNull(), any(GenericType.class));
    }

    @Test
    void testGetByLocationCode_EmptyList() {
        String code = "XXXXX";

        when(geoDefinition.getUri()).thenReturn("http://geo-service/geography");
        when(client.get(eq("http://geo-service/geography/XXXXX"), isNull(), any(GenericType.class)))
                .thenReturn(Optional.of(Collections.emptyList()));

        Optional<Geography> result = service.getByLocationCode(code);

        assertFalse(result.isPresent());
    }

    @Test
    void testGetByLocationCode_NullInList() {
        String code = "NULL";

        when(geoDefinition.getUri()).thenReturn("http://geo-service/geography");
        when(client.get(eq("http://geo-service/geography/NULL"), isNull(), any(GenericType.class)))
                .thenReturn(Optional.of(Arrays.asList((Geography) null)));

        Optional<Geography> result = service.getByLocationCode(code);

        assertFalse(result.isPresent());
    }

    @Test
    void testGetByLocationCode_NoResult() {
        String code = "NORES";

        when(geoDefinition.getUri()).thenReturn("http://geo-service/geography");
        when(client.get(eq("http://geo-service/geography/NORES"), isNull(), any(GenericType.class)))
                .thenReturn(Optional.empty());

        Optional<Geography> result = service.getByLocationCode(code);

        assertFalse(result.isPresent());
    }

    @Test
    void testGetByLocationCodes_Success() {
        List<String> codes = Arrays.asList("USNYC", "GBLON", "CNSHA");

        Geography geo1 = Geography.builder().locationId(1).locationName("New York").build();
        Geography geo2 = Geography.builder().locationId(2).locationName("London").build();
        Geography geo3 = Geography.builder().locationId(3).locationName("Shanghai").build();
        List<Geography> expectedGeographies = Arrays.asList(geo1, geo2, geo3);

        when(geoDefinition.getUri()).thenReturn("http://geo-service/geography");
        when(client.get(eq("http://geo-service/geography/codes"), any(MultivaluedHashMap.class), any(GenericType.class)))
                .thenReturn(Optional.of(expectedGeographies));

        List<Geography> result = service.getByLocationCodes(codes);

        assertNotNull(result);
        assertEquals(3, result.size());
        assertEquals("New York", result.get(0).getLocationName());
        assertEquals("London", result.get(1).getLocationName());
        assertEquals("Shanghai", result.get(2).getLocationName());

        // Verify the parameters were set correctly
        ArgumentCaptor<MultivaluedHashMap> paramsCaptor = ArgumentCaptor.forClass(MultivaluedHashMap.class);
        verify(client).get(eq("http://geo-service/geography/codes"), paramsCaptor.capture(), any(GenericType.class));

        MultivaluedHashMap<String, String> capturedParams = paramsCaptor.getValue();
        assertEquals(codes, capturedParams.get("code"));
    }

    @Test
    void testGetByLocationCodes_EmptyResult() {
        List<String> codes = Arrays.asList("INVALID");

        when(geoDefinition.getUri()).thenReturn("http://geo-service/geography");
        when(client.get(eq("http://geo-service/geography/codes"), any(MultivaluedHashMap.class), any(GenericType.class)))
                .thenReturn(Optional.empty());

        List<Geography> result = service.getByLocationCodes(codes);

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void testGetByLocationCodes_EmptyList() {
        List<String> codes = Collections.emptyList();

        when(geoDefinition.getUri()).thenReturn("http://geo-service/geography");
        when(client.get(eq("http://geo-service/geography/codes"), any(MultivaluedHashMap.class), any(GenericType.class)))
                .thenReturn(Optional.of(Collections.emptyList()));

        List<Geography> result = service.getByLocationCodes(codes);

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void testGetCountryById_Success() {
        Integer countryId = 100;
        Country country = Country.builder()
                .id(100)
                .standardName("United States")
                .build();

        when(countryDefinition.getUri()).thenReturn("http://geo-service/country");
        when(client.get(eq("http://geo-service/country/100"), any(MultivaluedHashMap.class), eq(Country.class)))
                .thenReturn(Optional.of(country));

        Optional<Country> result = service.getCountryById(countryId);

        assertTrue(result.isPresent());
        assertEquals(100, result.get().getId());
        assertEquals("United States", result.get().getStandardName());
        verify(client).get(eq("http://geo-service/country/100"), any(MultivaluedHashMap.class), eq(Country.class));
    }

    @Test
    void testGetCountryById_NotFound() {
        Integer countryId = 999;

        when(countryDefinition.getUri()).thenReturn("http://geo-service/country");
        when(client.get(eq("http://geo-service/country/999"), any(MultivaluedHashMap.class), eq(Country.class)))
                .thenReturn(Optional.empty());

        Optional<Country> result = service.getCountryById(countryId);

        assertFalse(result.isPresent());
    }

    @Test
    void testGetGeographyById_Success() {
        Integer geoId = 123;
        Geography geography = Geography.builder()
                .locationId(123)
                .locationName("Tokyo")
                .build();

        when(geoDefinition.getUri()).thenReturn("http://geo-service/geography");
        when(client.get(eq("http://geo-service/geography/search/123"), any(MultivaluedHashMap.class), eq(Geography.class)))
                .thenReturn(Optional.of(geography));

        Optional<Geography> result = service.getGeographyById(geoId);

        assertTrue(result.isPresent());
        assertEquals(123, result.get().getLocationId());
        assertEquals("Tokyo", result.get().getLocationName());
        verify(client).get(eq("http://geo-service/geography/search/123"), any(MultivaluedHashMap.class), eq(Geography.class));
    }

    @Test
    void testGetGeographyById_NotFound() {
        Integer geoId = 999;

        when(geoDefinition.getUri()).thenReturn("http://geo-service/geography");
        when(client.get(eq("http://geo-service/geography/search/999"), any(MultivaluedHashMap.class), eq(Geography.class)))
                .thenReturn(Optional.empty());

        Optional<Geography> result = service.getGeographyById(geoId);

        assertFalse(result.isPresent());
    }

    @Test
    void testGetCountryByISOCode_Success() {
        String isoCode = "US";
        Country country = Country.builder()
                .id(1)
                .standardName("United States")
                .build();

        when(countryDefinition.getUri()).thenReturn("http://geo-service/country");
        when(client.get(eq("http://geo-service/country"), any(MultivaluedHashMap.class), any(GenericType.class)))
                .thenReturn(Optional.of(Arrays.asList(country)));

        Optional<Country> result = service.getCountryByISOCode(isoCode);

        assertTrue(result.isPresent());
        assertEquals(1, result.get().getId());
        assertEquals("United States", result.get().getStandardName());

        // Verify the parameters were set correctly
        ArgumentCaptor<MultivaluedHashMap> paramsCaptor = ArgumentCaptor.forClass(MultivaluedHashMap.class);
        verify(client).get(eq("http://geo-service/country"), paramsCaptor.capture(), any(GenericType.class));

        MultivaluedHashMap<String, String> capturedParams = paramsCaptor.getValue();
        assertTrue(capturedParams.containsKey("ISOAlpha2"));
        assertEquals(isoCode, capturedParams.getFirst("ISOAlpha2"));
    }

    @Test
    void testGetCountryByISOCode_EmptyList() {
        String isoCode = "XX";

        when(countryDefinition.getUri()).thenReturn("http://geo-service/country");
        when(client.get(eq("http://geo-service/country"), any(MultivaluedHashMap.class), any(GenericType.class)))
                .thenReturn(Optional.of(Collections.emptyList()));

        Optional<Country> result = service.getCountryByISOCode(isoCode);

        assertFalse(result.isPresent());
    }

    @Test
    void testGetCountryByISOCode_NullInList() {
        String isoCode = "NULL";

        when(countryDefinition.getUri()).thenReturn("http://geo-service/country");
        when(client.get(eq("http://geo-service/country"), any(MultivaluedHashMap.class), any(GenericType.class)))
                .thenReturn(Optional.of(Arrays.asList((Country) null)));

        Optional<Country> result = service.getCountryByISOCode(isoCode);

        assertFalse(result.isPresent());
    }

    @Test
    void testGetCountryByISOCode_NoResult() {
        String isoCode = "NORES";

        when(countryDefinition.getUri()).thenReturn("http://geo-service/country");
        when(client.get(eq("http://geo-service/country"), any(MultivaluedHashMap.class), any(GenericType.class)))
                .thenReturn(Optional.empty());

        Optional<Country> result = service.getCountryByISOCode(isoCode);

        assertFalse(result.isPresent());
    }
}


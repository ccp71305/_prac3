package com.inttra.mercury.oceanschedules.process.common.networkservices.geography;

import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.oceanschedules.process.common.networkservices.NetworkServiceClient;
import com.inttra.mercury.oceanschedules.process.common.networkservices.alias.model.Alias;
import com.inttra.mercury.oceanschedules.process.common.networkservices.geography.model.Country;
import com.inttra.mercury.oceanschedules.process.common.networkservices.geography.model.Geography;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MultivaluedHashMap;
import jakarta.ws.rs.core.MultivaluedMap;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class GeographyServiceTest {

    @Mock
    private NetworkServiceClient networkServiceClient;

    private ServiceDefinition geoDefinition;
    private ServiceDefinition geoAliasDefinition;
    private ServiceDefinition countryDefinition;
    private GeographyService geographyService;

    private static final String GEO_SERVICE_URI = "https://geo.example.com/api";
    private static final String GEO_ALIAS_SERVICE_URI = "https://geo-alias.example.com/api";
    private static final String COUNTRY_SERVICE_URI = "https://country.example.com/api";
    private static final String LOCATION_CODE_1 = "USNYC";
    private static final String LOCATION_CODE_2 = "CNSHA";
    private static final String ALIAS_1 = "NYC";
    private static final int OWNER_ID = 12345;
    private static final int COUNTRY_ID = 1;
    private static final int GEOGRAPHY_ID = 100;

    @Before
    public void setUp() {
        geoDefinition = new ServiceDefinition();
        geoDefinition.setName("geography");
        geoDefinition.setUri(GEO_SERVICE_URI);

        geoAliasDefinition = new ServiceDefinition();
        geoAliasDefinition.setName("geography-alias");
        geoAliasDefinition.setUri(GEO_ALIAS_SERVICE_URI);

        countryDefinition = new ServiceDefinition();
        countryDefinition.setName("country");
        countryDefinition.setUri(COUNTRY_SERVICE_URI);

        geographyService = new GeographyService(geoDefinition, geoAliasDefinition, countryDefinition, networkServiceClient);
    }

    // ===== Constructor Tests =====

    @Test
    public void testConstructor_InitializesCorrectly() {
        // Arrange & Act
        GeographyService service = new GeographyService(geoDefinition, geoAliasDefinition, countryDefinition, networkServiceClient);

        // Assert
        assertNotNull(service);
    }

    // ===== getByLocationCode Tests =====

    @Test
    public void testGetByLocationCode_Success_ReturnsGeography() {
        // Arrange
        Geography expectedGeography = createGeography(1, LOCATION_CODE_1, "New York", "United States");
        List<Geography> geographyList = Collections.singletonList(expectedGeography);
        
        when(networkServiceClient.get(
            eq(GEO_SERVICE_URI + "/" + LOCATION_CODE_1),
            isNull(),
            any(GenericType.class)
        )).thenReturn(geographyList);

        // Act
        Optional<Geography> result = geographyService.getByLocationCode(LOCATION_CODE_1);

        // Assert
        assertTrue(result.isPresent());
        assertEquals(expectedGeography.getLocationId(), result.get().getLocationId());
        assertEquals(expectedGeography.getLocationName(), result.get().getLocationName());
        verify(networkServiceClient, times(1)).get(anyString(), isNull(), any(GenericType.class));
    }

    @Test
    public void testGetByLocationCode_NotFound_ReturnsEmptyOptional() {
        // Arrange
        when(networkServiceClient.get(
            eq(GEO_SERVICE_URI + "/" + LOCATION_CODE_1),
            isNull(),
            any(GenericType.class)
        )).thenReturn(null);

        // Act
        Optional<Geography> result = geographyService.getByLocationCode(LOCATION_CODE_1);

        // Assert
        assertFalse(result.isPresent());
    }

    @Test
    public void testGetByLocationCode_EmptyList_ReturnsEmptyOptional() {
        // Arrange
        when(networkServiceClient.get(
            eq(GEO_SERVICE_URI + "/" + LOCATION_CODE_1),
            isNull(),
            any(GenericType.class)
        )).thenReturn(Collections.emptyList());

        // Act
        Optional<Geography> result = geographyService.getByLocationCode(LOCATION_CODE_1);

        // Assert
        assertFalse(result.isPresent());
    }

    @Test
    public void testGetByLocationCode_CachesResult() {
        // Arrange
        Geography expectedGeography = createGeography(1, LOCATION_CODE_1, "New York", "United States");
        List<Geography> geographyList = Collections.singletonList(expectedGeography);
        
        when(networkServiceClient.get(
            eq(GEO_SERVICE_URI + "/" + LOCATION_CODE_1),
            isNull(),
            any(GenericType.class)
        )).thenReturn(geographyList);

        // Act - First call
        Optional<Geography> result1 = geographyService.getByLocationCode(LOCATION_CODE_1);
        // Act - Second call (should use cache)
        Optional<Geography> result2 = geographyService.getByLocationCode(LOCATION_CODE_1);

        // Assert
        assertTrue(result1.isPresent());
        assertTrue(result2.isPresent());
        assertEquals(result1.get().getLocationId(), result2.get().getLocationId());
        // Verify network call was made only once
        verify(networkServiceClient, times(1)).get(anyString(), isNull(), any(GenericType.class));
    }

    @Test
    public void testGetByLocationCode_MultipleLocations_CachedSeparately() {
        // Arrange
        Geography geo1 = createGeography(1, LOCATION_CODE_1, "New York", "United States");
        Geography geo2 = createGeography(2, LOCATION_CODE_2, "Shanghai", "China");
        
        when(networkServiceClient.get(
            eq(GEO_SERVICE_URI + "/" + LOCATION_CODE_1),
            isNull(),
            any(GenericType.class)
        )).thenReturn(Collections.singletonList(geo1));
        
        when(networkServiceClient.get(
            eq(GEO_SERVICE_URI + "/" + LOCATION_CODE_2),
            isNull(),
            any(GenericType.class)
        )).thenReturn(Collections.singletonList(geo2));

        // Act
        Optional<Geography> result1First = geographyService.getByLocationCode(LOCATION_CODE_1);
        Optional<Geography> result2First = geographyService.getByLocationCode(LOCATION_CODE_2);
        Optional<Geography> result1Second = geographyService.getByLocationCode(LOCATION_CODE_1);
        Optional<Geography> result2Second = geographyService.getByLocationCode(LOCATION_CODE_2);

        // Assert
        assertTrue(result1First.isPresent());
        assertTrue(result2First.isPresent());
        assertEquals(result1First.get().getLocationId(), result1Second.get().getLocationId());
        assertEquals(result2First.get().getLocationId(), result2Second.get().getLocationId());
        // Each location should be called only once
        verify(networkServiceClient, times(2)).get(anyString(), isNull(), any(GenericType.class));
    }

    // ===== getByAlias Tests =====

    @Test
    public void testGetByAlias_Success_ReturnsAlias() {
        // Arrange
        Alias expectedAlias = createAlias(1, ALIAS_1, OWNER_ID, 100);
        
        when(networkServiceClient.get(
            eq(GEO_ALIAS_SERVICE_URI + "/" + ALIAS_1),
            any(MultivaluedMap.class),
            eq(Alias.class)
        )).thenReturn(expectedAlias);

        // Act
        Optional<Alias> result = geographyService.getByAlias(ALIAS_1, OWNER_ID);

        // Assert
        assertTrue(result.isPresent());
        assertEquals(expectedAlias.getId(), result.get().getId());
        assertEquals(expectedAlias.getAlias(), result.get().getAlias());
    }

    @Test
    public void testGetByAlias_PassesCorrectParameters() {
        // Arrange
        Alias expectedAlias = createAlias(1, ALIAS_1, OWNER_ID, 100);
        ArgumentCaptor<MultivaluedMap> paramsCaptor = ArgumentCaptor.forClass(MultivaluedMap.class);
        
        when(networkServiceClient.get(
            eq(GEO_ALIAS_SERVICE_URI + "/" + ALIAS_1),
            any(MultivaluedMap.class),
            eq(Alias.class)
        )).thenReturn(expectedAlias);

        // Act
        geographyService.getByAlias(ALIAS_1, OWNER_ID);

        // Assert
        verify(networkServiceClient).get(
            eq(GEO_ALIAS_SERVICE_URI + "/" + ALIAS_1),
            paramsCaptor.capture(),
            eq(Alias.class)
        );
        
        MultivaluedMap<String, Integer> capturedParams = paramsCaptor.getValue();
        assertTrue(capturedParams.containsKey("ownerId"));
        assertEquals(OWNER_ID, capturedParams.getFirst("ownerId").intValue());
    }

    @Test
    public void testGetByAlias_NotFound_ReturnsEmptyOptional() {
        // Arrange
        when(networkServiceClient.get(
            eq(GEO_ALIAS_SERVICE_URI + "/" + ALIAS_1),
            any(MultivaluedMap.class),
            eq(Alias.class)
        )).thenReturn(null);

        // Act
        Optional<Alias> result = geographyService.getByAlias(ALIAS_1, OWNER_ID);

        // Assert
        assertFalse(result.isPresent());
    }

    @Test
    public void testGetByAlias_DifferentOwnerIds() {
        // Arrange
        Alias alias1 = createAlias(1, ALIAS_1, 100, 200);
        Alias alias2 = createAlias(2, ALIAS_1, 200, 300);
        
        when(networkServiceClient.get(
            eq(GEO_ALIAS_SERVICE_URI + "/" + ALIAS_1),
            argThat(map -> map.getFirst("ownerId").equals(100)),
            eq(Alias.class)
        )).thenReturn(alias1);
        
        when(networkServiceClient.get(
            eq(GEO_ALIAS_SERVICE_URI + "/" + ALIAS_1),
            argThat(map -> map.getFirst("ownerId").equals(200)),
            eq(Alias.class)
        )).thenReturn(alias2);

        // Act
        Optional<Alias> result1 = geographyService.getByAlias(ALIAS_1, 100);
        Optional<Alias> result2 = geographyService.getByAlias(ALIAS_1, 200);

        // Assert
        assertTrue(result1.isPresent());
        assertTrue(result2.isPresent());
        assertEquals(1, result1.get().getId());
        assertEquals(2, result2.get().getId());
    }

    // ===== getByLocationCodes Tests =====

    @Test
    public void testGetByLocationCodes_Success_ReturnsGeographyList() {
        // Arrange
        List<String> codes = Arrays.asList(LOCATION_CODE_1, LOCATION_CODE_2);
        Geography geo1 = createGeography(1, LOCATION_CODE_1, "New York", "United States");
        Geography geo2 = createGeography(2, LOCATION_CODE_2, "Shanghai", "China");
        List<Geography> expectedList = Arrays.asList(geo1, geo2);
        
        when(networkServiceClient.get(
            eq(GEO_SERVICE_URI + "/codes"),
            any(MultivaluedMap.class),
            any(GenericType.class)
        )).thenReturn(expectedList);

        // Act
        List<Geography> result = geographyService.getByLocationCodes(codes);

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals(geo1.getLocationId(), result.get(0).getLocationId());
        assertEquals(geo2.getLocationId(), result.get(1).getLocationId());
    }

    @Test
    public void testGetByLocationCodes_PassesCorrectParameters() {
        // Arrange
        List<String> codes = Arrays.asList(LOCATION_CODE_1, LOCATION_CODE_2);
        ArgumentCaptor<MultivaluedMap> paramsCaptor = ArgumentCaptor.forClass(MultivaluedMap.class);
        
        when(networkServiceClient.get(
            eq(GEO_SERVICE_URI + "/codes"),
            any(MultivaluedMap.class),
            any(GenericType.class)
        )).thenReturn(Collections.emptyList());

        // Act
        geographyService.getByLocationCodes(codes);

        // Assert
        verify(networkServiceClient).get(
            eq(GEO_SERVICE_URI + "/codes"),
            paramsCaptor.capture(),
            any(GenericType.class)
        );
        
        MultivaluedMap<String, String> capturedParams = paramsCaptor.getValue();
        assertTrue(capturedParams.containsKey("code"));
        assertEquals(codes, capturedParams.get("code"));
    }

    @Test
    public void testGetByLocationCodes_NullResponse_ReturnsEmptyList() {
        // Arrange
        List<String> codes = Arrays.asList(LOCATION_CODE_1);
        
        when(networkServiceClient.get(
            eq(GEO_SERVICE_URI + "/codes"),
            any(MultivaluedMap.class),
            any(GenericType.class)
        )).thenReturn(null);

        // Act
        List<Geography> result = geographyService.getByLocationCodes(codes);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    public void testGetByLocationCodes_EmptyCodeList_ReturnsEmptyList() {
        // Arrange
        List<String> emptyCodes = Collections.emptyList();
        
        when(networkServiceClient.get(
            eq(GEO_SERVICE_URI + "/codes"),
            any(MultivaluedMap.class),
            any(GenericType.class)
        )).thenReturn(Collections.emptyList());

        // Act
        List<Geography> result = geographyService.getByLocationCodes(emptyCodes);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    public void testGetByLocationCodes_SingleCode() {
        // Arrange
        List<String> codes = Collections.singletonList(LOCATION_CODE_1);
        Geography geo = createGeography(1, LOCATION_CODE_1, "New York", "United States");
        
        when(networkServiceClient.get(
            eq(GEO_SERVICE_URI + "/codes"),
            any(MultivaluedMap.class),
            any(GenericType.class)
        )).thenReturn(Collections.singletonList(geo));

        // Act
        List<Geography> result = geographyService.getByLocationCodes(codes);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(geo.getLocationId(), result.get(0).getLocationId());
    }

    @Test
    public void testGetByLocationCodes_MultipleCodes() {
        // Arrange
        List<String> codes = Arrays.asList("CODE1", "CODE2", "CODE3", "CODE4");
        List<Geography> expectedList = Arrays.asList(
            createGeography(1, "CODE1", "City1", "Country1"),
            createGeography(2, "CODE2", "City2", "Country2"),
            createGeography(3, "CODE3", "City3", "Country3"),
            createGeography(4, "CODE4", "City4", "Country4")
        );
        
        when(networkServiceClient.get(
            eq(GEO_SERVICE_URI + "/codes"),
            any(MultivaluedMap.class),
            any(GenericType.class)
        )).thenReturn(expectedList);

        // Act
        List<Geography> result = geographyService.getByLocationCodes(codes);

        // Assert
        assertNotNull(result);
        assertEquals(4, result.size());
    }

    // ===== getCountryById Tests =====

    @Test
    public void testGetCountryById_Success_ReturnsCountry() {
        // Arrange
        Country expectedCountry = createCountry(COUNTRY_ID, "United States", "ACTIVE");
        
        when(networkServiceClient.get(
            eq(COUNTRY_SERVICE_URI + "/" + COUNTRY_ID),
            any(MultivaluedMap.class),
            eq(Country.class)
        )).thenReturn(expectedCountry);

        // Act
        Optional<Country> result = geographyService.getCountryById(COUNTRY_ID);

        // Assert
        assertTrue(result.isPresent());
        assertEquals(expectedCountry.getId(), result.get().getId());
        assertEquals(expectedCountry.getStandardName(), result.get().getStandardName());
    }

    @Test
    public void testGetCountryById_NotFound_ReturnsEmptyOptional() {
        // Arrange
        when(networkServiceClient.get(
            eq(COUNTRY_SERVICE_URI + "/" + COUNTRY_ID),
            any(MultivaluedMap.class),
            eq(Country.class)
        )).thenReturn(null);

        // Act
        Optional<Country> result = geographyService.getCountryById(COUNTRY_ID);

        // Assert
        assertFalse(result.isPresent());
    }

    @Test
    public void testGetCountryById_ConstructsCorrectUrl() {
        // Arrange
        Country country = createCountry(COUNTRY_ID, "United States", "ACTIVE");
        
        when(networkServiceClient.get(
            eq(COUNTRY_SERVICE_URI + "/" + COUNTRY_ID),
            any(MultivaluedMap.class),
            eq(Country.class)
        )).thenReturn(country);

        // Act
        geographyService.getCountryById(COUNTRY_ID);

        // Assert
        verify(networkServiceClient).get(
            eq(COUNTRY_SERVICE_URI + "/" + COUNTRY_ID),
            any(MultivaluedMap.class),
            eq(Country.class)
        );
    }

    @Test
    public void testGetCountryById_DifferentIds() {
        // Arrange
        Country country1 = createCountry(1, "United States", "ACTIVE");
        Country country2 = createCountry(2, "China", "ACTIVE");
        
        when(networkServiceClient.get(
            eq(COUNTRY_SERVICE_URI + "/" + 1),
            any(MultivaluedMap.class),
            eq(Country.class)
        )).thenReturn(country1);
        
        when(networkServiceClient.get(
            eq(COUNTRY_SERVICE_URI + "/" + 2),
            any(MultivaluedMap.class),
            eq(Country.class)
        )).thenReturn(country2);

        // Act
        Optional<Country> result1 = geographyService.getCountryById(1);
        Optional<Country> result2 = geographyService.getCountryById(2);

        // Assert
        assertTrue(result1.isPresent());
        assertTrue(result2.isPresent());
        assertEquals("United States", result1.get().getStandardName());
        assertEquals("China", result2.get().getStandardName());
    }

    // ===== getGeographyById Tests =====

    @Test
    public void testGetGeographyById_Success_ReturnsGeography() {
        // Arrange
        Geography expectedGeography = createGeography(GEOGRAPHY_ID, LOCATION_CODE_1, "New York", "United States");
        
        when(networkServiceClient.get(
            eq(GEO_SERVICE_URI + "/" + GEOGRAPHY_ID),
            any(MultivaluedMap.class),
            eq(Geography.class)
        )).thenReturn(expectedGeography);

        // Act
        Optional<Geography> result = geographyService.getGeographyById(GEOGRAPHY_ID);

        // Assert
        assertTrue(result.isPresent());
        assertEquals(expectedGeography.getLocationId(), result.get().getLocationId());
        assertEquals(expectedGeography.getLocationName(), result.get().getLocationName());
    }

    @Test
    public void testGetGeographyById_NotFound_ReturnsEmptyOptional() {
        // Arrange
        when(networkServiceClient.get(
            eq(GEO_SERVICE_URI + "/" + GEOGRAPHY_ID),
            any(MultivaluedMap.class),
            eq(Geography.class)
        )).thenReturn(null);

        // Act
        Optional<Geography> result = geographyService.getGeographyById(GEOGRAPHY_ID);

        // Assert
        assertFalse(result.isPresent());
    }

    @Test
    public void testGetGeographyById_ConstructsCorrectUrl() {
        // Arrange
        Geography geography = createGeography(GEOGRAPHY_ID, LOCATION_CODE_1, "New York", "United States");
        
        when(networkServiceClient.get(
            eq(GEO_SERVICE_URI + "/" + GEOGRAPHY_ID),
            any(MultivaluedMap.class),
            eq(Geography.class)
        )).thenReturn(geography);

        // Act
        geographyService.getGeographyById(GEOGRAPHY_ID);

        // Assert
        verify(networkServiceClient).get(
            eq(GEO_SERVICE_URI + "/" + GEOGRAPHY_ID),
            any(MultivaluedMap.class),
            eq(Geography.class)
        );
    }

    @Test
    public void testGetGeographyById_DifferentIds() {
        // Arrange
        Geography geo1 = createGeography(100, LOCATION_CODE_1, "New York", "United States");
        Geography geo2 = createGeography(200, LOCATION_CODE_2, "Shanghai", "China");
        
        when(networkServiceClient.get(
            eq(GEO_SERVICE_URI + "/" + 100),
            any(MultivaluedMap.class),
            eq(Geography.class)
        )).thenReturn(geo1);
        
        when(networkServiceClient.get(
            eq(GEO_SERVICE_URI + "/" + 200),
            any(MultivaluedMap.class),
            eq(Geography.class)
        )).thenReturn(geo2);

        // Act
        Optional<Geography> result1 = geographyService.getGeographyById(100);
        Optional<Geography> result2 = geographyService.getGeographyById(200);

        // Assert
        assertTrue(result1.isPresent());
        assertTrue(result2.isPresent());
        assertEquals(100, result1.get().getLocationId());
        assertEquals(200, result2.get().getLocationId());
    }

    // ===== Exception Handling Tests =====

    @Test(expected = RuntimeException.class)
    public void testGetByLocationCode_NetworkException_ThrowsRuntimeException() {
        // Arrange
        when(networkServiceClient.get(
            anyString(),
            isNull(),
            any(GenericType.class)
        )).thenThrow(new RuntimeException("Network error"));

        // Act
        geographyService.getByLocationCode(LOCATION_CODE_1);

        // Assert - exception expected
    }

    @Test(expected = RuntimeException.class)
    public void testGetByAlias_NetworkException_ThrowsRuntimeException() {
        // Arrange
        when(networkServiceClient.get(
            anyString(),
            any(MultivaluedMap.class),
            eq(Alias.class)
        )).thenThrow(new RuntimeException("Network error"));

        // Act
        geographyService.getByAlias(ALIAS_1, OWNER_ID);

        // Assert - exception expected
    }

    // ===== Edge Cases =====

    @Test(expected = NullPointerException.class)
    public void testGetByLocationCode_WithNullCode() {
        // Act - NPE thrown by Guava cache before mock is used
        geographyService.getByLocationCode(null);

        // Assert - exception expected
    }

    @Test
    public void testGetByLocationCode_WithEmptyCode() {
        // Arrange
        String emptyCode = "";
        when(networkServiceClient.get(
            eq(GEO_SERVICE_URI + "/" + emptyCode),
            isNull(),
            any(GenericType.class)
        )).thenReturn(Collections.emptyList());

        // Act
        Optional<Geography> result = geographyService.getByLocationCode(emptyCode);

        // Assert
        assertFalse(result.isPresent());
    }

    @Test
    public void testGetByAlias_WithNullAlias() {
        // Arrange
        when(networkServiceClient.get(
            eq(GEO_ALIAS_SERVICE_URI + "/" + null),
            any(MultivaluedMap.class),
            eq(Alias.class)
        )).thenReturn(null);

        // Act
        Optional<Alias> result = geographyService.getByAlias(null, OWNER_ID);

        // Assert
        assertFalse(result.isPresent());
    }

    @Test
    public void testGetCountryById_WithNullId() {
        // Arrange
        when(networkServiceClient.get(
            eq(COUNTRY_SERVICE_URI + "/" + null),
            any(MultivaluedMap.class),
            eq(Country.class)
        )).thenReturn(null);

        // Act
        Optional<Country> result = geographyService.getCountryById(null);

        // Assert
        assertFalse(result.isPresent());
    }

    @Test
    public void testGetGeographyById_WithNullId() {
        // Arrange
        when(networkServiceClient.get(
            eq(GEO_SERVICE_URI + "/" + null),
            any(MultivaluedMap.class),
            eq(Geography.class)
        )).thenReturn(null);

        // Act
        Optional<Geography> result = geographyService.getGeographyById(null);

        // Assert
        assertFalse(result.isPresent());
    }

    // ===== Helper Methods =====

    private Geography createGeography(int locationId, String unLocode, String locationName, String countryName) {
        Geography geography = new Geography();
        geography.setLocationId(locationId);
        geography.setUnLocode(unLocode);
        geography.setLocationName(locationName);
        geography.setCountryName(countryName);
        geography.setCountryId(1);
        return geography;
    }

    private Alias createAlias(int id, String alias, int ownerId, int refId) {
        Alias a = new Alias();
        a.setId(id);
        a.setAlias(alias);
        a.setOwnerId(ownerId);
        a.setRefId(refId);
        return a;
    }

    private Country createCountry(Integer id, String standardName, String status) {
        Country country = new Country();
        country.setId(id);
        country.setStandardName(standardName);
        country.setStatus(status);
        return country;
    }
}

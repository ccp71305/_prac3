package com.inttra.mercury.rates.networkservices.geography;

import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.rates.networkservices.NetworkClient;
import com.inttra.mercury.rates.networkservices.geography.model.Geography;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MultivaluedMap;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for GeographyClient
 */
class GeographyClientTest {

    private static final DateTimeFormatter EFFECTIVE_DATETIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss").withZone(ZoneOffset.UTC);
    
    private ServiceDefinition geographyServiceDefinition;
    private NetworkClient networkClient;
    private GeographyClient geographyClient;

    @BeforeEach
    void setUp() {
        geographyServiceDefinition = mock(ServiceDefinition.class);
        networkClient = mock(NetworkClient.class);
        
        when(geographyServiceDefinition.getUri()).thenReturn("http://geography.service.com/api/geography");
        
        geographyClient = new GeographyClient(geographyServiceDefinition, networkClient);
    }

    @Test
    void constructor_shouldInitializeClient() {
        // When - Constructor is called in setUp
        
        // Then
        assertThat(geographyClient).isNotNull();
    }

    @Test
    void getLocationByUncode_shouldReturnGeography_whenLocationExists() {
        // Given
        String unLocCode = "USNYC";
        Geography expectedGeography = createGeography(unLocCode, "New York", "US");
        List<Geography> geographyList = Arrays.asList(expectedGeography);
        
        when(networkClient.get(anyString(), any(MultivaluedMap.class), any(GenericType.class)))
                .thenReturn(geographyList);
        
        // When
        Geography result = geographyClient.getLocationByUncode(unLocCode);
        
        // Then
        assertThat(result).isNotNull();
        assertThat(result.getUnLocode()).isEqualTo(unLocCode);
        assertThat(result.getLocationName()).isEqualTo("New York");
        assertThat(result.getCountryCode()).isEqualTo("US");
    }

    @Test
    void getLocationByUncode_shouldThrowRuntimeException_whenGeographyListIsNull() {
        // Given
        String unLocCode = "INVALID";
        when(networkClient.get(anyString(), any(MultivaluedMap.class), any(GenericType.class)))
                .thenReturn(null);
        
        // When/Then
        assertThat(org.assertj.core.api.Assertions.catchThrowable(() -> geographyClient.getLocationByUncode(unLocCode)))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("INVALID");
    }

    @Test
    void getLocationByUncode_shouldThrowRuntimeException_whenGeographyListIsEmpty() {
        // Given
        String unLocCode = "EMPTY";
        when(networkClient.get(anyString(), any(MultivaluedMap.class), any(GenericType.class)))
                .thenReturn(Collections.emptyList());
        
        // When/Then
        assertThat(org.assertj.core.api.Assertions.catchThrowable(() -> geographyClient.getLocationByUncode(unLocCode)))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("EMPTY");
    }

    @Test
    void getLocationByUncode_shouldThrowRuntimeException_whenFirstGeographyIsNull() {
        // Given
        String unLocCode = "NULLGEO";
        List<Geography> geographyList = new ArrayList<>();
        geographyList.add(null);
        
        when(networkClient.get(anyString(), any(MultivaluedMap.class), any(GenericType.class)))
                .thenReturn(geographyList);
        
        // When/Then
        assertThat(org.assertj.core.api.Assertions.catchThrowable(() -> geographyClient.getLocationByUncode(unLocCode)))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("NULLGEO");
    }

    @Test
    void getLocationByUncode_shouldConstructCorrectUrl() {
        // Given
        String unLocCode = "GBLON";
        Geography geography = createGeography(unLocCode, "London", "GB");
        when(networkClient.get(anyString(), any(MultivaluedMap.class), any(GenericType.class)))
                .thenReturn(Arrays.asList(geography));
        
        ArgumentCaptor<String> urlCaptor = ArgumentCaptor.forClass(String.class);
        
        // When
        geographyClient.getLocationByUncode(unLocCode);
        
        // Then
        verify(networkClient).get(urlCaptor.capture(), any(MultivaluedMap.class), any(GenericType.class));
        assertThat(urlCaptor.getValue()).isEqualTo("http://geography.service.com/api/geography/GBLON");
    }

    @Test
    void getLocationByUncode_shouldIncludeEffectiveDateParameter() {
        // Given
        String unLocCode = "SGSIN";
        Geography geography = createGeography(unLocCode, "Singapore", "SG");
        when(networkClient.get(anyString(), any(MultivaluedMap.class), any(GenericType.class)))
                .thenReturn(Arrays.asList(geography));
        
        ArgumentCaptor<MultivaluedMap> paramsCaptor = ArgumentCaptor.forClass(MultivaluedMap.class);
        
        // When
        geographyClient.getLocationByUncode(unLocCode);
        
        // Then
        verify(networkClient).get(anyString(), paramsCaptor.capture(), any(GenericType.class));
        MultivaluedMap<String, Object> params = paramsCaptor.getValue();
        assertThat(params).isNotNull();
        assertThat(params.containsKey("effectiveDate")).isTrue();
        
        // Verify date format is correct (yyyy-MM-dd HH:mm:ss)
        String effectiveDate = (String) params.getFirst("effectiveDate");
        assertThat(effectiveDate).matches("\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}");
    }

    @Test
    void getLocationByUncode_shouldPassCorrectGenericType() {
        // Given
        String unLocCode = "AEDXB";
        Geography geography = createGeography(unLocCode, "Dubai", "AE");
        when(networkClient.get(anyString(), any(MultivaluedMap.class), any(GenericType.class)))
                .thenReturn(Arrays.asList(geography));
        
        ArgumentCaptor<GenericType> typeCaptor = ArgumentCaptor.forClass(GenericType.class);
        
        // When
        geographyClient.getLocationByUncode(unLocCode);
        
        // Then
        verify(networkClient).get(anyString(), any(MultivaluedMap.class), typeCaptor.capture());
        assertThat(typeCaptor.getValue()).isNotNull();
    }

    @Test
    void getLocationByUncode_shouldCacheResults() {
        // Given
        String unLocCode = "HKHKG";
        Geography geography = createGeography(unLocCode, "Hong Kong", "HK");
        when(networkClient.get(anyString(), any(MultivaluedMap.class), any(GenericType.class)))
                .thenReturn(Arrays.asList(geography));
        
        // When - Call twice with same UN location code
        Geography result1 = geographyClient.getLocationByUncode(unLocCode);
        Geography result2 = geographyClient.getLocationByUncode(unLocCode);
        
        // Then - NetworkClient should only be called once due to caching
        verify(networkClient, times(1)).get(anyString(), any(MultivaluedMap.class), any(GenericType.class));
        assertThat(result1).isEqualTo(result2);
    }

    @Test
    void getLocationByUncode_shouldThrowRuntimeException_whenCacheLoaderFails() {
        // Given
        String unLocCode = "NOCACHE";
        when(networkClient.get(anyString(), any(MultivaluedMap.class), any(GenericType.class)))
                .thenThrow(new RuntimeException("Network error"));
        
        // When/Then
        assertThat(org.assertj.core.api.Assertions.catchThrowable(() -> geographyClient.getLocationByUncode(unLocCode)))
                .isInstanceOf(RuntimeException.class);
    }

    @Test
    void getLocationByUncode_shouldHandleDifferentUnLocCodes() {
        // Given
        String unLocCode1 = "USNYC";
        String unLocCode2 = "USCHI";
        Geography geography1 = createGeography(unLocCode1, "New York", "US");
        Geography geography2 = createGeography(unLocCode2, "Chicago", "US");
        
        when(networkClient.get(eq("http://geography.service.com/api/geography/USNYC"), any(MultivaluedMap.class), any(GenericType.class)))
                .thenReturn(Arrays.asList(geography1));
        when(networkClient.get(eq("http://geography.service.com/api/geography/USCHI"), any(MultivaluedMap.class), any(GenericType.class)))
                .thenReturn(Arrays.asList(geography2));
        
        // When
        Geography result1 = geographyClient.getLocationByUncode(unLocCode1);
        Geography result2 = geographyClient.getLocationByUncode(unLocCode2);
        
        // Then
        assertThat(result1.getUnLocode()).isEqualTo(unLocCode1);
        assertThat(result1.getLocationName()).isEqualTo("New York");
        assertThat(result2.getUnLocode()).isEqualTo(unLocCode2);
        assertThat(result2.getLocationName()).isEqualTo("Chicago");
    }

    @Test
    void getLocationByUncode_shouldHandleMultipleGeographiesInList_andReturnFirst() {
        // Given
        String unLocCode = "MULTI";
        Geography geography1 = createGeography(unLocCode, "First", "US");
        Geography geography2 = createGeography(unLocCode, "Second", "US");
        List<Geography> geographyList = Arrays.asList(geography1, geography2);
        
        when(networkClient.get(anyString(), any(MultivaluedMap.class), any(GenericType.class)))
                .thenReturn(geographyList);
        
        // When
        Geography result = geographyClient.getLocationByUncode(unLocCode);
        
        // Then - Should return first geography
        assertThat(result).isEqualTo(geography1);
        assertThat(result.getLocationName()).isEqualTo("First");
    }

    @Test
    void getLocationByUncode_shouldUseServiceDefinitionUri() {
        // Given
        String customUri = "http://custom.geography.service.com/v1/locations";
        ServiceDefinition customDefinition = mock(ServiceDefinition.class);
        when(customDefinition.getUri()).thenReturn(customUri);
        
        NetworkClient customNetworkClient = mock(NetworkClient.class);
        GeographyClient customGeographyClient = new GeographyClient(customDefinition, customNetworkClient);
        
        String unLocCode = "CUSTOM";
        Geography geography = createGeography(unLocCode, "Custom Location", "XX");
        when(customNetworkClient.get(anyString(), any(MultivaluedMap.class), any(GenericType.class)))
                .thenReturn(Arrays.asList(geography));
        
        ArgumentCaptor<String> urlCaptor = ArgumentCaptor.forClass(String.class);
        
        // When
        customGeographyClient.getLocationByUncode(unLocCode);
        
        // Then
        verify(customNetworkClient).get(urlCaptor.capture(), any(MultivaluedMap.class), any(GenericType.class));
        assertThat(urlCaptor.getValue()).isEqualTo("http://custom.geography.service.com/v1/locations/CUSTOM");
    }

    @Test
    void getLocationByUncode_shouldFormatEffectiveDateInUtc() {
        // Given
        String unLocCode = "UTCTEST";
        Geography geography = createGeography(unLocCode, "UTC Test", "XX");
        when(networkClient.get(anyString(), any(MultivaluedMap.class), any(GenericType.class)))
                .thenReturn(Arrays.asList(geography));
        
        ArgumentCaptor<MultivaluedMap> paramsCaptor = ArgumentCaptor.forClass(MultivaluedMap.class);
        
        // When
        geographyClient.getLocationByUncode(unLocCode);
        
        // Then
        verify(networkClient).get(anyString(), paramsCaptor.capture(), any(GenericType.class));
        MultivaluedMap<String, Object> params = paramsCaptor.getValue();
        String effectiveDate = (String) params.getFirst("effectiveDate");
        
        // Verify the date can be parsed back using the expected format
        LocalDateTime.parse(effectiveDate, EFFECTIVE_DATETIME_FORMAT);
        assertThat(effectiveDate).isNotNull();
    }

    // Helper method to create Geography objects for testing
    private Geography createGeography(String unLocationCode, String locationName, String countryCode) {
        Geography geography = new Geography();
        geography.setUnLocode(unLocationCode);
        geography.setLocationName(locationName);
        geography.setCountryCode(countryCode);
        return geography;
    }
}

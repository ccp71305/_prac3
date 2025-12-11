package com.inttra.mercury.oceanschedules.client.external.maersk;

import com.inttra.mercury.oceanschedules.client.external.maersk.model.MaerskLocation;
import com.inttra.mercury.oceanschedules.config.ExternalServiceDefinition;
import com.inttra.mercury.oceanschedules.persistence.portpair.model.PortPair;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class MaerskPortPairBuilderTest {

    @Mock
    private MaerskLocationClient maerskLocationClient;

    @Mock
    private ExternalServiceDefinition serviceDefinition;

    private MaerskPortPairBuilder builder;

    @BeforeEach
    public void setUp() {
        lenient().when(serviceDefinition.getScacs()).thenReturn(List.of("MAEU", "SEJJ", "SAFM"));
        builder = new MaerskPortPairBuilder(serviceDefinition, maerskLocationClient);
    }

    @Test
    public void testBuildRequestFromPortPair_ValidPortPair() {
        PortPair portPair = new PortPair();
        portPair.setLoadPortUnCode("USNYC");
        portPair.setDestinationPortUnCode("GBLON");
        portPair.setScac("MAEU");

        MaerskLocation originLocation = MaerskLocation.builder()
                .unLocationCode("USNYC")
                .cityName("New York")
                .countryCode("US")
                .build();

        MaerskLocation destLocation = MaerskLocation.builder()
                .unLocationCode("GBLON")
                .cityName("London")
                .countryCode("GB")
                .build();

        when(maerskLocationClient.resolveLocation("USNYC")).thenReturn(originLocation);
        when(maerskLocationClient.resolveLocation("GBLON")).thenReturn(destLocation);

        Map<String, Object> result = builder.buildRequestFromPortPair(portPair);

        assertNotNull(result);
        assertEquals("USNYC", result.get("collectionOriginUNLocationCode"));
        assertEquals("New York", result.get("collectionOriginCityName"));
        assertEquals("US", result.get("collectionOriginCountryCode"));
        assertEquals("GBLON", result.get("deliveryDestinationUNLocationCode"));
        assertEquals("London", result.get("deliveryDestinationCityName"));
        assertEquals("GB", result.get("deliveryDestinationCountryCode"));
        assertEquals("MAEU", result.get("vesselOperatorCarrierCode"));
        assertEquals("P8W", result.get("dateRange"));
    }

    @Test
    public void testBuildRequestFromPortPair_NullOriginLocation() {
        PortPair portPair = new PortPair();
        portPair.setLoadPortUnCode("UNKNOWN");
        portPair.setDestinationPortUnCode("GBLON");
        portPair.setScac("MAEU");

        when(maerskLocationClient.resolveLocation("UNKNOWN")).thenReturn(null);

        Map<String, Object> result = builder.buildRequestFromPortPair(portPair);

        assertNull(result);
    }

    @Test
    public void testBuildRequestFromPortPair_NullDestinationLocation() {
        PortPair portPair = new PortPair();
        portPair.setLoadPortUnCode("USNYC");
        portPair.setDestinationPortUnCode("UNKNOWN");
        portPair.setScac("MAEU");

        MaerskLocation originLocation = MaerskLocation.builder()
                .unLocationCode("USNYC")
                .cityName("New York")
                .countryCode("US")
                .build();

        when(maerskLocationClient.resolveLocation("USNYC")).thenReturn(originLocation);
        when(maerskLocationClient.resolveLocation("UNKNOWN")).thenReturn(null);

        Map<String, Object> result = builder.buildRequestFromPortPair(portPair);

        assertNull(result);
    }

    @Test
    public void testGetScacs_ReturnsCorrectScacs() {
        List<String> scacs = builder.getScacs();

        assertNotNull(scacs);
        assertEquals(3, scacs.size());
        assertTrue(scacs.contains("MAEU"));
        assertTrue(scacs.contains("SEJJ"));
        assertTrue(scacs.contains("SAFM"));
    }

    @Test
    public void testBuildJsonRequestFromPortPair_ValidPortPair() {
        PortPair portPair = new PortPair();
        portPair.setLoadPortUnCode("USNYC");
        portPair.setDestinationPortUnCode("GBLON");
        portPair.setScac("MAEU");

        MaerskLocation originLocation = MaerskLocation.builder()
                .unLocationCode("USNYC")
                .cityName("New York")
                .countryCode("US")
                .build();

        MaerskLocation destLocation = MaerskLocation.builder()
                .unLocationCode("GBLON")
                .cityName("London")
                .countryCode("GB")
                .build();

        when(maerskLocationClient.resolveLocation("USNYC")).thenReturn(originLocation);
        when(maerskLocationClient.resolveLocation("GBLON")).thenReturn(destLocation);

        String result = builder.buildJsonRequestFromPortPair(portPair);

        assertNotNull(result);
        assertTrue(result.contains("collectionOriginUNLocationCode"));
        assertTrue(result.contains("deliveryDestinationUNLocationCode"));
        assertTrue(result.contains("USNYC"));
        assertTrue(result.contains("GBLON"));
        assertTrue(result.contains("New York"));
        assertTrue(result.contains("London"));
        assertTrue(result.contains("P8W"));
    }

    @Test
    public void testBuildJsonRequestFromPortPair_NullRequest() {
        PortPair portPair = new PortPair();
        portPair.setLoadPortUnCode("UNKNOWN");
        portPair.setDestinationPortUnCode("GBLON");

        when(maerskLocationClient.resolveLocation(anyString())).thenReturn(null);

        String result = builder.buildJsonRequestFromPortPair(portPair);

        assertNull(result);
    }

    @Test
    public void testConstants() {
        assertEquals("collectionOriginUNLocationCode", MaerskPortPairBuilder.MAERSK_ORIGIN_PORT);
        assertEquals("collectionOriginCityName", MaerskPortPairBuilder.MAERSK_ORIGIN_CITY_NAME);
        assertEquals("collectionOriginCountryCode", MaerskPortPairBuilder.MAERSK_ORIGIN_COUNTRY_CODE);
        assertEquals("deliveryDestinationUNLocationCode", MaerskPortPairBuilder.MAERSK_DESTINATION_PORT);
        assertEquals("deliveryDestinationCityName", MaerskPortPairBuilder.MAERSK_DESTINATION_CITY_NAME);
        assertEquals("deliveryDestinationCountryCode", MaerskPortPairBuilder.MAERSK_DESTINATION_COUNTRY_CODE);
        assertEquals("vesselOperatorCarrierCode", MaerskPortPairBuilder.VESSEL_OPERATOR_CARRIER_CODE);
        assertEquals("dateRange", MaerskPortPairBuilder.DATE_RANGE);
        assertEquals("P8W", MaerskPortPairBuilder.DATE_RANGE_VALUE);
    }
}

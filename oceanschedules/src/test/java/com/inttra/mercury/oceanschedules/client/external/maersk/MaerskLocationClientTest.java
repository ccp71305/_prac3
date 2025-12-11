package com.inttra.mercury.oceanschedules.client.external.maersk;

import com.inttra.mercury.oceanschedules.client.SimpleClient;
import com.inttra.mercury.oceanschedules.client.external.maersk.model.MaerskLocation;
import com.inttra.mercury.oceanschedules.config.ExternalServiceDefinition;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MultivaluedMap;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.inttra.mercury.oceanschedules.util.SharedConstants.MAERSK_LOCATION_KEY;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class MaerskLocationClientTest {

    @Mock
    private SimpleClient simpleClient;

    @Mock
    private ExternalServiceDefinition serviceDefinition;

    private MaerskLocationClient maerskLocationClient;

    @BeforeEach
    public void setUp() {
        lenient().when(serviceDefinition.getMethod()).thenReturn("GET");
        lenient().when(serviceDefinition.getUri()).thenReturn("http://test.maersk.com/api");
        lenient().when(serviceDefinition.getName()).thenReturn("MaerskLocation");
        lenient().when(serviceDefinition.getHeaders()).thenReturn(new HashMap<>());
    }

    @Test
    public void testResolveLocation_ValidUnlocCode() {
        MaerskLocation expectedLocation = MaerskLocation.builder()
                .unLocationCode("USNYC")
                .cityName("New York")
                .countryCode("US")
                .countryName("United States")
                .build();

        List<MaerskLocation> locations = new ArrayList<>();
        locations.add(expectedLocation);

        when(simpleClient.get(anyString(), any(MultivaluedMap.class), anyInt(), 
                any(MultivaluedMap.class), any(GenericType.class)))
                .thenReturn(locations);

        maerskLocationClient = new MaerskLocationClient(serviceDefinition, simpleClient);
        MaerskLocation result = maerskLocationClient.resolveLocation("USNYC");

        assertNotNull(result);
        assertEquals("USNYC", result.getUnLocationCode());
        assertEquals("New York", result.getCityName());
        assertEquals("US", result.getCountryCode());
    }

    @Test
    public void testResolveLocation_EmptyUnlocCode() {
        maerskLocationClient = new MaerskLocationClient(serviceDefinition, simpleClient);
        MaerskLocation result = maerskLocationClient.resolveLocation("");

        assertNull(result);
    }

    @Test
    public void testResolveLocation_NullUnlocCode() {
        maerskLocationClient = new MaerskLocationClient(serviceDefinition, simpleClient);
        MaerskLocation result = maerskLocationClient.resolveLocation(null);

        assertNull(result);
    }

    @Test
    public void testResolveLocation_EmptyResponse() {
        when(simpleClient.get(anyString(), any(MultivaluedMap.class), anyInt(), 
                any(MultivaluedMap.class), any(GenericType.class)))
                .thenReturn(new ArrayList<>());

        maerskLocationClient = new MaerskLocationClient(serviceDefinition, simpleClient);
        MaerskLocation result = maerskLocationClient.resolveLocation("UNKNOWN");

        assertNull(result);
    }

    @Test
    public void testResolveLocation_NullResponse() {
        when(simpleClient.get(anyString(), any(MultivaluedMap.class), anyInt(), 
                any(MultivaluedMap.class), any(GenericType.class)))
                .thenReturn(null);

        maerskLocationClient = new MaerskLocationClient(serviceDefinition, simpleClient);
        MaerskLocation result = maerskLocationClient.resolveLocation("UNKNOWN");

        assertNull(result);
    }

    @Test
    public void testResolveLocation_ExceptionThrown() {
        when(simpleClient.get(anyString(), any(MultivaluedMap.class), anyInt(), 
                any(MultivaluedMap.class), any(GenericType.class)))
                .thenThrow(new RuntimeException("API Error"));

        maerskLocationClient = new MaerskLocationClient(serviceDefinition, simpleClient);
        MaerskLocation result = maerskLocationClient.resolveLocation("USNYC");

        assertNull(result);
    }

    @Test
    public void testConstructor_WithPostMethod() {
        when(serviceDefinition.getMethod()).thenReturn("POST");

        maerskLocationClient = new MaerskLocationClient(serviceDefinition, simpleClient);

        assertNotNull(maerskLocationClient);
    }

    @Test
    public void testConstructor_WithInvalidMethod() {
        when(serviceDefinition.getMethod()).thenReturn("INVALID");
        when(serviceDefinition.getName()).thenReturn("TestService");

        try {
            maerskLocationClient = new MaerskLocationClient(serviceDefinition, simpleClient);
        } catch (IllegalArgumentException e) {
            assertNotNull(e);
            assertEquals("Invalid method type INVALID was given for External Service Config TestService", 
                    e.getMessage());
        }
    }
}

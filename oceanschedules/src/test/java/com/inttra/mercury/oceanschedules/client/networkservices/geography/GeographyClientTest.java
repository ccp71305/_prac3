package com.inttra.mercury.oceanschedules.client.networkservices.geography;

import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.oceanschedules.client.networkservices.NetworkServiceClient;
import com.inttra.mercury.oceanschedules.client.networkservices.geography.model.Geography;
import com.inttra.mercury.oceanschedules.client.networkservices.geography.model.GeographyIdentifier;
import com.inttra.mercury.oceanschedules.client.networkservices.geography.model.LocationIdentifierAssociation;
import com.inttra.mercury.oceanschedules.client.networkservices.geography.model.LocationIdentifierType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MultivaluedHashMap;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class GeographyClientTest {

    private static final GenericType<List<Geography>> GEOGRAPHY_LIST_TYPE = new GenericType<List<Geography>>() {
    };

    @Mock
    NetworkServiceClient networkServiceClient;

    ServiceDefinition geographyServiceDefinition = new ServiceDefinition();
    GeographyClient geographyClient;

    @BeforeEach
    public void setUp() {
        geographyServiceDefinition.setUri("https://api-alpha.inttra.com/network/reference/geography");
        geographyServiceDefinition.setName("geography");
        geographyClient = new GeographyClient(geographyServiceDefinition, networkServiceClient);
    }

    @Test
    public void getGeoLocationDataByCode() {

        Map<String, List<Geography>> geoMap = createGeographyList(1, "USNYC");
        String key = geoMap.keySet().stream().findFirst().get();
        List<Geography> value = geoMap.values().stream().findFirst().get();
        
        when(networkServiceClient.get(eq(key), any(MultivaluedHashMap.class), eq(GEOGRAPHY_LIST_TYPE))).thenReturn(value);
        
        Optional<Geography> actualGeography = geographyClient.getGeoLocationDataByCode("USNYC");
        assertEquals(value.get(0), actualGeography.get());
    }

    @Test
    public void buildGeographyMap() {
        Map<String, List<Geography>> geoMap1 = createGeographyList(1, "USNYC");
        Map<String, List<Geography>> geoMap2 = createGeographyList(2, "AUMEL");
        Map<String, List<Geography>> geoMap3 = createGeographyList(3, "SGSIN");
        
        String key1 = geoMap1.keySet().stream().findFirst().get();
        List<Geography> value1 = geoMap1.values().stream().findFirst().get();
        String key2 = geoMap2.keySet().stream().findFirst().get();
        List<Geography> value2 = geoMap2.values().stream().findFirst().get();
        String key3 = geoMap3.keySet().stream().findFirst().get();
        List<Geography> value3 = geoMap3.values().stream().findFirst().get();
        
        when(networkServiceClient.get(eq(key1), any(MultivaluedHashMap.class), eq(GEOGRAPHY_LIST_TYPE))).thenReturn(value1);
        when(networkServiceClient.get(eq(key2), any(MultivaluedHashMap.class), eq(GEOGRAPHY_LIST_TYPE))).thenReturn(value2);
        when(networkServiceClient.get(eq(key3), any(MultivaluedHashMap.class), eq(GEOGRAPHY_LIST_TYPE))).thenReturn(value3);
        
        Set<String> unLocCodes = new HashSet<>(Arrays.asList("USNYC", "AUMEL", "SGSIN"));
        Map<String, Geography> actualGeographyMap = geographyClient.buildGeographyMap(unLocCodes);
        assertEquals(3, actualGeographyMap.size());
    }

    /**
     * Create a map where the url is the key and the list of Geography objects is the value
     * Used to mock the request/response of a call to Geography API
     */
    private Map<String, List<Geography>> createGeographyList(int id, String unLocCode) {
        Map<String, List<Geography>> geoMap = new HashMap<>();
        Geography geography = new Geography();
        geography.setUnLocode(unLocCode);
        geography.setLocationId(id);
        geography.setIdentifierAssociations(new ArrayList<>());
        LocationIdentifierAssociation locationIdentifierAssociation = new LocationIdentifierAssociation();
        locationIdentifierAssociation.setActive(true);
        locationIdentifierAssociation.setValue(unLocCode + "_alt1");
        geography.getIdentifierAssociations().add(locationIdentifierAssociation);

        geography.setIdentifiers(new ArrayList<>());
        GeographyIdentifier<LocationIdentifierType> geographyIdentifier = new GeographyIdentifier<>();
        geographyIdentifier.setId(id);
        geographyIdentifier.setType(LocationIdentifierType.UNLOCODE);
        geographyIdentifier.setValue(unLocCode);
        geography.getIdentifiers().add(geographyIdentifier);

        java.util.Date date = java.sql.Date.valueOf(LocalDate.now().plusMonths(360));
        geographyIdentifier = new GeographyIdentifier<>();
        geographyIdentifier.setId(id * -1);
        geographyIdentifier.setType(LocationIdentifierType.UNLOCODE);
        geographyIdentifier.setValue(unLocCode + "_alt2");
        geographyIdentifier.setEffectiveUntilUtc(date);
        geography.getIdentifiers().add(geographyIdentifier);

        List<Geography> geoList = Arrays.asList(geography);
        String url = geographyServiceDefinition.getUri();
        if (!url.endsWith("/")) {
            url = url + "/";
        }
        url = url + unLocCode;
        geoMap.put(url, geoList);
        return geoMap;
    }

    @Test
    public void getAllAlternateIdentifiers() {
        Map<String, List<Geography>> geoMap = createGeographyList(1, "USNYC");
        String key = geoMap.keySet().stream().findFirst().get();
        List<Geography> value = geoMap.values().stream().findFirst().get();
        
        when(networkServiceClient.get(eq(key), any(MultivaluedHashMap.class), eq(GEOGRAPHY_LIST_TYPE))).thenReturn(value);
        
        Optional<Geography> actualGeography = geographyClient.getGeoLocationDataByCode("USNYC");
        assertEquals(3, actualGeography.get().getIdentifiersAndAssociations().size());
        assertTrue(actualGeography.get().getIdentifiersAndAssociations().contains("USNYC"));
        assertTrue(actualGeography.get().getIdentifiersAndAssociations().contains("USNYC_alt1"));
        assertTrue(actualGeography.get().getIdentifiersAndAssociations().contains("USNYC_alt2"));

    }

    @Test
    public void getAllAlternateIdentifiersWithInactiveIdentifier() {
        Map<String, List<Geography>> geoMap = createGeographyList(1, "USNYC");
        Calendar calendar = Calendar.getInstance();
        calendar.set(2020, Calendar.APRIL,1);
        GeographyIdentifier<LocationIdentifierType> geographyIdentifier = new GeographyIdentifier<>();
        geographyIdentifier.setId(100);
        geographyIdentifier.setType(LocationIdentifierType.UNLOCODE);
        geographyIdentifier.setValue("inactive");
        geographyIdentifier.setEffectiveUntilUtc(calendar.getTime());
        geoMap.forEach((key, value) -> value.get(0).getIdentifiers().add(geographyIdentifier));

        String key = geoMap.keySet().stream().findFirst().get();
        List<Geography> value = geoMap.values().stream().findFirst().get();
        
        when(networkServiceClient.get(eq(key), any(MultivaluedHashMap.class), eq(GEOGRAPHY_LIST_TYPE))).thenReturn(value);
        
        Optional<Geography> actualGeography = geographyClient.getGeoLocationDataByCode("USNYC");
        assertEquals(3, actualGeography.get().getIdentifiers().size());
        assertEquals(1, actualGeography.get().getIdentifierAssociations().size());

        assertEquals(3, actualGeography.get().getIdentifiersAndAssociations().size());
        assertTrue(actualGeography.get().getIdentifiersAndAssociations().contains("USNYC"));
        assertTrue(actualGeography.get().getIdentifiersAndAssociations().contains("USNYC_alt1"));
        assertTrue(actualGeography.get().getIdentifiersAndAssociations().contains("USNYC_alt2"));
    }

    @Test
    public void getAllAlternateIdentifiersWithInactiveAssociation() {
        Map<String, List<Geography>> geoMap = createGeographyList(1, "USNYC");

        LocationIdentifierAssociation locationIdentifierAssociation = new LocationIdentifierAssociation();
        locationIdentifierAssociation.setActive(false);
        locationIdentifierAssociation.setValue("inactive");
        geoMap.forEach((key, value) -> value.get(0).getIdentifierAssociations().add(locationIdentifierAssociation));

        String key = geoMap.keySet().stream().findFirst().get();
        List<Geography> value = geoMap.values().stream().findFirst().get();
        
        when(networkServiceClient.get(eq(key), any(MultivaluedHashMap.class), eq(GEOGRAPHY_LIST_TYPE))).thenReturn(value);
        
        Optional<Geography> actualGeography = geographyClient.getGeoLocationDataByCode("USNYC");
        assertEquals(2, actualGeography.get().getIdentifiers().size());
        assertEquals(2, actualGeography.get().getIdentifierAssociations().size());

        assertEquals(3, actualGeography.get().getIdentifiersAndAssociations().size());
        assertTrue(actualGeography.get().getIdentifiersAndAssociations().contains("USNYC"));
        assertTrue(actualGeography.get().getIdentifiersAndAssociations().contains("USNYC_alt1"));
        assertTrue(actualGeography.get().getIdentifiersAndAssociations().contains("USNYC_alt2"));
    }
}


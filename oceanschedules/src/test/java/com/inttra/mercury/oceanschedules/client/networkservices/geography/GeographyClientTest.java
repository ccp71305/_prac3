package com.inttra.mercury.oceanschedules.client.networkservices.geography;

import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.oceanschedules.client.networkservices.NetworkServiceClient;
import com.inttra.mercury.oceanschedules.client.networkservices.geography.model.Geography;
import mockit.Expectations;
import mockit.Mocked;
import mockit.integration.junit4.JMockit;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import javax.ws.rs.core.GenericType;
import javax.ws.rs.core.MultivaluedHashMap;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.junit.Assert.assertEquals;

@RunWith(JMockit.class)
public class GeographyClientTest {

    private static final GenericType<List<Geography>> GEOGRAPHY_LIST_TYPE = new GenericType<List<Geography>>() {};

    @Mocked
    NetworkServiceClient networkServiceClient;

    ServiceDefinition  geographyServiceDefinition = new ServiceDefinition();
    GeographyClient geographyClient;

    @Before
    public void setUp() throws Exception {
        geographyServiceDefinition.setUri("https://api-alpha.inttra.com/network/reference/geography");
        geographyServiceDefinition.setName("geography");
        geographyClient = new GeographyClient(geographyServiceDefinition, networkServiceClient);
    }

    @Test
    public void getGeoLocationDataByCode() {

        Map<String, List<Geography>> geoMap = createGeographyList(1, "USNYC");
        new Expectations() {{
            networkServiceClient.get(geoMap.keySet().stream().findFirst().get(), (MultivaluedHashMap)any, GEOGRAPHY_LIST_TYPE);
            result = geoMap.values().stream().findFirst().get();
        }};
        Optional<Geography> actualGeography = geographyClient.getGeoLocationDataByCode("USNYC");
        assertEquals(geoMap.values().stream().findFirst().get().get(0), actualGeography.get());
    }

    @Test
    public void buildGeographyMap() {
        Map<String, List<Geography>> geoMap1 = createGeographyList(1, "USNYC");
        Map<String, List<Geography>> geoMap2 = createGeographyList(2, "AUMEL");
        Map<String, List<Geography>> geoMap3 = createGeographyList(3, "SGSIN");
        new Expectations() {{
            networkServiceClient.get(geoMap1.keySet().stream().findFirst().get(), (MultivaluedHashMap)any, GEOGRAPHY_LIST_TYPE);
            result = geoMap1.values().stream().findFirst().get();
            networkServiceClient.get(geoMap2.keySet().stream().findFirst().get(), (MultivaluedHashMap)any, GEOGRAPHY_LIST_TYPE);
            result = geoMap2.values().stream().findFirst().get();
            networkServiceClient.get(geoMap3.keySet().stream().findFirst().get(), (MultivaluedHashMap)any, GEOGRAPHY_LIST_TYPE);
            result = geoMap3.values().stream().findFirst().get();
        }};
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
        List<Geography> geoList = Arrays.asList(geography);
        String url = geographyServiceDefinition.getUri();
        if (!url.endsWith("/")) {
            url = url + "/";
        }
        url = url + unLocCode;
        geoMap.put(url, geoList);
        return geoMap;
    }
}
package com.inttra.mercury.oceanschedules.client.external.maersk;

import com.inttra.mercury.oceanschedules.client.SimpleClient;
import com.inttra.mercury.oceanschedules.client.external.maersk.model.MaerskLocation;
import com.inttra.mercury.oceanschedules.config.ExternalServiceDefinition;
import mockit.Expectations;
import mockit.Mocked;
import org.junit.Before;
import org.junit.Test;

import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MultivaluedMap;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

public class MaerskLocationClientTest {
    private ExternalServiceDefinition externalServiceDefinition;

    @Mocked
    private SimpleClient client;
    MaerskLocationClient maerskLocationClient;

    @Before
    public void setup() {
        externalServiceDefinition = new ExternalServiceDefinition();
        externalServiceDefinition.setName("name");
        externalServiceDefinition.setMethod("GET");
        externalServiceDefinition.setUri("URI");
        externalServiceDefinition.setRetry(1);

        maerskLocationClient = new MaerskLocationClient(externalServiceDefinition, client);
    }

    @Test
    public void getKnownLocation() {
        String unloc = "unloc";
        MaerskLocation location = newLocation("city", "US");
        List<MaerskLocation> locations = List.of(location);
        new Expectations() {{
            client.get(anyString, (MultivaluedMap<String, ?>)any, 1, (MultivaluedMap<String, Object>)any, (GenericType<?>)any);
            result = locations;
        }};

        MaerskLocation resolvedLocation = maerskLocationClient.resolveLocation(unloc);
        assertEquals(resolvedLocation, location);
    }

    @Test
    public void getUnKnownLocation() {
        String unloc = "unloc";
        new Expectations() {{
            client.get(anyString, (MultivaluedMap<String, ?>)any, 1, (MultivaluedMap<String, Object>)any, (GenericType<?>)any);
            result = null;
        }};

        MaerskLocation resolvedLocation = maerskLocationClient.resolveLocation(unloc);
        assertNull(resolvedLocation);
    }

    private MaerskLocation newLocation(String city, String country) {
        MaerskLocation maerskLocation = new MaerskLocation();
        maerskLocation.setCityName(city);
        maerskLocation.setCountryCode(country);
        return maerskLocation;
    }
}
package com.inttra.mercury.vas.networkservices.geography;

import com.google.common.cache.CacheLoader;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.vas.networkservices.NetworkClient;
import com.inttra.mercury.vas.networkservices.geography.model.Geography;
import org.junit.Before;
import org.junit.Test;

import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MultivaluedHashMap;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import java.util.Arrays;

import static com.inttra.mercury.vas.TestUtil.createGeography;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

public class GeographyClientTest {
    @Mock
    private NetworkClient networkClient;

    @Mock
    private CacheLoader cacheLoader;

    private GeographyClient geographyClient;

    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);
        ServiceDefinition serviceDefinition = new ServiceDefinition();
        serviceDefinition.setUri("some uri");
        serviceDefinition.setName("name");
        geographyClient = new GeographyClient(serviceDefinition, networkClient);
    }

    @Test
    public void getLocationByUncode() {
        Geography geography = createGeography("code");
    Mockito.when(
            networkClient.get(Mockito.anyString(),Mockito.any(MultivaluedHashMap.class), Mockito.any(GenericType.class)))
            .thenReturn(Arrays.asList(geography));
        Geography actualGeography = geographyClient.getLocationByUncode("code");
        assertEquals(geography, actualGeography);
    }

    @Test
    public void getLocationByUncodeNotFound() {
        Mockito.when(
                        networkClient.get(Mockito.anyString(),Mockito.any(MultivaluedHashMap.class), Mockito.any(GenericType.class)))
                .thenReturn(null);
        Geography actualGeography = geographyClient.getLocationByUncode("code");
        assertNull(actualGeography);
    }

    @Test
    public void getLocationByUncodeNullUncode() {
        Geography actualGeography = geographyClient.getLocationByUncode(null);
        assertNull(actualGeography);
    }

    @Test
    public void getLocationByUncodeEmptyUncode() {
        Geography actualGeography = geographyClient.getLocationByUncode("");
        assertNull(actualGeography);
    }
}

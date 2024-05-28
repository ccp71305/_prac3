package com.inttra.mercury.visibility.common.networkservices.geography;

import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.visibility.common.networkservices.NetworkServiceClient;
import com.inttra.mercury.visibility.common.networkservices.geography.model.Alias;
import mockit.Expectations;
import mockit.Mocked;
import org.junit.Before;
import org.junit.Test;

import jakarta.ws.rs.core.MultivaluedMap;
import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class GeographyAliasServiceImplTest {
    @Mocked
    private NetworkServiceClient client;

    private ServiceDefinition geoAliasServiceDef;
    private GeographyAliasServiceImpl geographyAliasService;

    @Before
    public void setup() {
        geoAliasServiceDef = new ServiceDefinition();
        geoAliasServiceDef.setName("geography-alias");
        geoAliasServiceDef.setUri("some url");
        geographyAliasService = new  GeographyAliasServiceImpl(geoAliasServiceDef, client);
    }

    @Test
    public void notFound() {
        new Expectations() {{
            client.get(anyString, (MultivaluedMap<String, Integer>)any, Alias.class);
            result = Optional.empty();
        }};
        Optional<Alias> result = geographyAliasService.getByAliasAndOwnerId("alias", 1);
        assertTrue(result.isEmpty());
    }

    @Test
    public void found() {
        Alias alias = new Alias();
        new Expectations() {{
            client.get(anyString, (MultivaluedMap<String, Integer>)any, Alias.class);
            result = Optional.of(alias);
        }};
        Optional<Alias> result = geographyAliasService.getByAliasAndOwnerId("alias", 1);
        assertEquals(alias, result.get());
    }
}
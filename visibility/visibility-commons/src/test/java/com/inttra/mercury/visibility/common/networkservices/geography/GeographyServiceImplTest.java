package com.inttra.mercury.visibility.common.networkservices.geography;

import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.visibility.common.networkservices.NetworkServiceClient;
import com.inttra.mercury.visibility.common.networkservices.geography.model.Alias;
import com.inttra.mercury.visibility.common.networkservices.geography.model.Geography;
import mockit.Expectations;
import mockit.Mocked;
import org.junit.Before;
import org.junit.Test;

import javax.ws.rs.core.GenericType;
import javax.ws.rs.core.MultivaluedMap;
import java.util.List;
import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class GeographyServiceImplTest {
    @Mocked
    private NetworkServiceClient client;

    @Mocked
    private GeographyAliasServiceImpl geographyAliasService;

    private ServiceDefinition geoServiceDef;
    private GeographyServiceImpl geographyService;

    @Before
    public void setup() {
        geoServiceDef = new ServiceDefinition();
        geoServiceDef.setName("geography");
        geoServiceDef.setUri("some url");
        geographyService = new  GeographyServiceImpl(geoServiceDef, client, geographyAliasService);
    }

    @Test
    public void codeNotFound() {
        new Expectations() {{
            client.get(anyString, (MultivaluedMap<String, Integer>)any, (GenericType<List<Geography>>)any);
            result = Optional.empty();
        }};
        Optional<Geography> result = geographyService.getByLocationCode("code");
        assertTrue(result.isEmpty());
    }

    @Test
    public void idNotFound() {
        new Expectations() {{
            client.get(anyString, null, (GenericType<Geography>)any);
            result = Optional.empty();
        }};
        Optional<Geography> result = geographyService.getById(1);
        assertTrue(result.isEmpty());
    }

    @Test
    public void aliasNotFound() {
        new Expectations() {{
            geographyAliasService.getByAliasAndOwnerId(anyString, anyInt);
            result = Optional.empty();
        }};
        Optional<Geography> result = geographyService.getByAliasAndOwnerId("alias", 1);
        assertTrue(result.isEmpty());
    }

    @Test
    public void aliasFound() {
        Alias alias = new Alias();
        alias.setRefId(2);

        Geography geography = new Geography();
        new Expectations() {{
            geographyAliasService.getByAliasAndOwnerId(anyString, anyInt);
            result = Optional.of(alias);

            client.get(anyString, null, (GenericType<Geography>)any);
            result = Optional.of(geography);
        }};
        Optional<Geography> result = geographyService.getByAliasAndOwnerId("alias", 1);
        assertEquals(geography, result.get());
    }
}

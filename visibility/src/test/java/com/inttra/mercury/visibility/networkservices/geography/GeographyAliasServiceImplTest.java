package com.inttra.mercury.visibility.networkservices.geography;

import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.visibility.networkservices.NetworkServiceClient;
import mockit.Expectations;
import mockit.Mocked;
import org.apache.ibatis.type.Alias;
import org.junit.Before;
import org.junit.Test;

import javax.ws.rs.core.MultivaluedMap;
import java.util.Optional;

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
        Optiona

    }
}
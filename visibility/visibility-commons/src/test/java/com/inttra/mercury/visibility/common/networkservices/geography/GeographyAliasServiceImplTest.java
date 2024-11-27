package com.inttra.mercury.visibility.common.networkservices.geography;

import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.visibility.common.networkservices.NetworkServiceClient;
import com.inttra.mercury.visibility.common.networkservices.geography.model.Alias;


import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class GeographyAliasServiceImplTest {
    @Mock
    private NetworkServiceClient client;
    private GeographyAliasServiceImpl geographyAliasService;

    @BeforeEach
    public void setup() {
        ServiceDefinition geoAliasServiceDef = new ServiceDefinition();
        geoAliasServiceDef.setName("geography-alias");
        geoAliasServiceDef.setUri("some url");
        geographyAliasService = new  GeographyAliasServiceImpl(geoAliasServiceDef, client);
    }

    @Test
    public void notFound() {
        when(client.get(anyString(), any(), eq(Alias.class))).thenReturn(Optional.empty());
        Optional<Alias> result = geographyAliasService.getByAliasAndOwnerId("alias", 1);
        assertTrue(result.isEmpty());
    }

    @Test
    public void found() {
        Alias alias = new Alias();
        when(client.get(anyString(), any(), eq(Alias.class))).thenReturn(Optional.of(alias));
        Optional<Alias> result = geographyAliasService.getByAliasAndOwnerId("alias", 1);
        assertEquals(alias, result.get());
    }
}
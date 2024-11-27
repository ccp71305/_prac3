package com.inttra.mercury.visibility.common.networkservices.geography;

import com.inttra.mercury.visibility.common.networkservices.geography.model.Alias;
import com.inttra.mercury.visibility.common.networkservices.geography.model.Geography;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class GeographyResolutionServiceTest {
    @Mock
    private GeographyAliasServiceImpl geographyAliasService;

    @Mock
    private GeographyServiceImpl geographyService;

    private GeographyResolutionService geographyResolutionService;

    @BeforeEach
    public void setup() {
        geographyResolutionService = new GeographyResolutionService(geographyAliasService, geographyService);
    }

    @Test
    public void aliasNotFound() {
        when(geographyAliasService.getByAliasAndOwnerId(anyString(), anyInt())).thenReturn(Optional.empty());
        Optional<Geography> result = geographyResolutionService.getGeographyByAliasAndOwner("alias", 1);
        assertTrue(result.isEmpty());
    }

    @Test
    public void aliasToGeographyFound() {
        Alias alias = new Alias();
        alias.setRefId(2);
        alias.setActive(true);

        Geography geography = new Geography();
        when(geographyAliasService.getByAliasAndOwnerId(anyString(), anyInt())).thenReturn(Optional.of(alias));
        when(geographyService.getById(anyInt())).thenReturn(Optional.of(geography));
        Optional<Geography> result = geographyResolutionService.getGeographyByAliasAndOwner("alias", 1);
        assertEquals(geography, result.get());
    }

    @Test
    public void geographyToAliasNotFound() {
        Geography geography = new Geography();
        geography.setLocationId(1);
        when(geographyAliasService.getByLocationIdAndOwnerId(anyInt(), anyInt())).thenReturn(Optional.empty());
        when(geographyService.getByLocationCode(anyString())).thenReturn(Optional.of(geography));
        Optional<Alias> result = geographyResolutionService.getAliasByUnlocCodeAndOwner("unloc", 1);
        assertTrue(result.isEmpty());
    }

    @Test
    public void geographyToAliasFound() {
        Geography geography = new Geography();
        geography.setLocationId(1);

        Alias alias = new Alias();
        alias.setRefId(1);
        alias.setAlias("alias");
        when(geographyAliasService.getByLocationIdAndOwnerId(anyInt(), anyInt())).thenReturn(Optional.of(alias));
        when(geographyService.getByLocationCode(anyString())).thenReturn(Optional.of(geography));
        Optional<Alias> result = geographyResolutionService.getAliasByUnlocCodeAndOwner("unloc", 1);
        assertEquals(alias, result.get());
    }

    @Test
    public void testGetGeographyByAliasAndOwner(){
        final Alias alias = Alias.builder().refId(1).alias("Alias").active(true).build();
        Geography geography = Geography.builder().locationId(1).build();
        when(geographyAliasService.getByAliasAndOwnerId(anyString(), anyInt())).thenReturn(Optional.of(alias));
        when(geographyService.getById(anyInt())).thenReturn(Optional.of(geography));
        Optional<Geography> result = geographyResolutionService.getGeographyByAliasAndOwner("Alias",1);
        assertTrue(result.isPresent());

        alias.setActive(false);
        result = geographyResolutionService.getGeographyByAliasAndOwner("Alias",1);
        assertTrue(result.isEmpty());
    }
}
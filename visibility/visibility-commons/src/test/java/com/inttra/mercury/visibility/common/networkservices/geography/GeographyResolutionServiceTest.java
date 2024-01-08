package com.inttra.mercury.visibility.common.networkservices.geography;

import com.inttra.mercury.visibility.common.networkservices.geography.model.Alias;
import com.inttra.mercury.visibility.common.networkservices.geography.model.Geography;
import mockit.Expectations;
import mockit.Mocked;
import org.junit.Before;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class GeographyResolutionServiceTest {
    @Mocked
    private GeographyAliasServiceImpl geographyAliasService;

    @Mocked
    private GeographyServiceImpl geographyService;

    private GeographyResolutionService geographyResolutionService;

    @Before
    public void setup() {
        geographyResolutionService = new GeographyResolutionService(geographyAliasService, geographyService);
    }

    @Test
    public void aliasNotFound() {
        new Expectations() {{
            geographyAliasService.getByAliasAndOwnerId(anyString, anyInt);
            result = Optional.empty();
        }};
        Optional<Geography> result = geographyResolutionService.getGeographyByAliasAndOwner("alias", 1);
        assertTrue(result.isEmpty());
    }

    @Test
    public void aliasToGeographyFound() {
        Alias alias = new Alias();
        alias.setRefId(2);
        alias.setActive(true);

        Geography geography = new Geography();
        new Expectations() {{
            geographyAliasService.getByAliasAndOwnerId(anyString, anyInt);
            result = Optional.of(alias);

            geographyService.getById(anyInt);
            result = Optional.of(geography);
        }};
        Optional<Geography> result = geographyResolutionService.getGeographyByAliasAndOwner("alias", 1);
        assertEquals(geography, result.get());
    }

    @Test
    public void geographyToAliasNotFound() {
        Geography geography = new Geography();
        geography.setLocationId(1);

        new Expectations() {{
            geographyService.getByLocationCode(anyString);
            result = Optional.of(geography);

            geographyAliasService.getByLocationIdAndOwnerId(anyInt, anyInt);
            result = Optional.empty();

        }};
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

        new Expectations() {{
            geographyService.getByLocationCode(anyString);
            result = Optional.of(geography);

            geographyAliasService.getByLocationIdAndOwnerId(anyInt, anyInt);
            result = Optional.of(alias);

        }};
        Optional<Alias> result = geographyResolutionService.getAliasByUnlocCodeAndOwner("unloc", 1);
        assertEquals(alias, result.get());
    }

    @Test
    public void testGetGeographyByAliasAndOwner(){
        final Alias alias = Alias.builder().refId(1).alias("Alias").active(true).build();
        Geography geography = Geography.builder().locationId(1).build();
        new Expectations() {{
            geographyAliasService.getByAliasAndOwnerId(anyString, anyInt);
            result = Optional.of(alias);
            geographyService.getById(anyInt);
            result = Optional.of(geography);
        }};

        Optional<Geography> result = geographyResolutionService.getGeographyByAliasAndOwner("Alias",1);
        assertTrue(result.isPresent());

        alias.setActive(false);
        result = geographyResolutionService.getGeographyByAliasAndOwner("Alias",1);
        assertTrue(result.isEmpty());
    }
}
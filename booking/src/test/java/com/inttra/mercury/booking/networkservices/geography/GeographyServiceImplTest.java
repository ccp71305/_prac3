package com.inttra.mercury.booking.networkservices.geography;

import com.inttra.mercury.booking.networkservices.NetworkServiceClient;
import com.inttra.mercury.booking.networkservices.alias.model.Alias;
import com.inttra.mercury.booking.networkservices.geography.model.Country;
import com.inttra.mercury.booking.networkservices.geography.model.CustomLocation;
import com.inttra.mercury.booking.networkservices.geography.model.Geography;
import com.inttra.mercury.config.ServiceDefinition;
import jakarta.ws.rs.core.GenericType;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class GeographyServiceImplTest {

    private GeographyServiceImpl geographyService;
    private NetworkServiceClient client;
    private ServiceDefinition geoDefinition;
    private ServiceDefinition geoAliasDefinition;
    private ServiceDefinition countryDefinition;
    private ServiceDefinition partnerCustomLocationDefinition;

    @BeforeEach
    public void setUp() {
        client = mock(NetworkServiceClient.class);
        geoDefinition = mock(ServiceDefinition.class);
        geoAliasDefinition = mock(ServiceDefinition.class);
        countryDefinition = mock(ServiceDefinition.class);
        partnerCustomLocationDefinition = mock(ServiceDefinition.class);

        when(geoDefinition.getUri()).thenReturn("geoUri");
        when(geoAliasDefinition.getUri()).thenReturn("geoAliasUri");
        when(countryDefinition.getUri()).thenReturn("countryUri");
        when(partnerCustomLocationDefinition.getUri()).thenReturn("partnerLocationUri");

        geographyService = new GeographyServiceImpl(
                geoDefinition,
                geoAliasDefinition,
                countryDefinition,
                partnerCustomLocationDefinition,
                client
        );
    }

    @Test
    public void testGetByLocationCode() {
        Geography geography = Geography.builder().locationId(1).build();
        when(client.get(eq("geoUri/USNYC"), any(), any(GenericType.class)))
                .thenReturn(Optional.of(Collections.singletonList(geography)));

        Optional<Geography> result = geographyService.getByLocationCode("USNYC");

        Assertions.assertTrue(result.isPresent());
        Assertions.assertEquals(1, result.get().getLocationId());
    }

    @Test
    public void testGetByAlias() {
        Alias alias = Alias.builder().refId(1).build();
        Geography geography = Geography.builder().locationId(1).build();

        when(client.get(eq("geoAliasUri/testAlias"), any(), eq(Alias.class)))
                .thenReturn(Optional.of(alias));
        when(client.get(eq("geoUri/search/1"), any(), eq(Geography.class)))
                .thenReturn(Optional.of(geography));

        Optional<Geography> result = geographyService.getByAlias("testAlias", 100);

        Assertions.assertTrue(result.isPresent());
        Assertions.assertEquals(1, result.get().getLocationId());
    }

    @Test
    public void testFindAlias() {
        Alias alias = Alias.builder().refId(1).build();
        when(client.get(eq("geoAliasUri/123/aliases"), any(), eq(Alias.class)))
                .thenReturn(Optional.of(alias));

        Optional<Alias> result = geographyService.findAlias(123, 100);

        Assertions.assertTrue(result.isPresent());
        Assertions.assertEquals(1, result.get().getRefId());
    }

    @Test
    public void testGetByLocationCodes() {
        Geography geography = Geography.builder().locationId(1).build();
        when(client.get(eq("geoUri/codes"), any(), any(GenericType.class)))
                .thenReturn(Optional.of(Collections.singletonList(geography)));

        List<Geography> result = geographyService.getByLocationCodes(Collections.singletonList("USNYC"));

        Assertions.assertEquals(1, result.size());
        Assertions.assertEquals(1, result.get(0).getLocationId());
    }

    @Test
    public void testGetCountryById() {
        Country country = Country.builder().id(1).build();
        when(client.get(eq("countryUri/1"), any(), eq(Country.class)))
                .thenReturn(Optional.of(country));

        Optional<Country> result = geographyService.getCountryById(1);

        Assertions.assertTrue(result.isPresent());
        Assertions.assertEquals(1, result.get().getId());
    }

    @Test
    public void testGetCountryByISOCode() {
        Country country = Country.builder().id(1).build();
        when(client.get(eq("countryUri"), any(), any(GenericType.class)))
                .thenReturn(Optional.of(Collections.singletonList(country)));

        Optional<Country> result = geographyService.getCountryByISOCode("US");

        Assertions.assertTrue(result.isPresent());
        Assertions.assertEquals(1, result.get().getId());
    }

    @Test
    public void testGetCountryByName() {
        Country country = Country.builder().id(1).build();
        when(client.get(eq("countryUri"), any(), any(GenericType.class)))
                .thenReturn(Optional.of(Collections.singletonList(country)));

        Optional<Country> result = geographyService.getCountryByName("United States");

        Assertions.assertTrue(result.isPresent());
        Assertions.assertEquals(1, result.get().getId());
    }

    @Test
    public void testGetPartnerCustomGeography() {
        CustomLocation customLocation = new CustomLocation(
                1,
                "USNYC",
                "Custom Location",
                123,
                "US",
                "USNYC");
        when(client.get(eq("partnerLocationUri"), any(), eq(CustomLocation.class)))
                .thenReturn(Optional.of(customLocation));

        Optional<Geography> result = geographyService.getPartnerCustomGeography("123", "USNYC");

        Assertions.assertTrue(result.isPresent());
        Assertions.assertEquals(1, result.get().getLocationId());
    }
}
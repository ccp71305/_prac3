package com.inttra.mercury.booking.networkservices.geography;

import com.inttra.mercury.booking.model.Common.Types.CountryCodeType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationIdentifierType;
import com.inttra.mercury.booking.networkservices.ServiceCache;
import com.inttra.mercury.booking.networkservices.alias.model.Alias;
import com.inttra.mercury.booking.networkservices.geography.model.Country;
import com.inttra.mercury.booking.networkservices.geography.model.Geography;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class GeographyServiceCacheTest {

    GeographyServiceCacheImpl geographyServiceCacheImpl ;

   GeographyServiceImpl geographyServiceImpl;

   ServiceCache<CountryCacheKey, Country> countryCache;

   ServiceCache<GeographyCacheKey, Geography> geographyCache;

   ServiceCache<PartnerCustomLocationCacheKey, Geography> partnerCustomLocationCache;
    
    @BeforeEach
    public void setUp() {
        geographyServiceImpl = mock(GeographyServiceImpl.class);
        countryCache = mock(ServiceCache.class);
        geographyCache = mock(ServiceCache.class);
        partnerCustomLocationCache = mock(ServiceCache.class);

        geographyServiceCacheImpl = new GeographyServiceCacheImpl(
                geographyServiceImpl,
                null,
                geographyCache,
                countryCache,
                partnerCustomLocationCache
        );
    }
    
    @Test
    public void getByLocationCodeReturnsGeographyWhenCodeExists() {
        GeographyCacheKey key = GeographyCacheKey.builder()
                .identifierType(LocationIdentifierType.UNLOC)
                .identifierValue("LOC123")
                .build();
        Geography geography = mock(Geography.class);
        when(geographyCache.getValue(key)).thenReturn(Optional.of(geography));

        Optional<Geography> result = geographyServiceCacheImpl.getByLocationCode("LOC123");

        Assertions.assertTrue(result.isPresent());
        Assertions.assertEquals(geography, result.get());
    }

    @Test
    public void getByLocationCodeReturnsEmptyWhenCodeDoesNotExist() {
        GeographyCacheKey key = GeographyCacheKey.builder()
                .identifierType(LocationIdentifierType.UNLOC)
                .identifierValue("INVALID")
                .build();
        when(geographyCache.getValue(key)).thenReturn(Optional.empty());

        Optional<Geography> result = geographyServiceCacheImpl.getByLocationCode("INVALID");

        Assertions.assertFalse(result.isPresent());
    }

    @Test
    public void getCountryByISOCodeReturnsCountryWhenCodeExists() {
        CountryCacheKey key = CountryCacheKey.builder()
                .countryCodeType(CountryCodeType.ISO)
                .countryCodeValue("US")
                .build();
        Country country = mock(Country.class);
        when(countryCache.getValue(key)).thenReturn(Optional.of(country));

        Optional<Country> result = geographyServiceCacheImpl.getCountryByISOCode("US");

        Assertions.assertTrue(result.isPresent());
        Assertions.assertEquals(country, result.get());
    }

    @Test
    public void getCountryByISOCodeReturnsEmptyWhenCodeDoesNotExist() {
        CountryCacheKey key = CountryCacheKey.builder()
                .countryCodeType(CountryCodeType.ISO)
                .countryCodeValue("INVALID")
                .build();
        when(countryCache.getValue(key)).thenReturn(Optional.empty());

        Optional<Country> result = geographyServiceCacheImpl.getCountryByISOCode("INVALID");

        Assertions.assertFalse(result.isPresent());
    }

    @Test
    public void getPartnerCustomGeographyReturnsGeographyWhenValidInputsProvided() {
        PartnerCustomLocationCacheKey key = PartnerCustomLocationCacheKey.builder()
                .inttraCompanyId("COMP123")
                .unlocCode("LOC456")
                .build();
        Geography geography = mock(Geography.class);
        when(partnerCustomLocationCache.getValue(key)).thenReturn(Optional.of(geography));

        Optional<Geography> result = geographyServiceCacheImpl.getPartnerCustomGeography("COMP123", "LOC456");

        Assertions.assertTrue(result.isPresent());
        Assertions.assertEquals(geography, result.get());
    }

    @Test
    public void getPartnerCustomGeographyReturnsEmptyWhenInputsAreInvalid() {
        PartnerCustomLocationCacheKey key = PartnerCustomLocationCacheKey.builder()
                .inttraCompanyId("INVALID")
                .unlocCode("INVALID")
                .build();
        when(partnerCustomLocationCache.getValue(key)).thenReturn(Optional.empty());

        Optional<Geography> result = geographyServiceCacheImpl.getPartnerCustomGeography("INVALID", "INVALID");

        Assertions.assertFalse(result.isPresent());
    }

    @Test
    public void getByAliasReturnsGeographyWhenAliasAndOwnerIdExist() {
        GeographyCacheKey key = GeographyCacheKey.builder()
                .identifierType(LocationIdentifierType.PartnerAlias)
                .identifierValue("ALIAS123")
                .ownerId(1)
                .build();
        Geography geography = mock(Geography.class);
        when(geographyCache.getValue(key)).thenReturn(Optional.of(geography));

        Optional<Geography> result = geographyServiceCacheImpl.getByAlias("ALIAS123", 1);

        Assertions.assertTrue(result.isPresent());
        Assertions.assertEquals(geography, result.get());
    }

    @Test
    public void getByAliasReturnsEmptyWhenAliasOrOwnerIdDoNotExist() {
        GeographyCacheKey key = GeographyCacheKey.builder()
                .identifierType(LocationIdentifierType.PartnerAlias)
                .identifierValue("INVALID")
                .ownerId(999)
                .build();
        when(geographyCache.getValue(key)).thenReturn(Optional.empty());

        Optional<Geography> result = geographyServiceCacheImpl.getByAlias("INVALID", 999);

        Assertions.assertFalse(result.isPresent());
    }

    @Test
    public void getCountryByNameReturnsCountryWhenNameExists() {
        CountryCacheKey key = CountryCacheKey.builder()
                .countryName("United States")
                .build();
        Country country = mock(Country.class);
        when(countryCache.getValue(key)).thenReturn(Optional.of(country));

        Optional<Country> result = geographyServiceCacheImpl.getCountryByName("United States");

        Assertions.assertTrue(result.isPresent());
        Assertions.assertEquals(country, result.get());
    }

    @Test
    public void getCountryByNameReturnsEmptyWhenNameDoesNotExist() {
        CountryCacheKey key = CountryCacheKey.builder()
                .countryName("InvalidCountry")
                .build();
        when(countryCache.getValue(key)).thenReturn(Optional.empty());

        Optional<Country> result = geographyServiceCacheImpl.getCountryByName("InvalidCountry");

        Assertions.assertFalse(result.isPresent());
    }

    @Test
    public void getGeographyByIdReturnsGeographyWhenIdExists() {
        GeographyCacheKey key = GeographyCacheKey.builder()
                .geographyId(123)
                .build();
        Geography geography = mock(Geography.class);
        when(geographyCache.getValue(key)).thenReturn(Optional.of(geography));

        Optional<Geography> result = geographyServiceCacheImpl.getGeographyById(123);

        Assertions.assertTrue(result.isPresent());
        Assertions.assertEquals(geography, result.get());
    }

    @Test
    public void getGeographyByIdReturnsEmptyWhenIdDoesNotExist() {
        GeographyCacheKey key = GeographyCacheKey.builder()
                .geographyId(999)
                .build();
        when(geographyCache.getValue(key)).thenReturn(Optional.empty());

        Optional<Geography> result = geographyServiceCacheImpl.getGeographyById(999);

        Assertions.assertFalse(result.isPresent());
    }

    @Test
    public void getByLocationCodeHandlesNullCode() {
        Optional<Geography> result = geographyServiceCacheImpl.getByLocationCode(null);

        Assertions.assertFalse(result.isPresent());
    }

    @Test
    public void getByAliasHandlesNullAlias() {
        Optional<Geography> result = geographyServiceCacheImpl.getByAlias(null, 1);

        Assertions.assertFalse(result.isPresent());
    }

    @Test
    public void getByAliasHandlesNegativeOwnerId() {
        Optional<Geography> result = geographyServiceCacheImpl.getByAlias("ALIAS123", -1);

        Assertions.assertFalse(result.isPresent());
    }

    @Test
    public void findAliasDelegatesToService() {
        int locationId = 123;
        int ownerId = 456;
        Alias alias = mock(Alias.class);
        when(geographyServiceImpl.findAlias(locationId, ownerId)).thenReturn(Optional.of(alias));

        Optional<Alias> result = geographyServiceCacheImpl.findAlias(locationId, ownerId);

        Assertions.assertTrue(result.isPresent());
        Assertions.assertEquals(alias, result.get());
    }

    @Test
    public void getByLocationCodesDelegatesToService() {
        List<String> codes = List.of("LOC1", "LOC2");
        List<Geography> geographies = List.of(mock(Geography.class));
        when(geographyServiceImpl.getByLocationCodes(codes)).thenReturn(geographies);

        List<Geography> result = geographyServiceCacheImpl.getByLocationCodes(codes);

        Assertions.assertEquals(geographies, result);
    }

    @Test
    public void getCountryByIdHandlesNullId() {
        Optional<Country> result = geographyServiceCacheImpl.getCountryById(null);

        Assertions.assertFalse(result.isPresent());
    }

    @Test
    public void getCountryByISOCodeHandlesNullCode() {
        Optional<Country> result = geographyServiceCacheImpl.getCountryByISOCode(null);

        Assertions.assertFalse(result.isPresent());
    }

    @Test
    public void getCountryByNameHandlesNullName() {
        Optional<Country> result = geographyServiceCacheImpl.getCountryByName(null);

        Assertions.assertFalse(result.isPresent());
    }

    @Test
    public void getPartnerCustomGeographyHandlesNullInputs() {
        Optional<Geography> result = geographyServiceCacheImpl.getPartnerCustomGeography(null, null);

        Assertions.assertFalse(result.isPresent());
    }

    @Test
    public void getPartnerCustomGeographyHandlesEmptyInputs() {
        Optional<Geography> result = geographyServiceCacheImpl.getPartnerCustomGeography("", "");

        Assertions.assertFalse(result.isPresent());
    }
}

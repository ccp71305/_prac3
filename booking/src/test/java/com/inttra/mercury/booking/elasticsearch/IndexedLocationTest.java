package com.inttra.mercury.booking.elasticsearch;

import com.inttra.mercury.booking.model.Common.Types.CountryCodeType;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.LocationAdditionalInfo;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationIdentifierType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationType;
import com.inttra.mercury.booking.networkservices.geography.model.Country;
import com.inttra.mercury.booking.networkservices.geography.model.CountryIdentifier;
import com.inttra.mercury.booking.networkservices.geography.model.CountryIdentifierType;
import com.inttra.mercury.booking.networkservices.geography.model.Geography;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.Collections;

public class IndexedLocationTest {
    @Test
    public void constructor_populatesFieldsWhenLocationAdditionalInfoIsProvided() {
        Geography geography = Mockito.mock(Geography.class);
        Mockito.when(geography.getLocationName()).thenReturn("Test City");
        Mockito.when(geography.getUnLocode()).thenReturn("UNLOC123");
        Mockito.when(geography.getSubdivisionName()).thenReturn("Test Subdivision");
        Mockito.when(geography.getCountryName()).thenReturn("Test Country");

        Country country = Mockito.mock(Country.class);
        Mockito.when(country.getStandardName()).thenReturn("Test Country");
        Mockito.when(country.getIdentifiers()).thenReturn(Collections.singletonList(
                new CountryIdentifier(1,"US",CountryIdentifierType.ISOAlpha2)
        ));

        LocationAdditionalInfo locationAdditionalInfo = Mockito.mock(LocationAdditionalInfo.class);
        Mockito.when(locationAdditionalInfo.getGeography()).thenReturn(geography);
        Mockito.when(locationAdditionalInfo.getCountry()).thenReturn(country);

        IndexedLocation indexedLocation = new IndexedLocation(null, locationAdditionalInfo);

        Assertions.assertEquals("Test City", indexedLocation.getCity());
        Assertions.assertEquals(LocationIdentifierType.UNLOC, indexedLocation.getIdentifierType());
        Assertions.assertEquals("UNLOC123", indexedLocation.getIdentifierValue());
        Assertions.assertEquals("Test Subdivision", indexedLocation.getSubdivision());
        Assertions.assertEquals("Test Country", indexedLocation.getCountryName());
        Assertions.assertEquals("ISOAlpha2", indexedLocation.getCountryCodeType());
        Assertions.assertEquals("US", indexedLocation.getCountryCodeValue());
    }

    @Test
    public void constructor_populatesFieldsWhenLocationIsProvided() {
        Location location = Mockito.mock(Location.class);
        Mockito.when(location.getCity()).thenReturn("Test City");
        Mockito.when(location.getIdentifierType()).thenReturn(LocationIdentifierType.UNLOC);
        Mockito.when(location.getIdentifierValue()).thenReturn("UNLOC123");
        Mockito.when(location.getLocationResolvedAlias()).thenReturn("Alias");
        Mockito.when(location.getLocationSystemLiteral()).thenReturn("Literal");
        Mockito.when(location.getLocationType()).thenReturn(LocationType.PlaceOfReceipt);
        Mockito.when(location.getSubdivision()).thenReturn("Test Subdivision");

        com.inttra.mercury.booking.model.Common.Artifacts.Country locationCountry = Mockito.mock(com.inttra.mercury.booking.model.Common.Artifacts.Country.class);
        Mockito.when(locationCountry.getCountryCodeType()).thenReturn(CountryCodeType.ISO);
        Mockito.when(locationCountry.getCountryCodeValue()).thenReturn("TC");
        Mockito.when(locationCountry.getCountryName()).thenReturn("Test Country");
        Mockito.when(location.getCountry()).thenReturn(locationCountry);

        IndexedLocation indexedLocation = new IndexedLocation(location, null);

        Assertions.assertEquals("Test City", indexedLocation.getCity());
        Assertions.assertEquals(LocationIdentifierType.UNLOC, indexedLocation.getIdentifierType());
        Assertions.assertEquals("UNLOC123", indexedLocation.getIdentifierValue());
        Assertions.assertEquals("Alias", indexedLocation.getLocationResolvedAlias());
        Assertions.assertEquals("Literal", indexedLocation.getLocationSystemLiteral());
        Assertions.assertEquals(LocationType.PlaceOfReceipt, indexedLocation.getLocationType());
        Assertions.assertEquals("Test Subdivision", indexedLocation.getSubdivision());
        Assertions.assertEquals("ISO", indexedLocation.getCountryCodeType());
        Assertions.assertEquals("TC", indexedLocation.getCountryCodeValue());
        Assertions.assertEquals("Test Country", indexedLocation.getCountryName());
    }
    
}

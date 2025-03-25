package com.inttra.mercury.booking.enrichment;


import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.Common.Artifacts.Charge;
import com.inttra.mercury.booking.model.Common.Artifacts.Leg;
import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.LocationAdditionalInfo;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationIdentifierType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationType;
import com.inttra.mercury.booking.networkservices.geography.GeographyService;
import com.inttra.mercury.booking.networkservices.geography.model.Country;
import com.inttra.mercury.booking.networkservices.geography.model.CountryIdentifier;
import com.inttra.mercury.booking.networkservices.geography.model.CountryIdentifierType;
import com.inttra.mercury.booking.networkservices.geography.model.Geography;
import com.inttra.mercury.booking.networkservices.participant.NetworkParticipantService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

public class LocationEnrichmentTest {

    private NetworkParticipantService networkParticipantService;
    private GeographyService geographyService;
    private LocationEnrichment locationEnrichment;

    private static final String carrierId = "10001";
    private static final String bookerId = "10002";
    private static final int countryId = 100;

    private Location headerLocationWithUnloc;
    private Location headerLocationWithCustomLocation;
    private Location legLocation;
    private Location chargeLocation;
    private Country country;

    @BeforeEach
    public void setUp() {
        this.networkParticipantService = mock(NetworkParticipantService.class);
        this.geographyService = mock(GeographyService.class);
        this.locationEnrichment = new LocationEnrichment(geographyService, networkParticipantService);

        headerLocationWithUnloc = Location.builder().locationType(LocationType.PlaceOfReceipt)
                .identifierValue("USNYC")
                .identifierType(LocationIdentifierType.UNLOC)
                .build();

        headerLocationWithCustomLocation = Location.builder().locationType(LocationType.PlaceOfDelivery)
                .identifierValue("USCUS1")
                .identifierType(LocationIdentifierType.UNLOC)
                .build();

        legLocation = Location.builder().locationType(LocationType.PlaceOfDelivery)
                .identifierValue("ALIAS")
                .identifierType(LocationIdentifierType.PartnerAlias)
                .build();

        chargeLocation = Location.builder().locationType(LocationType.PlaceOfPayment)
                .identifierValue("USNYC")
                .identifierType(LocationIdentifierType.UNLOC)
                .build();

        country = Country.builder()
                .id(countryId)
                .standardName("US")
                .status("Active")
                .identifiers(Collections.singletonList(CountryIdentifier.builder().type(CountryIdentifierType.ISOAlpha2).value("US").build()))
                .build();

        when(networkParticipantService.getByInttraCompanyId(anyString())).thenReturn(Optional.ofNullable(NetworkParticipant.builder().id(111).build()));

    }

    @Test
    public void testLocationEnrichment(){
        Geography geography = getDummyGeography("USNYC");
        BookingRequestContract contract = mock(BookingRequestContract.class);
        Leg leg = Leg.builder().startLocation(legLocation).build();
        TransactionParty tparty = TransactionParty.builder()
                .charges(Collections.singletonList(Charge.builder().chargeLocation(chargeLocation).build())).build();

        when(geographyService.getByLocationCode("USNYC")).thenReturn(Optional.of(geography));
        when(geographyService.getByAlias(eq("ALIAS"), eq(111))).thenReturn(Optional.of(geography));
        when(geographyService.getCountryById(countryId)).thenReturn(Optional.of(country));
        when(contract.getTransactionLocations()).thenReturn(Arrays.asList(headerLocationWithUnloc));
        when(contract.calcTrasnportLegs()).thenReturn(Collections.singletonList(leg));
        when(contract.getTransactionParties()).thenReturn(Collections.singletonList(tparty));

        List<LocationAdditionalInfo> result = locationEnrichment.enrichTransactionLocation(contract, bookerId, carrierId, bookerId);

        verify(geographyService, times(2)).getByLocationCode("USNYC");
        verify(geographyService, times(1)).getByAlias("ALIAS", 111);
        verify(geographyService, times(6)).getCountryById(countryId);
        verifyNoMoreInteractions(geographyService);
        assertNotNull(result);
        assertEquals(3, result.size());
    }

    @Test
    public void testLocationEnrichmentWithCustomLocation_InttraAsPartner() {
        Geography geography = getDummyGeography("USNYC");
        BookingRequestContract contract = mock(BookingRequestContract.class);

        when(contract.getTransactionLocations()).thenReturn(Arrays.asList(headerLocationWithUnloc));
        when(geographyService.getByLocationCode("USNYC")).thenReturn(Optional.empty());
        when(geographyService.getCountryById(countryId)).thenReturn(Optional.of(country));

        // With Partner as INTTRA
        when(geographyService.getPartnerCustomGeography("1000", "USNYC")).thenReturn(Optional.of(geography));
        List<LocationAdditionalInfo> result = locationEnrichment.enrichTransactionLocation(contract, bookerId, carrierId, bookerId);
        verify(geographyService, times(1)).getByLocationCode("USNYC");
        verify(geographyService, times(1)).getPartnerCustomGeography("1000", "USNYC");
        verify(geographyService, times(2)).getCountryById(countryId);
        verifyNoMoreInteractions(geographyService);
        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    public void testLocationEnrichmentWithCustomLocation_CarrierAsPartner() {
        Geography geography = getDummyGeography("USNYC");
        BookingRequestContract contract = mock(BookingRequestContract.class);

        when(contract.getTransactionLocations()).thenReturn(Arrays.asList(headerLocationWithUnloc));
        when(geographyService.getByLocationCode("USNYC")).thenReturn(Optional.empty());
        when(geographyService.getCountryById(countryId)).thenReturn(Optional.of(country));


        // With Partner as Carrier
        when(geographyService.getPartnerCustomGeography(carrierId, "USNYC")).thenReturn(Optional.of(geography));
        List<LocationAdditionalInfo> result = locationEnrichment.enrichTransactionLocation(contract, bookerId, carrierId, bookerId);
        verify(geographyService, times(1)).getByLocationCode("USNYC");
        verify(geographyService, times(1)).getPartnerCustomGeography("1000", "USNYC");
        verify(geographyService, times(1)).getPartnerCustomGeography(carrierId, "USNYC");
        verify(geographyService, times(2)).getCountryById(countryId);
        verifyNoMoreInteractions(geographyService);
        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    public void testLocationEnrichmentWithCustomLocation_BookerAsPartner() {
        Geography geography = getDummyGeography("USNYC");
        BookingRequestContract contract = mock(BookingRequestContract.class);

        when(contract.getTransactionLocations()).thenReturn(Arrays.asList(headerLocationWithUnloc));
        when(geographyService.getByLocationCode("USNYC")).thenReturn(Optional.empty());
        when(geographyService.getCountryById(countryId)).thenReturn(Optional.of(country));


        // With Partner as Carrier
        when(geographyService.getPartnerCustomGeography(bookerId, "USNYC")).thenReturn(Optional.of(geography));
        List<LocationAdditionalInfo> result = locationEnrichment.enrichTransactionLocation(contract, bookerId, carrierId, bookerId);
        verify(geographyService, times(1)).getByLocationCode("USNYC");
        verify(geographyService, times(1)).getPartnerCustomGeography("1000", "USNYC");
        verify(geographyService, times(1)).getPartnerCustomGeography(carrierId, "USNYC");
        verify(geographyService, times(1)).getPartnerCustomGeography(bookerId, "USNYC");
        verify(geographyService, times(2)).getCountryById(countryId);
        verifyNoMoreInteractions(geographyService);
        assertNotNull(result);
        assertEquals(1, result.size());
    }

    private Geography getDummyGeography(String unlocCode) {
        return Geography.builder()
                .unLocode(unlocCode)
                .countryName("United States of America")
                .countryId(countryId)
                .subdivisionName("New York")
                .locationName("New York City")
                .locationId(1001)
                .countryCode("US")
                .build();
    }


  
}

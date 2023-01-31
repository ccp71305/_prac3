package com.inttra.mercury.booking.outbound.enrichment;

import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Common.Artifacts.Charge;
import com.inttra.mercury.booking.model.Common.Artifacts.Leg;
import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.LocationAdditionalInfo;
import com.inttra.mercury.booking.model.INTTRACommon.Types.ChargeType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationIdentifierType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PaymentTermType;
import com.inttra.mercury.booking.networkservices.alias.model.Alias;
import com.inttra.mercury.booking.networkservices.geography.GeographyService;
import com.inttra.mercury.booking.networkservices.geography.model.Country;
import com.inttra.mercury.booking.networkservices.geography.model.CountryIdentifier;
import com.inttra.mercury.booking.networkservices.geography.model.CountryIdentifierType;
import com.inttra.mercury.booking.networkservices.geography.model.Geography;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;
import org.junit.Assert;
import org.junit.Ignore;
import org.mockito.Mockito;
import org.testng.annotations.Test;

import java.util.Arrays;
import java.util.Optional;
import static org.assertj.core.api.Assertions.assertThat;

public class LocationEnrichmentTest {
    private static LocationAdditionalInfo paymentLocationAdditionalInfo;
    private static BookingRequestContract contract;
    private static Alias alias;

    private static final int ownerId = 88888;
    private static final String bookerId = "88888";
    private static final int locationId = 99999;

    public static void setUp() {
        String locationidentifier = TestSupport.genRandomString("LOCATIONIDENTIFIER_");
        contract = new BookingRequestContract();
        contract.setBookingState(BookingState.REQUEST);


        Location paymentLocation = new Location();
        paymentLocation.setIdentifierType(LocationIdentifierType.UNLOC);
        paymentLocation.setIdentifierValue(locationidentifier);
        paymentLocation.setLocationType(LocationType.PlaceOfPayment);
        paymentLocation.setCity(TestSupport.genRandomString("CITY_"));


        Charge charge = Charge.builder().paymentTerm(PaymentTermType.Collect)
                .chargeType(ChargeType.OceanFreight).chargeLocation(paymentLocation).build();
        TransactionParty transactionParty = TransactionParty.builder().partyINTTRACompanyId(bookerId)
                .charges(Arrays.asList(charge)).build();
        contract.addTransactionParty(transactionParty);

        NetworkParticipant carrierParticipant = Mockito.mock(NetworkParticipant.class);
        Mockito.when(carrierParticipant.getId()).thenReturn(ownerId);
        Geography geography = new Geography();
        geography.setLocationId(locationId);


        paymentLocationAdditionalInfo =
                LocationAdditionalInfo.builder()
                        .geography(Geography.builder().locationId(locationId).build())
                        .identifierValue(locationidentifier)
                        .locationIdentifierType(LocationIdentifierType.UNLOC)
                        .locationType(LocationType.PlaceOfPayment)
                        .build();
        alias =  new Alias();
        alias.setAlias("TestAlias");
        alias.setId(locationId);
        alias.setOwnerId(ownerId);
//        alias.setPrime(true); // commented to revert ION-2403 changes as QA do not have bandwidth to test all Outbound maps in 22.4.3
    }

  @Test
  public void testEnrichTransactionLocations() throws Exception {

      String locationIdentifierValue = TestSupport.genRandomString("LOCATIONIDENTIFIER_");
      String locationIdentifierWithOutDetails = TestSupport.genRandomString("LOCATIONIDENTIFIER_");
      BookingRequestContract contract = new BookingRequestContract();
      contract.setBookingState(BookingState.REQUEST);

      Location locationWithDetails = new Location();
      locationWithDetails.setIdentifierValue(locationIdentifierValue);
      locationWithDetails.setLocationType(LocationType.PlaceOfDelivery);
      locationWithDetails.setCity(TestSupport.genRandomString("CITY_"));

      Location locationWithOutDetails = Location.builder()
          .identifierValue(locationIdentifierWithOutDetails)
          .locationType(LocationType.BookingOffice)
          .build();


      contract.getTransactionLocations().addAll(Arrays.asList(locationWithDetails,locationWithOutDetails));

      int ownerId = 88888;
      NetworkParticipant carrierParticipant = Mockito.mock(NetworkParticipant.class);
      Mockito.when(carrierParticipant.getId()).thenReturn(ownerId);

      int locationId = 99999;
      Geography geography = new Geography();
      geography.setLocationId(locationId);
      LocationAdditionalInfo locationAdditionalInfo = new LocationAdditionalInfo();
      locationAdditionalInfo.setGeography(geography);
      locationAdditionalInfo.setIdentifierValue(locationIdentifierValue);
      locationAdditionalInfo.setLocationType(LocationType.PlaceOfDelivery);

      Geography geography1 = Geography.builder()
          .locationId(locationId)
          .countryId(TestSupport.getRandomNumber())
          .countryName(TestSupport.genRandomString("COUNTRYNAME_"))
          .locationName(TestSupport.genRandomString("LOCATION_NAME_"))
          .subdivisionName(TestSupport.genRandomString("SUBDIVISION_"))
          .build();

      Country country = Country.builder()
          .id(TestSupport.getRandomNumber())
          .identifiers(
              Arrays.asList(
                  CountryIdentifier.builder()
                      .id(TestSupport.getRandomNumber())
                      .type(CountryIdentifierType.ISOAlpha2)
                      .value(TestSupport.genRandomString("ISOVALUE_"))
                      .build()))
          .build();
      LocationAdditionalInfo locationAdditionalInfo1 = LocationAdditionalInfo.builder()
          .locationType(LocationType.BookingOffice)
          .geography(geography1)
          .country(country)
          .identifierValue(locationIdentifierWithOutDetails)
          .build();

      Alias alias =  new Alias();
      alias.setAlias("TestAlias");
      alias.setId(locationId);
      alias.setOwnerId(ownerId);
//      alias.setPrime(true); // commented to revert ION-2403 changes as QA do not have bandwidth to test all Outbound maps in 22.4.3
      EnrichedAttributes enrichedAttributes = new EnrichedAttributes();
      enrichedAttributes.addTransactionLocationInfo(locationAdditionalInfo);
      enrichedAttributes.addTransactionLocationInfo(locationAdditionalInfo1);

      GeographyService geographyService = Mockito.mock(GeographyService.class);
      Mockito.when(geographyService.findAlias(Mockito.eq(locationId),Mockito.eq(ownerId))).thenReturn(Optional.ofNullable(alias));
      Mockito.when(geographyService.getCountryById(Mockito.any())).thenReturn(Optional.ofNullable(country));
      LocationEnrichment locationEnrichment = new LocationEnrichment(geographyService);
      locationEnrichment.enrichTransactionLocations(contract,enrichedAttributes,ownerId, true);

      Assert.assertNotNull(contract.getTransactionLocations());
      Assert.assertEquals(contract.getTransactionLocations().size(),2);

      // test for LocationResolvedAlias
      Assert.assertNotNull(contract.getTransactionLocations().get(0).getLocationResolvedAlias());
      Assert.assertNotNull(contract.getTransactionLocations().get(1).getLocationResolvedAlias());

      // Test for Literal Supplementation for header parties.
      Location locationWithNoSupplementation = contract.getTransactionLocations()
          .stream()
          .filter(location ->
              LocationType.PlaceOfDelivery.equals(location.getLocationType()))
          .findFirst()
          .get();

      Location locationWithSupplementation = contract.getTransactionLocations()
          .stream()
          .filter(location ->
              LocationType.BookingOffice.equals(location.getLocationType()))
          .findFirst()
          .get();

      Assert.assertNull(locationWithNoSupplementation.getSubdivision());
      Assert.assertNull(locationWithNoSupplementation.getCountry());
      Assert.assertNotNull(locationWithSupplementation.getCountry());
  }

  @Test
  public void testEnrichTransportLegLocations() throws Exception {

      String startLocationIdentifier = TestSupport.genRandomString("LOCATIONIDENTIFIER_");
      String endLocationIdentifier = TestSupport.genRandomString("LOCATIONIDENTIFIER_");

      BookingRequestContract contract = new BookingRequestContract();
      contract.setBookingState(BookingState.REQUEST);

      Location startLocation = getNamedLocation(startLocationIdentifier, LocationType.PlaceOfLoad);
      Location endLocation = getNamedLocation(endLocationIdentifier, LocationType.PlaceOfDelivery);

      Leg transportLeg = Leg.builder().endLocation(endLocation).startLocation(startLocation).build();
      contract.getTransportLegs().add(transportLeg);

      int ownerId = 88888;
      int locationId = 99999;
      NetworkParticipant carrierParticipant = Mockito.mock(NetworkParticipant.class);
      Mockito.when(carrierParticipant.getId()).thenReturn(ownerId);
      Geography geography = new Geography();
      geography.setLocationId(locationId);

      LocationAdditionalInfo startLocationAdditionalInfo =
          LocationAdditionalInfo.builder()
              .geography(Geography.builder().locationId(locationId).build())
              .identifierValue(startLocationIdentifier)
              .locationIdentifierType(LocationIdentifierType.UNLOC)
              .locationType(LocationType.PlaceOfLoad)
              .build();

      LocationAdditionalInfo endLocationAdditionalInfo =
          LocationAdditionalInfo.builder()
              .locationType(LocationType.PlaceOfDelivery)
              .geography(Geography.builder().locationId(locationId).build())
              .locationIdentifierType(LocationIdentifierType.UNLOC)
              .identifierValue(endLocationIdentifier)
              .build();

      Alias alias = new Alias();
      alias.setAlias("TestAlias");
      alias.setId(locationId);
      alias.setOwnerId(ownerId);
      //alias.setPrime(true); // commented to revert ION-2403 changes as QA do not have bandwidth to test all Outbound maps in 22.4.3

      EnrichedAttributes enrichedAttributes = new EnrichedAttributes();
      enrichedAttributes.addTransactionLocationInfo(startLocationAdditionalInfo);
      enrichedAttributes.addTransactionLocationInfo(endLocationAdditionalInfo);

      GeographyService geographyService = Mockito.mock(GeographyService.class);
      Mockito.when(geographyService.findAlias(Mockito.eq(locationId), Mockito.eq(ownerId)))
          .thenReturn(Optional.ofNullable(alias));
      LocationEnrichment locationEnrichment = new LocationEnrichment(geographyService);
      locationEnrichment.enrichTransportLegLocations(contract, enrichedAttributes, ownerId, true);

      // test for LocationResolvedAlias
      Assert.assertNotNull(contract.getTransportLegs());
      Assert.assertNotNull(contract.getTransportLegs().get(0));
      Assert.assertNotNull(contract.getTransportLegs().get(0).getStartLocation());
      Assert.assertNotNull(
          contract.getTransportLegs().get(0).getStartLocation().getLocationResolvedAlias());
      Assert.assertNotNull(contract.getTransportLegs().get(0).getEndLocation());
      Assert.assertNotNull(
          contract.getTransportLegs().get(0).getEndLocation().getLocationResolvedAlias());
  }

    private Location getNamedLocation(String identifierValue, LocationType locationType) {
        return Location.builder()
            .identifierType(LocationIdentifierType.UNLOC)
            .identifierValue(identifierValue)
            .locationType(locationType)
            .city(TestSupport.genRandomString("CITY_"))
            .build();
    }

  @Test
  public void testEnrichChargeLocations() {

      String locationidentifier = TestSupport.genRandomString("LOCATIONIDENTIFIER_");
      String bookerId = "88888";
      int ownerId = 88888;
      int locationId = 99999;

      BookingRequestContract contract = new BookingRequestContract();
      contract.setBookingState(BookingState.REQUEST);


      Location paymentLocation = new Location();
      paymentLocation.setIdentifierType(LocationIdentifierType.UNLOC);
      paymentLocation.setIdentifierValue(locationidentifier);
      paymentLocation.setLocationType(LocationType.PlaceOfPayment);
      paymentLocation.setCity(TestSupport.genRandomString("CITY_"));


      Charge charge = Charge.builder().paymentTerm(PaymentTermType.Collect)
          .chargeType(ChargeType.OceanFreight).chargeLocation(paymentLocation).build();
      TransactionParty transactionParty = TransactionParty.builder().partyINTTRACompanyId(bookerId)
          .charges(Arrays.asList(charge)).build();
      contract.addTransactionParty(transactionParty);

      NetworkParticipant carrierParticipant = Mockito.mock(NetworkParticipant.class);
      Mockito.when(carrierParticipant.getId()).thenReturn(ownerId);
      Geography geography = new Geography();
      geography.setLocationId(locationId);

      LocationAdditionalInfo paymentLocationAdditionalInfo =
          LocationAdditionalInfo.builder()
              .geography(Geography.builder().locationId(locationId).build())
              .identifierValue(locationidentifier)
              .locationIdentifierType(LocationIdentifierType.UNLOC)
              .locationType(LocationType.PlaceOfPayment)
              .build();

      Alias alias = new Alias();
      alias.setAlias("TestAlias");
      alias.setId(locationId);
      alias.setOwnerId(ownerId);
      //alias.setPrime(true); // commented to revert ION-2403 changes as QA do not have bandwidth to test all Outbound maps in 22.4.3

      EnrichedAttributes enrichedAttributes = new EnrichedAttributes();
      enrichedAttributes.addTransactionLocationInfo(paymentLocationAdditionalInfo);


      GeographyService geographyService = Mockito.mock(GeographyService.class);
      Mockito.when(geographyService.findAlias(Mockito.eq(locationId), Mockito.eq(ownerId)))
          .thenReturn(Optional.ofNullable(alias));
      LocationEnrichment locationEnrichment = new LocationEnrichment(geographyService);
      locationEnrichment.enrichChargeLocations(contract, enrichedAttributes, ownerId, true);

      Assert.assertNotNull(contract.getTransactionParties());
      Assert.assertNotNull(contract.getTransactionParties().get(0));
      Assert.assertNotNull(contract.getTransactionParties().get(0).getCharges());
      Assert.assertNotNull(contract.getTransactionParties().get(0).getCharges().get(0));
      Assert.assertNotNull(contract.getTransactionParties().get(0).getCharges().get(0).getChargeLocation());
      Assert.assertNotNull(contract.getTransactionParties().get(0).getCharges().get(0).getChargeLocation().getLocationResolvedAlias());
  }

    @Test
    public void testEnrichLocationName() {
        setUp();
        alias.setLocationName("Location 1");
        EnrichedAttributes enrichedAttributes = new EnrichedAttributes();
        enrichedAttributes.addTransactionLocationInfo(paymentLocationAdditionalInfo);


        GeographyService geographyService = Mockito.mock(GeographyService.class);
        Mockito.when(geographyService.findAlias(Mockito.eq(locationId), Mockito.eq(ownerId)))
                .thenReturn(Optional.ofNullable(alias));
        LocationEnrichment locationEnrichment = new LocationEnrichment(geographyService);
        locationEnrichment.enrichChargeLocations(contract, enrichedAttributes, ownerId, true);

        Assert.assertNotNull(contract.getTransactionParties());
        Assert.assertNotNull(contract.getTransactionParties().get(0));
        Assert.assertNotNull(contract.getTransactionParties().get(0).getCharges());
        Assert.assertNotNull(contract.getTransactionParties().get(0).getCharges().get(0));
        Assert.assertNotNull(contract.getTransactionParties().get(0).getCharges().get(0).getChargeLocation());
        Assert.assertNotNull(contract.getTransactionParties().get(0).getCharges().get(0).getChargeLocation().getLocationResolvedAlias());
        Assert.assertEquals("Location 1",contract.getTransactionParties().get(0).getCharges().get(0).getChargeLocation().getCity());
    }

    @Test
    public void testEnrichLocationNameWhenLocationIsNull() {
        setUp();

        EnrichedAttributes enrichedAttributes = new EnrichedAttributes();
        enrichedAttributes.addTransactionLocationInfo(paymentLocationAdditionalInfo);


        GeographyService geographyService = Mockito.mock(GeographyService.class);
        Mockito.when(geographyService.findAlias(Mockito.eq(locationId), Mockito.eq(ownerId)))
                .thenReturn(Optional.ofNullable(alias));
        LocationEnrichment locationEnrichment = new LocationEnrichment(geographyService);
        locationEnrichment.enrichChargeLocations(contract, enrichedAttributes, ownerId, true);

        Assert.assertNotNull(contract.getTransactionParties());
        Assert.assertNotNull(contract.getTransactionParties().get(0));
        Assert.assertNotNull(contract.getTransactionParties().get(0).getCharges());
        Assert.assertNotNull(contract.getTransactionParties().get(0).getCharges().get(0));
        Assert.assertNotNull(contract.getTransactionParties().get(0).getCharges().get(0).getChargeLocation());
        Assert.assertNotNull(contract.getTransactionParties().get(0).getCharges().get(0).getChargeLocation().getLocationResolvedAlias());
        Assert.assertNotEquals(null,contract.getTransactionParties().get(0).getCharges().get(0).getChargeLocation().getCity());
    }

    @Test
    public void testEnrichLocationNameWhenLocationIsBlank() {
        setUp();
        alias.setLocationName("");
        EnrichedAttributes enrichedAttributes = new EnrichedAttributes();
        enrichedAttributes.addTransactionLocationInfo(paymentLocationAdditionalInfo);


        GeographyService geographyService = Mockito.mock(GeographyService.class);
        Mockito.when(geographyService.findAlias(Mockito.eq(locationId), Mockito.eq(ownerId)))
                .thenReturn(Optional.ofNullable(alias));
        LocationEnrichment locationEnrichment = new LocationEnrichment(geographyService);
        locationEnrichment.enrichChargeLocations(contract, enrichedAttributes, ownerId, true);

        Assert.assertNotNull(contract.getTransactionParties());
        Assert.assertNotNull(contract.getTransactionParties().get(0));
        Assert.assertNotNull(contract.getTransactionParties().get(0).getCharges());
        Assert.assertNotNull(contract.getTransactionParties().get(0).getCharges().get(0));
        Assert.assertNotNull(contract.getTransactionParties().get(0).getCharges().get(0).getChargeLocation());
        Assert.assertNotNull(contract.getTransactionParties().get(0).getCharges().get(0).getChargeLocation().getLocationResolvedAlias());
        Assert.assertNotEquals("",contract.getTransactionParties().get(0).getCharges().get(0).getChargeLocation().getCity());
    }

    @Ignore("To revert ION-2403 changes as QA do not have bandwidth to test all Outbound maps in 22.4.3")
    public void testLocationResolvedAlias_PrimeFlag_false(){
        String startLocId = TestSupport.genRandomString("STARTLOCATIONID");
        String endLocId = TestSupport.genRandomString("ENDLOCATIONID");
        ConfirmPendingMessage contract = new ConfirmPendingMessage();
        contract.setBookingState(BookingState.CONFIRM);
        Location startLocation = getNamedLocation(startLocId, LocationType.PlaceOfLoad);
        Location endLocation = getNamedLocation(endLocId, LocationType.PlaceOfDelivery);

        Leg transportLeg = Leg.builder().endLocation(endLocation).startLocation(startLocation).build();
        contract.getTransportLegs().add(transportLeg);

        int ownerId = 88888;
        int locationId = 99999;
        NetworkParticipant carrierParticipant = Mockito.mock(NetworkParticipant.class);
        Mockito.when(carrierParticipant.getId()).thenReturn(ownerId);
        Geography geography = new Geography();
        geography.setLocationId(locationId);

        LocationAdditionalInfo startLocationAdditionalInfo =
                LocationAdditionalInfo.builder()
                        .geography(Geography.builder().locationId(locationId).build())
                        .identifierValue(startLocId)
                        .locationIdentifierType(LocationIdentifierType.UNLOC)
                        .locationType(LocationType.PlaceOfLoad)
                        .build();

        LocationAdditionalInfo endLocationAdditionalInfo =
                LocationAdditionalInfo.builder()
                        .locationType(LocationType.PlaceOfDelivery)
                        .geography(Geography.builder().locationId(locationId).build())
                        .locationIdentifierType(LocationIdentifierType.UNLOC)
                        .identifierValue(endLocId)
                        .build();

        Alias alias = new Alias();
        alias.setAlias("TestAlias");
        alias.setId(locationId);
        alias.setOwnerId(ownerId);
        alias.setPrime(false);

        EnrichedAttributes enrichedAttributes = new EnrichedAttributes();
        enrichedAttributes.addTransactionLocationInfo(startLocationAdditionalInfo);
        enrichedAttributes.addTransactionLocationInfo(endLocationAdditionalInfo);

        GeographyService geographyService = Mockito.mock(GeographyService.class);
        Mockito.when(geographyService.findAlias(Mockito.eq(locationId), Mockito.eq(ownerId)))
                .thenReturn(Optional.ofNullable(alias));
        LocationEnrichment locationEnrichment = new LocationEnrichment(geographyService);

        locationEnrichment.enrichTransportLegLocations(contract, enrichedAttributes, ownerId, true);

        // test for LocationResolvedAlias
        assertThat(contract.getTransportLegs()).isNotEmpty().isNotNull();
        assertThat(contract.getTransportLegs().get(0)).isNotNull();
        assertThat(contract.getTransportLegs().get(0).getStartLocation()).isNotNull();
        assertThat(contract.getTransportLegs().get(0).getStartLocation().getLocationResolvedAlias()).isNullOrEmpty();
        assertThat(contract.getTransportLegs().get(0).getEndLocation()).isNotNull();
        assertThat(contract.getTransportLegs().get(0).getEndLocation().getLocationResolvedAlias()).isNullOrEmpty();
    }
}

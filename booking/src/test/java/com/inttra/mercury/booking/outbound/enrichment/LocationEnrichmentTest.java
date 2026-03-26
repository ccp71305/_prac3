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
import org.junit.jupiter.api.Assertions;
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
        alias.setPrime(true); 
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
      alias.setPrime(true); 
      EnrichedAttributes enrichedAttributes = new EnrichedAttributes();
      enrichedAttributes.addTransactionLocationInfo(locationAdditionalInfo);
      enrichedAttributes.addTransactionLocationInfo(locationAdditionalInfo1);

      GeographyService geographyService = Mockito.mock(GeographyService.class);
      Mockito.when(geographyService.findAlias(Mockito.eq(locationId),Mockito.eq(ownerId))).thenReturn(Optional.ofNullable(alias));
      Mockito.when(geographyService.getCountryById(Mockito.any())).thenReturn(Optional.ofNullable(country));
      LocationEnrichment locationEnrichment = new LocationEnrichment(geographyService);
      locationEnrichment.enrichTransactionLocations(contract,enrichedAttributes,ownerId, true);

      Assertions.assertNotNull(contract.getTransactionLocations());
      Assertions.assertEquals(contract.getTransactionLocations().size(),2);

      // test for LocationResolvedAlias
      Assertions.assertNotNull(contract.getTransactionLocations().get(0).getLocationResolvedAlias());
      Assertions.assertNotNull(contract.getTransactionLocations().get(1).getLocationResolvedAlias());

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

      Assertions.assertNull(locationWithNoSupplementation.getSubdivision());
      Assertions.assertNull(locationWithNoSupplementation.getCountry());
      Assertions.assertNotNull(locationWithSupplementation.getCountry());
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
      alias.setPrime(true); 

      EnrichedAttributes enrichedAttributes = new EnrichedAttributes();
      enrichedAttributes.addTransactionLocationInfo(startLocationAdditionalInfo);
      enrichedAttributes.addTransactionLocationInfo(endLocationAdditionalInfo);

      GeographyService geographyService = Mockito.mock(GeographyService.class);
      Mockito.when(geographyService.findAlias(Mockito.eq(locationId), Mockito.eq(ownerId)))
          .thenReturn(Optional.ofNullable(alias));
      LocationEnrichment locationEnrichment = new LocationEnrichment(geographyService);
      locationEnrichment.enrichTransportLegLocations(contract, enrichedAttributes, ownerId, true);

      // test for LocationResolvedAlias
      Assertions.assertNotNull(contract.getTransportLegs());
      Assertions.assertNotNull(contract.getTransportLegs().get(0));
      Assertions.assertNotNull(contract.getTransportLegs().get(0).getStartLocation());
      Assertions.assertNotNull(
          contract.getTransportLegs().get(0).getStartLocation().getLocationResolvedAlias());
      Assertions.assertNotNull(contract.getTransportLegs().get(0).getEndLocation());
      Assertions.assertNotNull(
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
      alias.setPrime(true); 

      EnrichedAttributes enrichedAttributes = new EnrichedAttributes();
      enrichedAttributes.addTransactionLocationInfo(paymentLocationAdditionalInfo);


      GeographyService geographyService = Mockito.mock(GeographyService.class);
      Mockito.when(geographyService.findAlias(Mockito.eq(locationId), Mockito.eq(ownerId)))
          .thenReturn(Optional.ofNullable(alias));
      LocationEnrichment locationEnrichment = new LocationEnrichment(geographyService);
      locationEnrichment.enrichChargeLocations(contract, enrichedAttributes, ownerId, true);

      Assertions.assertNotNull(contract.getTransactionParties());
      Assertions.assertNotNull(contract.getTransactionParties().get(0));
      Assertions.assertNotNull(contract.getTransactionParties().get(0).getCharges());
      Assertions.assertNotNull(contract.getTransactionParties().get(0).getCharges().get(0));
      Assertions.assertNotNull(contract.getTransactionParties().get(0).getCharges().get(0).getChargeLocation());
      Assertions.assertNotNull(contract.getTransactionParties().get(0).getCharges().get(0).getChargeLocation().getLocationResolvedAlias());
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

        Assertions.assertNotNull(contract.getTransactionParties());
        Assertions.assertNotNull(contract.getTransactionParties().get(0));
        Assertions.assertNotNull(contract.getTransactionParties().get(0).getCharges());
        Assertions.assertNotNull(contract.getTransactionParties().get(0).getCharges().get(0));
        Assertions.assertNotNull(contract.getTransactionParties().get(0).getCharges().get(0).getChargeLocation());
        Assertions.assertNotNull(contract.getTransactionParties().get(0).getCharges().get(0).getChargeLocation().getLocationResolvedAlias());
        Assertions.assertEquals("Location 1",contract.getTransactionParties().get(0).getCharges().get(0).getChargeLocation().getCity());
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

        Assertions.assertNotNull(contract.getTransactionParties());
        Assertions.assertNotNull(contract.getTransactionParties().get(0));
        Assertions.assertNotNull(contract.getTransactionParties().get(0).getCharges());
        Assertions.assertNotNull(contract.getTransactionParties().get(0).getCharges().get(0));
        Assertions.assertNotNull(contract.getTransactionParties().get(0).getCharges().get(0).getChargeLocation());
        Assertions.assertNotNull(contract.getTransactionParties().get(0).getCharges().get(0).getChargeLocation().getLocationResolvedAlias());
        Assertions.assertNotNull(contract.getTransactionParties().get(0).getCharges().get(0).getChargeLocation().getCity());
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

        Assertions.assertNotNull(contract.getTransactionParties());
        Assertions.assertNotNull(contract.getTransactionParties().get(0));
        Assertions.assertNotNull(contract.getTransactionParties().get(0).getCharges());
        Assertions.assertNotNull(contract.getTransactionParties().get(0).getCharges().get(0));
        Assertions.assertNotNull(contract.getTransactionParties().get(0).getCharges().get(0).getChargeLocation());
        Assertions.assertNotNull(contract.getTransactionParties().get(0).getCharges().get(0).getChargeLocation().getLocationResolvedAlias());
        Assertions.assertNotNull("",contract.getTransactionParties().get(0).getCharges().get(0).getChargeLocation().getCity());
    }

    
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

    // -----------------------------------------------------------------------
    // Tests for location enrichment when booking location has country name only
    // -----------------------------------------------------------------------

    /**
     * Verifies that alias resolution (and UNLOC override) is performed correctly for a
     * MainCarriage PlaceOfLoad location that carries <em>only</em> a country name with no
     * {@code countryCodeValue}. This replicates the Denmark scenario from the sample booking where:
     * <pre>
     *   "country": { "countryName": "DENMARK" }
     * </pre>
     * After the fix that removed the country-code guard from {@code EnrichedAttributes.isMatch},
     * the {@link LocationAdditionalInfo} must be found and the location enriched normally.
     */
    @Test
    public void testEnrichTransportLegLocations_WhenPlaceOfLoadHasCountryNameOnly_AliasIsResolved() {
        String startLocationIdentifier = TestSupport.genRandomString("DK2NK_");

        BookingRequestContract bookingContract = new BookingRequestContract();
        bookingContract.setBookingState(BookingState.REQUEST);

        // PlaceOfLoad with country name only — no countryCodeValue
        Location startLocation = Location.builder()
                .locationType(LocationType.PlaceOfLoad)
                .identifierType(LocationIdentifierType.UNLOC)
                .identifierValue(startLocationIdentifier)
                .city("Refsvindinge")
                .subdivision("Syddanmark")
                .country(com.inttra.mercury.booking.model.Common.Artifacts.Country.builder()
                        .countryName("DENMARK")
                        .build())
                .build();

        Location endLocation = getNamedLocation(TestSupport.genRandomString("AUWFD_"), LocationType.PlaceOfDischarge);

        Leg transportLeg = Leg.builder()
                .startLocation(startLocation)
                .endLocation(endLocation)
                .build();
        bookingContract.getTransportLegs().add(transportLeg);

        int localOwnerId = 88888;
        int localLocationId = 99999;
        String expectedUnlocode = "DK2NK_RESOLVED";

        Geography resolvedGeography = Geography.builder()
                .locationId(localLocationId)
                .unLocode(expectedUnlocode)
                .locationName("Refsvindinge")
                .build();

        // LocationAdditionalInfo with no countryIdentifierValue — mirrors DB state
        LocationAdditionalInfo startLocationAdditionalInfo = LocationAdditionalInfo.builder()
                .geography(resolvedGeography)
                .identifierValue(startLocationIdentifier)
                .locationIdentifierType(LocationIdentifierType.UNLOC)
                .locationType(LocationType.PlaceOfLoad)
                .countryIdentifierValue(null)
                .build();

        Alias localAlias = new Alias();
        localAlias.setAlias("DK2NK_ALIAS");
        localAlias.setId(localLocationId);
        localAlias.setOwnerId(localOwnerId);
        localAlias.setPrime(true);

        EnrichedAttributes enrichedAttributes = new EnrichedAttributes();
        enrichedAttributes.addTransactionLocationInfo(startLocationAdditionalInfo);

        GeographyService geographyService = Mockito.mock(GeographyService.class);
        Mockito.when(geographyService.findAlias(Mockito.eq(localLocationId), Mockito.eq(localOwnerId)))
                .thenReturn(Optional.of(localAlias));

        LocationEnrichment locationEnrichment = new LocationEnrichment(geographyService);
        locationEnrichment.enrichTransportLegLocations(bookingContract, enrichedAttributes, localOwnerId, true);

        Location enrichedStart = bookingContract.getTransportLegs().get(0).getStartLocation();
        Assertions.assertNotNull(enrichedStart, "Start location must not be null after enrichment");
        Assertions.assertEquals(LocationIdentifierType.UNLOC, enrichedStart.getIdentifierType(),
                "Identifier type must be overridden to UNLOC after enrichment");
        Assertions.assertEquals(expectedUnlocode, enrichedStart.getIdentifierValue(),
                "Identifier value must be overridden to the resolved UNLOC");
        Assertions.assertNotNull(enrichedStart.getLocationResolvedAlias(),
                "Location resolved alias must be set when alias is prime and present");
        Assertions.assertEquals("DK2NK_ALIAS", enrichedStart.getLocationResolvedAlias(),
                "Location resolved alias must match the alias from geography service");
    }

    /**
     * Verifies that a transaction location (PlaceOfReceipt) with a {@code PartnerAlias} identifier
     * and country name only is correctly enriched to a UNLOC after the country-code guard removal.
     * This replicates the Switzerland PlaceOfReceipt in the sample booking.
     */
    @Test
    public void testEnrichTransactionLocations_WhenPlaceOfReceiptHasCountryNameOnlyWithAlias_IsEnriched() {
        String aliasIdentifier = "obalias_swiitzerland";
        String resolvedUnlocode = "CHZRH";
        int localOwnerId = 77777;
        int localLocationId = 12345;

        BookingRequestContract bookingContract = new BookingRequestContract();
        bookingContract.setBookingState(BookingState.REQUEST);

        Location placeOfReceipt = Location.builder()
                .locationType(LocationType.PlaceOfReceipt)
                .identifierType(LocationIdentifierType.PartnerAlias)
                .identifierValue(aliasIdentifier)
                .country(com.inttra.mercury.booking.model.Common.Artifacts.Country.builder()
                        .countryName("Switzerland")
                        .build())
                .build();

        bookingContract.getTransactionLocations().add(placeOfReceipt);

        Geography resolvedGeography = Geography.builder()
                .locationId(localLocationId)
                .unLocode(resolvedUnlocode)
                .locationName("Zurich")
                .build();

        LocationAdditionalInfo porInfo = LocationAdditionalInfo.builder()
                .locationType(LocationType.PlaceOfReceipt)
                .locationIdentifierType(LocationIdentifierType.PartnerAlias)
                .identifierValue(aliasIdentifier)
                .geography(resolvedGeography)
                .countryIdentifierValue(null)
                .build();

        Alias localAlias = new Alias();
        localAlias.setAlias("CH_ALIAS");
        localAlias.setId(localLocationId);
        localAlias.setOwnerId(localOwnerId);
        localAlias.setPrime(true);

        EnrichedAttributes enrichedAttributes = new EnrichedAttributes();
        enrichedAttributes.addTransactionLocationInfo(porInfo);

        GeographyService geographyService = Mockito.mock(GeographyService.class);
        Mockito.when(geographyService.findAlias(Mockito.eq(localLocationId), Mockito.eq(localOwnerId)))
                .thenReturn(Optional.of(localAlias));

        LocationEnrichment locationEnrichment = new LocationEnrichment(geographyService);
        locationEnrichment.enrichTransactionLocations(bookingContract, enrichedAttributes, localOwnerId, true);

        Assertions.assertEquals(1, bookingContract.getTransactionLocations().size());
        Location enrichedLoc = bookingContract.getTransactionLocations().get(0);
        Assertions.assertEquals(LocationIdentifierType.UNLOC, enrichedLoc.getIdentifierType(),
                "PlaceOfReceipt identifier type must be overridden to UNLOC after alias resolution");
        Assertions.assertEquals(resolvedUnlocode, enrichedLoc.getIdentifierValue(),
                "PlaceOfReceipt identifier value must be the resolved UNLOC");
        Assertions.assertEquals("CH_ALIAS", enrichedLoc.getLocationResolvedAlias(),
                "Location resolved alias must be set for the resolved PlaceOfReceipt");
    }

    /**
     * Confirms that when a location has a {@code countryCodeValue} set (e.g. "AU") but the
     * {@link LocationAdditionalInfo#getCountryIdentifierValue()} is {@code null}, enrichment still
     * proceeds — matching purely on identifier fields. Under the old country-code guard this lookup
     * would have failed silently.
     */
    @Test
    public void testEnrichTransportLegLocations_WhenCountryCodePresentButAbsentInInfo_StillEnriches() {
        String identifierValue = TestSupport.genRandomString("AUWFD_");
        int localOwnerId = 88888;
        int localLocationId = 55555;
        String expectedUnlocode = "AUWFD_RESOLVED";

        BookingRequestContract bookingContract = new BookingRequestContract();
        bookingContract.setBookingState(BookingState.REQUEST);

        // Location has both countryCodeValue and countryName
        Location placeOfLoadWithCountryCode = Location.builder()
                .locationType(LocationType.PlaceOfLoad)
                .identifierType(LocationIdentifierType.UNLOC)
                .identifierValue(identifierValue)
                .country(com.inttra.mercury.booking.model.Common.Artifacts.Country.builder()
                        .countryCodeType(com.inttra.mercury.booking.model.Common.Types.CountryCodeType.ISO)
                        .countryCodeValue("AU")
                        .countryName("AUSTRALIA")
                        .build())
                .build();

        Leg leg = Leg.builder()
                .startLocation(placeOfLoadWithCountryCode)
                .endLocation(getNamedLocation(TestSupport.genRandomString("END_"), LocationType.PlaceOfDischarge))
                .build();
        bookingContract.getTransportLegs().add(leg);

        Geography resolvedGeography = Geography.builder()
                .locationId(localLocationId)
                .unLocode(expectedUnlocode)
                .build();

        // countryIdentifierValue is null — simulates DB record without stored country code
        LocationAdditionalInfo info = LocationAdditionalInfo.builder()
                .locationType(LocationType.PlaceOfLoad)
                .locationIdentifierType(LocationIdentifierType.UNLOC)
                .identifierValue(identifierValue)
                .geography(resolvedGeography)
                .countryIdentifierValue(null)
                .build();

        EnrichedAttributes enrichedAttributes = new EnrichedAttributes();
        enrichedAttributes.addTransactionLocationInfo(info);

        Alias localAlias = new Alias();
        localAlias.setAlias("AU_ALIAS");
        localAlias.setId(localLocationId);
        localAlias.setOwnerId(localOwnerId);
        localAlias.setPrime(true);

        GeographyService geographyService = Mockito.mock(GeographyService.class);
        Mockito.when(geographyService.findAlias(Mockito.eq(localLocationId), Mockito.eq(localOwnerId)))
                .thenReturn(Optional.of(localAlias));

        LocationEnrichment locationEnrichment = new LocationEnrichment(geographyService);
        locationEnrichment.enrichTransportLegLocations(bookingContract, enrichedAttributes, localOwnerId, true);

        Location enrichedStart = bookingContract.getTransportLegs().get(0).getStartLocation();
        Assertions.assertEquals(expectedUnlocode, enrichedStart.getIdentifierValue(),
                "Location must be enriched even when countryCodeValue is present in location but absent in stored info");
        Assertions.assertEquals("AU_ALIAS", enrichedStart.getLocationResolvedAlias(),
                "Alias must be resolved after enrichment");
    }
}

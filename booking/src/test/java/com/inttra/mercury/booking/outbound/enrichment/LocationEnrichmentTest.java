package com.inttra.mercury.booking.outbound.enrichment;

import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.LocationAdditionalInfo;
import com.inttra.mercury.booking.model.INTTRACommon.Types.BookingRequestStateType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationType;
import com.inttra.mercury.booking.networkservices.alias.model.Alias;
import com.inttra.mercury.booking.networkservices.geography.GeographyService;
import com.inttra.mercury.booking.networkservices.geography.model.Geography;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;
import java.util.Optional;
import org.junit.Assert;
import org.mockito.Mockito;
import org.testng.annotations.Test;
import static org.testng.Assert.*;

public class LocationEnrichmentTest {

  @Test
  public void testEnrichTransactionLocations() throws Exception {

      String locationIdentifierValue = TestSupport.genRandomString("LOCATIONIDENTIFIER_");
      BookingRequestContract contract = new BookingRequestContract();
      contract.setBookingState(BookingRequestStateType.BookingRequest);

      Location location = new Location();
      location.setIdentifierValue(locationIdentifierValue);
      location.setLocationType(LocationType.PlaceOfDelivery);


      contract.getTransactionLocations().add(location);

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

      Alias alias =  new Alias();
      alias.setAlias("TestAlias");
      alias.setId(locationId);
      alias.setOwnerId(ownerId);
      EnrichedAttributes enrichedAttributes = new EnrichedAttributes();
      enrichedAttributes.addTransactionLocationInfo(locationAdditionalInfo);

      GeographyService geographyService = Mockito.mock(GeographyService.class);
      Mockito.when(geographyService.findAlias(Mockito.eq(locationId),Mockito.eq(ownerId))).thenReturn(Optional.ofNullable(alias));
      LocationEnrichment locationEnrichment = new LocationEnrichment(geographyService);
      locationEnrichment.enrichTransactionLocations(contract,enrichedAttributes,carrierParticipant);

      Assert.assertNotNull(contract.getTransactionLocations());
      Assert.assertEquals(contract.getTransactionLocations().size(),1);
      Assert.assertNotNull(contract.getTransactionLocations().get(0).getLocationResolvedAlias());
  }
}
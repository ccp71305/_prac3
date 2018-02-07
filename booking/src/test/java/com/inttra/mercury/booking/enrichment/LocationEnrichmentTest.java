package com.inttra.mercury.booking.enrichment;

import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import java.util.List;
import java.util.Optional;

import org.junit.Assert;
import org.mockito.Mockito;
import org.testng.annotations.Test;

import com.inttra.mercury.booking.AbstractIntegrationTest;
import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.LocationAdditionalInfo;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.LocationIdentifier;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationIdentifierType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationType;
import com.inttra.mercury.booking.model.request.artifacts.BRTransactionLocation;
import com.inttra.mercury.booking.model.request.types.BRTransactionPartyRole;
import com.inttra.mercury.booking.networkservices.alias.model.Alias;
import com.inttra.mercury.booking.networkservices.geography.GeographyService;
import com.inttra.mercury.booking.networkservices.geography.model.Country;
import com.inttra.mercury.booking.networkservices.geography.model.Geography;
import com.inttra.mercury.booking.service.PlatformService;
import com.inttra.mercury.util.CollectionSupport;

public class LocationEnrichmentTest extends AbstractIntegrationTest {

  @Test
  public void testEnrich() throws Exception {
      //removed booker resolution code, since booker should be resolved initially
      PlatformService platformService = Mockito.mock(PlatformService.class);
      GeographyService geographyService =  Mockito.mock(GeographyService.class);

      String uncLocationCode = "ABC123";
      String partnerAlias = "Alias";
      String partyID =TestSupport.genRandomString("BOOKERID_");
      BRTransactionLocation location1 = (BRTransactionLocation)TestSupport.getObject(BRTransactionLocation.class);
      location1.setIdentifierType(LocationIdentifierType.UNLOC);
      location1.setIdentifierValue(uncLocationCode);
      BRTransactionLocation location2 = (BRTransactionLocation)TestSupport.getObject(BRTransactionLocation.class);
      location2.setIdentifierType(LocationIdentifierType.PartnerAlias);
      location2.setIdentifierValue(partnerAlias);
      TransactionParty transactionParty = new TransactionParty();
      transactionParty.setRole(PartyRole.Booker);
      transactionParty.setPartyINTTRACompanyId(partyID);

      BookingRequestContract bookingRequest = new BookingRequestContract();
      bookingRequest.addTransactionLocation(location1);
      bookingRequest.addTransactionLocation(location2);
      bookingRequest.addTransactionParty(transactionParty);

      NetworkParticipant networkParticipant = (NetworkParticipant)TestSupport.getObject(NetworkParticipant.class);
      networkParticipant.setInttraCompanyId(partyID);

      Integer networkLocationID1 = TestSupport.getRandomNumber();
      Integer countryId1 = TestSupport.getRandomNumber();
      Geography geography1 = (Geography) TestSupport.getObject(Geography.class);
      geography1.setLocationId(networkLocationID1);
      geography1.setCountryId(countryId1);
      Country country1 = (Country)TestSupport.getObject(Country.class);
      country1.setId(countryId1);

      Integer networkLocationID2 = TestSupport.getRandomNumber();
      Integer countryId2 = TestSupport.getRandomNumber();
      Geography geography2 = (Geography) TestSupport.getObject(Geography.class);
      geography2.setLocationId(networkLocationID2);
      geography2.setCountryId(countryId2);
      Country country2 = (Country)TestSupport.getObject(Country.class);
      country2.setId(countryId2);

      Alias alias = new Alias();
      alias.setRefId(networkLocationID2);

      Mockito.when(platformService.resolveInttraId(Mockito.eq(partyID))).thenReturn(networkParticipant);
      Mockito.when(geographyService.getByLocationCode(Mockito.eq(uncLocationCode))).thenReturn(Optional.of(geography1));
      Mockito.when(geographyService.getByAlias(Mockito.eq(partnerAlias), Mockito.eq(networkParticipant.getId()))).thenReturn(Optional.of(alias));
      Mockito.when(geographyService.getGeographyById(Mockito.eq(networkLocationID2))).thenReturn(Optional.of(geography2));
      Mockito.when(geographyService.getCountryById(Mockito.eq(countryId1))).thenReturn(Optional.of(country1));
      Mockito.when(geographyService.getCountryById(Mockito.eq(countryId2))).thenReturn(Optional.of(country2));

      LocationEnrichment enrichment = new LocationEnrichment(geographyService,platformService);
      List<LocationAdditionalInfo> resultList =  enrichment.enrichTransactionLocation(bookingRequest,partyID);

      Assert.assertNotNull(resultList);
      Assert.assertEquals(resultList.size(), 2);
      Assert.assertTrue(resultList.stream().allMatch(x -> x.getGeography() != null));
      Assert.assertTrue(resultList.stream().allMatch(x -> x.getCountry() != null));
      
      Mockito.verify(platformService).resolveInttraId(Mockito.eq(partyID));
      Mockito.verify(geographyService).getByLocationCode(Mockito.eq(uncLocationCode));
      Mockito.verify(geographyService).getByAlias(Mockito.eq(partnerAlias), Mockito.eq(networkParticipant.getId()));
      Mockito.verify(geographyService).getGeographyById(Mockito.eq(networkLocationID2));
      Mockito.verify(geographyService).getCountryById(geography1.getCountryId());
      Mockito.verify(geographyService).getCountryById(geography2.getCountryId());
      
      Mockito.verifyNoMoreInteractions(platformService, geographyService);
  }
  
  @Test(groups = { "integration" })
  public void testEnrichLocationUnloc() {
	  
      LocationEnrichment enrichment = new LocationEnrichment(getInstance(GeographyService.class), getInstance(PlatformService.class));

	  List<LocationAdditionalInfo> additional = enrichment.enrichTransactionLocation(CollectionSupport.list(new LocationIdentifier(LocationType.PlaceOfReceipt, LocationIdentifierType.UNLOC, "CNSHA")), 888999);
	  
	  Assert.assertNotNull(additional);
	  Assert.assertTrue(additional.size() == 1);
	  Assert.assertNotNull(additional.get(0).getGeography());
	  Assert.assertNotNull(additional.get(0).getCountry());
	  
  }
  
}
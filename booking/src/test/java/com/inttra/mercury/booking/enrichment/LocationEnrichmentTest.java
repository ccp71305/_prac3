package com.inttra.mercury.booking.enrichment;

import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.Common.Artifacts.LocationAlias;
import com.inttra.mercury.booking.model.Common.Artifacts.NetworkLocation;
import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRABookingRequest.Artifacts.BRTransaction;
import com.inttra.mercury.booking.model.INTTRABookingRequest.Artifacts.BRTransactionLocation;
import com.inttra.mercury.booking.model.INTTRABookingRequest.Artifacts.BRTransactionParty;
import com.inttra.mercury.booking.model.INTTRABookingRequest.Types.BRTransactionPartyRole;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.LocationAdditionalInfo;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.SimpleParty;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationIdentifierType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.service.BookerLocator;
import com.inttra.mercury.booking.service.PlatformLocationService;
import com.inttra.mercury.booking.service.PlatformService;
import java.util.List;
import org.junit.Assert;
import org.mockito.Mockito;
import org.testng.annotations.Test;
import static org.testng.Assert.*;

public class LocationEnrichmentTest {

  @Test
  public void testEnrich() throws Exception {
      PlatformService platformService = Mockito.mock(PlatformService.class);
      PlatformLocationService platformLocationService =  Mockito.mock(PlatformLocationService.class);
      BookerLocator bookerLocator = Mockito.mock(BookerLocator.class);

      String uncLocationCode = "ABC123";
      String partyID =TestSupport.genRandomString("BOOKERID_");
      BRTransactionLocation location = (BRTransactionLocation)TestSupport.getObject(BRTransactionLocation.class);
      location.setIdentifierType(LocationIdentifierType.UNLOC);
      location.setIdentifierValue(uncLocationCode);
      BRTransactionParty transactionParty = new BRTransactionParty();
      transactionParty.setRole(BRTransactionPartyRole.Booker);
      transactionParty.setPartyINTTRACompanyId(partyID);
      BRTransaction transaction = new BRTransaction();
      transaction.addTransactionLocation(location);
      transaction.addTransactionParty(transactionParty);
      BookingRequestContract bookingRequest = new BookingRequestContract();
      bookingRequest.setTransaction(transaction);


      NetworkParticipant networkParticipant = (NetworkParticipant)TestSupport.getObject(NetworkParticipant.class);
      networkParticipant.setInttraCompanyId(partyID);

      Integer networkLocationID = TestSupport.getRandomNumber();
      NetworkLocation networkLocation = (NetworkLocation)TestSupport.getObject(NetworkLocation.class);
      networkLocation.setLocationId(networkLocationID);

      LocationAlias locationAlias = (LocationAlias)TestSupport.getObject(LocationAlias.class);
      locationAlias.setRefId(networkLocationID);


      SimpleParty party = new SimpleParty(PartyRole.Booker,partyID,TestSupport.genRandomString("PARTYNAME_"));
      Mockito.when(bookerLocator.getParty(Mockito.eq(bookingRequest))).thenReturn(party);
      Mockito.when(platformService.resolveInttraId(Mockito.eq(partyID))).thenReturn(networkParticipant);
      Mockito.when(platformLocationService.getLocationFromUNCLocationCode(Mockito.eq(uncLocationCode))).thenReturn(networkLocation);

      LocationEnrichment enrichment = new LocationEnrichment(platformLocationService,platformService);
      List<LocationAdditionalInfo> resultList =  enrichment.enrichTransactionLocation(bookingRequest);

      Assert.assertNotNull(resultList);
      Assert.assertSame(resultList.get(0).getNetworkLocationId(),networkLocationID);
  }
}
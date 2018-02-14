package com.inttra.mercury.booking.outbound.services;

import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.LocationAdditionalInfo;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.SimpleParty;
import com.inttra.mercury.booking.model.INTTRACommon.Types.BookingRequestStateType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.networkservices.geography.GeographyService;
import com.inttra.mercury.booking.networkservices.geography.model.Geography;
import com.inttra.mercury.booking.networkservices.participant.NetworkParticipantServiceImpl;
import com.inttra.mercury.booking.outbound.OutboundSupport;
import com.inttra.mercury.booking.outbound.enrichment.LocationEnrichment;
import com.inttra.mercury.booking.outbound.enrichment.PartyEnrichment;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;
import java.util.Optional;
import org.junit.Assert;
import org.mockito.Mockito;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import static org.testng.Assert.*;

public class EnrichmentServiceTest {

    private BookingRequestContract contract;
    EnrichedAttributes enrichedAttributes;
    String bookerID = "99999";
    String carrierID = "88888";
    NetworkParticipant carrierNetworkParticipant;
    int carrierNetworkId = 88888;
    int locationId = 88999;


  private void initialSetUp() {

      contract = new BookingRequestContract();
      enrichedAttributes = new EnrichedAttributes();
      contract.setBookingState(BookingRequestStateType.BookingRequest);

      // set parties.
      contract.getTransactionParties().add(OutboundSupport.getTransactionParty(bookerID, PartyRole.Booker));
      contract.getTransactionParties().add(OutboundSupport.getTransactionParty(carrierID, PartyRole.Carrier));

      enrichedAttributes.addTransactionParty(OutboundSupport.getTransactionParty(bookerID, PartyRole.Booker));
      enrichedAttributes.addTransactionParty(OutboundSupport.getTransactionParty(carrierID, PartyRole.Carrier));

      // set locations.
      contract.getTransactionLocations().add(OutboundSupport.getLocation(locationId, LocationType.PlaceOfDelivery));

      enrichedAttributes.addTransactionLocationInfo(OutboundSupport.getLocationAdditionalInfo(locationId,LocationType.PlaceOfDelivery));

      carrierNetworkParticipant = new NetworkParticipant();
      carrierNetworkParticipant.setInttraCompanyId(carrierID);
      carrierNetworkParticipant.setId(carrierNetworkId);

  }

  @Test
  public void testContractEnrichment() throws Exception {

      initialSetUp();

      GeographyService geographyService = Mockito.mock(GeographyService.class);
      NetworkParticipantServiceImpl networkParticipantService = Mockito.mock(NetworkParticipantServiceImpl.class);

      Mockito.when(networkParticipantService.getByInttraCompanyId(bookerID)).thenReturn(Optional.ofNullable(OutboundSupport.getNetworkParticipant(bookerID)));
      Mockito.when(networkParticipantService.getByInttraCompanyId(carrierID)).thenReturn(Optional.ofNullable(OutboundSupport.getNetworkParticipant(carrierID)));

      Mockito.when(networkParticipantService.findAlias(Mockito.anyInt(),Mockito.anyInt())).thenReturn(Optional.ofNullable(OutboundSupport.getTestAlias()));

      Location location = OutboundSupport.getLocation(locationId,LocationType.PlaceOfDelivery);
      LocationAdditionalInfo locationAdditionalInfo= OutboundSupport.getLocationAdditionalInfo(locationId,LocationType.PlaceOfDelivery);


      Mockito.when(geographyService.findAlias(Mockito.anyInt(),Mockito.anyInt())).thenReturn(Optional.ofNullable(OutboundSupport.getTestAlias()));

      PartyEnrichment partyEnrichment = new PartyEnrichment(networkParticipantService);
      LocationEnrichment locationEnrichment = new LocationEnrichment(geographyService);

      EnrichmentService enrichmentService = new EnrichmentService(locationEnrichment,partyEnrichment);
      enrichmentService.contractEnrichment(contract, enrichedAttributes);

      Assert.assertNotNull(contract);
      Assert.assertNotNull(contract.getTransactionLocations());
      Assert.assertNotNull(contract.getTransactionParties());
      Assert.assertEquals(contract.getTransactionLocations().size(),1);
      Assert.assertEquals(contract.getTransactionParties().size(),2);
      Assert.assertNotNull(contract.getTransactionLocations().get(0).getLocationResolvedAlias());
      Assert.assertNotNull(contract.getTransactionParties().get(0).getPartyResolvedAlias());
      Assert.assertNotNull(contract.getTransactionParties().get(1).getPartyResolvedAlias());
  }
}
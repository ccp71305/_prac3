package com.inttra.mercury.booking.outbound.enrichment;

import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.networkservices.alias.model.Alias;
import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.SimpleParty;
import com.inttra.mercury.booking.model.INTTRACommon.Types.BookingRequestStateType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.networkservices.participant.NetworkParticipantService;
import com.inttra.mercury.booking.networkservices.participant.NetworkParticipantServiceImpl;
import com.inttra.mercury.booking.outbound.OutboundSupport;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;
import java.util.Optional;
import org.mockito.Mockito;
import org.testng.Assert;
import org.testng.annotations.Test;
import static org.testng.Assert.*;

public class PartyEnrichmentTest {

  @Test
  public void testEnrichTransactionParties() throws Exception {

      BookingRequestContract contract = new BookingRequestContract();
      contract.setBookingState(BookingRequestStateType.BookingRequest);

      String carrierId = "99999";
      String bookerId = "88888";

      EnrichedAttributes enrichedAttributes = new EnrichedAttributes();
      enrichedAttributes.addTransactionParty(new SimpleParty(PartyRole.Carrier,carrierId,null,null));
      enrichedAttributes.addTransactionParty(new SimpleParty(PartyRole.Booker,bookerId,null,null));


      contract.getTransactionParties().add(OutboundSupport.getTransactionParty(bookerId,PartyRole.Booker));
      contract.getTransactionParties().add(OutboundSupport.getTransactionParty(carrierId,PartyRole.Carrier));

      NetworkParticipant carrier = OutboundSupport.getNetworkParticipant(carrierId);
      NetworkParticipant booker = OutboundSupport.getNetworkParticipant(bookerId);
      Alias bookerAlias = new Alias();
      bookerAlias.setAlias(TestSupport.genRandomString("BOOKERALIAS_"));

      Alias carrierAlias = new Alias();
      carrierAlias.setAlias(TestSupport.genRandomString("CARRIERALIAS_"));


      NetworkParticipantServiceImpl networkParticipantService = Mockito.mock(NetworkParticipantServiceImpl.class);

      Mockito.when(networkParticipantService.getByInttraCompanyId(carrierId)).thenReturn(Optional.ofNullable(carrier));
      Mockito.when(networkParticipantService.getByInttraCompanyId(bookerId)).thenReturn(Optional.ofNullable(booker));
      Mockito.when(networkParticipantService.findAlias(carrier.getId(),carrier.getId())).thenReturn(Optional.ofNullable(carrierAlias));
      Mockito.when(networkParticipantService.findAlias(booker.getId(),carrier.getId())).thenReturn(Optional.ofNullable(bookerAlias));


      PartyEnrichment partyEnrichment = new PartyEnrichment(networkParticipantService);
      partyEnrichment.enrichTransactionParties(contract,enrichedAttributes,carrier);

      Assert.assertNotNull(contract);
      Assert.assertNotNull(contract.getTransactionParties());
      Assert.assertEquals(contract.getTransactionParties().size(),2);
      Assert.assertNotNull(contract.getTransactionParties().get(0).getPartyResolvedAlias());
      Assert.assertNotNull(contract.getTransactionParties().get(1).getPartyResolvedAlias());


  }

  @Test
  public void testGetCarrierNetworkParticipant() throws Exception {

      String carrierId = "99999";
      EnrichedAttributes enrichedAttributes = new EnrichedAttributes();
      enrichedAttributes.addTransactionParty(new SimpleParty(PartyRole.Carrier,carrierId,null,null));

      int networkParticipantId = TestSupport.getRandomNumber();
      NetworkParticipant carrierNetworkParticipant = new NetworkParticipant();
      carrierNetworkParticipant.setInttraCompanyId(carrierId);
      carrierNetworkParticipant.setId(networkParticipantId);
      carrierNetworkParticipant.setName(TestSupport.genRandomString("CARRIER_NAME_"));

      NetworkParticipantServiceImpl networkParticipantService = Mockito.mock(NetworkParticipantServiceImpl.class);
      Mockito.when(networkParticipantService.getByInttraCompanyId(carrierId)).thenReturn(Optional.ofNullable(carrierNetworkParticipant));
      PartyEnrichment partyEnrichment = new PartyEnrichment(networkParticipantService);

      NetworkParticipant resultCarrier = partyEnrichment.getCarrierNetworkParticipant(enrichedAttributes);

      Assert.assertNotNull(resultCarrier);
      Assert.assertNotNull(resultCarrier.getId());
      Assert.assertEquals(resultCarrier.getId(),networkParticipantId);
  }
}
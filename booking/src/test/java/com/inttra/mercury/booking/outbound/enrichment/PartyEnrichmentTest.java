package com.inttra.mercury.booking.outbound.enrichment;

import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.SimpleParty;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.networkservices.alias.ParticipantsAliasService;
import com.inttra.mercury.booking.networkservices.alias.ParticipantsAliasServiceCacheImpl;
import com.inttra.mercury.booking.networkservices.alias.model.Alias;
import com.inttra.mercury.booking.networkservices.geography.GeographyService;
import com.inttra.mercury.booking.networkservices.participant.NetworkParticipantServiceImpl;
import com.inttra.mercury.booking.outbound.OutboundSupport;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;
import org.mockito.Mockito;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.Optional;

public class PartyEnrichmentTest {

  @Test
  public void testEnrichTransactionParties() throws Exception {

      BookingRequestContract contract = new BookingRequestContract();
      contract.setBookingState(BookingState.REQUEST);

      String carrierId = "99999";
      String bookerId = "88888";
      String customsBrokerId = "77777";
      final String carrierScac = "CARRIER_SCAC";

      EnrichedAttributes enrichedAttributes = new EnrichedAttributes();
      enrichedAttributes.addTransactionParty(SimpleParty.builder()
    		  .partyRole(PartyRole.Carrier)
    		  .partyId(carrierId)
              .address(OutboundSupport.getTransactionAddress())
    		  .build());
      enrichedAttributes.addTransactionParty(SimpleParty.builder()
    		  .partyRole(PartyRole.Booker)
    		  .partyId(bookerId)
              .address(OutboundSupport.getTransactionAddress())
    		  .build());
      enrichedAttributes.addTransactionParty(SimpleParty.builder()
              .partyRole(PartyRole.CustomsBroker)
              .partyId(customsBrokerId)
              .address(OutboundSupport.getTransactionAddress())
              .build());


      TransactionParty bookerPartyWithOnlyIdentifier = TransactionParty.builder()
          .partyRole(PartyRole.Booker.toString())
          .partyINTTRACompanyId(bookerId).build();

      TransactionParty carrierPartyWithMorethanIdentifier = TransactionParty.builder()
          .partyRole(PartyRole.Carrier.toString())
          .partyINTTRACompanyId(carrierId)
          .partyName1(TestSupport.genRandomString("PARTYNAME_")).build();

      TransactionParty cbPartyWithOnlyIdentifier = TransactionParty.builder()
              .partyRole(PartyRole.CustomsBroker.toString())
              .partyINTTRACompanyId(customsBrokerId).build();

      contract.getTransactionParties().add(bookerPartyWithOnlyIdentifier);
      contract.getTransactionParties().add(carrierPartyWithMorethanIdentifier);
      contract.getTransactionParties().add(cbPartyWithOnlyIdentifier);

      NetworkParticipant carrier = OutboundSupport.getNetworkParticipant(carrierId);
      carrier.setScacCode(carrierScac);
      NetworkParticipant booker = OutboundSupport.getNetworkParticipant(bookerId);
      Alias bookerAlias = new Alias();
      bookerAlias.setAlias(TestSupport.genRandomString("BOOKERALIAS_"));
      NetworkParticipant cbParty = OutboundSupport.getNetworkParticipant(customsBrokerId);
      Alias cbPartyAlias = new Alias();
      cbPartyAlias.setAlias(TestSupport.genRandomString("CBALIAS_"));

      NetworkParticipantServiceImpl networkParticipantService = Mockito.mock(NetworkParticipantServiceImpl.class);
      ParticipantsAliasService participantsAliasService = Mockito.mock(ParticipantsAliasServiceCacheImpl.class);
      GeographyService geographyService = Mockito.mock(GeographyService.class);

      Mockito.when(networkParticipantService.getByInttraCompanyId(carrierId)).thenReturn(Optional.ofNullable(carrier));
      Mockito.when(networkParticipantService.getByInttraCompanyId(bookerId)).thenReturn(Optional.ofNullable(booker));
      Mockito.when(networkParticipantService.getByInttraCompanyId(customsBrokerId)).thenReturn(Optional.ofNullable(cbParty));
      Mockito.when(participantsAliasService.getByParticipantId(carrier.getId(),carrier.getId())).thenReturn(Optional.empty());
      Mockito.when(participantsAliasService.getByParticipantId(booker.getId(),carrier.getId())).thenReturn(Optional.ofNullable(bookerAlias));
      Mockito.when(participantsAliasService.getByParticipantId(cbParty.getId(),carrier.getId())).thenReturn(Optional.ofNullable(cbPartyAlias));


      PartyEnrichment partyEnrichment = new PartyEnrichment(networkParticipantService, participantsAliasService, geographyService);
      partyEnrichment.enrichTransactionParties(contract,enrichedAttributes,carrier.getId(), true);

      TransactionParty enrichedCarrier = contract.getTransactionParties().get(1);

      Assert.assertNotNull(contract);
      Assert.assertNotNull(contract.getTransactionParties());
      Assert.assertEquals(contract.getTransactionParties().size(),3);
      Assert.assertNotNull(contract.getTransactionParties().get(0).getPartyResolvedAlias());
      Assert.assertNotNull(contract.getTransactionParties().get(1).getPartyResolvedAlias());
      Assert.assertNotNull(contract.getTransactionParties().get(2).getPartyResolvedAlias());
      Assert.assertNotNull(contract.getTransactionParties().get(0).getPartyName());
      Assert.assertNotNull(contract.getTransactionParties().get(0).getAddress().getCity());
      Assert.assertNotNull(contract.getTransactionParties().get(0).getAddress().getCountry());
      Assert.assertNotNull(contract.getTransactionParties().get(0).getAddress().getPostalCode());
      Assert.assertNotNull(contract.getTransactionParties().get(0).getAddress().getState());
      Assert.assertNotNull(contract.getTransactionParties().get(0).getAddress().getStreet01());
      Assert.assertNotNull(contract.getTransactionParties().get(0).getAddress().getStreet02());
      Assert.assertNotNull(contract.getTransactionParties().get(0).getAddress().getCountry().getCountryName());
      Assert.assertEquals(enrichedCarrier.getPartyResolvedAlias(),carrierScac);
      Assert.assertNull(contract.getTransactionParties().get(1).getAddress());

  }
}

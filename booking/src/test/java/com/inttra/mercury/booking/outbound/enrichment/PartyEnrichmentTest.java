package com.inttra.mercury.booking.outbound.enrichment;

import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Common.Artifacts.Address;
import com.inttra.mercury.booking.model.Common.Artifacts.Country;
import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.SimpleParty;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.networkservices.alias.ParticipantsAliasService;
import com.inttra.mercury.booking.networkservices.alias.ParticipantsAliasServiceCacheImpl;
import com.inttra.mercury.booking.networkservices.alias.model.Alias;
import com.inttra.mercury.booking.networkservices.geography.GeographyService;
import com.inttra.mercury.booking.networkservices.geography.model.CountryIdentifier;
import com.inttra.mercury.booking.networkservices.geography.model.CountryIdentifierType;
import com.inttra.mercury.booking.networkservices.participant.NetworkParticipantServiceImpl;
import com.inttra.mercury.booking.outbound.OutboundSupport;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;
import org.mockito.Mockito;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.List;
import java.util.Optional;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertNull;

public class PartyEnrichmentTest {

  @Test
  public void testEnrichTransactionParties() {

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
      assertEquals(contract.getTransactionParties().size(),3);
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
      assertEquals(enrichedCarrier.getPartyResolvedAlias(),carrierScac);
      assertNull(contract.getTransactionParties().get(1).getAddress());

  }

    @Test
    public void enrichTransactionParties_resolvesAliasForValidParties() {
        Contract contract = new BookingRequestContract();
        EnrichedAttributes enrichedAttributes = new EnrichedAttributes();
        Integer ownerNetworkParticipantId = 12345;
        Alias alias = new Alias();
        alias.setAlias("Alias123");
        TransactionParty party = TransactionParty.builder()
                .partyRole(PartyRole.Carrier.toString())
                .partyINTTRACompanyId("carrierId")
                .build();
        contract.getTransactionParties().add(party);

        NetworkParticipant participant = new NetworkParticipant();
        participant.setScacCode("SCAC123");
        NetworkParticipantServiceImpl networkParticipantService = Mockito.mock(NetworkParticipantServiceImpl.class);
        Mockito.when(networkParticipantService.getByInttraCompanyId("carrierId"))
                .thenReturn(Optional.of(participant));
        ParticipantsAliasService participantsAliasService = Mockito.mock(ParticipantsAliasServiceCacheImpl.class);
        Mockito.when(participantsAliasService.getByParticipantId(participant.getId(), ownerNetworkParticipantId))
                .thenReturn(Optional.ofNullable(alias));
        GeographyService geographyService = Mockito.mock(GeographyService.class);

        PartyEnrichment enrichment = new PartyEnrichment(networkParticipantService, participantsAliasService, geographyService);
        enrichment.enrichTransactionParties(contract, enrichedAttributes, ownerNetworkParticipantId, true);

        assertEquals(contract.getTransactionParties().get(0).getPartyResolvedAlias(),"Alias123");
    }

    @Test
    public void enrichTransactionParties_removesInvalidPartyIdentifier() {
        Contract contract = new BookingRequestContract();
        EnrichedAttributes enrichedAttributes = new EnrichedAttributes();
        Integer ownerNetworkParticipantId = 12345;

        TransactionParty party = TransactionParty.builder()
                .partyRole(PartyRole.Carrier.toString())
                .partyINTTRACompanyId("invalidId")
                .build();
        contract.getTransactionParties().add(party);
        NetworkParticipant participant = new NetworkParticipant();
        participant.setScacCode("SCAC123");
        NetworkParticipantServiceImpl networkParticipantService = Mockito.mock(NetworkParticipantServiceImpl.class);
        Mockito.when(networkParticipantService.getByInttraCompanyId("invalidId"))
                .thenReturn(Optional.empty());
        ParticipantsAliasService participantsAliasService = Mockito.mock(ParticipantsAliasServiceCacheImpl.class);
        GeographyService geographyService = Mockito.mock(GeographyService.class);

        PartyEnrichment enrichment = new PartyEnrichment(networkParticipantService, participantsAliasService, geographyService);
        enrichment.enrichTransactionParties(contract, enrichedAttributes, ownerNetworkParticipantId, true);

        assertNull(contract.getTransactionParties().get(0).getPartyINTTRACompanyId());
        assertEquals("invalidId", contract.getTransactionParties().get(0).getPassThroughCode());
    }

    @Test
    public void enrichTransactionParties_setsCountryCodeForValidCountryName() {
        Contract contract = new BookingRequestContract();
        EnrichedAttributes enrichedAttributes = new EnrichedAttributes();
        Integer ownerNetworkParticipantId = 12345;

        Address address = Address.builder().country(Country.builder().countryName("USA").build()).build();
        TransactionParty party = TransactionParty.builder()
                .partyRole(PartyRole.Carrier.toString())
                .address(address)
                .build();
        contract.getTransactionParties().add(party);

        com.inttra.mercury.booking.networkservices.geography.model.Country country =
                new com.inttra.mercury.booking.networkservices.geography.model.Country();
        country.setStandardName("United States");
        country.setIdentifiers(List.of(new CountryIdentifier(555,"US",CountryIdentifierType.ISOAlpha2)));
        GeographyService geographyService = Mockito.mock(GeographyService.class);
        Mockito.when(geographyService.getCountryByName("USA"))
                .thenReturn(Optional.of(country));
        NetworkParticipant participant = new NetworkParticipant();
        participant.setScacCode("SCAC123");
        NetworkParticipantServiceImpl networkParticipantService = Mockito.mock(NetworkParticipantServiceImpl.class);
        Mockito.when(networkParticipantService.getByInttraCompanyId("12345"))
                .thenReturn(Optional.empty());
        ParticipantsAliasService participantsAliasService = Mockito.mock(ParticipantsAliasServiceCacheImpl.class);

        PartyEnrichment enrichment = new PartyEnrichment(networkParticipantService, participantsAliasService, geographyService);
        enrichment.enrichTransactionParties(contract, enrichedAttributes, ownerNetworkParticipantId, true);

        assertEquals("US", contract.getTransactionParties().get(0).getAddress().getCountry().getCountryCodeValue());
        assertEquals("United States", contract.getTransactionParties().get(0).getAddress().getCountry().getCountryName());
    }

    @Test
    public void enrichTransactionParties_doesNotSetAliasForNonCarrierRole() {
        Contract contract = new BookingRequestContract();
        EnrichedAttributes enrichedAttributes = new EnrichedAttributes();
        Integer ownerNetworkParticipantId = 12345;

        TransactionParty party = TransactionParty.builder()
                .partyRole(PartyRole.Booker.toString())
                .partyINTTRACompanyId("bookerId")
                .build();
        contract.getTransactionParties().add(party);
        NetworkParticipantServiceImpl networkParticipantService = Mockito.mock(NetworkParticipantServiceImpl.class);
        Mockito.when(networkParticipantService.getByInttraCompanyId("bookerId"))
                .thenReturn(Optional.of(new NetworkParticipant()));
        ParticipantsAliasService participantsAliasService = Mockito.mock(ParticipantsAliasServiceCacheImpl.class);
        GeographyService geographyService = Mockito.mock(GeographyService.class);
        PartyEnrichment enrichment = new PartyEnrichment(networkParticipantService, participantsAliasService, geographyService);
        enrichment.enrichTransactionParties(contract, enrichedAttributes, ownerNetworkParticipantId, true);

        assertNull(contract.getTransactionParties().get(0).getPartyResolvedAlias());
    }
}

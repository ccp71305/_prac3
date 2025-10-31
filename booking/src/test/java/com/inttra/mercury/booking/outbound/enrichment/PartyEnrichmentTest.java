package com.inttra.mercury.booking.outbound.enrichment;

import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Common.Artifacts.Address;
import com.inttra.mercury.booking.model.Common.Artifacts.Country;
import com.inttra.mercury.booking.model.Common.Artifacts.Equipment;
import com.inttra.mercury.booking.model.Common.Artifacts.EquipmentHaulage;
import com.inttra.mercury.booking.model.Common.Artifacts.HaulagePoint;
import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.SimpleParty;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.networkservices.NetworkServiceClient;
import com.inttra.mercury.booking.networkservices.alias.ParticipantsAliasService;
import com.inttra.mercury.booking.networkservices.alias.ParticipantsAliasServiceCacheImpl;
import com.inttra.mercury.booking.networkservices.alias.model.Alias;
import com.inttra.mercury.booking.networkservices.geography.GeographyService;
import com.inttra.mercury.booking.networkservices.geography.model.CountryIdentifier;
import com.inttra.mercury.booking.networkservices.geography.model.CountryIdentifierType;
import com.inttra.mercury.booking.networkservices.participant.NetworkParticipantServiceImpl;
import com.inttra.mercury.booking.networkservices.partnerships.PartnershipServiceImpl;
import com.inttra.mercury.booking.outbound.OutboundSupport;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;
import com.inttra.mercury.config.ServiceDefinition;
import jakarta.ws.rs.core.GenericType;
import org.junit.jupiter.api.BeforeEach;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertNotNull;
import static org.testng.Assert.assertNull;
import static org.testng.Assert.assertTrue;

public class PartyEnrichmentTest {

    private NetworkServiceClient client;
    private ServiceDefinition serviceDefinition;
    private PartnershipServiceImpl service;

    @BeforeMethod
    public void setUp() {
        client = mock(NetworkServiceClient.class);
        serviceDefinition = mock(ServiceDefinition.class);
        when(serviceDefinition.getUri()).thenReturn("http://test");
        service = new PartnershipServiceImpl(serviceDefinition, client);
    }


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

        NetworkParticipantServiceImpl networkParticipantService = mock(NetworkParticipantServiceImpl.class);
        ParticipantsAliasService participantsAliasService = mock(ParticipantsAliasServiceCacheImpl.class);
        GeographyService geographyService = mock(GeographyService.class);

        when(networkParticipantService.getByInttraCompanyId(carrierId)).thenReturn(Optional.ofNullable(carrier));
        when(networkParticipantService.getByInttraCompanyId(bookerId)).thenReturn(Optional.ofNullable(booker));
        when(networkParticipantService.getByInttraCompanyId(customsBrokerId)).thenReturn(Optional.ofNullable(cbParty));
        when(participantsAliasService.getByParticipantId(carrier.getId(),carrier.getId())).thenReturn(Optional.empty());
        when(participantsAliasService.getByParticipantId(booker.getId(),carrier.getId())).thenReturn(Optional.ofNullable(bookerAlias));
        when(participantsAliasService.getByParticipantId(cbParty.getId(),carrier.getId())).thenReturn(Optional.ofNullable(cbPartyAlias));


        PartyEnrichment partyEnrichment = new PartyEnrichment(networkParticipantService, participantsAliasService, geographyService);
        partyEnrichment.enrichTransactionParties(contract,enrichedAttributes,carrier.getId(), true);

        TransactionParty enrichedCarrier = contract.getTransactionParties().get(1);

        assertNotNull(contract);
        assertNotNull(contract.getTransactionParties());
        assertEquals(contract.getTransactionParties().size(),3);
        assertNotNull(contract.getTransactionParties().get(0).getPartyResolvedAlias());
        assertNotNull(contract.getTransactionParties().get(1).getPartyResolvedAlias());
        assertNotNull(contract.getTransactionParties().get(2).getPartyResolvedAlias());
        assertNotNull(contract.getTransactionParties().get(0).getPartyName());
        assertNotNull(contract.getTransactionParties().get(0).getAddress().getCity());
        assertNotNull(contract.getTransactionParties().get(0).getAddress().getCountry());
        assertNotNull(contract.getTransactionParties().get(0).getAddress().getPostalCode());
        assertNotNull(contract.getTransactionParties().get(0).getAddress().getState());
        assertNotNull(contract.getTransactionParties().get(0).getAddress().getStreet01());
        assertNotNull(contract.getTransactionParties().get(0).getAddress().getStreet02());
        assertNotNull(contract.getTransactionParties().get(0).getAddress().getCountry().getCountryName());
        assertEquals(enrichedCarrier.getPartyResolvedAlias(),carrierScac);
        assertNull(contract.getTransactionParties().get(1).getAddress());
        assertTrue(contract.getTransactionParties().get(0).getAddress().getCity().length() <= 35);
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
        NetworkParticipantServiceImpl networkParticipantService = mock(NetworkParticipantServiceImpl.class);
        when(networkParticipantService.getByInttraCompanyId("carrierId"))
                .thenReturn(Optional.of(participant));
        ParticipantsAliasService participantsAliasService = mock(ParticipantsAliasServiceCacheImpl.class);
        when(participantsAliasService.getByParticipantId(participant.getId(), ownerNetworkParticipantId))
                .thenReturn(Optional.ofNullable(alias));
        GeographyService geographyService = mock(GeographyService.class);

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
        NetworkParticipantServiceImpl networkParticipantService = mock(NetworkParticipantServiceImpl.class);
        when(networkParticipantService.getByInttraCompanyId("invalidId"))
                .thenReturn(Optional.empty());
        ParticipantsAliasService participantsAliasService = mock(ParticipantsAliasServiceCacheImpl.class);
        GeographyService geographyService = mock(GeographyService.class);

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
        GeographyService geographyService = mock(GeographyService.class);
        when(geographyService.getCountryByName("USA"))
                .thenReturn(Optional.of(country));
        NetworkParticipant participant = new NetworkParticipant();
        participant.setScacCode("SCAC123");
        NetworkParticipantServiceImpl networkParticipantService = mock(NetworkParticipantServiceImpl.class);
        when(networkParticipantService.getByInttraCompanyId("12345"))
                .thenReturn(Optional.empty());
        ParticipantsAliasService participantsAliasService = mock(ParticipantsAliasServiceCacheImpl.class);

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
        NetworkParticipantServiceImpl networkParticipantService = mock(NetworkParticipantServiceImpl.class);
        when(networkParticipantService.getByInttraCompanyId("bookerId"))
                .thenReturn(Optional.of(new NetworkParticipant()));
        ParticipantsAliasService participantsAliasService = mock(ParticipantsAliasServiceCacheImpl.class);
        GeographyService geographyService = mock(GeographyService.class);
        PartyEnrichment enrichment = new PartyEnrichment(networkParticipantService, participantsAliasService, geographyService);
        enrichment.enrichTransactionParties(contract, enrichedAttributes, ownerNetworkParticipantId, true);

        assertNull(contract.getTransactionParties().get(0).getPartyResolvedAlias());
    }





    @Test
    void testGetPartnershipParticipantsReturnsList() {
        List<NetworkParticipant> expected = Arrays.asList(mock(NetworkParticipant.class), mock(NetworkParticipant.class));
        when(client.get(eq("http://test/verify/123"), isNull(), any(GenericType.class)))
                .thenReturn(Optional.of(expected));

        List<NetworkParticipant> result = service.getPartnershipParticipants(123);

        assertEquals(expected, result);
    }

    @Test
    void testGetPartnershipParticipantsReturnsEmptyListOnEmptyOptional() {
        when(client.get(anyString(), isNull(), any(GenericType.class)))
                .thenReturn(Optional.empty());

        List<NetworkParticipant> result = service.getPartnershipParticipants(456);

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void testGetPartnershipParticipantsWithNullId() {
        when(client.get(eq("http://test/verify/null"), isNull(), any(GenericType.class)))
                .thenReturn(Optional.of(Collections.emptyList()));

        List<NetworkParticipant> result = service.getPartnershipParticipants(null);

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    public void testEnrichHaulageParties_WithValidAddress() {
        BookingRequestContract contract = new BookingRequestContract();
        EnrichedAttributes enrichedAttributes = new EnrichedAttributes();
        Integer ownerNetworkParticipantId = 12345;

        Address validAddress = Address.builder()
                .city("New York")
                .country(Country.builder().countryName("USA").build())
                .build();

        TransactionParty haulageParty = TransactionParty.builder()
                .partyRole(PartyRole.ShipFrom.toString())
                .address(validAddress)
                .build();
        
        enrichedAttributes.addTransactionParty(haulageParty);

        contract.getEquipments().add(Equipment.builder()
                .haulage(EquipmentHaulage.builder()
                        .points(List.of(HaulagePoint.builder()
                                .haulageParty(haulageParty)
                                .build()))
                        .build())
                .build());

        GeographyService geographyService = mock(GeographyService.class);
        NetworkParticipantServiceImpl networkParticipantService = mock(NetworkParticipantServiceImpl.class);
        ParticipantsAliasService participantsAliasService = mock(ParticipantsAliasServiceCacheImpl.class);

        PartyEnrichment enrichment = new PartyEnrichment(networkParticipantService, participantsAliasService, geographyService);
        enrichment.enrichHaulageParties(contract, enrichedAttributes, ownerNetworkParticipantId, true);

        assertNotNull(contract.calcEquipment().get(0).getHaulage().getPoints().get(0).getHaulageParty().getAddress());
        assertEquals("New York", contract.calcEquipment().get(0).getHaulage().getPoints().get(0).getHaulageParty().getAddress().getCity());
    }

   @Test
    public void testEnrichHaulageParties_WithEmptyAddress() {
        BookingRequestContract contract = new BookingRequestContract();
        EnrichedAttributes enrichedAttributes = new EnrichedAttributes();
        Integer ownerNetworkParticipantId = 12345;

        Address emptyAddress = Address.builder().build();

        TransactionParty haulageParty = TransactionParty.builder()
                .partyRole(PartyRole.ShipFrom.toString())
                .address(emptyAddress)
                .build();

       contract.getEquipments().add(Equipment.builder()
               .haulage(EquipmentHaulage.builder()
                       .points(List.of(HaulagePoint.builder()
                               .haulageParty(haulageParty)
                               .build()))
                       .build())
               .build());
       TransactionParty resolvedParty = TransactionParty.builder()
               .partyRole(PartyRole.ShipFrom.toString())
               .address(Address.builder()
                       .city("Default City")
                       .country(Country.builder().countryName("Default Country").build())
                       .build())
               .build();
       enrichedAttributes.addTransactionParty(resolvedParty);

        GeographyService geographyService = mock(GeographyService.class);
        NetworkParticipantServiceImpl networkParticipantService = mock(NetworkParticipantServiceImpl.class);
        ParticipantsAliasService participantsAliasService = mock(ParticipantsAliasServiceCacheImpl.class);

        PartyEnrichment enrichment = new PartyEnrichment(networkParticipantService, participantsAliasService, geographyService);
        enrichment.enrichHaulageParties(contract, enrichedAttributes, ownerNetworkParticipantId, true);
       assertEquals("Default City", contract.calcEquipment().get(0).getHaulage().getPoints().get(0).getHaulageParty().getAddress().getCity());

    }
    @Test
    public void testEnrichHaulageParties_WithCityNameTooLong() {
        BookingRequestContract contract = new BookingRequestContract();
        EnrichedAttributes enrichedAttributes = new EnrichedAttributes();
        Integer ownerNetworkParticipantId = 12345;

        Address validAddress = Address.builder()
                .city(TestSupport.genRandomString("CITY_", 70))
                .country(Country.builder().countryName("USA").build())
                .build();

        TransactionParty haulageParty = TransactionParty.builder()
                .partyRole(PartyRole.ShipFrom.toString())
                .address(validAddress)
                .build();
        
        enrichedAttributes.addTransactionParty(haulageParty);

        contract.getEquipments().add(Equipment.builder()
                .haulage(EquipmentHaulage.builder()
                        .points(List.of(HaulagePoint.builder()
                                .haulageParty(haulageParty)
                                .build()))
                        .build())
                .build());

        GeographyService geographyService = mock(GeographyService.class);
        NetworkParticipantServiceImpl networkParticipantService = mock(NetworkParticipantServiceImpl.class);
        ParticipantsAliasService participantsAliasService = mock(ParticipantsAliasServiceCacheImpl.class);

        PartyEnrichment enrichment = new PartyEnrichment(networkParticipantService, participantsAliasService, geographyService);
        enrichment.enrichHaulageParties(contract, enrichedAttributes, ownerNetworkParticipantId, true);

        assertNotNull(contract.calcEquipment().get(0).getHaulage().getPoints().get(0).getHaulageParty().getAddress().getCity());
        assertTrue(contract.calcEquipment().get(0).getHaulage().getPoints().get(0).getHaulageParty().getAddress().getCity().length() <= 35);
    }

}

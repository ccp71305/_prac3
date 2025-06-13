package com.inttra.mercury.booking.service;

import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.Common.Artifacts.Contact;
import com.inttra.mercury.booking.model.Common.Artifacts.NetworkContact;
import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.model.Party;
import com.inttra.mercury.booking.networkservices.alias.ParticipantsAliasService;
import com.inttra.mercury.booking.networkservices.alias.model.Alias;
import com.inttra.mercury.booking.networkservices.alias.model.ReferencedEntityType;
import com.inttra.mercury.booking.networkservices.participant.NetworkParticipantServiceImpl;
import org.mockito.Mockito;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.when;

public class PartyLocatorTest {

    @Test
    public void testGetPartyWithInttraId() throws Exception {

        String carrierId = TestSupport.genRandomString("CARRIER_");

        NetworkParticipantServiceImpl networkService = Mockito.mock(NetworkParticipantServiceImpl.class);
        ParticipantsAliasService aliasService = Mockito.mock(ParticipantsAliasService.class);
        PartyLocator partyLocator = new PartyLocator(networkService, aliasService);

        when(networkService.getByInttraCompanyId(Mockito.eq(carrierId)))
            .thenReturn(Optional.of(new NetworkParticipant(0, carrierId, carrierId, null)));

        BookingRequestContract input = new BookingRequestContract();
        TransactionParty transactionParty = new TransactionParty();
        transactionParty.setPartyRole(PartyRole.Carrier.toString());
        transactionParty.setPartyINTTRACompanyId(carrierId);
        input.addTransactionParty(transactionParty);

        Party carrier = partyLocator.resolveParty(transactionParty,TestSupport.genRandomString("Booker_"));

        Assert.assertNotNull(carrier);
        Assert.assertNotNull(carrier.getPartyId());
        Assert.assertEquals(carrier.getPartyId(), carrierId);

        Mockito.verify(networkService).getByInttraCompanyId(Mockito.eq(carrierId));
        Mockito.verifyNoMoreInteractions(networkService);
    }

    @Test
    public void testGetPartyWithUnresolvableCarrierId() throws Exception {

        String carrierId = TestSupport.genRandomString("CARRIER_");

        NetworkParticipantServiceImpl networkService = Mockito.mock(NetworkParticipantServiceImpl.class);
        when(networkService.getByInttraCompanyId(Mockito.eq(carrierId))).thenReturn(Optional.empty());

        BookingRequestContract input = new BookingRequestContract();
        TransactionParty transactionParty = new TransactionParty();
        transactionParty.setRole(PartyRole.Carrier);
        transactionParty.setPartyINTTRACompanyId(carrierId);
        input.addTransactionParty(transactionParty);

        ParticipantsAliasService aliasService = Mockito.mock(ParticipantsAliasService.class);
        PartyLocator partyLocator = new PartyLocator(networkService, aliasService);

        partyLocator.resolveParty(transactionParty,TestSupport.genRandomString("Booker_"));
    }

    @Test
    public void testGetPartyWithUnresolvableAlias() throws Exception {

        String carrierAlias = TestSupport.genRandomString("ALIAS");
        String aliasOwner = TestSupport.genRandomString("ALIAS_OWNER");

        String carrierId = "123456";

        ParticipantsAliasService aliasService = Mockito.mock(ParticipantsAliasService.class);
        when(aliasService.getByAliasName(any(), anyInt())).thenReturn(Optional.empty());

        NetworkParticipantServiceImpl networkService = Mockito.mock(NetworkParticipantServiceImpl.class);
        when(networkService.getByInttraCompanyId(any())).thenReturn(Optional.empty());

        BookingRequestContract input = new BookingRequestContract();

        TransactionParty transactionParty = new TransactionParty();
        transactionParty.setRole(PartyRole.Carrier);
        transactionParty.setPartyAlias(carrierAlias);

        TransactionParty transactionParty2 = new TransactionParty();
        transactionParty2.setRole(PartyRole.Booker);
        transactionParty2.setPartyINTTRACompanyId(aliasOwner);
        input.addTransactionParty(transactionParty);

        PartyLocator partyLocator = new PartyLocator(networkService, aliasService);

        partyLocator.resolveParty(transactionParty,aliasOwner);
    }

    @Test
    public void testGetPartyWithScac() throws Exception {

        String carrierId = TestSupport.genRandomString("CARRIER_");
        String carrierScac = TestSupport.genRandomString("SCAC_");

        NetworkParticipantServiceImpl networkService = Mockito.mock(NetworkParticipantServiceImpl.class);
        when(networkService.getByScacCode(Mockito.eq(carrierScac)))
                .thenReturn(Optional.of(new NetworkParticipant(0, carrierId, carrierId, null)));

        BookingRequestContract input = new BookingRequestContract();
        TransactionParty transactionParty = new TransactionParty();
        transactionParty.setRole(PartyRole.Carrier);
        transactionParty.setPartyAlias(carrierScac);
        input.addTransactionParty(transactionParty);

        ParticipantsAliasService aliasService = Mockito.mock(ParticipantsAliasService.class);
        PartyLocator partyLocator = new PartyLocator(networkService, aliasService);

        Party carrier = partyLocator.resolveCarrier(transactionParty,TestSupport.genRandomString("Booker_"));

        Assert.assertNotNull(carrier);
        Assert.assertNotNull(carrier.getPartyId());
        Assert.assertEquals(carrier.getPartyId(), carrierId);
        Mockito.verify(networkService).getByScacCode(Mockito.eq(carrierScac));
    }

    @Test
    public void testGetPartyWithAlias() throws Exception {

        String carrierId = TestSupport.genRandomString("CARRIER_");
        String carrierAlias = TestSupport.genRandomString("ALIAS_");
        String aliasOwner = "1230504";
        int aliasOwnerId = 1230504;

        NetworkParticipantServiceImpl networkService = Mockito.mock(NetworkParticipantServiceImpl.class);
        ParticipantsAliasService aliasService = Mockito.mock(ParticipantsAliasService.class);
        PartyLocator partyLocator = new PartyLocator(networkService, aliasService);

        when(networkService.getByInttraCompanyId(Mockito.eq(aliasOwner)))
            .thenReturn(Optional.of(new NetworkParticipant(aliasOwnerId, aliasOwner, aliasOwner, null)));
        when(networkService.getByScacCode(Mockito.eq(carrierAlias))).thenReturn(Optional.empty());
        when(aliasService.getByAliasName(Mockito.eq(carrierAlias), Mockito.eq(aliasOwnerId)))
            .thenReturn(Optional.of(Collections.singletonList(Alias.builder().refId(1).build())));

        when(networkService.getByNetworkParticipantId(1)).thenReturn(
                Optional.of(new NetworkParticipant(1, carrierId, carrierId, null))
        );
        TransactionParty transactionParty = new TransactionParty();
        transactionParty.setRole(PartyRole.Carrier);
        transactionParty.setPartyAlias(carrierAlias);

        Party carrier = partyLocator.resolveParty(transactionParty,aliasOwner);

        Assert.assertNotNull(carrier);
        Assert.assertNotNull(carrier.getPartyId());
        Assert.assertEquals(carrier.getPartyId(), carrierId);

        Mockito.verify(aliasService).getByAliasName(Mockito.eq(carrierAlias),Mockito.eq(aliasOwnerId));

    }

    @Test
    public void testGetPartyWithNoCarrierId() throws Exception {
        BookingRequestContract input = Mockito.mock(BookingRequestContract.class);
        when(input.getCarrier()).thenReturn(null);

        NetworkParticipantServiceImpl networkService = Mockito.mock(NetworkParticipantServiceImpl.class);
        ParticipantsAliasService aliasService = Mockito.mock(ParticipantsAliasService.class);
        PartyLocator partyLocator = new PartyLocator(networkService, aliasService);

        Party carrier = partyLocator.resolveParty(null,TestSupport.genRandomString("Booker_"));

        Assert.assertNull(carrier);
    }
    
    @Test
    public void testResolvePartyAlias_emptyParty(){

        NetworkParticipantServiceImpl networkService = Mockito.mock(NetworkParticipantServiceImpl.class);
        ParticipantsAliasService aliasService = Mockito.mock(ParticipantsAliasService.class);
        PartyLocator partyLocator = new PartyLocator(networkService, aliasService);
        TransactionParty transactionParty = new TransactionParty();
        transactionParty.setRole(PartyRole.Carrier);
        transactionParty.setPartyINTTRACompanyId(null);
        transactionParty.setPartyAlias("ALIAS");
        NetworkParticipant networkParticipant = new NetworkParticipant(1, "CARRIER_ID", "CARRIER_NAME", null);
        Alias alias1 = Alias.builder().refId(1).refType(ReferencedEntityType.PARTICIPANT).build();
        Alias alias2 = Alias.builder().refId(2).refType(ReferencedEntityType.PARTICIPANT).build();
        when(aliasService.getByAliasName(any(),anyInt())).thenReturn(Optional.of(List.of(alias1, alias2)));
        
        when(networkService.getByInttraCompanyId(Mockito.anyString())).thenReturn(Optional.of(networkParticipant));
        TransactionParty party = partyLocator.resolveParty(transactionParty, TestSupport.genRandomString("Booker_"));
        Assert.assertTrue(party!=null);
    }

    @Test
    public void testResolvePartyCompanyId(){

        NetworkParticipantServiceImpl networkService = Mockito.mock(NetworkParticipantServiceImpl.class);
        ParticipantsAliasService aliasService = Mockito.mock(ParticipantsAliasService.class);
        PartyLocator partyLocator = new PartyLocator(networkService, aliasService);
        TransactionParty transactionParty = new TransactionParty();
        transactionParty.setRole(PartyRole.Carrier);
        transactionParty.setPartyINTTRACompanyId("12345");
        transactionParty.setPartyAlias(null);
        NetworkParticipant networkParticipant = new NetworkParticipant(1, "CARRIER_ID", "CARRIER_NAME", null);
        networkParticipant.setContact(NetworkContact.builder().id(123).emailAddress("testemail")
                        .primaryPhone("testphone")
                        .fax("testfax")
                        .firstName("TestFirstName")
                        .surname("TestSurname")
                
                .build());

        when(networkService.getByInttraCompanyId(Mockito.anyString())).thenReturn(Optional.of(networkParticipant));
        TransactionParty party = partyLocator.resolveParty(transactionParty, TestSupport.genRandomString("Booker_"));
        Assert.assertTrue(party!=null);
    }
    
}

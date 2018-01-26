package com.inttra.mercury.booking.service;

import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;
import com.inttra.mercury.booking.model.request.artifacts.BRTransaction;
import com.inttra.mercury.booking.model.request.artifacts.BRTransactionParty;
import com.inttra.mercury.booking.model.request.types.BRTransactionPartyRole;
import com.inttra.mercury.booking.model.Party;
import org.mockito.Mockito;
import org.testng.Assert;
import org.testng.annotations.Test;

public class OtherPartyLocatorTest {

    @Test
    public void testGetPartyWithInttraId() throws Exception {

        String carrierId = TestSupport.genRandomString("CARRIER_");

        PlatformService platformService = Mockito.mock(PlatformService.class);
        Mockito.when(platformService.resolveInttraId(Mockito.eq(carrierId)))
            .thenReturn(new NetworkParticipant(0, carrierId, carrierId, null));

        BookingRequestContract input = new BookingRequestContract();
        BRTransactionParty transactionParty = new BRTransactionParty();
        transactionParty.setRole(BRTransactionPartyRole.Carrier);
        transactionParty.setPartyINTTRACompanyId(carrierId);
        input.setTransaction(new BRTransaction());
        input.getTransaction().addTransactionParty(transactionParty);

        OtherPartyLocator otherPartyLocator = new OtherPartyLocator(platformService);

        Party carrier = otherPartyLocator.getParty(input);

        Assert.assertNotNull(carrier);
        Assert.assertNotNull(carrier.getPartyId());
        Assert.assertEquals(carrier.getPartyId(), carrierId);

        Mockito.verify(platformService).resolveInttraId(Mockito.eq(carrierId));
        Mockito.verifyNoMoreInteractions(platformService);
    }

    @Test(expectedExceptions = IllegalArgumentException.class)
    public void testGetPartyWithUnresolvableCarrierId() throws Exception {

        String carrierId = TestSupport.genRandomString("CARRIER_");

        PlatformService platformService = Mockito.mock(PlatformService.class);
        Mockito.when(platformService.resolveInttraId(Mockito.eq(carrierId))).thenReturn(null);

        BookingRequestContract input = new BookingRequestContract();
        BRTransactionParty transactionParty = new BRTransactionParty();
        transactionParty.setRole(BRTransactionPartyRole.Carrier);
        transactionParty.setPartyINTTRACompanyId(carrierId);
        input.setTransaction(new BRTransaction());
        input.getTransaction().addTransactionParty(transactionParty);

        OtherPartyLocator otherPartyLocator = new OtherPartyLocator(platformService);

        otherPartyLocator.getParty(input);
    }

    @Test(expectedExceptions = IllegalArgumentException.class)
    public void testGetPartyWithUnresolvableAlias() throws Exception {

        String carrierAlias = TestSupport.genRandomString("ALIAS");
        String aliasOwner = TestSupport.genRandomString("ALIAS_OWNER");

        PlatformService platformService = Mockito.mock(PlatformService.class);
        Mockito.when(
            platformService.resolvePartyAlias(Mockito.eq(aliasOwner), Mockito.eq(carrierAlias)))
            .thenReturn(null);

        BookingRequestContract input = new BookingRequestContract();

        BRTransactionParty transactionParty = new BRTransactionParty();
        transactionParty.setRole(BRTransactionPartyRole.Carrier);
        transactionParty.setPartyAlias(carrierAlias);

        BRTransactionParty transactionParty2 = new BRTransactionParty();
        transactionParty2.setRole(BRTransactionPartyRole.Booker);
        transactionParty2.setPartyINTTRACompanyId(aliasOwner);

        input.setTransaction(new BRTransaction());
        input.getTransaction().addTransactionParty(transactionParty);

        OtherPartyLocator otherPartyLocator = new OtherPartyLocator(platformService);

        otherPartyLocator.getParty(input);
    }

    @Test
    public void testGetPartyWithScac() throws Exception {

        String carrierId = TestSupport.genRandomString("CARRIER_");
        String carrierScac = TestSupport.genRandomString("SCAC_");

        PlatformService platformService = Mockito.mock(PlatformService.class);
        Mockito.when(platformService.resolveScac(Mockito.eq(carrierScac)))
            .thenReturn(new NetworkParticipant(0, carrierId, carrierId, null));

        BookingRequestContract input = new BookingRequestContract();
        BRTransactionParty transactionParty = new BRTransactionParty();
        transactionParty.setRole(BRTransactionPartyRole.Carrier);
        transactionParty.setPartyAlias(carrierScac);
        input.setTransaction(new BRTransaction());
        input.getTransaction().addTransactionParty(transactionParty);

        OtherPartyLocator otherPartyLocator = new OtherPartyLocator(platformService);

        Party carrier = otherPartyLocator.getParty(input);

        Assert.assertNotNull(carrier);
        Assert.assertNotNull(carrier.getPartyId());
        Assert.assertEquals(carrier.getPartyId(), carrierId);
        Mockito.verify(platformService).resolveScac(Mockito.eq(carrierScac));
        Mockito.verifyNoMoreInteractions(platformService);
    }

    @Test
    public void testGetPartyWithAlias() throws Exception {

        String carrierId = TestSupport.genRandomString("CARRIER_");
        String carrierAlias = TestSupport.genRandomString("ALIAS_");
        String aliasOwner = TestSupport.genRandomString("ALIAS_OWNER_");

        PlatformService platformService = Mockito.mock(PlatformService.class);
        Mockito.when(platformService.resolveInttraId(Mockito.eq(aliasOwner)))
            .thenReturn(new NetworkParticipant(0, aliasOwner, aliasOwner, null));
        Mockito.when(platformService.resolveScac(Mockito.eq(carrierAlias))).thenReturn(null);
        Mockito.when(
            platformService.resolvePartyAlias(Mockito.eq(aliasOwner), Mockito.eq(carrierAlias)))
            .thenReturn(new NetworkParticipant(1, carrierId, carrierId, null));

        BookingRequestContract input = new BookingRequestContract();
        BRTransactionParty transactionParty = new BRTransactionParty();
        transactionParty.setRole(BRTransactionPartyRole.Carrier);
        transactionParty.setPartyAlias(carrierAlias);
        input.setTransaction(new BRTransaction());
        input.getTransaction().addTransactionParty(transactionParty);

        transactionParty = new BRTransactionParty();
        transactionParty.setRole(BRTransactionPartyRole.Booker);
        transactionParty.setPartyINTTRACompanyId(aliasOwner);
        input.getTransaction().addTransactionParty(transactionParty);

        OtherPartyLocator otherPartyLocator = new OtherPartyLocator(platformService);

        Party carrier = otherPartyLocator.getParty(input);

        Assert.assertNotNull(carrier);
        Assert.assertNotNull(carrier.getPartyId());
        Assert.assertEquals(carrier.getPartyId(), carrierId);

        Mockito.verify(platformService).resolveInttraId(Mockito.eq(aliasOwner));
        Mockito.verify(platformService).resolveScac(Mockito.eq(carrierAlias));
        Mockito.verify(platformService)
            .resolvePartyAlias(Mockito.eq(aliasOwner), Mockito.eq(carrierAlias));
        Mockito.verifyNoMoreInteractions(platformService);
    }

    @Test
    public void testGetPartyWithNoCarrierId() throws Exception {

        PlatformService platformService = Mockito.mock(PlatformService.class);

        BookingRequestContract input = Mockito.mock(BookingRequestContract.class);
        Mockito.when(input.getCarrier()).thenReturn(null);

        OtherPartyLocator otherPartyLocator = new OtherPartyLocator(platformService);

        Party carrier = otherPartyLocator.getParty(input);

        Assert.assertNull(carrier);
    }
}

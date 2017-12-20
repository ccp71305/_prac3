package com.inttra.mercury.booking.service;

import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.INTTRABookingRequest.Artifacts.BRTransactionParty;
import com.inttra.mercury.booking.model.INTTRABookingRequest.Types.BRTransactionPartyRole;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyIdentifierType;
import com.inttra.mercury.booking.model.Party;
import org.junit.Ignore;
import org.mockito.Mockito;
import org.testng.Assert;
import org.testng.annotations.Test;

import com.inttra.mercury.booking.TestSupport;

public class CarrierLocatorTest {

	@Test
	public void testGetPartyWithInttraId() throws Exception {
		
		String carrierId = TestSupport.genRandomString("CARRIER_");
		
		PlatformService platformService = Mockito.mock(PlatformService.class);
		Mockito.when(platformService.isValidInttraId(Mockito.eq(carrierId))).thenReturn(true);

		BookingRequestContract input = new BookingRequestContract();
		BRTransactionParty transactionParty = new BRTransactionParty();
		transactionParty.setRole(BRTransactionPartyRole.Carrier);
		transactionParty.setPartyINTTRACompanyId(carrierId);
		input.addTransactionParty(transactionParty);
		
		CarrierLocator carrierLocator = new CarrierLocator(platformService);

		Party carrier = carrierLocator.getParty(input);
		
		Assert.assertNotNull(carrier);
		Assert.assertNotNull(carrier.getPartyId());
		Assert.assertEquals(carrier.getPartyId(), carrierId);
		
		Mockito.verify(platformService).isValidInttraId(Mockito.eq(carrierId));
		Mockito.verifyNoMoreInteractions(platformService);

	}
	
	@Test(expectedExceptions = IllegalArgumentException.class)
	public void testGetPartyWithUnresolvableCarrierId() throws Exception {
		
		String carrierId = TestSupport.genRandomString("CARRIER_");
		String alias = TestSupport.genRandomString("ALIAS_");
		String aliasOwner = TestSupport.genRandomString("ALIAS_OWNER_");		
		
		PlatformService platformService = Mockito.mock(PlatformService.class);
		Mockito.when(platformService.isValidInttraId(Mockito.eq(carrierId))).thenReturn(false);
		Mockito.when(platformService.resolveScac(Mockito.eq(carrierId))).thenReturn(null);
		Mockito.when(platformService.resolvePartyAlias(Mockito.eq(aliasOwner), Mockito.eq(alias))).thenReturn(null);

		BookingRequestContract input = new BookingRequestContract();
		BRTransactionParty transactionParty = new BRTransactionParty();
		transactionParty.setRole(BRTransactionPartyRole.Carrier);
		transactionParty.setPartyINTTRACompanyId(carrierId);
		input.addTransactionParty(transactionParty);

		CarrierLocator carrierLocator = new CarrierLocator(platformService);
		
		carrierLocator.getParty(input);

	}
	
	@Test
	@Ignore
	public void testGetPartyWithScac() throws Exception {
		
		String scac = TestSupport.genRandomString("SCAC_");
		String carrierId = TestSupport.genRandomString("CARRIER_");
		
		PlatformService platformService = Mockito.mock(PlatformService.class);
		Mockito.when(platformService.resolveScac(Mockito.eq(scac))).thenReturn(carrierId);

		BookingRequestContract input = new BookingRequestContract();
		BRTransactionParty transactionParty = new BRTransactionParty();
		transactionParty.setRole(BRTransactionPartyRole.Carrier);
		transactionParty.setPartyINTTRACompanyId(carrierId);
		input.addTransactionParty(transactionParty);
		
		CarrierLocator carrierLocator = new CarrierLocator(platformService);

		Party carrier = carrierLocator.getParty(input);
		
		Assert.assertNotNull(carrier);
		Assert.assertNotNull(carrier.getPartyId());
		Assert.assertEquals(carrier.getPartyId(), carrierId);
		
		Mockito.verify(platformService).isValidInttraId(Mockito.eq(scac));
		Mockito.verify(platformService).resolveScac(Mockito.eq(scac));
		Mockito.verifyNoMoreInteractions(platformService);

	}
	
	@Test
	public void testGetPartyWithAlias() throws Exception {

		String carrierId = TestSupport.genRandomString("CARRIER_");
		String alias = TestSupport.genRandomString("ALIAS_");
		String aliasOwner = TestSupport.genRandomString("ALIAS_OWNER_");
		
		PlatformService platformService = Mockito.mock(PlatformService.class);
		Mockito.when(platformService.isValidInttraId(Mockito.eq(alias))).thenReturn(false);
		Mockito.when(platformService.resolveScac(Mockito.eq(alias))).thenReturn(null);
		Mockito.when(platformService.resolvePartyAlias(Mockito.eq(aliasOwner), Mockito.eq(alias))).thenReturn(carrierId);

		BookingRequestContract input = new BookingRequestContract();
		BRTransactionParty transactionParty = new BRTransactionParty();
		transactionParty.setRole(BRTransactionPartyRole.Carrier);
		transactionParty.setPartyAlias(alias);
		input.addTransactionParty(transactionParty);

		transactionParty = new BRTransactionParty();
		transactionParty.setRole(BRTransactionPartyRole.Booker);
		transactionParty.setPartyINTTRACompanyId(aliasOwner);
		input.addTransactionParty(transactionParty);
		
		CarrierLocator carrierLocator = new CarrierLocator(platformService);

		Party carrier = carrierLocator.getParty(input);
		
		Assert.assertNotNull(carrier);
		Assert.assertNotNull(carrier.getPartyId());
		Assert.assertEquals(carrier.getPartyId(), carrierId);
		
		Mockito.verify(platformService).isValidInttraId(Mockito.eq(alias));
		Mockito.verify(platformService).resolveScac(Mockito.eq(alias));
		Mockito.verify(platformService).resolvePartyAlias(Mockito.eq(aliasOwner), Mockito.eq(alias));
		Mockito.verifyNoMoreInteractions(platformService);
	}
	
	@Test
	public void testGetPartyWithNoCarrierId() throws Exception {
		
		PlatformService platformService = Mockito.mock(PlatformService.class);

		BookingRequestContract input = new BookingRequestContract();
		Mockito.when(input.getCarrierId()).thenReturn(null);

		CarrierLocator carrierLocator = new CarrierLocator(platformService);
		
		Party carrier = carrierLocator.getParty(input);
		
		Assert.assertNull(carrier);
	}

}

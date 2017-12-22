package com.inttra.mercury.booking.service;

import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.INTTRABookingRequest.Artifacts.BRTransaction;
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
		input.setBrTransaction(new BRTransaction());
		input.getBrTransaction().addTransactionParty(transactionParty);
		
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
		
		PlatformService platformService = Mockito.mock(PlatformService.class);
		Mockito.when(platformService.isValidInttraId(Mockito.eq(carrierId))).thenReturn(false);

		BookingRequestContract input = new BookingRequestContract();
		BRTransactionParty transactionParty = new BRTransactionParty();
		transactionParty.setRole(BRTransactionPartyRole.Carrier);
		transactionParty.setPartyINTTRACompanyId(carrierId);
		input.setBrTransaction(new BRTransaction());
		input.getBrTransaction().addTransactionParty(transactionParty);

		CarrierLocator carrierLocator = new CarrierLocator(platformService);
		
		carrierLocator.getParty(input);

	}

	@Test(expectedExceptions = IllegalArgumentException.class)
	public void testGetPartyWithUnresolvableAlias() throws Exception {

		String carrierAlias = TestSupport.genRandomString("ALIAS");
		String aliasOwner = TestSupport.genRandomString("ALIAS_OWNER");

		PlatformService platformService = Mockito.mock(PlatformService.class);
		Mockito.when(platformService.resolvePartyAlias(Mockito.eq(aliasOwner),Mockito.eq(carrierAlias))).thenReturn(null);

		BookingRequestContract input = new BookingRequestContract();

		BRTransactionParty transactionParty = new BRTransactionParty();
		transactionParty.setRole(BRTransactionPartyRole.Carrier);
		transactionParty.setPartyAlias(carrierAlias);

		BRTransactionParty transactionParty2 = new BRTransactionParty();
		transactionParty2.setRole(BRTransactionPartyRole.Booker);
		transactionParty2.setPartyINTTRACompanyId(aliasOwner);

		input.setBrTransaction(new BRTransaction());
		input.getBrTransaction().addTransactionParty(transactionParty);

		CarrierLocator carrierLocator = new CarrierLocator(platformService);

		carrierLocator.getParty(input);

	}
	
	@Test
	public void testGetPartyWithScac() throws Exception {
		
		String partyIdFromScac = TestSupport.genRandomString("SCAC_");
		String carrierScac = TestSupport.genRandomString("CARRIER_");
		
		PlatformService platformService = Mockito.mock(PlatformService.class);
		Mockito.when(platformService.resolveScac(Mockito.eq(carrierScac))).thenReturn(partyIdFromScac);

		BookingRequestContract input = new BookingRequestContract();
		BRTransactionParty transactionParty = new BRTransactionParty();
		transactionParty.setRole(BRTransactionPartyRole.Carrier);
		transactionParty.setPartyAlias(carrierScac);
		input.setBrTransaction(new BRTransaction());
		input.getBrTransaction().addTransactionParty(transactionParty);
		
		CarrierLocator carrierLocator = new CarrierLocator(platformService);

		Party carrier = carrierLocator.getParty(input);
		
		Assert.assertNotNull(carrier);
		Assert.assertNotNull(carrier.getPartyId());
		Assert.assertEquals(carrier.getPartyId(), partyIdFromScac);
		Mockito.verify(platformService).resolveScac(Mockito.eq(carrierScac));
		Mockito.verifyNoMoreInteractions(platformService);

	}
	
	@Test
	public void testGetPartyWithAlias() throws Exception {

		String carrierId = TestSupport.genRandomString("CARRIER_");
		String carrierAlias = TestSupport.genRandomString("ALIAS_");
		String aliasOwner = TestSupport.genRandomString("ALIAS_OWNER_");
		
		PlatformService platformService = Mockito.mock(PlatformService.class);
		Mockito.when(platformService.isValidInttraId(Mockito.eq(aliasOwner))).thenReturn(true);
		Mockito.when(platformService.resolveScac(Mockito.eq(carrierAlias))).thenReturn(null);
		Mockito.when(platformService.resolvePartyAlias(Mockito.eq(aliasOwner), Mockito.eq(carrierAlias))).thenReturn(carrierId);


		BookingRequestContract input = new BookingRequestContract();
		BRTransactionParty transactionParty = new BRTransactionParty();
		transactionParty.setRole(BRTransactionPartyRole.Carrier);
		transactionParty.setPartyAlias(carrierAlias);
		input.setBrTransaction(new BRTransaction());
		input.getBrTransaction().addTransactionParty(transactionParty);

		transactionParty = new BRTransactionParty();
		transactionParty.setRole(BRTransactionPartyRole.Booker);
		transactionParty.setPartyINTTRACompanyId(aliasOwner);
		input.getBrTransaction().addTransactionParty(transactionParty);
		
		CarrierLocator carrierLocator = new CarrierLocator(platformService);

		Party carrier = carrierLocator.getParty(input);
		
		Assert.assertNotNull(carrier);
		Assert.assertNotNull(carrier.getPartyId());
		Assert.assertEquals(carrier.getPartyId(), carrierId);

		Mockito.verify(platformService).isValidInttraId(Mockito.eq(aliasOwner));
		Mockito.verify(platformService).resolveScac(Mockito.eq(carrierAlias));
		Mockito.verify(platformService).resolvePartyAlias(Mockito.eq(aliasOwner), Mockito.eq(carrierAlias));
		Mockito.verifyNoMoreInteractions(platformService);
	}
	
	@Test
	public void testGetPartyWithNoCarrierId() throws Exception {
		
		PlatformService platformService = Mockito.mock(PlatformService.class);

		BookingRequestContract input = Mockito.mock(BookingRequestContract.class);
		Mockito.when(input.getCarrier()).thenReturn(null);

		CarrierLocator carrierLocator = new CarrierLocator(platformService);
		
		Party carrier = carrierLocator.getParty(input);
		
		Assert.assertNull(carrier);
	}

}

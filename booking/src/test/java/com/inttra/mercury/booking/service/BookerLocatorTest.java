package com.inttra.mercury.booking.service;

import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.INTTRABookingRequest.Artifacts.BRTransactionParty;
import com.inttra.mercury.booking.model.INTTRABookingRequest.Types.BRTransactionPartyRole;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyIdentifierType;
import com.inttra.mercury.booking.model.Party;
import org.mockito.Mockito;
import org.testng.Assert;
import org.testng.annotations.Test;

import com.inttra.mercury.booking.TestSupport;

public class BookerLocatorTest {

	@Test
	public void testGetPartyWithInttraId() throws Exception {
		
		String bookerId = TestSupport.genRandomString("SHIPPER_");
		
		PlatformService platformService = Mockito.mock(PlatformService.class);
		Mockito.when(platformService.isValidInttraId(Mockito.eq(bookerId))).thenReturn(true);

		BRTransactionParty transactionParty = new BRTransactionParty();
		transactionParty.setRole(BRTransactionPartyRole.Booker);
		transactionParty.setPartyINTTRACompanyId(bookerId);
		BookingRequestContract input = new BookingRequestContract();
		input.addTransactionParty(transactionParty);
		
		BookerLocator bookerLocator = new BookerLocator(platformService);

		Party submitter = bookerLocator.getParty(input);
		
		Assert.assertNotNull(bookerId);
		Assert.assertNotNull(submitter.getPartyId());
		Assert.assertEquals(submitter.getPartyId(), bookerId);
		
		Mockito.verify(platformService).isValidInttraId(Mockito.eq(bookerId));
		Mockito.verifyNoMoreInteractions(platformService);

	}
	
	@Test(expectedExceptions = IllegalArgumentException.class)
	public void testGetPartyWithUnresolvableSubmitterId() throws Exception {
		
		String bookerId = TestSupport.genRandomString("SHIPPER_");
		
		PlatformService platformService = Mockito.mock(PlatformService.class);
		Mockito.when(platformService.isValidInttraId(Mockito.eq(bookerId))).thenReturn(false);
		Mockito.when(platformService.resolvePartyAlias(Mockito.eq(BookerLocator.INTTRA_ALIAS_OWNER), Mockito.eq(bookerId))).thenReturn(null);

		BRTransactionParty transactionParty = new BRTransactionParty();
		transactionParty.setRole(BRTransactionPartyRole.Booker);
		transactionParty.setPartyINTTRACompanyId(bookerId);
		BookingRequestContract input = new BookingRequestContract();
		input.addTransactionParty(transactionParty);
		
		BookerLocator bookerLocator = new BookerLocator(platformService);
		
		bookerLocator.getParty(input);
	}
	
	@Test
	public void testGetPartyWithAlias() throws Exception {
		
		String bookerAlias = TestSupport.genRandomString("ALIAS_");
		String bookerId = TestSupport.genRandomString("SHIPPER_");
		
		PlatformService platformService = Mockito.mock(PlatformService.class);
		Mockito.when(platformService.resolvePartyAlias(Mockito.eq(BookerLocator.INTTRA_ALIAS_OWNER), Mockito.eq(bookerAlias))).thenReturn(bookerId);

		BRTransactionParty transactionParty = new BRTransactionParty();
		transactionParty.setRole(BRTransactionPartyRole.Booker);
		transactionParty.setPartyINTTRACompanyId(bookerAlias);
		BookingRequestContract input = new BookingRequestContract();
		input.addTransactionParty(transactionParty);
		
		BookerLocator bookerLocator = new BookerLocator(platformService);

		Party booker = bookerLocator.getParty(input);
		Assert.assertNotNull(booker);
		Assert.assertNotNull(booker.getPartyId());
		Assert.assertEquals(booker.getPartyId(), bookerId);
		
		Mockito.verify(platformService).isValidInttraId(Mockito.eq(bookerAlias));
		Mockito.verify(platformService).resolvePartyAlias(Mockito.eq(BookerLocator.INTTRA_ALIAS_OWNER), Mockito.eq(bookerAlias));
		Mockito.verifyNoMoreInteractions(platformService);
	}
	
	@Test(expectedExceptions = IllegalArgumentException.class)
	public void testGetPartyWithInvalidAlias() throws Exception {

		String alias = TestSupport.genRandomString("ALIAS_");
		
		PlatformService platformService = Mockito.mock(PlatformService.class);
		Mockito.when(platformService.resolvePartyAlias(Mockito.eq(BookerLocator.INTTRA_ALIAS_OWNER), Mockito.eq(alias))).thenReturn(null);
				
		BookingRequestContract input = Mockito.mock(BookingRequestContract.class);
		Mockito.when(input.getBookerId()).thenReturn(alias);
		
		BookerLocator bookerLocator = new BookerLocator(platformService);

		bookerLocator.getParty(input);

	}
	
	@Test
	public void testGetPartyWithNoSubmitterId() throws Exception {
		
		PlatformService platformService = Mockito.mock(PlatformService.class);

		BookingRequestContract input = Mockito.mock(BookingRequestContract.class);
		Mockito.when(input.getBookerId()).thenReturn(null);

		BookerLocator bookerLocator = new BookerLocator(platformService);
		
		Party booker = bookerLocator.getParty(input);
		
		Assert.assertNull(booker);

	}
	

}

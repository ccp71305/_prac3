package com.inttra.mercury.booking.service;

import java.security.Principal;
import java.util.Optional;

import org.mockito.Mockito;
import org.testng.Assert;
import org.testng.annotations.Test;

import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.dao.BookingDao;
import com.inttra.mercury.booking.dao.BookingDetailDao;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingAction;
import com.inttra.mercury.booking.model.Input;
import com.inttra.mercury.booking.model.PartyRole;

public class BookingServiceTest {
	
	@Test
	public void testCalcRole() throws Exception {

		String shipperId = TestSupport.genRandomString("SHIPPER_");
		Principal shipperPrincipal = Mockito.mock(Principal.class);
		
		String carrierId = TestSupport.genRandomString("CARRIER_");
		Principal carrierPrincipal = Mockito.mock(Principal.class);
		
		String forwarderId = TestSupport.genRandomString("FORWARDER_");
		Principal forwarderPrincipal = Mockito.mock(Principal.class);
				
		PlatformService ps = Mockito.mock(PlatformService.class);
		Mockito.when(ps.getOrganization(shipperPrincipal)).thenReturn(Optional.of(shipperId));
		Mockito.when(ps.getOrganization(carrierPrincipal)).thenReturn(Optional.of(carrierId));
		Mockito.when(ps.getOrganization(forwarderPrincipal)).thenReturn(Optional.of(forwarderId));
		
		Booking b = Mockito.mock(Booking.class);
		Mockito.when(b.getShipperId()).thenReturn(shipperId);
		Mockito.when(b.getCarrierId()).thenReturn(carrierId);
		Mockito.when(b.getForwarderId()).thenReturn(forwarderId);
		Mockito.when(b.calcCarrierCounterParties()).thenCallRealMethod();
		
		BookingLocator locator = Mockito.mock(BookingLocator.class);
		
		BookingDao bd = Mockito.mock(BookingDao.class);
		
		BookingDetailDao bdd = Mockito.mock(BookingDetailDao.class);
		
		BookingEventRelay relay = Mockito.mock(BookingEventRelay.class);
		
		BookingService bs = new BookingService(ps, bd, bdd, locator, relay);
		
		Assert.assertEquals(bs.calcRole(forwarderPrincipal, b), PartyRole.CARRIER_COUNTERPARTY);
		Assert.assertEquals(bs.calcRole(shipperPrincipal, b), PartyRole.CARRIER_COUNTERPARTY);
		Assert.assertEquals(bs.calcRole(carrierPrincipal, b), PartyRole.CARRIER);
		
	}
	
	@Test(expectedExceptions = SecurityException.class)
	public void testCalcRoleNoRole() throws Exception {
		
		Principal p = Mockito.mock(Principal.class);

		PlatformService ps = Mockito.mock(PlatformService.class);
		Mockito.when(ps.getOrganization(Mockito.eq(p))).thenReturn(Optional.of(TestSupport.genRandomString("ORGANIZATION_")));

		BookingLocator locator = Mockito.mock(BookingLocator.class);
		
		BookingDao bd = Mockito.mock(BookingDao.class);
		
		BookingDetailDao bdd = Mockito.mock(BookingDetailDao.class);
		
		BookingEventRelay relay = Mockito.mock(BookingEventRelay.class);
		
		BookingService bs = new BookingService(ps, bd, bdd, locator, relay);
		
		Booking b = Mockito.mock(Booking.class);
		Mockito.when(b.getCarrierId()).thenReturn(TestSupport.genRandomString("CARRIER_"));
		Mockito.when(b.calcCarrierCounterParties()).thenCallRealMethod();

		bs.calcRole(p, b);

	}
	
	@Test
	public void testHandleUpdateBookingNotFound() throws Exception {

		PlatformService ps = Mockito.mock(PlatformService.class);

		BookingDao bd = Mockito.mock(BookingDao.class);
		
		BookingDetailDao bdd = Mockito.mock(BookingDetailDao.class);

		BookingLocator locator = Mockito.mock(BookingLocator.class);
		Mockito.when(locator.getBooking(Mockito.any(Input.class))).thenReturn(Optional.empty());

		BookingEventRelay relay = Mockito.mock(BookingEventRelay.class);
		
		Principal p = Mockito.mock(Principal.class);
		
		Input i = Mockito.mock(Input.class);
		Mockito.when(i.getBookingId()).thenReturn(Optional.of(TestSupport.genRandomString("BOOKING_")));
		Mockito.when(i.getAction()).thenReturn(BookingAction.CONFIRM);
		
		BookingService bs = new BookingService(ps, bd, bdd, locator, relay);
		
		bs.handle(p, i);
	}
	
	@Test
	public void testHandleCreateBookingFromRequest() throws Exception {
	}
	
	@Test
	public void testHandleCreateBookingFromConfirm() throws Exception {
	}

}

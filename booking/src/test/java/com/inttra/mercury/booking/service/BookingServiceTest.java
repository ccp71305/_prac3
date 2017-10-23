package com.inttra.mercury.booking.service;

import java.security.Principal;
import java.util.Optional;
import java.util.Set;

import org.mockito.Mockito;
import org.testng.Assert;
import org.testng.annotations.Test;

import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.dao.BookingDetailDao;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingAction;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Input;
import com.inttra.mercury.booking.model.PartyRole;
import com.inttra.mercury.util.CollectionSupport;

public class BookingServiceTest {
	
	@Test
	public void testGetRole() {

		String shipperId = TestSupport.genRandomString("SHIPPER_");
		Principal shipperPrincipal = Mockito.mock(Principal.class);
		
		String carrierId = TestSupport.genRandomString("CARRIER_");
		Principal carrierPrincipal = Mockito.mock(Principal.class);
		
		String forwarderId = TestSupport.genRandomString("FORWARDER_");
		Principal forwarderPrincipal = Mockito.mock(Principal.class);
		
		Principal nobody = Mockito.mock(Principal.class);
		
		PlatformService ps = Mockito.mock(PlatformService.class);
		Mockito.when(ps.getOrganization(shipperPrincipal)).thenReturn(shipperId);
		Mockito.when(ps.getOrganization(carrierPrincipal)).thenReturn(carrierId);
		Mockito.when(ps.getOrganization(forwarderPrincipal)).thenReturn(forwarderId);
		
		Booking b = Mockito.mock(Booking.class);
		Mockito.when(b.getShipperId()).thenReturn(shipperId);
		Mockito.when(b.getCarrierId()).thenReturn(carrierId);
		Mockito.when(b.getForwarderId()).thenReturn(forwarderId);
		Mockito.when(b.calcCarrierCounterParties()).thenCallRealMethod();
		
		BookingLocator locator = Mockito.mock(BookingLocator.class);
		
		BookingDetailDao bdd = Mockito.mock(BookingDetailDao.class);
		
		BookingEventRelay relay = Mockito.mock(BookingEventRelay.class);
		
		BookingService bs = new BookingService(ps, bdd, locator, relay);
		
		Assert.assertEquals(bs.calcRole(forwarderPrincipal, b), Optional.of(PartyRole.CARRIER_COUNTERPARTY));
		Assert.assertEquals(bs.calcRole(shipperPrincipal, b), Optional.of(PartyRole.CARRIER_COUNTERPARTY));
		Assert.assertEquals(bs.calcRole(carrierPrincipal, b), Optional.of(PartyRole.CARRIER));
		Assert.assertEquals(bs.calcRole(nobody, b), Optional.empty());
		
	}
	
	@Test
	public void testShipperAmend() throws Exception {
		
		String carrierId = TestSupport.genRandomString("CARRIER_");

		String shipperId = TestSupport.genRandomString("SHIPPER_");
		Principal shipperPrincipal = Mockito.mock(Principal.class);
		
		PlatformService ps = Mockito.mock(PlatformService.class);
		Mockito.when(ps.getOrganization(Mockito.eq(shipperPrincipal))).thenReturn(shipperId);
		
		BookingDetailDao bdd = Mockito.mock(BookingDetailDao.class);
		
		BookingLocator locator = Mockito.mock(BookingLocator.class);
		
		BookingEventRelay relay = Mockito.mock(BookingEventRelay.class);
		
		BookingService bs = new BookingService(ps, bdd, locator, relay);
		
		Input i = Mockito.mock(Input.class);
		
		// shipper may amend a request in the confirmed or pending state only
		
		for (BookingState s : CollectionSupport.list(BookingState.CONFIRMED, BookingState.PENDING)) {
			
			Booking b = Mockito.mock(Booking.class);
			Mockito.when(b.getCarrierId()).thenReturn(carrierId);
			Mockito.when(b.getShipperId()).thenReturn(shipperId);
			Mockito.when(b.calcCarrierCounterParties()).thenCallRealMethod();
			Mockito.when(b.calcState()).thenReturn(s);
			
			Assert.assertEquals(bs.calcTransition(shipperPrincipal, BookingAction.AMEND, b, i), Optional.of(BookingState.PENDING));

			
		}
		
		// but not in any other state
		
		Set<BookingState> notAllowed = CollectionSupport.set(BookingState.values());
		notAllowed.removeAll(CollectionSupport.set(BookingState.CONFIRMED, BookingState.PENDING));
		for (BookingState s : notAllowed) {

			Booking b = Mockito.mock(Booking.class);
			Mockito.when(b.getCarrierId()).thenReturn(carrierId);
			Mockito.when(b.getShipperId()).thenReturn(shipperId);
			Mockito.when(b.calcCarrierCounterParties()).thenCallRealMethod();
			Mockito.when(b.calcState()).thenReturn(s);
			
			Assert.assertEquals(bs.calcTransition(shipperPrincipal, BookingAction.AMEND, b, i), Optional.empty());
			
		}

	}

	@Test
	public void testShipperCancel() throws Exception {
		
		String carrierId = TestSupport.genRandomString("CARRIER_");

		String shipperId = TestSupport.genRandomString("SHIPPER_");
		Principal shipperPrincipal = Mockito.mock(Principal.class);
		
		PlatformService ps = Mockito.mock(PlatformService.class);
		Mockito.when(ps.getOrganization(Mockito.eq(shipperPrincipal))).thenReturn(shipperId);
		
		BookingDetailDao bdd = Mockito.mock(BookingDetailDao.class);
		
		BookingLocator locator = Mockito.mock(BookingLocator.class);
		
		BookingEventRelay relay = Mockito.mock(BookingEventRelay.class);

		BookingService bs = new BookingService(ps, bdd, locator, relay);
		
		Input i = Mockito.mock(Input.class);
		
		// shipper can cancel from any active state

		for (BookingState s : BookingState.ACTIVE) {

			Booking b = Mockito.mock(Booking.class);
			Mockito.when(b.getCarrierId()).thenReturn(carrierId);
			Mockito.when(b.getShipperId()).thenReturn(shipperId);
			Mockito.when(b.calcCarrierCounterParties()).thenCallRealMethod();
			Mockito.when(b.calcState()).thenReturn(s);
			
			Assert.assertEquals(bs.calcTransition(shipperPrincipal, BookingAction.CANCEL, b, i), Optional.of(BookingState.CANCELLED));
		}
		
		// shipper can cancel from any inactive state, but the state will not be changed (i.e. ignore)
		
		for (BookingState s : BookingState.INACTIVE) {

			Booking b = Mockito.mock(Booking.class);
			Mockito.when(b.getCarrierId()).thenReturn(carrierId);
			Mockito.when(b.getShipperId()).thenReturn(shipperId);
			Mockito.when(b.calcCarrierCounterParties()).thenCallRealMethod();
			Mockito.when(b.calcState()).thenReturn(s);
			
			Assert.assertEquals(bs.calcTransition(shipperPrincipal, BookingAction.CANCEL, b, i), Optional.of(s));
		}
		
	}
	
	@Test
	public void testShipperOther() throws Exception {
		
		String carrierId = TestSupport.genRandomString("CARRIER_");

		String shipperId = TestSupport.genRandomString("SHIPPER_");
		Principal shipperPrincipal = Mockito.mock(Principal.class);
		
		PlatformService ps = Mockito.mock(PlatformService.class);
		Mockito.when(ps.getOrganization(Mockito.eq(shipperPrincipal))).thenReturn(shipperId);
		
		BookingDetailDao bdd = Mockito.mock(BookingDetailDao.class);
		
		BookingLocator locator = Mockito.mock(BookingLocator.class);
		
		BookingEventRelay relay = Mockito.mock(BookingEventRelay.class);

		BookingService bs = new BookingService(ps, bdd, locator, relay);
		
		Input i = Mockito.mock(Input.class);

		// the only events a shipper may initiate are request, cancel and amend, regardless of state
		
		Set<BookingAction> notAllowed = CollectionSupport.set(BookingAction.values());
		notAllowed.removeAll(CollectionSupport.set(BookingAction.REQUEST, BookingAction.CANCEL, BookingAction.AMEND));
		for (BookingAction be : notAllowed) {
			for (BookingState s : BookingState.values()) {
				Booking b = Mockito.mock(Booking.class);
				Mockito.when(b.getCarrierId()).thenReturn(carrierId);
				Mockito.when(b.getShipperId()).thenReturn(shipperId);
				Mockito.when(b.calcCarrierCounterParties()).thenCallRealMethod();
				Mockito.when(b.calcState()).thenReturn(s);

				Assert.assertEquals(bs.calcTransition(shipperPrincipal, be, b, i), Optional.empty());
			}
		}
		
		
	}
	
	@Test
	public void testCarrierOther() throws Exception {

		String carrierId = TestSupport.genRandomString("CARRIER_");
		Principal carrierPrincipal = Mockito.mock(Principal.class);

		String shipperId = TestSupport.genRandomString("SHIPPER_");
		
		PlatformService ps = Mockito.mock(PlatformService.class);
		Mockito.when(ps.getOrganization(Mockito.eq(carrierPrincipal))).thenReturn(carrierId);
		
		BookingDetailDao bdd = Mockito.mock(BookingDetailDao.class);
		
		BookingLocator locator = Mockito.mock(BookingLocator.class);
		
		BookingEventRelay relay = Mockito.mock(BookingEventRelay.class);

		BookingService bs = new BookingService(ps, bdd, locator, relay);
		
		Input i = Mockito.mock(Input.class);
		
		// the only events a carrier may initiate are acknowledge, decline, confirm and replace, regardless of state
		
		Set<BookingAction> notAllowed = CollectionSupport.set(BookingAction.values());
		notAllowed.removeAll(CollectionSupport.set(BookingAction.ACKNOWLEDGE, BookingAction.DECLINE, BookingAction.CONFIRM, BookingAction.REPLACE));
		for (BookingAction be : notAllowed) {
			for (BookingState s : BookingState.values()) {

				Booking b = Mockito.mock(Booking.class);
				Mockito.when(b.getCarrierId()).thenReturn(carrierId);
				Mockito.when(b.getShipperId()).thenReturn(shipperId);
				Mockito.when(b.calcCarrierCounterParties()).thenCallRealMethod();
				Mockito.when(b.calcState()).thenReturn(s);

				Assert.assertEquals(bs.calcTransition(carrierPrincipal, be, b, i), Optional.empty());
			}
		}
	}
	
	
	@Test
	public void testCarrierDecline() throws Exception {
		
		String carrierId = TestSupport.genRandomString("CARRIER_");
		Principal carrierPrincipal = Mockito.mock(Principal.class);

		String shipperId = TestSupport.genRandomString("SHIPPER_");
		
		PlatformService ps = Mockito.mock(PlatformService.class);
		Mockito.when(ps.getOrganization(Mockito.eq(carrierPrincipal))).thenReturn(carrierId);
		
		BookingDetailDao bdd = Mockito.mock(BookingDetailDao.class);
		
		BookingLocator locator = Mockito.mock(BookingLocator.class);
		
		BookingEventRelay relay = Mockito.mock(BookingEventRelay.class);

		BookingService bs = new BookingService(ps, bdd, locator, relay);
		
		Input i = Mockito.mock(Input.class);
		
		// carrier can decline from any active state
		
		for (BookingState s : BookingState.ACTIVE) {

			Booking b = Mockito.mock(Booking.class);
			Mockito.when(b.getCarrierId()).thenReturn(carrierId);
			Mockito.when(b.getShipperId()).thenReturn(shipperId);
			Mockito.when(b.calcCarrierCounterParties()).thenCallRealMethod();
			Mockito.when(b.calcState()).thenReturn(s);
			
			Assert.assertEquals(bs.calcTransition(carrierPrincipal, BookingAction.DECLINE, b, i), Optional.of(BookingState.DECLINED));
		}
		
		// carrier may decline from cancelled or declined, but the state will not be changed (i.e. ignore)
		
		for (BookingState s : CollectionSupport.set(BookingState.CANCELLED, BookingState.DECLINED)) {
			
			Booking b = Mockito.mock(Booking.class);
			Mockito.when(b.getCarrierId()).thenReturn(carrierId);
			Mockito.when(b.getShipperId()).thenReturn(shipperId);
			Mockito.when(b.calcCarrierCounterParties()).thenCallRealMethod();
			Mockito.when(b.calcState()).thenReturn(s);
			
			Assert.assertEquals(bs.calcTransition(carrierPrincipal, BookingAction.DECLINE, b, i), Optional.of(s));
			
		}
		
		// carrier may not decline from replaced
		
		Booking b = Mockito.mock(Booking.class);
		Mockito.when(b.getCarrierId()).thenReturn(carrierId);
		Mockito.when(b.getShipperId()).thenReturn(shipperId);
		Mockito.when(b.calcCarrierCounterParties()).thenCallRealMethod();
		Mockito.when(b.calcState()).thenReturn(BookingState.REPLACED);
		
		Assert.assertEquals(bs.calcTransition(carrierPrincipal, BookingAction.DECLINE, b, i), Optional.empty());
		
	}
	
	@Test
	public void testCarrierConfirm() throws Exception {
		
		String carrierId = TestSupport.genRandomString("CARRIER_");
		Principal carrierPrincipal = Mockito.mock(Principal.class);

		String shipperId = TestSupport.genRandomString("SHIPPER_");
		
		PlatformService ps = Mockito.mock(PlatformService.class);
		Mockito.when(ps.getOrganization(Mockito.eq(carrierPrincipal))).thenReturn(carrierId);
		
		BookingDetailDao bdd = Mockito.mock(BookingDetailDao.class);
		
		BookingLocator locator = Mockito.mock(BookingLocator.class);
		
		BookingEventRelay relay = Mockito.mock(BookingEventRelay.class);

		BookingService bs = new BookingService(ps, bdd, locator, relay);
		
		Input i = Mockito.mock(Input.class);
		
		// carrier can confirm from any active state
		
		for (BookingState s : BookingState.ACTIVE) {

			Booking b = Mockito.mock(Booking.class);
			Mockito.when(b.getCarrierId()).thenReturn(carrierId);
			Mockito.when(b.getShipperId()).thenReturn(shipperId);
			Mockito.when(b.calcCarrierCounterParties()).thenCallRealMethod();
			Mockito.when(b.calcState()).thenReturn(s);
			
			Assert.assertEquals(bs.calcTransition(carrierPrincipal, BookingAction.CONFIRM, b, i), Optional.of(BookingState.CONFIRMED));
		}
		
		// carrier may not confirm from any inactive state

		for (BookingState s : BookingState.INACTIVE) {

			Booking b = Mockito.mock(Booking.class);
			Mockito.when(b.getCarrierId()).thenReturn(carrierId);
			Mockito.when(b.getShipperId()).thenReturn(shipperId);
			Mockito.when(b.calcCarrierCounterParties()).thenCallRealMethod();
			Mockito.when(b.calcState()).thenReturn(s);
			
			Assert.assertEquals(bs.calcTransition(carrierPrincipal, BookingAction.CONFIRM, b, i), Optional.empty());
		}

	}
	
	@Test
	public void testCarrierAcknowledge() throws Exception {
		
		String carrierId = TestSupport.genRandomString("CARRIER_");
		Principal carrierPrincipal = Mockito.mock(Principal.class);

		String shipperId = TestSupport.genRandomString("SHIPPER_");
		
		PlatformService ps = Mockito.mock(PlatformService.class);
		Mockito.when(ps.getOrganization(Mockito.eq(carrierPrincipal))).thenReturn(carrierId);
		
		BookingDetailDao bdd = Mockito.mock(BookingDetailDao.class);
		
		BookingLocator locator = Mockito.mock(BookingLocator.class);
		
		BookingEventRelay relay = Mockito.mock(BookingEventRelay.class);

		BookingService bs = new BookingService(ps, bdd, locator, relay);
		
		Input i = Mockito.mock(Input.class);
		
		// carrier can acknowledge from any active state except confirmed
		
		for (BookingState s : BookingState.ACTIVE) {
			Booking b = Mockito.mock(Booking.class);
			Mockito.when(b.getCarrierId()).thenReturn(carrierId);
			Mockito.when(b.getShipperId()).thenReturn(shipperId);
			Mockito.when(b.calcCarrierCounterParties()).thenCallRealMethod();
			Mockito.when(b.calcState()).thenReturn(s);
			
			if (s == BookingState.CONFIRMED) {
				Assert.assertEquals(bs.calcTransition(carrierPrincipal, BookingAction.ACKNOWLEDGE, b, i), Optional.empty());
			}
			else {
				Assert.assertEquals(bs.calcTransition(carrierPrincipal, BookingAction.ACKNOWLEDGE, b, i), Optional.of(BookingState.PENDING));
			}
		}
		
		// carrier may not acknowledge from any inactive state
		
		for (BookingState s : BookingState.INACTIVE) {

			Booking b = Mockito.mock(Booking.class);
			Mockito.when(b.getCarrierId()).thenReturn(carrierId);
			Mockito.when(b.getShipperId()).thenReturn(shipperId);
			Mockito.when(b.calcCarrierCounterParties()).thenCallRealMethod();
			Mockito.when(b.calcState()).thenReturn(s);
			
			Assert.assertEquals(bs.calcTransition(carrierPrincipal, BookingAction.ACKNOWLEDGE, b, i), Optional.empty());
		}


	}
	
	@Test
	public void testCarrierReplace() throws Exception {
		
		String carrierId = TestSupport.genRandomString("CARRIER_");
		Principal carrierPrincipal = Mockito.mock(Principal.class);

		String shipperId = TestSupport.genRandomString("SHIPPER_");
		
		PlatformService ps = Mockito.mock(PlatformService.class);
		Mockito.when(ps.getOrganization(Mockito.eq(carrierPrincipal))).thenReturn(carrierId);
		
		BookingDetailDao bdd = Mockito.mock(BookingDetailDao.class);
		
		BookingLocator locator = Mockito.mock(BookingLocator.class);
		
		BookingEventRelay relay = Mockito.mock(BookingEventRelay.class);

		BookingService bs = new BookingService(ps, bdd, locator, relay);
		
		Input i = Mockito.mock(Input.class);

		// carrier can replace from any active state
		
		for (BookingState s : BookingState.ACTIVE) {

			Booking b = Mockito.mock(Booking.class);
			Mockito.when(b.getCarrierId()).thenReturn(carrierId);
			Mockito.when(b.getShipperId()).thenReturn(shipperId);
			Mockito.when(b.calcCarrierCounterParties()).thenCallRealMethod();
			Mockito.when(b.calcState()).thenReturn(s);
			
			Assert.assertEquals(bs.calcTransition(carrierPrincipal, BookingAction.REPLACE, b, i), Optional.of(BookingState.REPLACED));
		}
		
		// carrier may not replace from any inactive state

		for (BookingState s : BookingState.INACTIVE) {

			Booking b = Mockito.mock(Booking.class);
			Mockito.when(b.getCarrierId()).thenReturn(carrierId);
			Mockito.when(b.getShipperId()).thenReturn(shipperId);
			Mockito.when(b.calcCarrierCounterParties()).thenCallRealMethod();
			Mockito.when(b.calcState()).thenReturn(s);
			
			Assert.assertEquals(bs.calcTransition(carrierPrincipal, BookingAction.REPLACE, b, i), Optional.empty());
		}

	}

}

package com.inttra.mercury.booking.service;

import java.security.Principal;
import java.util.List;
import java.util.Optional;

import org.mockito.Mockito;
import org.testng.Assert;
import org.testng.annotations.Test;

import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.dao.AbstractDaoTest;
import com.inttra.mercury.booking.dao.BookingDao;
import com.inttra.mercury.booking.dao.BookingDetailDao;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Input;

public class BookingServiceIntegrationTest extends AbstractDaoTest {

	private BookingService newBookingService() {
		// XXX integrate with platform at some point
		PlatformService ps = Mockito.mock(PlatformService.class);
		Mockito.when(ps.isValidInttraId(Mockito.anyString())).thenReturn(true);
		BookingDao bd = new BookingDao(getMapper());
		BookingDetailDao bdd = new BookingDetailDao(getMapper());
		CarrierLocator cl = new CarrierLocator(ps);
		SubmitterLocator sl = new SubmitterLocator(ps);
		BookingLocator bl = new BookingLocator(bd);
		BookingEventRelay relay = Mockito.mock(BookingEventRelay.class);
		BookingService bs = new BookingService(ps, bd, bdd, cl, sl, bl, relay);
		return bs;
	}
	
	@Test(groups = { "integration" })
	public void testSubmitterRequest() throws Exception {
		
		Principal p = Mockito.mock(Principal.class);
		
		Input request = TestSupport.getJsonResource("request.json", Input.class);

		BookingService bs = newBookingService();
		
		BookingResult res = bs.handle(p, request);
		
		BookingDao bd = bs.getBookingDao();
		Optional<Booking> ob = bd.findOne(res.getBooking().getBookingId());
		
		Assert.assertNotNull(ob);
		Assert.assertTrue(ob.isPresent());

		Booking b = ob.get();
		Assert.assertNotNull(b.getBookingId());
		Assert.assertEquals(b.getSubmitterId(), request.getSubmitterId());
		Assert.assertEquals(b.getCarrierId(), request.getCarrierId().get());
		Assert.assertEquals(b.getState(), BookingState.REQUESTED);
		
		BookingDetailDao bdd = bs.getBookingDetailDao();
		List<BookingDetail> details = bdd.findByBookingId(ob.get().getBookingId());
		
		Assert.assertNotNull(details);
		Assert.assertTrue(details.size() == 1);
		
		BookingDetail detail = details.get(0);
		Assert.assertNotNull(detail.getBookingId());
		Assert.assertEquals(detail.getBookingId(), b.getBookingId());
		Assert.assertEquals(detail.getPayload(), request);
	
	}
	
	@Test(groups = { "integration" })
	public void testSubmitterRequestCarrierAcknowledge() throws Exception {
		
		Principal p = Mockito.mock(Principal.class);
		
		Input request = TestSupport.getJsonResource("request.json", Input.class);

		BookingService bs = newBookingService();
		
		BookingResult res0 = bs.handle(p, request);

		Input acknowledge = TestSupport.getJsonResource("acknowledge.json", Input.class);
		acknowledge.setBookingId(Optional.of(res0.getBooking().getBookingId()));
		
		BookingResult res1 = bs.handle(p, acknowledge);
		
		BookingDao bd = bs.getBookingDao();
		Optional<Booking> ob = bd.findOne(res1.getBooking().getBookingId());
		
		Assert.assertNotNull(ob);
		Assert.assertTrue(ob.isPresent());

		Booking b = ob.get();
		Assert.assertNotNull(b.getBookingId());
		Assert.assertEquals(b.getSubmitterId(), request.getSubmitterId());
		Assert.assertEquals(b.getCarrierId(), request.getCarrierId().get());
		Assert.assertEquals(b.getState(), BookingState.PENDING);
		
		BookingDetailDao bdd = bs.getBookingDetailDao();
		List<BookingDetail> details = bdd.findByBookingId(ob.get().getBookingId());
		
		Assert.assertNotNull(details);
		Assert.assertTrue(details.size() == 2);
		
		int last = details.size() - 1;
		BookingDetail detail = details.get(last);
		Assert.assertNotNull(detail.getBookingId());
		Assert.assertEquals(detail.getBookingId(), b.getBookingId());
		Assert.assertEquals(detail.getPayload(), acknowledge);

	}
	


}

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
		Mockito.when(ps.resolveScac(Mockito.eq("ABCD"))).thenReturn(Optional.of("800000"));	
		Mockito.when(ps.resolvePartyAlias(Mockito.eq(SubmitterLocator.INTTRA_ALIAS_OWNER), Mockito.anyString())).thenReturn(Optional.of("999999"));
		Mockito.when(ps.isValidInttraId(Mockito.eq("800000"))).thenReturn(true);
		Mockito.when(ps.isValidInttraId(Mockito.eq("787878"))).thenReturn(true);
		
		BookingDao bd = new BookingDao(getMapper());
		BookingDetailDao bdd = new BookingDetailDao(getMapper());
		CarrierLocator cl = new CarrierLocator(ps);
		SubmitterLocator sl = new SubmitterLocator(ps);
		BookingLocator bl = new BookingLocator(bd);
		BookingEventRelay relay = Mockito.mock(BookingEventRelay.class);
		BookingService bs = new BookingService(ps, bd, bdd, cl, sl, bl, relay);
		return bs;
	}
	
	private void verifyRequested(BookingService bs, Input request, BookingResult res) throws Exception {

		Assert.assertEquals(res.getDisposition(), BookingDisposition.APPLIED);
		
		BookingDao bd = bs.getBookingDao();
		Optional<Booking> ob = bd.findOne(res.getBooking().getBookingId());
		
		Assert.assertNotNull(ob);
		Assert.assertTrue(ob.isPresent());

		Booking b = ob.get();
		Assert.assertNotNull(b.getBookingId());
		Assert.assertNotNull(b.getSubmitterId());
		Assert.assertNotNull(b.getCarrierId());
		Assert.assertEquals(b.getState(), BookingState.REQUESTED);
		Assert.assertNotNull(b.getExpiresOn());
		Assert.assertNotNull(b.getAudit());
		
		BookingDetailDao bdd = bs.getBookingDetailDao();
		List<BookingDetail> details = bdd.findByBookingId(ob.get().getBookingId());
		
		Assert.assertNotNull(details);
		Assert.assertTrue(details.size() == 1);
		
		BookingDetail detail = details.get(0);
		Assert.assertNotNull(detail.getBookingId());
		Assert.assertEquals(detail.getBookingId(), b.getBookingId());
		Assert.assertEquals(detail.getPayload(), request);
		Assert.assertNotNull(detail.getExpiresOn());
		Assert.assertEquals(detail.getExpiresOn(), b.getExpiresOn());
		Assert.assertNotNull(detail.getAudit());
	

	}
	
	@Test(groups = { "integration" })
	public void testRequest() throws Exception {
		
		Principal p = Mockito.mock(Principal.class);
		
		Input request = TestSupport.getJsonResource("request.json", Input.class);

		BookingService bs = newBookingService();
		
		BookingResult res = bs.handle(p, request);
		
		verifyRequested(bs, request, res);
		
		Assert.assertEquals(res.getBooking().getSubmitterId(), request.getSubmitterId());
		Assert.assertEquals(res.getBooking().getCarrierId(), request.getCarrierId().get());
		
	}
	
	@Test(groups = { "integration" })
	public void testRequestWithCarrierScac() throws Exception {
		
		Principal p = Mockito.mock(Principal.class);
		
		Input request = TestSupport.getJsonResource("request_scac.json", Input.class);

		BookingService bs = newBookingService();
		
		BookingResult res = bs.handle(p, request);

		verifyRequested(bs, request, res);
		
		Assert.assertEquals(res.getBooking().getSubmitterId(), request.getSubmitterId());
		Assert.assertEquals(res.getBooking().getCarrierId(), "800000"); // XXX see newBookingService()

	}
	
	@Test(groups = { "integration" })
	public void testRequestWithSubmitterAlias() throws Exception {
		Principal p = Mockito.mock(Principal.class);
		
		Input request = TestSupport.getJsonResource("request_alias.json", Input.class);

		BookingService bs = newBookingService();
		
		BookingResult res = bs.handle(p, request);

		verifyRequested(bs, request, res);
		
		Assert.assertEquals(res.getBooking().getSubmitterId(), Optional.of("999999")); // XXX see newBookingService()
		Assert.assertEquals(res.getBooking().getCarrierId(), "800000"); 

	}
	
	@Test(groups = { "integration" })
	public void testRequestWithSubmitterAliasAndCarrierScac() throws Exception {
		
		Principal p = Mockito.mock(Principal.class);
		
		Input request = TestSupport.getJsonResource("request_alias_scac.json", Input.class);

		BookingService bs = newBookingService();
		
		BookingResult res = bs.handle(p, request);

		verifyRequested(bs, request, res);
		
		Assert.assertEquals(res.getBooking().getSubmitterId(), Optional.of("999999")); // XXX see newBookingService()
		Assert.assertEquals(res.getBooking().getCarrierId(), "800000"); 
		
	}
	
	private void verifyAcknowleged(BookingService bs, Input request, Input acknowledge, BookingResult res1) throws Exception {
	
		Assert.assertEquals(res1.getDisposition(), BookingDisposition.APPLIED);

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
	
	@Test(groups = { "integration" })
	public void testRequestAcknowledge() throws Exception {
		
		Principal p = Mockito.mock(Principal.class);
		
		Input request = TestSupport.getJsonResource("request.json", Input.class);

		BookingService bs = newBookingService();
		
		BookingResult res0 = bs.handle(p, request);

		Input acknowledge = TestSupport.getJsonResource("acknowledge.json", Input.class);
		acknowledge.setBookingId(Optional.of(res0.getBooking().getBookingId()));
		
		BookingResult res1 = bs.handle(p, acknowledge);
		
		verifyAcknowleged(bs, request, acknowledge, res1);

	}
	
	@Test(groups = { "integration" })
	public void testRequestAcknowledgeWithCarrierReferenceNumber() throws Exception {
		
		Principal p = Mockito.mock(Principal.class);
		
		Input request = TestSupport.getJsonResource("request.json", Input.class);

		BookingService bs = newBookingService();
		
		BookingResult res0 = bs.handle(p, request);

		Input acknowledge = TestSupport.getJsonResource("acknowledge_carrier_reference_num.json", Input.class);
		acknowledge.setBookingId(Optional.of(res0.getBooking().getBookingId()));
		
		BookingResult res1 = bs.handle(p, acknowledge);
		
		verifyAcknowleged(bs, request, acknowledge, res1);
		
		Assert.assertEquals(res1.getBooking().getCarrierReferenceNumber(), Optional.of("800000-123456"));

		
	}
	
	
	


}

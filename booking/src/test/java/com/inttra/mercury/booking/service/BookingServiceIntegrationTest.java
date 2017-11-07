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
		PlatformService platformService = Mockito.mock(PlatformService.class);
		Mockito.when(platformService.resolveScac(Mockito.eq("ABCD"))).thenReturn("800000");	
		Mockito.when(platformService.resolvePartyAlias(Mockito.eq(SubmitterLocator.INTTRA_ALIAS_OWNER), Mockito.anyString())).thenReturn("999999");
		Mockito.when(platformService.isValidInttraId(Mockito.eq("800000"))).thenReturn(true);
		Mockito.when(platformService.isValidInttraId(Mockito.eq("787878"))).thenReturn(true);
		
		BookingDao bookingDao = new BookingDao(getMapper());
		BookingDetailDao bookingDetailDao = new BookingDetailDao(getMapper());
		CarrierLocator carrierLocator = new CarrierLocator(platformService);
		SubmitterLocator submitterLocator = new SubmitterLocator(platformService);
		BookingLocator bookingLocator = new BookingLocator(bookingDao);
		BookingEventRelay relay = Mockito.mock(BookingEventRelay.class);
		BookingService bookingService = new BookingService(platformService, bookingDao, bookingDetailDao, carrierLocator, submitterLocator, bookingLocator, relay);
		return bookingService;
	}
	
	private void verifyRequested(BookingService bs, Input request, BookingResult res) throws Exception {

		Assert.assertEquals(res.getDisposition(), BookingDisposition.APPLIED);
		
		BookingDao bookingDao = bs.getBookingDao();
		Optional<Booking> ob = bookingDao.findOne(res.getBooking().getBookingId());
		
		Assert.assertNotNull(ob);
		Assert.assertTrue(ob.isPresent());

		Booking booking = ob.get();
		Assert.assertNotNull(booking.getBookingId());
		Assert.assertNotNull(booking.getSubmitterId());
		Assert.assertNotNull(booking.getCarrierId());
		Assert.assertEquals(booking.getState(), BookingState.REQUESTED);
		Assert.assertNotNull(booking.getExpiresOn());
		Assert.assertNotNull(booking.getAudit());
		
		BookingDetailDao bookingDetailDao = bs.getBookingDetailDao();
		List<BookingDetail> details = bookingDetailDao.findByBookingId(ob.get().getBookingId());
		
		Assert.assertNotNull(details);
		Assert.assertTrue(details.size() == 1);
		
		BookingDetail detail = details.get(0);
		Assert.assertNotNull(detail.getBookingId());
		Assert.assertEquals(detail.getBookingId(), booking.getBookingId());
		Assert.assertEquals(detail.getPayload(), request);
		Assert.assertNotNull(detail.getExpiresOn());
		Assert.assertEquals(detail.getExpiresOn(), booking.getExpiresOn());
		Assert.assertNotNull(detail.getAudit());
	

	}
	
	@Test(groups = { "integration" })
	public void testRequest() throws Exception {
		
		Principal actor = Mockito.mock(Principal.class);
		
		Input request = TestSupport.getJsonResource("request.json", Input.class);

		BookingService bookingService = newBookingService();
		
		BookingResult res = bookingService.handle(actor, request);
		
		verifyRequested(bookingService, request, res);
		
		Assert.assertNotNull(res.getBooking().getSubmitterId());
		Assert.assertEquals(res.getBooking().getSubmitterId(), request.getSubmitterId());
		Assert.assertNotNull(res.getBooking().getCarrierId());
		Assert.assertEquals(res.getBooking().getCarrierId(), request.getCarrierId());
		
	}
	
	@Test(groups = { "integration" })
	public void testRequestWithCarrierScac() throws Exception {
		
		Principal actor = Mockito.mock(Principal.class);
		
		Input request = TestSupport.getJsonResource("request_scac.json", Input.class);

		BookingService bookingService = newBookingService();
		
		BookingResult res = bookingService.handle(actor, request);

		verifyRequested(bookingService, request, res);
		
		Assert.assertNotNull(res.getBooking().getSubmitterId());
		Assert.assertEquals(res.getBooking().getSubmitterId(), request.getSubmitterId());
		Assert.assertNotNull(res.getBooking().getCarrierId());
		Assert.assertEquals(res.getBooking().getCarrierId(), "800000"); // XXX see newBookingService()

	}
	
	@Test(groups = { "integration" })
	public void testRequestWithSubmitterAlias() throws Exception {

		Principal actor = Mockito.mock(Principal.class);
		
		Input request = TestSupport.getJsonResource("request_alias.json", Input.class);

		BookingService bookingService = newBookingService();
		
		BookingResult res = bookingService.handle(actor, request);

		verifyRequested(bookingService, request, res);
		
		Assert.assertEquals(res.getBooking().getSubmitterId(), "999999"); // XXX see newBookingService()
		Assert.assertEquals(res.getBooking().getCarrierId(), "800000"); 

	}
	
	@Test(groups = { "integration" })
	public void testRequestWithSubmitterAliasAndCarrierScac() throws Exception {
		
		Principal actor = Mockito.mock(Principal.class);
		
		Input request = TestSupport.getJsonResource("request_alias_scac.json", Input.class);

		BookingService bookingService = newBookingService();
		
		BookingResult res = bookingService.handle(actor, request);

		verifyRequested(bookingService, request, res);

		Assert.assertNotNull(res.getBooking().getSubmitterId());
		Assert.assertEquals(res.getBooking().getSubmitterId(), "999999"); // XXX see newBookingService()
		Assert.assertNotNull(res.getBooking().getCarrierId());
		Assert.assertEquals(res.getBooking().getCarrierId(), "800000"); 
		
	}
	
	private void verifyAcknowleged(BookingService bookingService, Input request, Input acknowledge, BookingResult res) throws Exception {
	
		Assert.assertEquals(res.getDisposition(), BookingDisposition.APPLIED);

		BookingDao bookingDao = bookingService.getBookingDao();
		Optional<Booking> ob = bookingDao.findOne(res.getBooking().getBookingId());
		
		Assert.assertNotNull(ob);
		Assert.assertTrue(ob.isPresent());

		Booking booking = ob.get();
		Assert.assertNotNull(booking.getBookingId());
		Assert.assertNotNull(booking.getSubmitterId());
		Assert.assertEquals(booking.getSubmitterId(), request.getSubmitterId());
		Assert.assertNotNull(booking.getCarrierId());
		Assert.assertEquals(booking.getCarrierId(), request.getCarrierId());
		Assert.assertNotNull(booking.getState());
		Assert.assertEquals(booking.getState(), BookingState.PENDING);
		
		BookingDetailDao bookingDetailDao = bookingService.getBookingDetailDao();
		List<BookingDetail> details = bookingDetailDao.findByBookingId(ob.get().getBookingId());
		
		Assert.assertNotNull(details);
		Assert.assertTrue(details.size() == 2);
		
		int last = details.size() - 1;
		BookingDetail detail = details.get(last);
		Assert.assertNotNull(detail.getBookingId());
		Assert.assertEquals(detail.getBookingId(), booking.getBookingId());
		Assert.assertEquals(detail.getPayload(), acknowledge);

	}
	
	@Test(groups = { "integration" })
	public void testRequestAcknowledge() throws Exception {
		
		Principal actor = Mockito.mock(Principal.class);
		
		Input request = TestSupport.getJsonResource("request.json", Input.class);

		BookingService bookingService = newBookingService();
		
		BookingResult res0 = bookingService.handle(actor, request);

		Input acknowledge = TestSupport.getJsonResource("acknowledge.json", Input.class);
		acknowledge.setBookingId(res0.getBooking().getBookingId());
		
		BookingResult res1 = bookingService.handle(actor, acknowledge);
		
		verifyAcknowleged(bookingService, request, acknowledge, res1);

	}
	
	@Test(groups = { "integration" })
	public void testRequestAcknowledgeWithCarrierReferenceNumber() throws Exception {
		
		Principal actor = Mockito.mock(Principal.class);
		
		Input request = TestSupport.getJsonResource("request.json", Input.class);

		BookingService bookingService = newBookingService();
		
		BookingResult res0 = bookingService.handle(actor, request);

		Input acknowledge = TestSupport.getJsonResource("acknowledge_carrier_reference_num.json", Input.class);
		acknowledge.setBookingId(res0.getBooking().getBookingId());
		
		BookingResult res1 = bookingService.handle(actor, acknowledge);
		
		verifyAcknowleged(bookingService, request, acknowledge, res1);
		
		Assert.assertNotNull(res1.getBooking());
		Assert.assertNotNull(res1.getBooking().getCarrierReferenceNumber());
		Assert.assertEquals(res1.getBooking().getCarrierReferenceNumber(), "800000-123456");

		
	}
	
	
	


}

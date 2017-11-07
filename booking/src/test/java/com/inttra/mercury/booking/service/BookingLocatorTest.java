package com.inttra.mercury.booking.service;

import java.util.ArrayList;
import java.util.Optional;

import org.mockito.Mockito;
import org.testng.Assert;
import org.testng.annotations.Test;

import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.dao.BookingDao;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingAction;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Input;
import com.inttra.mercury.util.CollectionSupport;

public class BookingLocatorTest {

	
	@Test
	public void testGetBookingWithBookingId() throws Exception {

		String carrierId = TestSupport.genRandomString("CARRIER_");
				
		String bookingId = TestSupport.genRandomString("BOOKING_");
		
		BookingDao bookingDao = Mockito.mock(BookingDao.class);
		Mockito.when(bookingDao.findOne(Mockito.eq(bookingId))).thenReturn(Optional.of(new Booking()));
		
		Input input = Mockito.mock(Input.class);
		Mockito.when(input.getBookingId()).thenReturn(Optional.of(bookingId));
		Mockito.when(input.getAction()).thenReturn(BookingAction.ACKNOWLEDGE);
		
		BookingLocator locator = new BookingLocator(bookingDao);
		
		Optional<Booking> booking = locator.getBooking(Optional.of(carrierId), Optional.empty(), input);
		
		Assert.assertNotNull(booking);
		Assert.assertTrue(booking.isPresent());
		
		Mockito.verify(input).getBookingId();
		Mockito.verify(bookingDao).findOne(Mockito.eq(bookingId));
		Mockito.verifyNoMoreInteractions(bookingDao, input);
		
	}
	
	@Test
	public void testGetBookingWithBookingIdNotFound() throws Exception {

		String carrierId = TestSupport.genRandomString("CARRIER_");
		
		String bookingId = TestSupport.genRandomString("BOOKING_");
		
		BookingDao bookingDao = Mockito.mock(BookingDao.class);
		Mockito.when(bookingDao.findOne(Mockito.anyString())).thenReturn(Optional.empty());
		
		Input input = Mockito.mock(Input.class);
		Mockito.when(input.getBookingId()).thenReturn(Optional.of(bookingId));
		Mockito.when(input.getAction()).thenReturn(BookingAction.ACKNOWLEDGE);
		Mockito.when(input.getCarrierId()).thenReturn(Optional.of(carrierId));
		Mockito.when(input.getSubmitterId()).thenReturn(Optional.empty());
		
		BookingLocator locator = new BookingLocator(bookingDao);
		
		Optional<Booking> booking = locator.getBooking(Optional.of(carrierId), Optional.empty(), input);
		
		Assert.assertNotNull(booking);
		Assert.assertFalse(booking.isPresent());
		
		Mockito.verify(input).getBookingId();
		Mockito.verify(bookingDao).findOne(Mockito.eq(bookingId));
		Mockito.verifyNoMoreInteractions(bookingDao, input);
		
	}
	
	@Test
	public void testGetBookingWithCarrierIdAndCarrierReferenceNumber() throws Exception {
		
		String carrierId = TestSupport.genRandomString("CARRIER_");
		String carrierReferenceNumber = TestSupport.genRandomString("CARRIER_REFERENCE_");
		
		Booking booking0 = new Booking();
		booking0.setBookingId(TestSupport.genRandomString("BOOKING_"));
		booking0.setCarrierId(carrierId);
		booking0.setCarrierReferenceNumber(Optional.of(carrierReferenceNumber));
		
		BookingDao bookingDao = Mockito.mock(BookingDao.class);
		Mockito.when(bookingDao.findByCarrierIdAndCarrierReferenceNumber(Mockito.eq(carrierId), Mockito.eq(carrierReferenceNumber))).thenReturn(CollectionSupport.list(booking0));
		
		Input input = Mockito.mock(Input.class);
		Mockito.when(input.getAction()).thenReturn(BookingAction.CONFIRM);
		Mockito.when(input.getCarrierId()).thenReturn(Optional.of(carrierId));
		Mockito.when(input.getCarrierReferenceNumber()).thenReturn(Optional.of(carrierReferenceNumber));
		
		BookingLocator locator = new BookingLocator(bookingDao);

		Optional<Booking> booking1 = locator.getBooking(Optional.of(carrierId), Optional.empty(), input);
		
		Assert.assertNotNull(booking1);
		Assert.assertEquals(booking1, Optional.of(booking0));
		
		Mockito.verify(input).getBookingId();
		Mockito.verify(input).getAction();
		Mockito.verify(input).getCarrierReferenceNumber();
		Mockito.verify(bookingDao).findByCarrierIdAndCarrierReferenceNumber(Mockito.eq(carrierId), Mockito.eq(carrierReferenceNumber));
		Mockito.verifyNoMoreInteractions(bookingDao, input);

	}
	
	@Test
	public void testGetBookingWithCarrierIdAndCarrierReferenceNumberNotFound() throws Exception {
		
		String carrierId = TestSupport.genRandomString("CARRIER_");
		String carrierReferenceNumber = TestSupport.genRandomString("CARRIER_REFERENCE_");
		
		Booking booking0 = new Booking();
		booking0.setBookingId(TestSupport.genRandomString("BOOKING_"));
		booking0.setCarrierId(carrierId);
		booking0.setCarrierReferenceNumber(Optional.of(carrierReferenceNumber));
		
		BookingDao bookingDao = Mockito.mock(BookingDao.class);
		Mockito.when(bookingDao.findByCarrierIdAndCarrierReferenceNumber(Mockito.eq(carrierId), Mockito.eq(carrierReferenceNumber))).thenReturn(CollectionSupport.list());
		
		Input input = Mockito.mock(Input.class);
		Mockito.when(input.getAction()).thenReturn(BookingAction.CONFIRM);
		Mockito.when(input.getCarrierId()).thenReturn(Optional.of(carrierId));
		Mockito.when(input.getCarrierReferenceNumber()).thenReturn(Optional.of(carrierReferenceNumber));

		BookingLocator locator = new BookingLocator(bookingDao);

		Optional<Booking> booking1 = locator.getBooking(Optional.of(carrierId), Optional.empty(), input);
		
		Assert.assertNotNull(booking1);
		Assert.assertEquals(booking1, Optional.empty());
		
		Mockito.verify(input).getBookingId();
		Mockito.verify(input).getAction();
		Mockito.verify(input).getCarrierReferenceNumber();
		Mockito.verify(bookingDao).findByCarrierIdAndCarrierReferenceNumber(Mockito.eq(carrierId), Mockito.eq(carrierReferenceNumber));
		Mockito.verifyNoMoreInteractions(bookingDao, input);

	}

	
	@Test
	public void testFindBySubmitterIdAndShipmentId() throws Exception {
		
		String submitterId = TestSupport.genRandomString("SHIPPER_");
		String shipmentId = TestSupport.genRandomString("SHIPMENT_");
		
		Booking booking0 = new Booking();
		booking0.setBookingId(TestSupport.genRandomString("BOOKING_"));
		booking0.setSubmitterId(Optional.of(submitterId));
		booking0.setShipmentId(Optional.of(shipmentId));

		BookingDao bookingDao = Mockito.mock(BookingDao.class);
		Mockito.when(bookingDao.findBySubmitterIdAndShipmentId(Mockito.eq(submitterId), Mockito.eq(shipmentId))).thenReturn(CollectionSupport.list(booking0));

		BookingLocator locator = new BookingLocator(bookingDao);
		
		Optional<Booking> booking1 = locator.findBySubmitterIdAndShipmentId(submitterId, shipmentId);
		
		Assert.assertEquals(booking1, Optional.of(booking0));

	}
	
	@Test
	public void testFindBySubmitterIdAndShipmentIdNotFound() throws Exception {
		
		String submitterId = TestSupport.genRandomString("SHIPPER_");
		String shipmentId = TestSupport.genRandomString("SHIPMENT_");
		
		BookingDao bookingDao = Mockito.mock(BookingDao.class);
		Mockito.when(bookingDao.findByCarrierIdAndCarrierReferenceNumber(Mockito.eq(submitterId), Mockito.eq(shipmentId))).thenReturn(new ArrayList<Booking>());
		
		BookingLocator locator = new BookingLocator(bookingDao);
		
		Optional<Booking> booking = locator.findBySubmitterIdAndShipmentId(submitterId, shipmentId);
		
		Assert.assertEquals(booking, Optional.empty());
		
	}
	
	@Test(expectedExceptions = IllegalStateException.class)
	public void testFindBySubmitterIdAndShipmentIdMultipleActive() throws Exception {
		
		String submitterId = TestSupport.genRandomString("SHIPPER_");
		String shipmentId = TestSupport.genRandomString("SHIPMENT_");
		
		Booking booking0 = Mockito.mock(Booking.class);
		Mockito.when(booking0.getState()).thenReturn(BookingState.CONFIRMED);
		Mockito.when(booking0.getBookingId()).thenReturn(TestSupport.genRandomString("BOOKING_"));
		Mockito.when(booking0.getSubmitterId()).thenReturn(Optional.of(submitterId));
		Mockito.when(booking0.getShipmentId()).thenReturn(Optional.of(shipmentId));
		
		Booking booking1 = Mockito.mock(Booking.class);
		Mockito.when(booking1.getState()).thenReturn(BookingState.CONFIRMED);
		Mockito.when(booking1.getBookingId()).thenReturn(TestSupport.genRandomString("BOOKING_"));
		Mockito.when(booking1.getSubmitterId()).thenReturn(Optional.of(submitterId));
		Mockito.when(booking1.getShipmentId()).thenReturn(Optional.of(shipmentId));

		BookingDao bookingDao = Mockito.mock(BookingDao.class);
		Mockito.when(bookingDao.findBySubmitterIdAndShipmentId(Mockito.eq(submitterId), Mockito.eq(shipmentId))).thenReturn(CollectionSupport.list(booking0, booking1));
		
		BookingLocator locator = new BookingLocator(bookingDao);
		
		locator.findBySubmitterIdAndShipmentId(submitterId, shipmentId);

	}
	
	@Test
	public void testFindBySubmitterIdAndShipmentIdMultipleOneActive() throws Exception {
		
		String submitterId = TestSupport.genRandomString("SHIPPER_");
		String shipmentId = TestSupport.genRandomString("SHIPMENT_");
		
		Booking booking0 = Mockito.mock(Booking.class);
		Mockito.when(booking0.getState()).thenReturn(BookingState.CANCELLED);
		Mockito.when(booking0.getBookingId()).thenReturn(TestSupport.genRandomString("BOOKING_"));
		Mockito.when(booking0.getSubmitterId()).thenReturn(Optional.of(submitterId));
		Mockito.when(booking0.getShipmentId()).thenReturn(Optional.of(shipmentId));
		
		Booking booking1 = Mockito.mock(Booking.class);
		Mockito.when(booking1.getState()).thenReturn(BookingState.CONFIRMED);
		Mockito.when(booking1.getBookingId()).thenReturn(TestSupport.genRandomString("BOOKING_"));
		Mockito.when(booking1.getSubmitterId()).thenReturn(Optional.of(submitterId));
		Mockito.when(booking1.getShipmentId()).thenReturn(Optional.of(shipmentId));

		BookingDao bookingDao = Mockito.mock(BookingDao.class);
		Mockito.when(bookingDao.findBySubmitterIdAndShipmentId(Mockito.eq(submitterId), Mockito.eq(shipmentId))).thenReturn(CollectionSupport.list(booking0, booking1));
		
		BookingLocator locator = new BookingLocator(bookingDao);
		
		Optional<Booking> active = locator.findBySubmitterIdAndShipmentId(submitterId, shipmentId);
		
		Assert.assertNotNull(active);
		Assert.assertEquals(active, Optional.of(booking1));

	}

	@Test
	public void testFindByCarrierIdAndCarrierReferenceNumber() throws Exception {
		
		String carrierId = TestSupport.genRandomString("CARRIER_");
		String carrierReferenceNumber = TestSupport.genRandomString("CARRIER_REFERENCE_");
		
		Booking booking = new Booking();
		booking.setBookingId(TestSupport.genRandomString("BOOKING_"));
		booking.setCarrierId(carrierId);
		booking.setCarrierReferenceNumber(Optional.of(carrierReferenceNumber));
		
		BookingDao bookingDao = Mockito.mock(BookingDao.class);
		Mockito.when(bookingDao.findByCarrierIdAndCarrierReferenceNumber(Mockito.eq(carrierId), Mockito.eq(carrierReferenceNumber))).thenReturn(CollectionSupport.list(booking));
		
		BookingLocator locator = new BookingLocator(bookingDao);
		
		Optional<Booking> booking1 = locator.findByCarrierIdAndCarrierReferenceNumber(carrierId, carrierReferenceNumber);
		
		Assert.assertEquals(booking1, Optional.of(booking));

	}
	
	@Test
	public void testFindByCarrierIdAndCarrierReferenceNumberNotFound() throws Exception {
		
		String carrierId = TestSupport.genRandomString("CARRIER_");
		String carrierReferenceNumber = TestSupport.genRandomString("CARRIER_REFERENCE_");
		
		BookingDao bookingDao = Mockito.mock(BookingDao.class);
		Mockito.when(bookingDao.findByCarrierIdAndCarrierReferenceNumber(Mockito.eq(carrierId), Mockito.eq(carrierReferenceNumber))).thenReturn(new ArrayList<Booking>());
		
		BookingLocator locator = new BookingLocator(bookingDao);
		
		Optional<Booking> booking = locator.findByCarrierIdAndCarrierReferenceNumber(carrierId, carrierReferenceNumber);
		
		Assert.assertEquals(booking, Optional.empty());
		
	}
	
	@Test(expectedExceptions = IllegalStateException.class)
	public void testFindByCarrierIdAndCarrierReferenceNumberMultiple() throws Exception {
		
		String carrierId = TestSupport.genRandomString("CARRIER_");
		String carrierReferenceNumber = TestSupport.genRandomString("CARRIER_REFERENCE_");
		
		Booking booking0 = new Booking();
		booking0.setBookingId(TestSupport.genRandomString("BOOKING_"));
		booking0.setCarrierId(carrierId);
		booking0.setCarrierReferenceNumber(Optional.of(carrierReferenceNumber));
		
		Booking booking1 = new Booking();
		booking1.setBookingId(TestSupport.genRandomString("BOOKING_"));
		booking1.setCarrierId(carrierId);
		booking1.setCarrierReferenceNumber(Optional.of(carrierReferenceNumber));

		BookingDao bookingDao = Mockito.mock(BookingDao.class);
		Mockito.when(bookingDao.findByCarrierIdAndCarrierReferenceNumber(Mockito.eq(carrierId), Mockito.eq(carrierReferenceNumber))).thenReturn(CollectionSupport.list(booking0, booking1));
		
		BookingLocator locator = new BookingLocator(bookingDao);
		
		locator.findByCarrierIdAndCarrierReferenceNumber(carrierId, carrierReferenceNumber);

	}
	
}

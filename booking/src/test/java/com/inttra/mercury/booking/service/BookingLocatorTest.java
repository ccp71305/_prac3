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
		
		BookingDao bd = Mockito.mock(BookingDao.class);
		Mockito.when(bd.findOne(Mockito.eq(bookingId))).thenReturn(Optional.of(new Booking()));
		
		Input i = Mockito.mock(Input.class);
		Mockito.when(i.getBookingId()).thenReturn(Optional.of(bookingId));
		Mockito.when(i.getAction()).thenReturn(BookingAction.ACKNOWLEDGE);
		
		BookingLocator locator = new BookingLocator(bd);
		
		Optional<Booking> b = locator.getBooking(Optional.of(carrierId), Optional.empty(), i);
		
		Assert.assertNotNull(b);
		Assert.assertTrue(b.isPresent());
		
		Mockito.verify(i).getBookingId();
		Mockito.verify(bd).findOne(Mockito.eq(bookingId));
		Mockito.verifyNoMoreInteractions(bd, i);
		
	}
	
	@Test
	public void testGetBookingWithBookingIdNotFound() throws Exception {

		String carrierId = TestSupport.genRandomString("CARRIER_");
		
		String bookingId = TestSupport.genRandomString("BOOKING_");
		
		BookingDao bd = Mockito.mock(BookingDao.class);
		Mockito.when(bd.findOne(Mockito.anyString())).thenReturn(Optional.empty());
		
		Input i = Mockito.mock(Input.class);
		Mockito.when(i.getBookingId()).thenReturn(Optional.of(bookingId));
		Mockito.when(i.getAction()).thenReturn(BookingAction.ACKNOWLEDGE);
		Mockito.when(i.getCarrierId()).thenReturn(Optional.of(carrierId));
		Mockito.when(i.getSubmitterId()).thenReturn(Optional.empty());
		Mockito.when(i.getSubmitterAlias()).thenReturn(Optional.empty());
		
		BookingLocator locator = new BookingLocator(bd);
		
		Optional<Booking> b = locator.getBooking(Optional.of(carrierId), Optional.empty(), i);
		
		Assert.assertNotNull(b);
		Assert.assertFalse(b.isPresent());
		
		Mockito.verify(i).getBookingId();
		Mockito.verify(bd).findOne(Mockito.eq(bookingId));
		Mockito.verifyNoMoreInteractions(bd, i);
		
	}
	
	@Test
	public void testGetBookingWithCarrierIdAndCarrierReferenceNumber() throws Exception {
		
		String carrierId = TestSupport.genRandomString("CARRIER_");
		String carrierReferenceNumber = TestSupport.genRandomString("CARRIER_REFERENCE_");
		
		Booking b = new Booking();
		b.setBookingId(TestSupport.genRandomString("BOOKING_"));
		b.setCarrierId(carrierId);
		b.setCarrierReferenceNumber(Optional.of(carrierReferenceNumber));
		
		BookingDao bd = Mockito.mock(BookingDao.class);
		Mockito.when(bd.findByCarrierIdAndCarrierReferenceNumber(Mockito.eq(carrierId), Mockito.eq(carrierReferenceNumber))).thenReturn(CollectionSupport.list(b));
		
		Input i = Mockito.mock(Input.class);
		Mockito.when(i.getAction()).thenReturn(BookingAction.CONFIRM);
		Mockito.when(i.getCarrierId()).thenReturn(Optional.of(carrierId));
		Mockito.when(i.getCarrierReferenceNumber()).thenReturn(Optional.of(carrierReferenceNumber));
		
		BookingLocator locator = new BookingLocator(bd);

		Optional<Booking> b1 = locator.getBooking(Optional.of(carrierId), Optional.empty(), i);
		
		Assert.assertNotNull(b1);
		Assert.assertEquals(b1, Optional.of(b));
		
		Mockito.verify(i).getBookingId();
		Mockito.verify(i).getAction();
		Mockito.verify(i).getCarrierReferenceNumber();
		Mockito.verify(bd).findByCarrierIdAndCarrierReferenceNumber(Mockito.eq(carrierId), Mockito.eq(carrierReferenceNumber));
		Mockito.verifyNoMoreInteractions(bd, i);

	}
	
	@Test
	public void testGetBookingWithCarrierIdAndCarrierReferenceNumberNotFound() throws Exception {
		
		String carrierId = TestSupport.genRandomString("CARRIER_");
		String carrierReferenceNumber = TestSupport.genRandomString("CARRIER_REFERENCE_");
		
		Booking b = new Booking();
		b.setBookingId(TestSupport.genRandomString("BOOKING_"));
		b.setCarrierId(carrierId);
		b.setCarrierReferenceNumber(Optional.of(carrierReferenceNumber));
		
		BookingDao bd = Mockito.mock(BookingDao.class);
		Mockito.when(bd.findByCarrierIdAndCarrierReferenceNumber(Mockito.eq(carrierId), Mockito.eq(carrierReferenceNumber))).thenReturn(CollectionSupport.list());
		
		Input i = Mockito.mock(Input.class);
		Mockito.when(i.getAction()).thenReturn(BookingAction.CONFIRM);
		Mockito.when(i.getCarrierId()).thenReturn(Optional.of(carrierId));
		Mockito.when(i.getCarrierReferenceNumber()).thenReturn(Optional.of(carrierReferenceNumber));

		BookingLocator locator = new BookingLocator(bd);

		Optional<Booking> b1 = locator.getBooking(Optional.of(carrierId), Optional.empty(), i);
		
		Assert.assertNotNull(b1);
		Assert.assertEquals(b1, Optional.empty());
		
		Mockito.verify(i).getBookingId();
		Mockito.verify(i).getAction();
		Mockito.verify(i).getCarrierReferenceNumber();
		Mockito.verify(bd).findByCarrierIdAndCarrierReferenceNumber(Mockito.eq(carrierId), Mockito.eq(carrierReferenceNumber));
		Mockito.verifyNoMoreInteractions(bd, i);

	}

	
	@Test
	public void testFindBySubmitterIdAndShipmentId() throws Exception {
		
		String submitterId = TestSupport.genRandomString("SHIPPER_");
		String shipmentId = TestSupport.genRandomString("SHIPMENT_");
		
		Booking b = new Booking();
		b.setBookingId(TestSupport.genRandomString("BOOKING_"));
		b.setSubmitterId(Optional.of(submitterId));
		b.setShipmentId(Optional.of(shipmentId));

		BookingDao bd = Mockito.mock(BookingDao.class);
		Mockito.when(bd.findBySubmitterIdAndShipmentId(Mockito.eq(submitterId), Mockito.eq(shipmentId))).thenReturn(CollectionSupport.list(b));

		BookingLocator locator = new BookingLocator(bd);
		
		Optional<Booking> b1 = locator.findBySubmitterIdAndShipmentId(submitterId, shipmentId);
		
		Assert.assertEquals(b1, Optional.of(b));

	}
	
	@Test
	public void testFindBySubmitterIdAndShipmentIdNotFound() throws Exception {
		
		String submitterId = TestSupport.genRandomString("SHIPPER_");
		String shipmentId = TestSupport.genRandomString("SHIPMENT_");
		
		BookingDao bd = Mockito.mock(BookingDao.class);
		Mockito.when(bd.findByCarrierIdAndCarrierReferenceNumber(Mockito.eq(submitterId), Mockito.eq(shipmentId))).thenReturn(new ArrayList<Booking>());
		
		BookingLocator locator = new BookingLocator(bd);
		
		Optional<Booking> b = locator.findBySubmitterIdAndShipmentId(submitterId, shipmentId);
		
		Assert.assertEquals(b, Optional.empty());
		
	}
	
	@Test(expectedExceptions = IllegalStateException.class)
	public void testFindBySubmitterIdAndShipmentIdMultipleActive() throws Exception {
		
		String submitterId = TestSupport.genRandomString("SHIPPER_");
		String shipmentId = TestSupport.genRandomString("SHIPMENT_");
		
		Booking b0 = Mockito.mock(Booking.class);
		Mockito.when(b0.getState()).thenReturn(BookingState.CONFIRMED);
		Mockito.when(b0.getBookingId()).thenReturn(TestSupport.genRandomString("BOOKING_"));
		Mockito.when(b0.getSubmitterId()).thenReturn(Optional.of(submitterId));
		Mockito.when(b0.getShipmentId()).thenReturn(Optional.of(shipmentId));
		
		Booking b1 = Mockito.mock(Booking.class);
		Mockito.when(b1.getState()).thenReturn(BookingState.CONFIRMED);
		Mockito.when(b1.getBookingId()).thenReturn(TestSupport.genRandomString("BOOKING_"));
		Mockito.when(b1.getSubmitterId()).thenReturn(Optional.of(submitterId));
		Mockito.when(b1.getShipmentId()).thenReturn(Optional.of(shipmentId));

		BookingDao bd = Mockito.mock(BookingDao.class);
		Mockito.when(bd.findBySubmitterIdAndShipmentId(Mockito.eq(submitterId), Mockito.eq(shipmentId))).thenReturn(CollectionSupport.list(b0, b1));
		
		BookingLocator locator = new BookingLocator(bd);
		
		locator.findBySubmitterIdAndShipmentId(submitterId, shipmentId);

	}
	
	@Test
	public void testFindBySubmitterIdAndShipmentIdMultipleOneActive() throws Exception {
		
		String submitterId = TestSupport.genRandomString("SHIPPER_");
		String shipmentId = TestSupport.genRandomString("SHIPMENT_");
		
		Booking b0 = Mockito.mock(Booking.class);
		Mockito.when(b0.getState()).thenReturn(BookingState.CANCELLED);
		Mockito.when(b0.getBookingId()).thenReturn(TestSupport.genRandomString("BOOKING_"));
		Mockito.when(b0.getSubmitterId()).thenReturn(Optional.of(submitterId));
		Mockito.when(b0.getShipmentId()).thenReturn(Optional.of(shipmentId));
		
		Booking b1 = Mockito.mock(Booking.class);
		Mockito.when(b1.getState()).thenReturn(BookingState.CONFIRMED);
		Mockito.when(b1.getBookingId()).thenReturn(TestSupport.genRandomString("BOOKING_"));
		Mockito.when(b1.getSubmitterId()).thenReturn(Optional.of(submitterId));
		Mockito.when(b1.getShipmentId()).thenReturn(Optional.of(shipmentId));

		BookingDao bd = Mockito.mock(BookingDao.class);
		Mockito.when(bd.findBySubmitterIdAndShipmentId(Mockito.eq(submitterId), Mockito.eq(shipmentId))).thenReturn(CollectionSupport.list(b0, b1));
		
		BookingLocator locator = new BookingLocator(bd);
		
		Optional<Booking> active = locator.findBySubmitterIdAndShipmentId(submitterId, shipmentId);
		
		Assert.assertNotNull(active);
		Assert.assertEquals(active, Optional.of(b1));

	}

	@Test
	public void testFindByCarrierIdAndCarrierReferenceNumber() throws Exception {
		
		String carrierId = TestSupport.genRandomString("CARRIER_");
		String carrierReferenceNumber = TestSupport.genRandomString("CARRIER_REFERENCE_");
		
		Booking b = new Booking();
		b.setBookingId(TestSupport.genRandomString("BOOKING_"));
		b.setCarrierId(carrierId);
		b.setCarrierReferenceNumber(Optional.of(carrierReferenceNumber));
		
		BookingDao bd = Mockito.mock(BookingDao.class);
		Mockito.when(bd.findByCarrierIdAndCarrierReferenceNumber(Mockito.eq(carrierId), Mockito.eq(carrierReferenceNumber))).thenReturn(CollectionSupport.list(b));
		
		BookingLocator locator = new BookingLocator(bd);
		
		Optional<Booking> b1 = locator.findByCarrierIdAndCarrierReferenceNumber(carrierId, carrierReferenceNumber);
		
		Assert.assertEquals(b1, Optional.of(b));

	}
	
	@Test
	public void testFindByCarrierIdAndCarrierReferenceNumberNotFound() throws Exception {
		
		String carrierId = TestSupport.genRandomString("CARRIER_");
		String carrierReferenceNumber = TestSupport.genRandomString("CARRIER_REFERENCE_");
		
		BookingDao bd = Mockito.mock(BookingDao.class);
		Mockito.when(bd.findByCarrierIdAndCarrierReferenceNumber(Mockito.eq(carrierId), Mockito.eq(carrierReferenceNumber))).thenReturn(new ArrayList<Booking>());
		
		BookingLocator locator = new BookingLocator(bd);
		
		Optional<Booking> b = locator.findByCarrierIdAndCarrierReferenceNumber(carrierId, carrierReferenceNumber);
		
		Assert.assertEquals(b, Optional.empty());
		
	}
	
	@Test(expectedExceptions = IllegalStateException.class)
	public void testFindByCarrierIdAndCarrierReferenceNumberMultiple() throws Exception {
		
		String carrierId = TestSupport.genRandomString("CARRIER_");
		String carrierReferenceNumber = TestSupport.genRandomString("CARRIER_REFERENCE_");
		
		Booking b0 = new Booking();
		b0.setBookingId(TestSupport.genRandomString("BOOKING_"));
		b0.setCarrierId(carrierId);
		b0.setCarrierReferenceNumber(Optional.of(carrierReferenceNumber));
		
		Booking b1 = new Booking();
		b1.setBookingId(TestSupport.genRandomString("BOOKING_"));
		b1.setCarrierId(carrierId);
		b1.setCarrierReferenceNumber(Optional.of(carrierReferenceNumber));

		BookingDao bd = Mockito.mock(BookingDao.class);
		Mockito.when(bd.findByCarrierIdAndCarrierReferenceNumber(Mockito.eq(carrierId), Mockito.eq(carrierReferenceNumber))).thenReturn(CollectionSupport.list(b0, b1));
		
		BookingLocator locator = new BookingLocator(bd);
		
		locator.findByCarrierIdAndCarrierReferenceNumber(carrierId, carrierReferenceNumber);

	}
	
}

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
		
		PartyLocator cl = Mockito.mock(PartyLocator.class);
		Mockito.when(cl.getParty(Mockito.eq(i))).thenReturn(Optional.of(carrierId));
		
		PartyLocator sl = Mockito.mock(PartyLocator.class);
		Mockito.when(sl.getParty(Mockito.any(Input.class))).thenReturn(Optional.empty());

		BookingLocator locator = new BookingLocator(bd, cl, sl);
		
		Optional<Booking> b = locator.getBooking(i);
		
		Assert.assertNotNull(b);
		Assert.assertTrue(b.isPresent());
		
		Mockito.verify(i).getBookingId();
		Mockito.verify(cl).getParty(Mockito.eq(i));
		Mockito.verify(sl).getParty(Mockito.eq(i));
		Mockito.verify(bd).findOne(Mockito.eq(bookingId));
		Mockito.verifyNoMoreInteractions(bd, i, cl, sl);
		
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
		
		PartyLocator cl = Mockito.mock(PartyLocator.class);
		Mockito.when(cl.getParty(Mockito.eq(i))).thenReturn(Optional.of(carrierId));
		
		PartyLocator sl = Mockito.mock(PartyLocator.class);
		Mockito.when(sl.getParty(Mockito.eq(i))).thenReturn(Optional.empty());

		BookingLocator locator = new BookingLocator(bd, cl, sl);
		
		Optional<Booking> b = locator.getBooking(i);
		
		Assert.assertNotNull(b);
		Assert.assertFalse(b.isPresent());
		
		Mockito.verify(i).getBookingId();
		Mockito.verify(cl).getParty(Mockito.eq(i));
		Mockito.verify(sl).getParty(Mockito.eq(i));
		Mockito.verify(bd).findOne(Mockito.eq(bookingId));
		Mockito.verifyNoMoreInteractions(bd, i, cl, sl);
		
	}
	
	@Test
	public void testGetBookingWithCarrierIdAndCarrierReferenceNumber() throws Exception {
		
		String carrierId = TestSupport.genRandomString("CARRIER_");
		String carrierReferenceNumber = TestSupport.genRandomString("CARRIER_REFERENCE_NUMBER_");
		
		Booking b = new Booking();
		b.setBookingId(TestSupport.genRandomString("BOOKING_"));
		b.setCarrierId(carrierId);
		b.setCarrierReferenceNumber(carrierReferenceNumber);
		
		BookingDao bd = Mockito.mock(BookingDao.class);
		Mockito.when(bd.findByCarrierIdAndCarrierReferenceNumber(Mockito.eq(carrierId), Mockito.eq(carrierReferenceNumber))).thenReturn(CollectionSupport.list(b));
		
		Input i = Mockito.mock(Input.class);
		Mockito.when(i.getAction()).thenReturn(BookingAction.CONFIRM);
		Mockito.when(i.getCarrierId()).thenReturn(Optional.of(carrierId));
		Mockito.when(i.getCarrierReferenceNumber()).thenReturn(Optional.of(carrierReferenceNumber));
		
		PartyLocator cl = Mockito.mock(PartyLocator.class);
		Mockito.when(cl.getParty(Mockito.eq(i))).thenReturn(Optional.of(carrierId));
		
		PartyLocator sl = Mockito.mock(PartyLocator.class);
		Mockito.when(sl.getParty(Mockito.eq(i))).thenReturn(Optional.empty());

		BookingLocator locator = new BookingLocator(bd, cl, sl);

		Optional<Booking> b1 = locator.getBooking(i);
		
		Assert.assertNotNull(b1);
		Assert.assertEquals(b1, Optional.of(b));
		
		Mockito.verify(i).getBookingId();
		Mockito.verify(cl).getParty(Mockito.eq(i));
		Mockito.verify(sl).getParty(Mockito.eq(i));
		Mockito.verify(i).getAction();
		Mockito.verify(i).getCarrierReferenceNumber();
		Mockito.verify(bd).findByCarrierIdAndCarrierReferenceNumber(Mockito.eq(carrierId), Mockito.eq(carrierReferenceNumber));
		Mockito.verifyNoMoreInteractions(bd, i, cl, sl);

	}
	
	@Test
	public void testGetBookingWithCarrierIdAndCarrierReferenceNumberNotFound() throws Exception {
		
		String carrierId = TestSupport.genRandomString("CARRIER_");
		String carrierReferenceNumber = TestSupport.genRandomString("CARRIER_REFERENCE_NUMBER_");
		
		Booking b = new Booking();
		b.setBookingId(TestSupport.genRandomString("BOOKING_"));
		b.setCarrierId(carrierId);
		b.setCarrierReferenceNumber(carrierReferenceNumber);
		
		BookingDao bd = Mockito.mock(BookingDao.class);
		Mockito.when(bd.findByCarrierIdAndCarrierReferenceNumber(Mockito.eq(carrierId), Mockito.eq(carrierReferenceNumber))).thenReturn(CollectionSupport.list());
		
		Input i = Mockito.mock(Input.class);
		Mockito.when(i.getAction()).thenReturn(BookingAction.CONFIRM);
		Mockito.when(i.getCarrierId()).thenReturn(Optional.of(carrierId));
		Mockito.when(i.getCarrierReferenceNumber()).thenReturn(Optional.of(carrierReferenceNumber));

		PartyLocator cl = Mockito.mock(PartyLocator.class);
		Mockito.when(cl.getParty(Mockito.eq(i))).thenReturn(Optional.of(carrierId));
		
		PartyLocator sl = Mockito.mock(PartyLocator.class);
		Mockito.when(sl.getParty(Mockito.eq(i))).thenReturn(Optional.empty());

		BookingLocator locator = new BookingLocator(bd, cl, sl);

		Optional<Booking> b1 = locator.getBooking(i);
		
		Assert.assertNotNull(b1);
		Assert.assertEquals(b1, Optional.empty());
		
		Mockito.verify(i).getBookingId();
		Mockito.verify(cl).getParty(Mockito.eq(i));
		Mockito.verify(sl).getParty(Mockito.eq(i));
		Mockito.verify(i).getAction();
		Mockito.verify(i).getCarrierReferenceNumber();
		Mockito.verify(bd).findByCarrierIdAndCarrierReferenceNumber(Mockito.eq(carrierId), Mockito.eq(carrierReferenceNumber));
		Mockito.verifyNoMoreInteractions(bd, i, cl, sl);

	}

	
	@Test
	public void testFindBySubmitterIdAndShipmentId() throws Exception {
		
		PlatformService ps = Mockito.mock(PlatformService.class);

		PartyLocator carrierLocator = Mockito.mock(PartyLocator.class);
		
		PartyLocator submitterLocator = Mockito.mock(PartyLocator.class);

		String submitterId = TestSupport.genRandomString("SHIPPER_");
		String shipmentId = TestSupport.genRandomString("SHIPMENT_");
		
		Booking b = new Booking();
		b.setBookingId(TestSupport.genRandomString("BOOKING_"));
		b.setSubmitterId(submitterId);
		b.setShipmentId(shipmentId);

		BookingDao bd = Mockito.mock(BookingDao.class);
		Mockito.when(bd.findBySubmitterIdAndShipmentId(Mockito.eq(submitterId), Mockito.eq(shipmentId))).thenReturn(CollectionSupport.list(b));

		BookingLocator locator = new BookingLocator(bd, carrierLocator, submitterLocator);
		
		Optional<Booking> b1 = locator.findBySubmitterIdAndShipmentId(submitterId, shipmentId);
		
		Assert.assertEquals(b1, Optional.of(b));

	}
	
	@Test
	public void testFindBySubmitterIdAndShipmentIdNotFound() throws Exception {
		
		PlatformService ps = Mockito.mock(PlatformService.class);
		
		PartyLocator carrierLocator = Mockito.mock(PartyLocator.class);
		
		PartyLocator submitterLocator = Mockito.mock(PartyLocator.class);
		
		String submitterId = TestSupport.genRandomString("SHIPPER_");
		String shipmentId = TestSupport.genRandomString("SHIPMENT_");
		
		BookingDao bd = Mockito.mock(BookingDao.class);
		Mockito.when(bd.findByCarrierIdAndCarrierReferenceNumber(Mockito.eq(submitterId), Mockito.eq(shipmentId))).thenReturn(new ArrayList<Booking>());
		
		BookingLocator locator = new BookingLocator(bd, carrierLocator, submitterLocator);
		
		Optional<Booking> b = locator.findBySubmitterIdAndShipmentId(submitterId, shipmentId);
		
		Assert.assertEquals(b, Optional.empty());
		
	}
	
	@Test(expectedExceptions = IllegalStateException.class)
	public void testFindBySubmitterIdAndShipmentIdMultipleActive() throws Exception {
		
		PlatformService ps = Mockito.mock(PlatformService.class);
		
		PartyLocator carrierLocator = Mockito.mock(PartyLocator.class);
		
		PartyLocator submitterLocator = Mockito.mock(PartyLocator.class);
		
		String submitterId = TestSupport.genRandomString("SHIPPER_");
		String shipmentId = TestSupport.genRandomString("SHIPMENT_");
		
		Booking b0 = Mockito.mock(Booking.class);
		Mockito.when(b0.calcState()).thenReturn(BookingState.CONFIRMED);
		Mockito.when(b0.getBookingId()).thenReturn(TestSupport.genRandomString("BOOKING_"));
		Mockito.when(b0.getSubmitterId()).thenReturn(submitterId);
		Mockito.when(b0.getShipmentId()).thenReturn(shipmentId);
		
		Booking b1 = Mockito.mock(Booking.class);
		Mockito.when(b1.calcState()).thenReturn(BookingState.CONFIRMED);
		Mockito.when(b1.getBookingId()).thenReturn(TestSupport.genRandomString("BOOKING_"));
		Mockito.when(b1.getSubmitterId()).thenReturn(submitterId);
		Mockito.when(b1.getShipmentId()).thenReturn(shipmentId);

		BookingDao bd = Mockito.mock(BookingDao.class);
		Mockito.when(bd.findBySubmitterIdAndShipmentId(Mockito.eq(submitterId), Mockito.eq(shipmentId))).thenReturn(CollectionSupport.list(b0, b1));
		
		BookingLocator locator = new BookingLocator(bd, carrierLocator, submitterLocator);
		
		locator.findBySubmitterIdAndShipmentId(submitterId, shipmentId);

	}
	
	@Test
	public void testFindBySubmitterIdAndShipmentIdMultipleOneActive() throws Exception {
		
		PlatformService ps = Mockito.mock(PlatformService.class);
		
		PartyLocator carrierLocator = Mockito.mock(PartyLocator.class);
		
		PartyLocator submitterLocator = Mockito.mock(PartyLocator.class);
		
		String submitterId = TestSupport.genRandomString("SHIPPER_");
		String shipmentId = TestSupport.genRandomString("SHIPMENT_");
		
		Booking b0 = Mockito.mock(Booking.class);
		Mockito.when(b0.calcState()).thenReturn(BookingState.CANCELLED);
		Mockito.when(b0.getBookingId()).thenReturn(TestSupport.genRandomString("BOOKING_"));
		Mockito.when(b0.getSubmitterId()).thenReturn(submitterId);
		Mockito.when(b0.getShipmentId()).thenReturn(shipmentId);
		
		Booking b1 = Mockito.mock(Booking.class);
		Mockito.when(b1.calcState()).thenReturn(BookingState.CONFIRMED);
		Mockito.when(b1.getBookingId()).thenReturn(TestSupport.genRandomString("BOOKING_"));
		Mockito.when(b1.getSubmitterId()).thenReturn(submitterId);
		Mockito.when(b1.getShipmentId()).thenReturn(shipmentId);

		BookingDao bd = Mockito.mock(BookingDao.class);
		Mockito.when(bd.findBySubmitterIdAndShipmentId(Mockito.eq(submitterId), Mockito.eq(shipmentId))).thenReturn(CollectionSupport.list(b0, b1));
		
		BookingLocator locator = new BookingLocator(bd, carrierLocator, submitterLocator);
		
		Optional<Booking> active = locator.findBySubmitterIdAndShipmentId(submitterId, shipmentId);
		
		Assert.assertNotNull(active);
		Assert.assertEquals(active, Optional.of(b1));

	}

	@Test
	public void testFindByCarrierIdAndCarrierReferenceNumber() throws Exception {
		
		PlatformService ps = Mockito.mock(PlatformService.class);
		
		PartyLocator carrierLocator = Mockito.mock(PartyLocator.class);
		
		PartyLocator submitterLocator = Mockito.mock(PartyLocator.class);
		
		String carrierId = TestSupport.genRandomString("CARRIER_");
		String carrierReferenceNumber = TestSupport.genRandomString("CARRIER_REFERENCE_NUMBER_");
		
		Booking b = new Booking();
		b.setBookingId(TestSupport.genRandomString("BOOKING_"));
		b.setCarrierId(carrierId);
		b.setCarrierReferenceNumber(carrierReferenceNumber);
		
		BookingDao bd = Mockito.mock(BookingDao.class);
		Mockito.when(bd.findByCarrierIdAndCarrierReferenceNumber(Mockito.eq(carrierId), Mockito.eq(carrierReferenceNumber))).thenReturn(CollectionSupport.list(b));
		
		BookingLocator locator = new BookingLocator(bd, carrierLocator, submitterLocator);
		
		Optional<Booking> b1 = locator.findByCarrierIdAndCarrierReferenceNumber(carrierId, carrierReferenceNumber);
		
		Assert.assertEquals(b1, Optional.of(b));

	}
	
	@Test
	public void testFindByCarrierIdAndCarrierReferenceNumberNotFound() throws Exception {
		
		PlatformService ps = Mockito.mock(PlatformService.class);
		
		PartyLocator carrierLocator = Mockito.mock(PartyLocator.class);
		
		PartyLocator submitterLocator = Mockito.mock(PartyLocator.class);
		
		String carrierId = TestSupport.genRandomString("CARRIER_");
		String carrierReferenceNumber = TestSupport.genRandomString("CARRIER_REFERENCE_NUMBER_");
		
		BookingDao bd = Mockito.mock(BookingDao.class);
		Mockito.when(bd.findByCarrierIdAndCarrierReferenceNumber(Mockito.eq(carrierId), Mockito.eq(carrierReferenceNumber))).thenReturn(new ArrayList<Booking>());
		
		BookingLocator locator = new BookingLocator(bd, carrierLocator, submitterLocator);
		
		Optional<Booking> b = locator.findByCarrierIdAndCarrierReferenceNumber(carrierId, carrierReferenceNumber);
		
		Assert.assertEquals(b, Optional.empty());
		
	}
	
	@Test(expectedExceptions = IllegalStateException.class)
	public void testFindByCarrierIdAndCarrierReferenceNumberMultiple() throws Exception {
		
		PlatformService ps = Mockito.mock(PlatformService.class);
		
		PartyLocator carrierLocator = Mockito.mock(PartyLocator.class);
		
		PartyLocator submitterLocator = Mockito.mock(PartyLocator.class);
		
		String carrierId = TestSupport.genRandomString("CARRIER_");
		String carrierReferenceNumber = TestSupport.genRandomString("CARRIER_REFERENCE_NUMBER_");
		
		Booking b0 = new Booking();
		b0.setBookingId(TestSupport.genRandomString("BOOKING_"));
		b0.setCarrierId(carrierId);
		b0.setCarrierReferenceNumber(carrierReferenceNumber);
		
		Booking b1 = new Booking();
		b1.setBookingId(TestSupport.genRandomString("BOOKING_"));
		b1.setCarrierId(carrierId);
		b1.setCarrierReferenceNumber(carrierReferenceNumber);

		BookingDao bd = Mockito.mock(BookingDao.class);
		Mockito.when(bd.findByCarrierIdAndCarrierReferenceNumber(Mockito.eq(carrierId), Mockito.eq(carrierReferenceNumber))).thenReturn(CollectionSupport.list(b0, b1));
		
		BookingLocator locator = new BookingLocator(bd, carrierLocator, submitterLocator);
		
		locator.findByCarrierIdAndCarrierReferenceNumber(carrierId, carrierReferenceNumber);

	}
	
}

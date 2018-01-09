package com.inttra.mercury.booking.service;

import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.dao.BookingDao;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.util.CollectionSupport;
import java.util.ArrayList;
import java.util.Optional;
import org.mockito.Mockito;
import org.testng.Assert;
import org.testng.annotations.Test;

public class BookingLocatorTest {

    @Test
    public void testGetBookingWithBookingId() throws Exception {

        String carrierId = TestSupport.genRandomString("CARRIER_");

        String bookingId = TestSupport.genRandomString("BOOKING_");

        BookingDao bookingDao = Mockito.mock(BookingDao.class);
        Mockito.when(bookingDao.findOne(Mockito.eq(bookingId))).thenReturn(Optional.of(new Booking()));

        BookingRequestContract input = Mockito.mock(BookingRequestContract.class);
        Mockito.when(input.getBookingId()).thenReturn(bookingId);
        Mockito.when(input.getBookingStateValue()).thenReturn(BookingState.REQUEST);

        BookingLocator locator = new BookingLocator(bookingDao);

        Booking booking = locator.getBooking(carrierId, null, input);

        Assert.assertNotNull(booking);

        Mockito.verify(input).getBookingId();
        Mockito.verify(bookingDao).findOne(Mockito.eq(bookingId));
        Mockito.verifyNoMoreInteractions(bookingDao, input);
    }

    @Test(
        expectedExceptions = IllegalArgumentException.class,
        expectedExceptionsMessageRegExp =
            "The INTTRA Reference .* provided with the incoming transaction is invalid."
    )
    public void testGetBookingWithBookingIdNotFound() throws Exception {

        String carrierId = TestSupport.genRandomString("CARRIER_");

        String bookingId = TestSupport.genRandomString("BOOKING_");

        BookingDao bookingDao = Mockito.mock(BookingDao.class);
        Mockito.when(bookingDao.findOne(Mockito.anyString())).thenReturn(Optional.empty());

        BookingRequestContract input = Mockito.mock(BookingRequestContract.class);
        Mockito.when(input.getBookingId()).thenReturn(bookingId);
        Mockito.when(input.getBookingStateValue()).thenReturn(BookingState.REQUEST);
        Mockito.when(input.getCarrierId()).thenReturn(carrierId);
        Mockito.when(input.getBookerId()).thenReturn(null);

        BookingLocator locator = new BookingLocator(bookingDao);

        locator.getBooking(carrierId, null, input);
    }

    @Test
    public void testGetBookingWithCarrierIdAndCarrierReferenceNumber() throws Exception {

        String carrierId = TestSupport.genRandomString("CARRIER_");
        String carrierReferenceNumber = TestSupport.genRandomString("CARRIER_REFERENCE_");

        Booking booking0 = new Booking();
        booking0.setBookingId(TestSupport.genRandomString("BOOKING_"));
        booking0.setCarrierId(carrierId);
        booking0.setCarrierReferenceNumber(carrierReferenceNumber);

        BookingDao bookingDao = Mockito.mock(BookingDao.class);
        Mockito.when(
            bookingDao.findByCarrierIdAndCarrierReferenceNumber(
                Mockito.eq(carrierId), Mockito.eq(carrierReferenceNumber)))
            .thenReturn(CollectionSupport.list(booking0));

        BookingRequestContract input = Mockito.mock(BookingRequestContract.class);
        Mockito.when(input.getBookingStateValue()).thenReturn(BookingState.CONFIRM);
        Mockito.when(input.getCarrierId()).thenReturn(carrierId);
        Mockito.when(input.getCarrierReferenceNumber()).thenReturn(carrierReferenceNumber);

        BookingLocator locator = new BookingLocator(bookingDao);

        Booking booking1 = locator.getBooking(carrierId, null, input);

        Assert.assertNotNull(booking1);
        Assert.assertEquals(booking1, booking0);

        Mockito.verify(input).getBookingId();
        Mockito.verify(input).getBookingStateValue();
        Mockito.verify(input).getCarrierReferenceNumber();
        Mockito.verify(bookingDao)
            .findByCarrierIdAndCarrierReferenceNumber(
                Mockito.eq(carrierId), Mockito.eq(carrierReferenceNumber));
        Mockito.verifyNoMoreInteractions(bookingDao, input);
    }

    @Test
    public void testGetBookingWithCarrierIdAndCarrierReferenceNumberNotFound() throws Exception {

        String carrierId = TestSupport.genRandomString("CARRIER_");
        String carrierReferenceNumber = TestSupport.genRandomString("CARRIER_REFERENCE_");

        Booking booking0 = new Booking();
        booking0.setBookingId(TestSupport.genRandomString("BOOKING_"));
        booking0.setCarrierId(carrierId);
        booking0.setCarrierReferenceNumber(carrierReferenceNumber);

        BookingDao bookingDao = Mockito.mock(BookingDao.class);
        Mockito.when(
            bookingDao.findByCarrierIdAndCarrierReferenceNumber(
                Mockito.eq(carrierId), Mockito.eq(carrierReferenceNumber)))
            .thenReturn(CollectionSupport.list());

        BookingRequestContract input = Mockito.mock(BookingRequestContract.class);
        Mockito.when(input.getBookingStateValue()).thenReturn(BookingState.CONFIRM);
        Mockito.when(input.getCarrierId()).thenReturn(carrierId);
        Mockito.when(input.getCarrierReferenceNumber()).thenReturn(carrierReferenceNumber);

        BookingLocator locator = new BookingLocator(bookingDao);

        Booking booking1 = locator.getBooking(carrierId, null, input);

        Assert.assertNull(booking1);

        Mockito.verify(input).getBookingId();
        Mockito.verify(input).getBookingStateValue();
        Mockito.verify(input).getCarrierReferenceNumber();
        Mockito.verify(bookingDao)
            .findByCarrierIdAndCarrierReferenceNumber(
                Mockito.eq(carrierId), Mockito.eq(carrierReferenceNumber));
        Mockito.verifyNoMoreInteractions(bookingDao, input);
    }

    @Test
    public void testFindByBookierIdAndShipmentId() throws Exception {

        String bookerId = TestSupport.genRandomString("SHIPPER_");
        String shipmentId = TestSupport.genRandomString("SHIPMENT_");

        BookingRequestContract input = Mockito.mock(BookingRequestContract.class);
        Mockito.when(input.getShipmentId()).thenReturn(shipmentId);

        Booking booking0 = new Booking();
        booking0.setBookingId(TestSupport.genRandomString("BOOKING_"));
        booking0.setBookerId(bookerId);
        booking0.setShipmentId(shipmentId);

        BookingDao bookingDao = Mockito.mock(BookingDao.class);
        Mockito.when(
            bookingDao.findBySubmitterIdAndShipmentId(Mockito.eq(bookerId), Mockito.eq(shipmentId)))
            .thenReturn(CollectionSupport.list(booking0));

        BookingLocator locator = new BookingLocator(bookingDao);

        Booking booking1 = locator.findByBookerIdAndShipmentId(bookerId, shipmentId, input);

        Assert.assertEquals(booking1, booking0);
    }

    @Test
    public void testFindByBookerIdAndShipmentIdNotFound() throws Exception {

        String bookerId = TestSupport.genRandomString("SHIPPER_");
        String shipmentId = TestSupport.genRandomString("SHIPMENT_");

        BookingDao bookingDao = Mockito.mock(BookingDao.class);
        Mockito.when(
            bookingDao.findByCarrierIdAndCarrierReferenceNumber(
                Mockito.eq(bookerId), Mockito.eq(shipmentId)))
            .thenReturn(new ArrayList<Booking>());

        BookingRequestContract input = Mockito.mock(BookingRequestContract.class);
        Mockito.when(input.getShipmentId()).thenReturn(shipmentId);

        BookingLocator locator = new BookingLocator(bookingDao);

        Booking booking = locator.findByBookerIdAndShipmentId(bookerId, shipmentId, input);

        Assert.assertNull(booking);
    }

    @Test(
        expectedExceptions = IllegalStateException.class,
        expectedExceptionsMessageRegExp =
            "Shipment ID .* provided for booking is invalid. It must be unique among all active bookings."
    )
    public void testFindByBookerIdAndShipmentIdMultipleActive() throws Exception {

        String submitterId = TestSupport.genRandomString("SHIPPER_");
        String shipmentId = TestSupport.genRandomString("SHIPMENT_");

        BookingRequestContract input = Mockito.mock(BookingRequestContract.class);
        Mockito.when(input.getShipmentId()).thenReturn(shipmentId);

        Booking booking0 = Mockito.mock(Booking.class);
        Mockito.when(booking0.getState()).thenReturn(BookingState.CONFIRM);
        Mockito.when(booking0.getBookingId()).thenReturn(TestSupport.genRandomString("BOOKING_"));
        Mockito.when(booking0.getBookerId()).thenReturn(submitterId);
        Mockito.when(booking0.getShipmentId()).thenReturn(shipmentId);

        Booking booking1 = Mockito.mock(Booking.class);
        Mockito.when(booking1.getState()).thenReturn(BookingState.CONFIRM);
        Mockito.when(booking1.getBookingId()).thenReturn(TestSupport.genRandomString("BOOKING_"));
        Mockito.when(booking1.getBookerId()).thenReturn(submitterId);
        Mockito.when(booking1.getShipmentId()).thenReturn(shipmentId);

        BookingDao bookingDao = Mockito.mock(BookingDao.class);
        Mockito.when(
            bookingDao.findBySubmitterIdAndShipmentId(
                Mockito.eq(submitterId), Mockito.eq(shipmentId)))
            .thenReturn(CollectionSupport.list(booking0, booking1));

        BookingLocator locator = new BookingLocator(bookingDao);

        locator.findByBookerIdAndShipmentId(submitterId, shipmentId, input);
    }

    @Test
    public void testFindByBookerIdAndShipmentIdMultipleOneActive() throws Exception {

        String submitterId = TestSupport.genRandomString("SHIPPER_");
        String shipmentId = TestSupport.genRandomString("SHIPMENT_");

        BookingRequestContract input = Mockito.mock(BookingRequestContract.class);
        Mockito.when(input.getShipmentId()).thenReturn(shipmentId);

        Booking booking0 = Mockito.mock(Booking.class);
        Mockito.when(booking0.getState()).thenReturn(BookingState.CANCEL);
        Mockito.when(booking0.getBookingId()).thenReturn(TestSupport.genRandomString("BOOKING_"));
        Mockito.when(booking0.getBookerId()).thenReturn(submitterId);
        Mockito.when(booking0.getShipmentId()).thenReturn(shipmentId);

        Booking booking1 = Mockito.mock(Booking.class);
        Mockito.when(booking1.getState()).thenReturn(BookingState.CONFIRM);
        Mockito.when(booking1.getBookingId()).thenReturn(TestSupport.genRandomString("BOOKING_"));
        Mockito.when(booking1.getBookerId()).thenReturn(submitterId);
        Mockito.when(booking1.getShipmentId()).thenReturn(shipmentId);

        BookingDao bookingDao = Mockito.mock(BookingDao.class);
        Mockito.when(
            bookingDao.findBySubmitterIdAndShipmentId(
                Mockito.eq(submitterId), Mockito.eq(shipmentId)))
            .thenReturn(CollectionSupport.list(booking0, booking1));

        BookingLocator locator = new BookingLocator(bookingDao);

        Booking active = locator.findByBookerIdAndShipmentId(submitterId, shipmentId, input);

        Assert.assertNotNull(active);
        Assert.assertEquals(active, booking1);
    }

    @Test
    public void testFindByCarrierIdAndCarrierReferenceNumber() throws Exception {

        String carrierId = TestSupport.genRandomString("CARRIER_");
        String carrierReferenceNumber = TestSupport.genRandomString("CARRIER_REFERENCE_");

        BookingRequestContract input = Mockito.mock(BookingRequestContract.class);
        Mockito.when(input.getCarrierReferenceNumber()).thenReturn(carrierReferenceNumber);

        Booking booking = new Booking();
        booking.setBookingId(TestSupport.genRandomString("BOOKING_"));
        booking.setCarrierId(carrierId);
        booking.setCarrierReferenceNumber(carrierReferenceNumber);

        BookingDao bookingDao = Mockito.mock(BookingDao.class);
        Mockito.when(
            bookingDao.findByCarrierIdAndCarrierReferenceNumber(
                Mockito.eq(carrierId), Mockito.eq(carrierReferenceNumber)))
            .thenReturn(CollectionSupport.list(booking));

        BookingLocator locator = new BookingLocator(bookingDao);

        Booking booking1 =
            locator.findByCarrierIdAndCarrierReferenceNumber(carrierId, carrierReferenceNumber, input);

        Assert.assertEquals(booking1, booking);
    }

    @Test
    public void testFindByCarrierIdAndCarrierReferenceNumberNotFound() throws Exception {

        String carrierId = TestSupport.genRandomString("CARRIER_");
        String carrierReferenceNumber = TestSupport.genRandomString("CARRIER_REFERENCE_");

        BookingRequestContract input = Mockito.mock(BookingRequestContract.class);
        Mockito.when(input.getCarrierReferenceNumber()).thenReturn(carrierReferenceNumber);

        BookingDao bookingDao = Mockito.mock(BookingDao.class);
        Mockito.when(
            bookingDao.findByCarrierIdAndCarrierReferenceNumber(
                Mockito.eq(carrierId), Mockito.eq(carrierReferenceNumber)))
            .thenReturn(new ArrayList<Booking>());

        BookingLocator locator = new BookingLocator(bookingDao);

        Booking booking =
            locator.findByCarrierIdAndCarrierReferenceNumber(carrierId, carrierReferenceNumber, input);

        Assert.assertNull(booking);
    }

    @Test(
        expectedExceptions = IllegalStateException.class,
        expectedExceptionsMessageRegExp =
            "Carrier ID .* and Carrier Booking Number .* combination is invalid. It resolves to more than one active booking."
    )
    public void testFindByCarrierIdAndCarrierReferenceNumberMultiple() throws Exception {

        String carrierId = TestSupport.genRandomString("CARRIER_");
        String carrierReferenceNumber = TestSupport.genRandomString("CARRIER_REFERENCE_");

        BookingRequestContract input = Mockito.mock(BookingRequestContract.class);
        Mockito.when(input.getCarrierReferenceNumber()).thenReturn(carrierReferenceNumber);

        Booking booking0 = new Booking();
        booking0.setBookingId(TestSupport.genRandomString("BOOKING_"));
        booking0.setCarrierId(carrierId);
        booking0.setCarrierReferenceNumber(carrierReferenceNumber);

        Booking booking1 = new Booking();
        booking1.setBookingId(TestSupport.genRandomString("BOOKING_"));
        booking1.setCarrierId(carrierId);
        booking1.setCarrierReferenceNumber(carrierReferenceNumber);

        BookingDao bookingDao = Mockito.mock(BookingDao.class);
        Mockito.when(
            bookingDao.findByCarrierIdAndCarrierReferenceNumber(
                Mockito.eq(carrierId), Mockito.eq(carrierReferenceNumber)))
            .thenReturn(CollectionSupport.list(booking0, booking1));

        BookingLocator locator = new BookingLocator(bookingDao);

        locator.findByCarrierIdAndCarrierReferenceNumber(carrierId, carrierReferenceNumber, input);
    }
}

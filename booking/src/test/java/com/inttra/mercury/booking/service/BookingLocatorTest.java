package com.inttra.mercury.booking.service;

import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.dao.BookingDetailDao;
import com.inttra.mercury.booking.exceptions.BookingNotFoundException;
import com.inttra.mercury.booking.exceptions.ResolutionException;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.INTTRACommon.Types.BookingRequestStateType;
import com.inttra.mercury.util.CollectionSupport;

import org.mockito.Mockito;
import org.testng.Assert;
import org.testng.annotations.Test;

public class BookingLocatorTest {

    @Test
    public void testGetBookingWithInttraReference() throws Exception {

        String inttraReference = TestSupport.genRandomString("INTTRARef_");

        BookingRequestContract input = Mockito.mock(BookingRequestContract.class);
        Mockito.when(input.getInttraReference()).thenReturn(inttraReference);
        Mockito.when(input.getBookingStateValue()).thenReturn(BookingState.REQUEST);

        BookingDetail detail = Mockito.mock(BookingDetail.class);
        
        BookingDetailDao bookingDetailDao = Mockito.mock(BookingDetailDao.class);
        Mockito.when(bookingDetailDao.findByInttraReferenceNumber(Mockito.eq(inttraReference))).thenReturn(CollectionSupport.list(detail));

        BookingLocator locator = new BookingLocator(bookingDetailDao);

        Booking booking = locator.getBooking(null, null, input);

        Assert.assertNotNull(booking);

        Mockito.verify(input).getInttraReference();
        Mockito.verify(input).getOriginalInttraReference();
        Mockito.verify(bookingDetailDao).findByInttraReferenceNumber(Mockito.eq(inttraReference));
        Mockito.verifyNoMoreInteractions(bookingDetailDao, input);
    }

    @Test
    public void testGetBookingWithOriginalInttraReference() throws Exception {

    	String originalInttraReference = TestSupport.genRandomString("INTTRARef_");

    	ConfirmPendingMessage input = Mockito.mock(ConfirmPendingMessage.class);
    	Mockito.when(input.getOriginalInttraReference()).thenReturn(originalInttraReference);
    	Mockito.when(input.getBookingStateValue()).thenReturn(BookingState.CONFIRM);

    	BookingDetail detail = Mockito.mock(BookingDetail.class);

    	BookingDetailDao bookingDetailDao = Mockito.mock(BookingDetailDao.class);
    	Mockito.when(bookingDetailDao.findByInttraReferenceNumber(Mockito.eq(originalInttraReference))).thenReturn(CollectionSupport.list(detail));

    	BookingLocator locator = new BookingLocator(bookingDetailDao);

    	Booking booking = locator.getBooking(null, null, input);

    	Assert.assertNotNull(booking);

    	Mockito.verify(input).getInttraReference();
    	Mockito.verify(input).getOriginalInttraReference();
    	Mockito.verify(bookingDetailDao).findByInttraReferenceNumber(Mockito.eq(originalInttraReference));
    	Mockito.verifyNoMoreInteractions(bookingDetailDao, input);

    }
    
    @Test(
        expectedExceptions = BookingNotFoundException.class,
        expectedExceptionsMessageRegExp =
            "Booking with INTTRA Reference Number '.*' does not exist in INTTRA."
    )
    public void testGetBookingWithInttraReferenceNotFound() throws Exception {

        String inttraReference = TestSupport.genRandomString("INTTRARef_");

        BookingDetailDao bookingDetailDao = Mockito.mock(BookingDetailDao.class);
        Mockito.when(bookingDetailDao.findByInttraReferenceNumber(Mockito.eq(inttraReference))).thenReturn(CollectionSupport.list());

        BookingRequestContract input = Mockito.mock(BookingRequestContract.class);
        Mockito.when(input.getInttraReference()).thenReturn(inttraReference);
        Mockito.when(input.getBookingStateValue()).thenReturn(BookingState.REQUEST);

        BookingLocator locator = new BookingLocator(bookingDetailDao);

        locator.getBooking(null, null, input);
        
    }

    @Test(
            expectedExceptions = BookingNotFoundException.class,
            expectedExceptionsMessageRegExp =
                "Booking with INTTRA Reference Number '.*' does not exist in INTTRA."
        )
        public void testGetBookingWithOriginalInttraReferenceNotFound() throws Exception {

            String originalInttraReference = TestSupport.genRandomString("INTTRARef_");

            BookingDetailDao bookingDetailDao = Mockito.mock(BookingDetailDao.class);
            Mockito.when(bookingDetailDao.findByInttraReferenceNumber(Mockito.eq(originalInttraReference))).thenReturn(CollectionSupport.list());

            ConfirmPendingMessage input = Mockito.mock(ConfirmPendingMessage.class);
            Mockito.when(input.getOriginalInttraReference()).thenReturn(originalInttraReference);
            Mockito.when(input.getBookingStateValue()).thenReturn(BookingState.CONFIRM);

            BookingLocator locator = new BookingLocator(bookingDetailDao);

            locator.getBooking(null, null, input);
            
        }

    @Test
    public void testGetBookingWithCarrierIdAndCarrierReferenceNumber() throws Exception {
    	
        String carrierId = TestSupport.genRandomString("CARRIER_");

        String carrierReferenceNumber = TestSupport.genRandomString("CARRIER_REFERENCE_");

        ConfirmPendingMessage input = Mockito.mock(ConfirmPendingMessage.class);
        Mockito.when(input.getCarrierReferenceNumber()).thenReturn(carrierReferenceNumber);
        Mockito.when(input.getCarrierId()).thenReturn(carrierId);
        Mockito.when(input.getBookingStateValue()).thenReturn(BookingState.CONFIRM);

        BookingDetail detail = Mockito.mock(BookingDetail.class);
        Mockito.when(detail.getBookingId()).thenReturn(TestSupport.genRandomString("BOOKING_"));
        
        BookingDetailDao bookingDetailDao = Mockito.mock(BookingDetailDao.class);
        Mockito.when(bookingDetailDao.findByCarrierIdAndCarrierReferenceNumber(
                Mockito.eq(carrierId), Mockito.eq(carrierReferenceNumber))).thenReturn(CollectionSupport.list(detail));

        BookingLocator locator = new BookingLocator(bookingDetailDao);

        Booking booking = locator.getBooking(carrierId, null, input);

        Assert.assertNotNull(booking);

        Mockito.verify(input).getInttraReference();
        Mockito.verify(input).getOriginalInttraReference();
        Mockito.verify(input).getBookingStateValue();
        Mockito.verify(input).getCarrierReferenceNumber();
        Mockito.verify(input).getOriginalCarrierReferenceNumber();
        Mockito.verify(bookingDetailDao)
            .findByCarrierIdAndCarrierReferenceNumber(
                Mockito.eq(carrierId), Mockito.eq(carrierReferenceNumber));
        Mockito.verifyNoMoreInteractions(bookingDetailDao, input);

    }
    
    @Test
    public void testGetBookingWithOriginalCarrierIdAndCarrierReferenceNumber() throws Exception {
    	
        String carrierId = TestSupport.genRandomString("CARRIER_");

        String originalCarrierReferenceNumber = TestSupport.genRandomString("CARRIER_REFERENCE_");

        ConfirmPendingMessage input = Mockito.mock(ConfirmPendingMessage.class);
        Mockito.when(input.getOriginalCarrierReferenceNumber()).thenReturn(originalCarrierReferenceNumber);
        Mockito.when(input.getCarrierId()).thenReturn(carrierId);
        Mockito.when(input.getBookingStateValue()).thenReturn(BookingState.CONFIRM);

        BookingDetail detail = Mockito.mock(BookingDetail.class);
        Mockito.when(detail.getBookingId()).thenReturn(TestSupport.genRandomString("BOOKING_"));
        
        BookingDetailDao bookingDetailDao = Mockito.mock(BookingDetailDao.class);
        Mockito.when(bookingDetailDao.findByCarrierIdAndCarrierReferenceNumber(
                Mockito.eq(carrierId), Mockito.eq(originalCarrierReferenceNumber))).thenReturn(CollectionSupport.list(detail));

        BookingLocator locator = new BookingLocator(bookingDetailDao);

        Booking booking = locator.getBooking(carrierId, null, input);

        Assert.assertNotNull(booking);

        Mockito.verify(input).getInttraReference();
        Mockito.verify(input).getOriginalInttraReference();
        Mockito.verify(input).getBookingStateValue();
        Mockito.verify(input).getCarrierReferenceNumber();
        Mockito.verify(input).getOriginalCarrierReferenceNumber();
        Mockito.verify(bookingDetailDao)
            .findByCarrierIdAndCarrierReferenceNumber(
                Mockito.eq(carrierId), Mockito.eq(originalCarrierReferenceNumber));
        Mockito.verifyNoMoreInteractions(bookingDetailDao, input);

    }

    @Test
    public void testGetBookingWithCarrierIdAndCarrierReferenceNumberNotFound() throws Exception {

        String bookerId = TestSupport.genRandomString("SHIPPER_");

        String carrierId = TestSupport.genRandomString("CARRIER_");

        String carrierReferenceNumber = TestSupport.genRandomString("CARRIER_REFERENCE_");

        BookingDetailDao bookingDetailDao = Mockito.mock(BookingDetailDao.class);
        Mockito.when(
            bookingDetailDao.findByCarrierIdAndCarrierReferenceNumber(
                Mockito.eq(carrierId), Mockito.eq(carrierReferenceNumber)))
            .thenReturn(CollectionSupport.list());

        BookingRequestContract confirmContract = Mockito.mock(BookingRequestContract.class);
        Mockito.when(confirmContract.getBookingStateValue()).thenReturn(BookingState.CONFIRM);
        Mockito.when(confirmContract.getCarrierId()).thenReturn(carrierId);
        Mockito.when(confirmContract.getCarrierReferenceNumber()).thenReturn(carrierReferenceNumber);

        BookingLocator locator = new BookingLocator(bookingDetailDao);

        Booking booking = locator.getBooking(carrierId, bookerId, confirmContract);

        Assert.assertNull(booking);

        Mockito.verify(confirmContract).getInttraReference();
        Mockito.verify(confirmContract).getOriginalInttraReference();
        Mockito.verify(confirmContract).getBookingStateValue();
        Mockito.verify(confirmContract).getCarrierReferenceNumber();
        Mockito.verify(confirmContract).getOriginalCarrierReferenceNumber();
        Mockito.verify(bookingDetailDao)
            .findByCarrierIdAndCarrierReferenceNumber(
                Mockito.eq(carrierId), Mockito.eq(carrierReferenceNumber));
        Mockito.verifyNoMoreInteractions(bookingDetailDao, confirmContract);
    }

    @Test
    public void testGetBookingWithBookerIdAndShipmentId() throws Exception {

        String carrierId = TestSupport.genRandomString("CARRIER_");

        String bookerId = TestSupport.genRandomString("SHIPPER_");
        
        String shipmentId = TestSupport.genRandomString("SHIPMENT_");

        String bookingId = TestSupport.genRandomString("BOOKING_");
        
        BookingDetail detail0 = Mockito.mock(BookingDetail.class,Mockito.RETURNS_DEEP_STUBS);

        Mockito.when(detail0.getBookingId()).thenReturn(bookingId);
        Mockito.when(detail0.getBookerId()).thenReturn(bookerId);
        Mockito.when(detail0.getShipmentId()).thenReturn(shipmentId);
        Mockito.when(detail0.getState()).thenReturn(BookingState.REQUEST);

        
        BookingRequestContract requestContract = Mockito.mock(BookingRequestContract.class);
        Mockito.when(requestContract.getShipmentId()).thenReturn(shipmentId);
        Mockito.when(requestContract.getBookerId()).thenReturn(bookerId);
        Mockito.when(requestContract.getBookingStateValue()).thenReturn(BookingState.AMEND);
        Mockito.when(requestContract.getBookingState()).thenReturn(BookingRequestStateType.BookingAmendment);



        BookingDetailDao bookingDetailDao = Mockito.mock(BookingDetailDao.class,Mockito.RETURNS_DEEP_STUBS);
        Mockito.when(
            bookingDetailDao.findBySubmitterIdAndShipmentId(
                Mockito.eq(bookerId), Mockito.eq(shipmentId)))
            .thenReturn(CollectionSupport.list(detail0));

        BookingLocator locator = new BookingLocator(bookingDetailDao);

        Booking booking = locator.getBooking(carrierId, bookerId, requestContract);

        Assert.assertNotNull(booking);
        
        Mockito.verify(bookingDetailDao)
            .findBySubmitterIdAndShipmentId(
                Mockito.eq(bookerId), Mockito.eq(shipmentId));
        Mockito.verify(detail0).getBookingId();
        Mockito.verify(detail0).getState();
        Mockito.verifyNoMoreInteractions(bookingDetailDao);

    }

    @Test
    public void testGetBookingWithBookerIdAndShipmentIdNotFound() throws Exception {

        String carrierId = TestSupport.genRandomString("CARRIER_");

        String bookerId = TestSupport.genRandomString("SHIPPER_");
        
        String shipmentId = TestSupport.genRandomString("SHIPMENT_");

        BookingDetailDao bookingDetailDao = Mockito.mock(BookingDetailDao.class);
        Mockito.when(
            bookingDetailDao.findBySubmitterIdAndShipmentId(
                Mockito.eq(bookerId), Mockito.eq(shipmentId)))
            .thenReturn(CollectionSupport.list());

        BookingRequestContract requestContract = Mockito.mock(BookingRequestContract.class);
        Mockito.when(requestContract.getShipmentId()).thenReturn(shipmentId);
        Mockito.when(requestContract.getBookerId()).thenReturn(bookerId);
        Mockito.when(requestContract.getBookingStateValue()).thenReturn(BookingState.REQUEST);

        BookingLocator locator = new BookingLocator(bookingDetailDao);

        Booking booking = locator.getBooking(carrierId, bookerId, requestContract);

        Assert.assertNull(booking);

        Mockito.verify(bookingDetailDao)
            .findBySubmitterIdAndShipmentId(
                Mockito.eq(bookerId), Mockito.eq(shipmentId));
        Mockito.verifyNoMoreInteractions(bookingDetailDao);
    }

    @Test(
        expectedExceptions = ResolutionException.class,
        expectedExceptionsMessageRegExp =
            "Shipment ID .* provided for booking is invalid. It must be unique among all active bookings."
    )
    public void testGetBookingWithBookerIdAndShipmentIdMultipleActive() throws Exception {

        String carrierId = TestSupport.genRandomString("CARRIER_");

        String bookerId = TestSupport.genRandomString("SHIPPER_");
        
        String shipmentId = TestSupport.genRandomString("SHIPMENT_");

        String bookingId0 = TestSupport.genRandomString("BOOKING_");
    	
        String bookingId1 = TestSupport.genRandomString("BOOKING_");

        BookingDetail detail0 = Mockito.mock(BookingDetail.class);
        Mockito.when(detail0.getBookingId()).thenReturn(bookingId0);
        Mockito.when(detail0.getBookerId()).thenReturn(bookerId);
        Mockito.when(detail0.getShipmentId()).thenReturn(shipmentId);
        Mockito.when(detail0.getState()).thenReturn(BookingState.REQUEST);

        BookingDetail detail1 = Mockito.mock(BookingDetail.class);
        Mockito.when(detail1.getBookingId()).thenReturn(bookingId1);
        Mockito.when(detail1.getBookerId()).thenReturn(bookerId);
        Mockito.when(detail1.getShipmentId()).thenReturn(shipmentId);
        Mockito.when(detail1.getState()).thenReturn(BookingState.REQUEST);

        BookingDetailDao bookingDetailDao = Mockito.mock(BookingDetailDao.class);
        Mockito.when(
            bookingDetailDao.findBySubmitterIdAndShipmentId(
                Mockito.eq(bookerId), Mockito.eq(shipmentId)))
            .thenReturn(CollectionSupport.list(detail0, detail1));
        
        BookingRequestContract requestContract = Mockito.mock(BookingRequestContract.class);
        Mockito.when(requestContract.getShipmentId()).thenReturn(shipmentId);
        Mockito.when(requestContract.getBookerId()).thenReturn(bookerId);
        Mockito.when(requestContract.getBookingStateValue()).thenReturn(BookingState.AMEND);

        BookingLocator locator = new BookingLocator(bookingDetailDao);

        locator.getBooking(carrierId, bookerId, requestContract);
        
    }

    @Test
    public void testGetBookingWithBookerIdAndShipmentIdMultipleOneActive() throws Exception {

        String carrierId = TestSupport.genRandomString("CARRIER_");

        String bookerId = TestSupport.genRandomString("SHIPPER_");
        
        String shipmentId = TestSupport.genRandomString("SHIPMENT_");

        String bookingId0 = TestSupport.genRandomString("BOOKING_");
    	
        String bookingId1 = TestSupport.genRandomString("BOOKING_");

        BookingDetail detail0 = Mockito.mock(BookingDetail.class);
        Mockito.when(detail0.getBookingId()).thenReturn(bookingId0);
        Mockito.when(detail0.getBookerId()).thenReturn(bookerId);
        Mockito.when(detail0.getShipmentId()).thenReturn(shipmentId);
        Mockito.when(detail0.getState()).thenReturn(BookingState.REQUEST);

        BookingDetail detail1 = Mockito.mock(BookingDetail.class);
        Mockito.when(detail1.getBookingId()).thenReturn(bookingId0);
        Mockito.when(detail1.getBookerId()).thenReturn(bookerId);
        Mockito.when(detail1.getShipmentId()).thenReturn(shipmentId);
        Mockito.when(detail1.getState()).thenReturn(BookingState.CANCEL);
        
        BookingDetail detail2 = Mockito.mock(BookingDetail.class);
        Mockito.when(detail2.getBookingId()).thenReturn(bookingId1);
        Mockito.when(detail2.getBookerId()).thenReturn(bookerId);
        Mockito.when(detail2.getShipmentId()).thenReturn(shipmentId);
        Mockito.when(detail2.getState()).thenReturn(BookingState.REQUEST);        

        BookingDetailDao bookingDetailDao = Mockito.mock(BookingDetailDao.class);
        Mockito.when(
            bookingDetailDao.findBySubmitterIdAndShipmentId(
                Mockito.eq(bookerId), Mockito.eq(shipmentId)))
            .thenReturn(CollectionSupport.list(detail0, detail1, detail2));
        
        BookingRequestContract requestContract = Mockito.mock(BookingRequestContract.class);
        Mockito.when(requestContract.getShipmentId()).thenReturn(shipmentId);
        Mockito.when(requestContract.getBookerId()).thenReturn(bookerId);
        Mockito.when(requestContract.getBookingStateValue()).thenReturn(BookingState.AMEND);

        BookingLocator locator = new BookingLocator(bookingDetailDao);

        Booking active = locator.getBooking(carrierId, bookerId, requestContract);

        Assert.assertNotNull(active);
        Assert.assertEquals(active.getBookingId(), bookingId1);
        
        Mockito.verify(bookingDetailDao)
            .findBySubmitterIdAndShipmentId(
                Mockito.eq(bookerId), Mockito.eq(shipmentId));
        Mockito.verifyNoMoreInteractions(bookingDetailDao);

    }

    @Test(expectedExceptions = ResolutionException.class)
    public void testFindByCarrierIdAndCarrierReferenceNumberMultiple() throws Exception {

        String carrierId = TestSupport.genRandomString("CARRIER_");

        String bookerId = TestSupport.genRandomString("SHIPPER_");
        
        String shipmentId = TestSupport.genRandomString("SHIPMENT_");
        
        String carrierReferenceNumber = TestSupport.genRandomString("CARRIER_REFERENCE_");

        String bookingId0 = TestSupport.genRandomString("BOOKING_");
    	
        String bookingId1 = TestSupport.genRandomString("BOOKING_");

        BookingDetail detail0 = Mockito.mock(BookingDetail.class);
        Mockito.when(detail0.getBookingId()).thenReturn(bookingId0);
        Mockito.when(detail0.getBookerId()).thenReturn(bookerId);
        Mockito.when(detail0.getShipmentId()).thenReturn(shipmentId);
        Mockito.when(detail0.getState()).thenReturn(BookingState.REQUEST);

        BookingDetail detail1 = Mockito.mock(BookingDetail.class);
        Mockito.when(detail1.getBookingId()).thenReturn(bookingId1);
        Mockito.when(detail1.getBookerId()).thenReturn(bookerId);
        Mockito.when(detail1.getShipmentId()).thenReturn(shipmentId);
        Mockito.when(detail1.getState()).thenReturn(BookingState.REQUEST);

        BookingDetailDao bookingDetailDao = Mockito.mock(BookingDetailDao.class);
        Mockito.when(
            bookingDetailDao.findByCarrierIdAndCarrierReferenceNumber(
                Mockito.eq(carrierId), Mockito.eq(carrierReferenceNumber)))
            .thenReturn(CollectionSupport.list(detail0, detail1));
        
        ConfirmPendingMessage confirmPendingMessage = Mockito.mock(ConfirmPendingMessage.class);
        Mockito.when(confirmPendingMessage.getCarrierId()).thenReturn(carrierId);
        Mockito.when(confirmPendingMessage.getCarrierReferenceNumber()).thenReturn(carrierReferenceNumber);
        Mockito.when(confirmPendingMessage.getBookingStateValue()).thenReturn(BookingState.CONFIRM);

        BookingLocator locator = new BookingLocator(bookingDetailDao);

        locator.getBooking(carrierId, bookerId, confirmPendingMessage);
    }

}

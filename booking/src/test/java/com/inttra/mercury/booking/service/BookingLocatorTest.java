package com.inttra.mercury.booking.service;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.dao.BookingDetailDao;
import com.inttra.mercury.booking.dynamodb.Audit;
import com.inttra.mercury.booking.exceptions.BookingNotFoundException;
import com.inttra.mercury.booking.exceptions.ResolutionException;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.util.CollectionSupport;

import org.mockito.Mockito;
import org.testng.Assert;
import org.testng.annotations.Test;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.eq;

public class BookingLocatorTest {

    @Test
    public void testGetBookingWithInttraReference() throws Exception {

        String inttraReference = TestSupport.genRandomString("INTTRARef_");

        BookingRequestContract input = mock(BookingRequestContract.class);
        when(input.getInttraReference()).thenReturn(inttraReference);
        when(input.getBookingStateValue()).thenReturn(BookingState.REQUEST);

        BookingDetail detail = mock(BookingDetail.class);
        
        BookingDetailDao bookingDetailDao = mock(BookingDetailDao.class);
        when(bookingDetailDao.findByInttraReferenceNumber(eq(inttraReference))).thenReturn(CollectionSupport.list(detail));

        BookingLocator locator = new BookingLocator(bookingDetailDao);

        Booking booking = locator.getBooking(null, null, input);

        Assert.assertNotNull(booking);

        verify(input).getInttraReference();
        verify(bookingDetailDao).findByInttraReferenceNumber(eq(inttraReference));
        verifyNoMoreInteractions(bookingDetailDao, input);
    }

    @Test(
        expectedExceptions = BookingNotFoundException.class,
        expectedExceptionsMessageRegExp =
            "Booking with INTTRA Reference Number '.*' does not exist in INTTRA."
    )
    public void testGetBookingWithInttraReferenceNotFound() throws Exception {

        String inttraReference = TestSupport.genRandomString("INTTRARef_");

        BookingDetailDao bookingDetailDao = mock(BookingDetailDao.class);
        when(bookingDetailDao.findByInttraReferenceNumber(eq(inttraReference))).thenReturn(CollectionSupport.list());

        BookingRequestContract input = mock(BookingRequestContract.class);
        when(input.getInttraReference()).thenReturn(inttraReference);
        when(input.getBookingStateValue()).thenReturn(BookingState.REQUEST);

        BookingLocator locator = new BookingLocator(bookingDetailDao);

        locator.getBooking(null, null, input);
        
    }

    @Test
    public void testGetBookingWithCarrierIdAndCarrierReferenceNumber() throws Exception {
    	
        String carrierId = TestSupport.genRandomString("CARRIER_");

        String carrierReferenceNumber = TestSupport.genRandomString("CARRIER_REFERENCE_");

        ConfirmPendingMessage input = mock(ConfirmPendingMessage.class);
        when(input.getCarrierReferenceNumber()).thenReturn(carrierReferenceNumber);
        when(input.getCarrierId()).thenReturn(carrierId);
        when(input.getBookingStateValue()).thenReturn(BookingState.CONFIRM);
        when(input.isSplit()).thenReturn(false);

        BookingDetail detail = mock(BookingDetail.class);
        when(detail.getBookingId()).thenReturn(TestSupport.genRandomString("BOOKING_"));
        when(detail.getCarrierReferenceNumber()).thenReturn(carrierReferenceNumber);
        
        BookingDetailDao bookingDetailDao = mock(BookingDetailDao.class);
        when(bookingDetailDao.findByCarrierIdAndCarrierReferenceNumber(
                eq(carrierId), eq(carrierReferenceNumber))).thenReturn(CollectionSupport.list(detail));

        BookingLocator locator = new BookingLocator(bookingDetailDao);

        Booking booking = locator.getBooking(carrierId, null, input);

        Assert.assertNotNull(booking);

        verify(input).getInttraReference();
        verify(input).getBookingStateValue();
        verify(input).getCarrierReferenceNumber();
        verify(input).calcCarrierSourceBookingNumber();
        verify(input).isSplit();
        verify(bookingDetailDao)
            .findByCarrierIdAndCarrierReferenceNumber(
                eq(carrierId), eq(carrierReferenceNumber));
        verifyNoMoreInteractions(bookingDetailDao, input);

    }
    
    @Test
    public void testGetBookingWithOriginalCarrierIdAndCarrierReferenceNumber() throws Exception {
    	
        String carrierId = TestSupport.genRandomString("CARRIER_");

        String carrierReferenceNumber = TestSupport.genRandomString("CARRIER_REFERENCE_");

        String originalCarrierReferenceNumber = TestSupport.genRandomString("CARRIER_REFERENCE_");

        ConfirmPendingMessage input = mock(ConfirmPendingMessage.class);
        when(input.getCarrierReferenceNumber()).thenReturn(carrierReferenceNumber);
        when(input.calcCarrierSourceBookingNumber()).thenReturn(originalCarrierReferenceNumber);
        when(input.isSplit()).thenReturn(true);
        when(input.getCarrierId()).thenReturn(carrierId);
        when(input.getBookingStateValue()).thenReturn(BookingState.CONFIRM);

        BookingDetail detail = mock(BookingDetail.class);
        when(detail.getBookingId()).thenReturn(TestSupport.genRandomString("BOOKING_"));
        when(detail.getCarrierReferenceNumber()).thenReturn(originalCarrierReferenceNumber);
        
        BookingDetailDao bookingDetailDao = mock(BookingDetailDao.class);
        when(bookingDetailDao.findByCarrierIdAndCarrierReferenceNumber(
                eq(carrierId), eq(originalCarrierReferenceNumber))).thenReturn(CollectionSupport.list(detail));

        BookingLocator locator = new BookingLocator(bookingDetailDao);

        Booking booking = locator.getBooking(carrierId, null, input);

        Assert.assertNotNull(booking);

        verify(input).getInttraReference();
        verify(input).getBookingStateValue();
        verify(input).getCarrierReferenceNumber();
        verify(input).calcCarrierSourceBookingNumber();
        verify(input).isSplit();
        verify(bookingDetailDao)
            .findByCarrierIdAndCarrierReferenceNumber(
                eq(carrierId), eq(originalCarrierReferenceNumber));
        verifyNoMoreInteractions(bookingDetailDao, input);

    }

    @Test
    public void testGetBookingWithCarrierIdAndCarrierReferenceNumberNotFound() throws Exception {

        String bookerId = TestSupport.genRandomString("SHIPPER_");

        String carrierId = TestSupport.genRandomString("CARRIER_");

        String carrierReferenceNumber = TestSupport.genRandomString("CARRIER_REFERENCE_");

        BookingDetailDao bookingDetailDao = mock(BookingDetailDao.class);
        when(
            bookingDetailDao.findByCarrierIdAndCarrierReferenceNumber(
                eq(carrierId), eq(carrierReferenceNumber)))
            .thenReturn(CollectionSupport.list());

        BookingRequestContract confirmContract = mock(BookingRequestContract.class);
        when(confirmContract.getBookingStateValue()).thenReturn(BookingState.CONFIRM);
        when(confirmContract.getCarrierId()).thenReturn(carrierId);
        when(confirmContract.getCarrierReferenceNumber()).thenReturn(carrierReferenceNumber);
        when(confirmContract.isSplit()).thenReturn(false);

        BookingLocator locator = new BookingLocator(bookingDetailDao);

        Booking booking = locator.getBooking(carrierId, bookerId, confirmContract);

        Assert.assertNull(booking);

        verify(confirmContract).getInttraReference();
        verify(confirmContract).getBookingStateValue();
        verify(confirmContract).getCarrierReferenceNumber();
        verify(confirmContract).calcCarrierSourceBookingNumber();
        verify(confirmContract).isSplit();
        verify(bookingDetailDao)
            .findByCarrierIdAndCarrierReferenceNumber(
                eq(carrierId), eq(carrierReferenceNumber));
        verifyNoMoreInteractions(bookingDetailDao, confirmContract);
    }

    @Test
    public void testGetBookingWithBookerIdAndShipmentId() throws Exception {

        String carrierId = TestSupport.genRandomString("CARRIER_");

        String bookerId = TestSupport.genRandomString("SHIPPER_");
        
        String shipmentId = TestSupport.genRandomString("SHIPMENT_");

        String bookingId = TestSupport.genRandomString("BOOKING_");
        
        BookingDetail detail0 = mock(BookingDetail.class, Mockito.RETURNS_DEEP_STUBS);

        when(detail0.getBookingId()).thenReturn(bookingId);
        when(detail0.getBookerId()).thenReturn(bookerId);
        when(detail0.getShipmentId()).thenReturn(shipmentId);
        when(detail0.getState()).thenReturn(BookingState.REQUEST);

        
        BookingRequestContract requestContract = mock(BookingRequestContract.class);
        when(requestContract.getShipmentId()).thenReturn(shipmentId);
        when(requestContract.getBookerId()).thenReturn(bookerId);
        when(requestContract.getBookingStateValue()).thenReturn(BookingState.AMEND);
        when(requestContract.getBookingState()).thenReturn(BookingState.AMEND);



        BookingDetailDao bookingDetailDao = mock(BookingDetailDao.class, Mockito.RETURNS_DEEP_STUBS);
        when(
            bookingDetailDao.findBySubmitterIdAndShipmentId(
                eq(bookerId), eq(shipmentId)))
            .thenReturn(CollectionSupport.list(detail0));

        BookingLocator locator = new BookingLocator(bookingDetailDao);

        Booking booking = locator.getBooking(carrierId, bookerId, requestContract);

        Assert.assertNotNull(booking);
        
        verify(bookingDetailDao)
            .findBySubmitterIdAndShipmentId(
                eq(bookerId), eq(shipmentId));
        verify(detail0).getBookingId();
        verify(detail0).getState();
        verifyNoMoreInteractions(bookingDetailDao);

    }

    @Test
    public void testGetBookingWithBookerIdAndShipmentIdNotFound() throws Exception {

        String carrierId = TestSupport.genRandomString("CARRIER_");

        String bookerId = TestSupport.genRandomString("SHIPPER_");
        
        String shipmentId = TestSupport.genRandomString("SHIPMENT_");

        BookingDetailDao bookingDetailDao = mock(BookingDetailDao.class);
        when(
            bookingDetailDao.findBySubmitterIdAndShipmentId(
                eq(bookerId), eq(shipmentId)))
            .thenReturn(CollectionSupport.list());

        BookingRequestContract requestContract = mock(BookingRequestContract.class);
        when(requestContract.getShipmentId()).thenReturn(shipmentId);
        when(requestContract.getBookerId()).thenReturn(bookerId);
        when(requestContract.getBookingStateValue()).thenReturn(BookingState.REQUEST);

        BookingLocator locator = new BookingLocator(bookingDetailDao);

        Booking booking = locator.getBooking(carrierId, bookerId, requestContract);

        Assert.assertNull(booking);

        verify(bookingDetailDao)
            .findBySubmitterIdAndShipmentId(
                eq(bookerId), eq(shipmentId));
        verifyNoMoreInteractions(bookingDetailDao);
    }

    @Test(
        expectedExceptions = ResolutionException.class,
        expectedExceptionsMessageRegExp =
            "Your .* cannot be processed because more than one booking exists for '.*'. A valid INTTRA Reference Number or a Carrier Booking Number must also be provided to identify the transaction that should be .*"
    )
    public void testGetBookingWithBookerIdAndShipmentIdMultipleActive() throws Exception {

        String carrierId = TestSupport.genRandomString("CARRIER_");

        String bookerId = TestSupport.genRandomString("SHIPPER_");
        
        String shipmentId = TestSupport.genRandomString("SHIPMENT_");

        String bookingId0 = TestSupport.genRandomString("BOOKING_");
    	
        String bookingId1 = TestSupport.genRandomString("BOOKING_");

        BookingDetail detail0 = mock(BookingDetail.class);
        when(detail0.getBookingId()).thenReturn(bookingId0);
        when(detail0.getBookerId()).thenReturn(bookerId);
        when(detail0.getShipmentId()).thenReturn(shipmentId);
        when(detail0.getState()).thenReturn(BookingState.REQUEST);

        BookingDetail detail1 = mock(BookingDetail.class);
        when(detail1.getBookingId()).thenReturn(bookingId1);
        when(detail1.getBookerId()).thenReturn(bookerId);
        when(detail1.getShipmentId()).thenReturn(shipmentId);
        when(detail1.getState()).thenReturn(BookingState.REQUEST);

        BookingDetailDao bookingDetailDao = mock(BookingDetailDao.class);
        when(
            bookingDetailDao.findBySubmitterIdAndShipmentId(
                eq(bookerId), eq(shipmentId)))
            .thenReturn(CollectionSupport.list(detail0, detail1));
        
        BookingRequestContract requestContract = mock(BookingRequestContract.class);
        when(requestContract.getShipmentId()).thenReturn(shipmentId);
        when(requestContract.getBookerId()).thenReturn(bookerId);
        when(requestContract.getBookingStateValue()).thenReturn(BookingState.AMEND);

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

        BookingDetail detail0 = mock(BookingDetail.class);
        when(detail0.getBookingId()).thenReturn(bookingId0);
        when(detail0.getBookerId()).thenReturn(bookerId);
        when(detail0.getShipmentId()).thenReturn(shipmentId);
        when(detail0.getState()).thenReturn(BookingState.REQUEST);

        BookingDetail detail1 = mock(BookingDetail.class);
        when(detail1.getBookingId()).thenReturn(bookingId0);
        when(detail1.getBookerId()).thenReturn(bookerId);
        when(detail1.getShipmentId()).thenReturn(shipmentId);
        when(detail1.getState()).thenReturn(BookingState.CANCEL);
        
        BookingDetail detail2 = mock(BookingDetail.class);
        when(detail2.getBookingId()).thenReturn(bookingId1);
        when(detail2.getBookerId()).thenReturn(bookerId);
        when(detail2.getShipmentId()).thenReturn(shipmentId);
        when(detail2.getState()).thenReturn(BookingState.REQUEST);        

        BookingDetailDao bookingDetailDao = mock(BookingDetailDao.class);
        when(
            bookingDetailDao.findBySubmitterIdAndShipmentId(
                eq(bookerId), eq(shipmentId)))
            .thenReturn(CollectionSupport.list(detail0, detail1, detail2));
        
        BookingRequestContract requestContract = mock(BookingRequestContract.class);
        when(requestContract.getShipmentId()).thenReturn(shipmentId);
        when(requestContract.getBookerId()).thenReturn(bookerId);
        when(requestContract.getBookingStateValue()).thenReturn(BookingState.AMEND);

        BookingLocator locator = new BookingLocator(bookingDetailDao);

        Booking active = locator.getBooking(carrierId, bookerId, requestContract);

        Assert.assertNotNull(active);
        Assert.assertEquals(active.getBookingId(), bookingId1);
        
        verify(bookingDetailDao)
            .findBySubmitterIdAndShipmentId(
                eq(bookerId), eq(shipmentId));
        verifyNoMoreInteractions(bookingDetailDao);

    }

    @Test
    public void testFindByCarrierIdAndCarrierReferenceNumberMultiple() throws Exception {

        String carrierId = TestSupport.genRandomString("CARRIER_");

        String bookerId = TestSupport.genRandomString("SHIPPER_");
        
        String shipmentId = TestSupport.genRandomString("SHIPMENT_");
        
        String carrierReferenceNumber = TestSupport.genRandomString("CARRIER_REFERENCE_");

        String bookingId0 = TestSupport.genRandomString("BOOKING_");
    	
        String bookingId1 = TestSupport.genRandomString("BOOKING_");

        String inttraReference1= TestSupport.genRandomString("IR_");
        String inttraReference2 = TestSupport.genRandomString("IR2_");

        InttraPrincipal user = mock(InttraPrincipal.class);
        Audit audit0 = new Audit(user);
        Audit audit1 = new Audit(user);

        BookingDetail detail0 = mock(BookingDetail.class);
        when(detail0.getBookingId()).thenReturn(bookingId0);
        when(detail0.getBookerId()).thenReturn(bookerId);
        when(detail0.getShipmentId()).thenReturn(shipmentId);
        when(detail0.getState()).thenReturn(BookingState.REQUEST);
        when(detail0.getCarrierReferenceNumber()).thenReturn(carrierReferenceNumber);
        when(detail0.getAudit()).thenReturn(audit0);
        when(detail0.getInttraReferenceNumber()).thenReturn(inttraReference1);

        BookingDetail detail1 = mock(BookingDetail.class);
        when(detail1.getBookingId()).thenReturn(bookingId1);
        when(detail1.getBookerId()).thenReturn(bookerId);
        when(detail1.getShipmentId()).thenReturn(shipmentId);
        when(detail1.getState()).thenReturn(BookingState.REQUEST);
        when(detail1.getCarrierReferenceNumber()).thenReturn(carrierReferenceNumber);
        when(detail1.getAudit()).thenReturn(audit1);
        when(detail1.getInttraReferenceNumber()).thenReturn(inttraReference2);

        BookingDetailDao bookingDetailDao = mock(BookingDetailDao.class);
        when(bookingDetailDao.findByCarrierIdAndCarrierReferenceNumber(eq(carrierId), eq(carrierReferenceNumber)))
            .thenReturn(CollectionSupport.list(detail0, detail1));
        
        ConfirmPendingMessage confirmPendingMessage = mock(ConfirmPendingMessage.class);
        when(confirmPendingMessage.getCarrierId()).thenReturn(carrierId);
        when(confirmPendingMessage.getCarrierReferenceNumber()).thenReturn(carrierReferenceNumber);
        when(confirmPendingMessage.getBookingStateValue()).thenReturn(BookingState.CONFIRM);

        BookingLocator locator = new BookingLocator(bookingDetailDao);

        Booking booking = locator.getBooking(carrierId, bookerId, confirmPendingMessage);

        // Should return latest booking
        Assert.assertEquals(booking.getBookingId(), bookingId1);
    }

    @Test(expectedExceptions = ResolutionException.class)
    public void testFindByShipmentIdMultipleAndNoCarRef() throws Exception {

        String carrierId = TestSupport.genRandomString("CARRIER_");

        String bookerId = TestSupport.genRandomString("SHIPPER_");

        String shipmentId = TestSupport.genRandomString("SHIPMENT_");

        String bookingId0 = TestSupport.genRandomString("BOOKING_");

        String bookingId1 = TestSupport.genRandomString("BOOKING_");

        BookingDetail detail0 = mock(BookingDetail.class);
        when(detail0.getBookingId()).thenReturn(bookingId0);
        when(detail0.getBookerId()).thenReturn(bookerId);
        when(detail0.getShipmentId()).thenReturn(shipmentId);
        when(detail0.getState()).thenReturn(BookingState.REQUEST);

        BookingDetail detail1 = mock(BookingDetail.class);
        when(detail1.getBookingId()).thenReturn(bookingId1);
        when(detail1.getBookerId()).thenReturn(bookerId);
        when(detail1.getShipmentId()).thenReturn(shipmentId);
        when(detail1.getState()).thenReturn(BookingState.REQUEST);

        BookingDetailDao bookingDetailDao = mock(BookingDetailDao.class);
        when(
                bookingDetailDao.findBySubmitterIdAndShipmentId(
                        eq(bookerId), eq(shipmentId)))
                .thenReturn(CollectionSupport.list(detail0, detail1));

        BookingRequestContract bookingRequestContract = mock(BookingRequestContract.class);
        when(bookingRequestContract.getBookerId()).thenReturn(bookerId);
        when(bookingRequestContract.getShipmentId()).thenReturn(shipmentId);
        when(bookingRequestContract.getBookingStateValue()).thenReturn(BookingState.AMEND);

        BookingLocator locator = new BookingLocator(bookingDetailDao);

        locator.getBooking(carrierId, bookerId, bookingRequestContract);
    }

}

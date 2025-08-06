package com.inttra.mercury.booking.service;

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
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.util.CollectionSupport;
import org.mockito.Mockito;
import org.testng.annotations.Test;

import java.time.OffsetDateTime;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertNotNull;
import static org.testng.Assert.assertNull;
import static org.testng.Assert.assertTrue;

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

        assertNotNull(booking);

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

        assertNotNull(booking);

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

        assertNotNull(booking);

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

        assertNull(booking);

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

        assertNotNull(booking);
        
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

        assertNull(booking);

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

        assertNotNull(active);
        assertEquals(active.getBookingId(), bookingId1);
        
        verify(bookingDetailDao)
            .findBySubmitterIdAndShipmentId(
                eq(bookerId), eq(shipmentId));
        verifyNoMoreInteractions(bookingDetailDao);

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

    @Test
    public void testFindByCarrierIdOriginalCBNCoreBookingTrue() {        

        String carrierId = TestSupport.genRandomString("CARRIER_");
        String carrierReferenceNumber = TestSupport.genRandomString("CARRIER_REFERENCE_");
        String originalCarrierReferenceNumber = TestSupport.genRandomString("CARRIER_REFERENCE_");

        ConfirmPendingMessage input = mock(ConfirmPendingMessage.class);        
        
        // stubbing 
        when(input.getInttraReference()).thenReturn(null);
        when(input.getBookingStateValue()).thenReturn(BookingState.CONFIRM);
        when(input.getCarrierReferenceNumber()).thenReturn(carrierReferenceNumber);
        when(input.calcCarrierSourceBookingNumber()).thenReturn(originalCarrierReferenceNumber);
        when(input.isSplit()).thenReturn(true);
        when(input.getCarrierId()).thenReturn(carrierId);

        BookingDetail detail = mock(BookingDetail.class);
        
        when(detail.isCoreBooking()).thenReturn(true);
        
        when(detail.getCarrierReferenceNumber()).thenReturn(originalCarrierReferenceNumber);
        when(detail.getBookingId()).thenReturn(TestSupport.genRandomString("BOOKING_"));

        BookingDetailDao bookingDetailDao = mock(BookingDetailDao.class);
        when(bookingDetailDao.findByCarrierIdAndCarrierReferenceNumber(
                eq(carrierId), eq(originalCarrierReferenceNumber))).thenReturn(CollectionSupport.list(detail));

        BookingLocator locator = new BookingLocator(bookingDetailDao);
        Booking booking = locator.getBooking(carrierId, null, input);

        assertNotNull(booking);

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
    void findByBookingId_returnsBookingWhenFound() {

        BookingDetailDao bookingDetailDao = mock(BookingDetailDao.class);
       BookingLocator bookingLocator = new BookingLocator(bookingDetailDao);
        String bookingId = "BOOKING123";
        BookingDetail detail = mock(BookingDetail.class);
        when(bookingDetailDao.findByBookingId(bookingId)).thenReturn(Collections.singletonList(detail));

        Booking result = bookingLocator.findByBookingId(bookingId);

        assertNotNull(result);
        assertEquals(1, result.getDetails().size());
        assertEquals(detail, result.getDetails().get(0));
        verify(bookingDetailDao).findByBookingId(bookingId);
    }

    @Test
    void findByBookingId_returnsNullWhenNotFound() {

        BookingDetailDao bookingDetailDao = mock(BookingDetailDao.class);
        BookingLocator bookingLocator = new BookingLocator(bookingDetailDao);
        String bookingId = "BOOKING123";
        when(bookingDetailDao.findByBookingId(bookingId)).thenReturn(Collections.emptyList());

        Booking result = bookingLocator.findByBookingId(bookingId);

        assertNull(result);
        verify(bookingDetailDao).findByBookingId(bookingId);
    }

    @Test
    void findByBookerIdAndShipmentIdIncludeCoreBooking_returnsBookingsWhenFound() {
        BookingDetailDao bookingDetailDao = mock(BookingDetailDao.class);
        BookingLocator bookingLocator = new BookingLocator(bookingDetailDao);
        String submitterId = "BOOKER123";
        String shipmentId = "SHIPMENT123";
        BookingDetail detail1 = BookingDetail.builder().bookingId("123").build();
        BookingDetail detail2 = BookingDetail.builder().bookingId("234").build();
        when(bookingDetailDao.findBySubmitterIdAndShipmentId(submitterId, shipmentId))
                .thenReturn(List.of(detail1, detail2));

        List<Booking> result = bookingLocator.findByBookerIdAndShipmentIdIncludeCoreBooking(submitterId, shipmentId);

        assertNotNull(result);
        assertEquals(2, result.size());
        verify(bookingDetailDao).findBySubmitterIdAndShipmentId(submitterId, shipmentId);
    }

    @Test
    void findByBookerIdAndShipmentIdIncludeCoreBooking_returnsEmptyListWhenNotFound() {
        BookingDetailDao bookingDetailDao = mock(BookingDetailDao.class);
        BookingLocator bookingLocator = new BookingLocator(bookingDetailDao);
        String submitterId = "BOOKER123";
        String shipmentId = "SHIPMENT123";
        when(bookingDetailDao.findBySubmitterIdAndShipmentId(submitterId, shipmentId))
                .thenReturn(Collections.emptyList());

        List<Booking> result = bookingLocator.findByBookerIdAndShipmentIdIncludeCoreBooking(submitterId, shipmentId);

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(bookingDetailDao).findBySubmitterIdAndShipmentId(submitterId, shipmentId);
    }

    @Test
    void findActiveBookingsByCarrierIdAndCarrierReferenceNumber_returnsActiveBookingsWhenFound() {
        String carrierId = "CARRIER123";
        String carrierReferenceNumber = "REF123";
        BookingDetailDao bookingDetailDao = mock(BookingDetailDao.class);
        BookingLocator bookingLocator = new BookingLocator(bookingDetailDao);

        BookingDetail detail1 = mock(BookingDetail.class);
        when(detail1.getBookingId()).thenReturn("BOOKING1");
        when(detail1.getState()).thenReturn(BookingState.CONFIRM);

        BookingDetail detail2 = mock(BookingDetail.class);
        when(detail2.getBookingId()).thenReturn("BOOKING2");
        when(detail2.getState()).thenReturn(BookingState.CONFIRM);

        when(bookingDetailDao.findByCarrierIdAndCarrierReferenceNumber(carrierId, carrierReferenceNumber))
                .thenReturn(List.of(detail1, detail2));

        List<Booking> result = bookingLocator.findActiveBookingsByCarrierIdAndCarrierReferenceNumber(carrierId, carrierReferenceNumber);

        assertNotNull(result);
        assertEquals(2, result.size());
        verify(bookingDetailDao).findByCarrierIdAndCarrierReferenceNumber(carrierId, carrierReferenceNumber);
    }

    @Test
    void findActiveBookingsByCarrierIdAndCarrierReferenceNumber_returnsEmptyListWhenNotFound() {
        String carrierId = "CARRIER123";
        String carrierReferenceNumber = "REF123";
        BookingDetailDao bookingDetailDao = mock(BookingDetailDao.class);
        BookingLocator bookingLocator = new BookingLocator(bookingDetailDao);
        when(bookingDetailDao.findByCarrierIdAndCarrierReferenceNumber(carrierId, carrierReferenceNumber))
                .thenReturn(Collections.emptyList());

        List<Booking> result = bookingLocator.findActiveBookingsByCarrierIdAndCarrierReferenceNumber(carrierId, carrierReferenceNumber);

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(bookingDetailDao).findByCarrierIdAndCarrierReferenceNumber(carrierId, carrierReferenceNumber);
    }

    @Test
    void findByInttraReferenceNumber_returnsBookingWhenFound() {
        BookingDetailDao bookingDetailDao = mock(BookingDetailDao.class);
        BookingLocator bookingLocator = new BookingLocator(bookingDetailDao);
        String inttraReferenceNumber = "INTTRA123";
        BookingDetail detail = mock(BookingDetail.class);
        when(bookingDetailDao.findByInttraReferenceNumber(inttraReferenceNumber))
                .thenReturn(Collections.singletonList(detail));

        Booking result = bookingLocator.findByInttraReferenceNumber(inttraReferenceNumber);

        assertNotNull(result);
        assertEquals(1, result.getDetails().size());
        assertEquals(detail, result.getDetails().get(0));
        verify(bookingDetailDao).findByInttraReferenceNumber(inttraReferenceNumber);
    }

    @Test
    void findByInttraReferenceNumber_throwsExceptionWhenNotFound() {
        BookingDetailDao bookingDetailDao = mock(BookingDetailDao.class);
        BookingLocator bookingLocator = new BookingLocator(bookingDetailDao);
        String inttraReferenceNumber = "INTTRA123";
        when(bookingDetailDao.findByInttraReferenceNumber(inttraReferenceNumber))
                .thenReturn(Collections.emptyList());

        BookingNotFoundException exception = assertThrows(
                BookingNotFoundException.class,
                () -> bookingLocator.findByInttraReferenceNumber(inttraReferenceNumber)
        );

        assertTrue(exception.getMessage().contains("does not exist"));
        verify(bookingDetailDao).findByInttraReferenceNumber(inttraReferenceNumber);
    }

    @Test
    void findLatestCarrierAndCustomerVersions_returnsDetailsWhenFound() {
        BookingDetailDao bookingDetailDao = mock(BookingDetailDao.class);
        BookingLocator bookingLocator = new BookingLocator(bookingDetailDao);
        String inttraReferenceNumber = "INTTRA123";
        BookingDetail detail1 = mock(BookingDetail.class);
        BookingDetail detail2 = mock(BookingDetail.class);

        when(bookingDetailDao.findLatestCarrierAndCustomerVersions(inttraReferenceNumber))
                .thenReturn(List.of(detail1, detail2));

        List<BookingDetail> result = bookingLocator.findLatestCarrierAndCustomerVersions(inttraReferenceNumber);

        assertNotNull(result);
        assertEquals(2, result.size());
        assertTrue(result.contains(detail1));
        assertTrue(result.contains(detail2));
        verify(bookingDetailDao).findLatestCarrierAndCustomerVersions(inttraReferenceNumber);
    }

    @Test
    void findLatestCarrierAndCustomerVersions_throwsExceptionWhenNotFound() {
        BookingDetailDao bookingDetailDao = mock(BookingDetailDao.class);
        BookingLocator bookingLocator = new BookingLocator(bookingDetailDao);
        String inttraReferenceNumber = "INTTRA123";

        when(bookingDetailDao.findLatestCarrierAndCustomerVersions(inttraReferenceNumber))
                .thenReturn(null);

        BookingNotFoundException exception = assertThrows(
                BookingNotFoundException.class,
                () -> bookingLocator.findLatestCarrierAndCustomerVersions(inttraReferenceNumber)
        );

        assertTrue(exception.getMessage().contains("does not exist"));
        verify(bookingDetailDao).findLatestCarrierAndCustomerVersions(inttraReferenceNumber);
    }

    @Test
    void findBookingForCarrierMessage_returnsBookingWhenFound() {
        BookingDetailDao bookingDetailDao = mock(BookingDetailDao.class);
        BookingLocator bookingLocator = new BookingLocator(bookingDetailDao);
        String carrierId = "CARRIER123";
        String carrierReferenceNumber = "REF123";

        BookingDetail detail = BookingDetail.builder()
                .bookingId("BOOKING1")
                .carrierReferenceNumber(carrierReferenceNumber)
                .audit(Audit.builder().createdDateUtc(OffsetDateTime.now()).build())
                .build();

        when(bookingDetailDao.findByCarrierIdAndCarrierReferenceNumber(carrierId, carrierReferenceNumber))
                .thenReturn(Collections.singletonList(detail));

        Contract input = mock(Contract.class);
        when(input.getCarrierReferenceNumber()).thenReturn(carrierReferenceNumber);
        when(input.calcCarrierSourceBookingNumber()).thenReturn(carrierReferenceNumber);
        when(input.isSplit()).thenReturn(false);

        Booking result = bookingLocator.findBookingForCarrierMessage(carrierId, input);

        assertNotNull(result);
        assertEquals("BOOKING1", result.getBookingId());
        verify(bookingDetailDao).findByCarrierIdAndCarrierReferenceNumber(carrierId, carrierReferenceNumber);
    }

    @Test
    void findBookingForCarrierMessage_returnsLatestBookingWhenMultipleFound() {
        BookingDetailDao bookingDetailDao = mock(BookingDetailDao.class);
        BookingLocator bookingLocator = new BookingLocator(bookingDetailDao);
        String carrierId = "CARRIER123";
        String carrierReferenceNumber = "REF123";

        BookingDetail detail1 = BookingDetail.builder().bookingId("BOOKING1")
                .audit(Audit.builder().createdDateUtc(OffsetDateTime.now()).build())
                .carrierId(carrierId)
                .carrierReferenceNumber(carrierReferenceNumber)
                .build();

        BookingDetail detail2 = BookingDetail.builder().bookingId("BOOKING2")
                .audit(Audit.builder().createdDateUtc(OffsetDateTime.now().minusHours(5)).build())
                .carrierId(carrierId)
                .carrierReferenceNumber(carrierReferenceNumber)
                .build();

        when(bookingDetailDao.findByCarrierIdAndCarrierReferenceNumber(carrierId, carrierReferenceNumber))
                .thenReturn(List.of(detail1, detail2));

        Contract input = mock(Contract.class);
        when(input.getCarrierReferenceNumber()).thenReturn(carrierReferenceNumber);
        when(input.calcCarrierSourceBookingNumber()).thenReturn(carrierReferenceNumber);
        when(input.isSplit()).thenReturn(false);

        Booking result = bookingLocator.findBookingForCarrierMessage(carrierId, input);

        assertNotNull(result);
        assertEquals( result.getBookingId(),"BOOKING1");
        verify(bookingDetailDao).findByCarrierIdAndCarrierReferenceNumber(carrierId, carrierReferenceNumber);
    }

    @Test
    void findBookingForCarrierMessage_returnsNullWhenNotFound() {

        BookingDetailDao bookingDetailDao = mock(BookingDetailDao.class);
        BookingLocator bookingLocator = new BookingLocator(bookingDetailDao);
        String carrierId = "CARRIER123";
        String carrierReferenceNumber = "REF123";

        when(bookingDetailDao.findByCarrierIdAndCarrierReferenceNumber(carrierId, carrierReferenceNumber))
                .thenReturn(Collections.emptyList());

        Contract input = mock(Contract.class);
        when(input.getCarrierReferenceNumber()).thenReturn(carrierReferenceNumber);
        when(input.calcCarrierSourceBookingNumber()).thenReturn(carrierReferenceNumber);
        when(input.isSplit()).thenReturn(false);

        Booking result = bookingLocator.findBookingForCarrierMessage(carrierId, input);

        assertNull(result);
        verify(bookingDetailDao).findByCarrierIdAndCarrierReferenceNumber(carrierId, carrierReferenceNumber);
    }

    @Test
    void findBookingForCarrierMessage_throwsExceptionWhenCarrierReferenceNumberMissing() {
        String carrierId = "CARRIER123";
        BookingDetailDao bookingDetailDao = mock(BookingDetailDao.class);
        BookingLocator bookingLocator = new BookingLocator(bookingDetailDao);
        Contract input = mock(Contract.class);
        when(input.getCarrierReferenceNumber()).thenReturn(null);
        when(input.calcCarrierSourceBookingNumber()).thenReturn(null);
        when(input.getBookingStateValue()).thenReturn(BookingState.CONFIRM);

        ResolutionException exception = assertThrows(
                ResolutionException.class,
                () -> bookingLocator.findBookingForCarrierMessage(carrierId, input)
        );

        assertTrue(exception.getCode().contains("224160"));
        verify(input).getCarrierReferenceNumber();
        verify(input).calcCarrierSourceBookingNumber();
    }
}

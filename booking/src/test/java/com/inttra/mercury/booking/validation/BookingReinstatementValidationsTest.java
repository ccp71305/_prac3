package com.inttra.mercury.booking.validation;

import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Party;
import com.inttra.mercury.booking.service.BookingLocator;
import org.mockito.Mockito;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.Collections;
import java.util.List;

public class BookingReinstatementValidationsTest {


    @Test
    public void shipmentIdMustBeUnique_neg() {

        String bookerId = TestSupport.genRandomString("BOOKER_");
        String shipmentId = TestSupport.genRandomString("SHIPMENT_ID_");
        String inttraRef = TestSupport.genRandomString("INTTRA_REF_");
        String originalInttraRef = null;
        Party bookerParty = TransactionParty.builder().partyINTTRACompanyId(bookerId).build();

        Booking booking = Mockito.mock(Booking.class);
        Mockito.when(booking.getBookerId()).thenReturn(bookerId);
        Mockito.when(booking.getShipmentId()).thenReturn(shipmentId);
        Mockito.when(booking.calcState()).thenReturn(BookingState.CONFIRM);
        Mockito.when(booking.getInttraReferenceNumber()).thenReturn("INTTRA_REF");
        Mockito.when(booking.getOriginalInttraReferenceNumber()).thenReturn(null);

        BookingLocator bookingLocator = Mockito.mock(BookingLocator.class);
        Mockito.when(
                        bookingLocator.findByBookerIdAndShipmentId(
                                Mockito.eq(bookerId), Mockito.eq(shipmentId)))
                .thenReturn(Collections.singletonList(booking));

        BookingReinstatementValidations validations = new BookingReinstatementValidations(bookingLocator);


        List<ValidationError> errors = validations.shipmentIdMustBeUnique(shipmentId, bookerId, inttraRef, originalInttraRef, false);

        Assert.assertNotNull(errors);
        Assert.assertEquals(errors.size(), 1);
        Assert.assertEquals(errors.get(0).getCode(), BookingReinstatementValidations.ERROR_221104);
    }

    @Test
    public void shipmentIdMustBeUnique_pos() {

        String bookerId = TestSupport.genRandomString("BOOKER_");
        String shipmentId = TestSupport.genRandomString("SHIPMENT_ID_");
        String inttraRef = TestSupport.genRandomString("INTTRA_REF_");
        String originalInttraRef = null;
        Party bookerParty = TransactionParty.builder().partyINTTRACompanyId(bookerId).build();

        BookingLocator bookingLocator = Mockito.mock(BookingLocator.class);
        Mockito.when(
                        bookingLocator.findByBookerIdAndShipmentId(
                                Mockito.eq(bookerId), Mockito.eq(shipmentId)))
                .thenReturn(Collections.emptyList());

        BookingReinstatementValidations validations = new BookingReinstatementValidations(bookingLocator);


        List<ValidationError> errors = validations.shipmentIdMustBeUnique(shipmentId, bookerId, inttraRef, originalInttraRef, false);

        Assert.assertNotNull(errors);
        Assert.assertEquals(errors.size(), 0);
    }

    @Test
    public void shipmentIdMustBeUnique_noActiveBookings() {
        String bookerId = TestSupport.genRandomString("BOOKER_");
        String shipmentId = TestSupport.genRandomString("SHIPMENT_ID_");
        String inttraRef = TestSupport.genRandomString("INTTRA_REF_");
        String originalInttraRef = TestSupport.genRandomString("ORIGINAL_INTTRA_REF_");

        Booking booking = Mockito.mock(Booking.class);
        Mockito.when(booking.calcState()).thenReturn(BookingState.CANCEL);

        BookingLocator bookingLocator = Mockito.mock(BookingLocator.class);
        Mockito.when(
                        bookingLocator.findByBookerIdAndShipmentId(
                                Mockito.eq(bookerId), Mockito.eq(shipmentId)))
                .thenReturn(Collections.singletonList(booking));

        BookingReinstatementValidations validations = new BookingReinstatementValidations(bookingLocator);

        List<ValidationError> errors = validations.shipmentIdMustBeUnique(shipmentId, bookerId, inttraRef, originalInttraRef, false);

        Assert.assertNotNull(errors);
        Assert.assertTrue(errors.isEmpty());
    }

    @Test
    public void shipmentIdMustBeUnique_matchingOriginalInttraRefAndInttraRef() {
        String bookerId = TestSupport.genRandomString("BOOKER_");
        String shipmentId = TestSupport.genRandomString("SHIPMENT_ID_");
        String inttraRef = TestSupport.genRandomString("INTTRA_REF_");
        String originalInttraRef = TestSupport.genRandomString("ORIGINAL_INTTRA_REF_");

        BookingDetail bookingDetail = Mockito.mock(BookingDetail.class);
        Mockito.when(bookingDetail.getOriginalInttraReferenceNumber()).thenReturn(originalInttraRef);

        Booking booking = Mockito.mock(Booking.class);
        Mockito.when(booking.calcState()).thenReturn(BookingState.CONFIRM);
        Mockito.when(booking.getDetails()).thenReturn(Collections.singletonList(bookingDetail));
        Mockito.when(booking.getInttraReferenceNumber()).thenReturn(originalInttraRef);

        BookingLocator bookingLocator = Mockito.mock(BookingLocator.class);
        Mockito.when(
                        bookingLocator.findByBookerIdAndShipmentId(
                                Mockito.eq(bookerId), Mockito.eq(shipmentId)))
                .thenReturn(Collections.singletonList(booking));

        BookingReinstatementValidations validations = new BookingReinstatementValidations(bookingLocator);

        List<ValidationError> errors = validations.shipmentIdMustBeUnique(shipmentId, bookerId, inttraRef, originalInttraRef, true);

        Assert.assertNotNull(errors);
        Assert.assertEquals(errors.size(), 0);
    }

    @Test
    public void shipmentIdMustBeUnique_noMatchingReferences() {
        String bookerId = TestSupport.genRandomString("BOOKER_");
        String shipmentId = TestSupport.genRandomString("SHIPMENT_ID_");
        String inttraRef = TestSupport.genRandomString("INTTRA_REF_");
        String originalInttraRef = TestSupport.genRandomString("ORIGINAL_INTTRA_REF_");

        BookingDetail bookingDetail = Mockito.mock(BookingDetail.class);
        Mockito.when(bookingDetail.getOriginalInttraReferenceNumber()).thenReturn("DIFFERENT_REF");

        Booking booking = Mockito.mock(Booking.class);
        Mockito.when(booking.calcState()).thenReturn(BookingState.CONFIRM);
        Mockito.when(booking.getDetails()).thenReturn(Collections.singletonList(bookingDetail));
        Mockito.when(booking.getInttraReferenceNumber()).thenReturn("DIFFERENT_REF");

        BookingLocator bookingLocator = Mockito.mock(BookingLocator.class);
        Mockito.when(
                        bookingLocator.findByBookerIdAndShipmentId(
                                Mockito.eq(bookerId), Mockito.eq(shipmentId)))
                .thenReturn(Collections.singletonList(booking));

        BookingReinstatementValidations validations = new BookingReinstatementValidations(bookingLocator);

        List<ValidationError> errors = validations.shipmentIdMustBeUnique(shipmentId, bookerId, inttraRef, originalInttraRef, false);

        Assert.assertNotNull(errors);
        Assert.assertTrue(errors.size()==1);
        Assert.assertEquals(errors.get(0).getCode(), BookingReinstatementValidations.ERROR_221104);
    }
}

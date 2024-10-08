package com.inttra.mercury.booking.validation;

import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.SimpleParty;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.model.Party;
import com.inttra.mercury.booking.service.BookingLocator;
import org.mockito.Mockito;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.Collections;
import java.util.List;

public class BookingReinstatementValidationsTest {


    @Test
    public void shipmentIdMustBeUnique_provided_neg() {

        String bookerId = TestSupport.genRandomString("BOOKER_");
        String shipmentId = TestSupport.genRandomString("SHIPMENT_ID_");
        Party bookerParty = TransactionParty.builder().partyINTTRACompanyId(bookerId).build();

        Booking booking = Mockito.mock(Booking.class);
        Mockito.when(booking.getBookerId()).thenReturn(bookerId);
        Mockito.when(booking.getShipmentId()).thenReturn(shipmentId);
        Mockito.when(booking.calcState()).thenReturn(BookingState.CONFIRM);

        BookingLocator bookingLocator = Mockito.mock(BookingLocator.class);
        Mockito.when(
                        bookingLocator.findByBookerIdAndShipmentId(
                                Mockito.eq(bookerId), Mockito.eq(shipmentId)))
                .thenReturn(Collections.singletonList(booking));

        BookingReinstatementValidations validations = new BookingReinstatementValidations(bookingLocator);


        List<ValidationError> errors = validations.shipmentIdMustBeUnique(shipmentId, bookerParty,true);

        Assert.assertNotNull(errors);
        Assert.assertEquals(errors.size(), 1);
        Assert.assertEquals(errors.get(0).getCode(), BookingReinstatementValidations.ERROR_221001);
    }


    @Test
    public void shipmentIdMustBeUnique_provided_pos() {

        String bookerId = TestSupport.genRandomString("BOOKER_");
        String shipmentId = TestSupport.genRandomString("SHIPMENT_ID_");
        Party bookerParty = TransactionParty.builder().partyINTTRACompanyId(bookerId).build();

        BookingLocator bookingLocator = Mockito.mock(BookingLocator.class);
        Mockito.when(
                        bookingLocator.findByBookerIdAndShipmentId(
                                Mockito.eq(bookerId), Mockito.eq(shipmentId)))
                .thenReturn(Collections.emptyList());

        BookingReinstatementValidations validations = new BookingReinstatementValidations(bookingLocator);


        List<ValidationError> errors = validations.shipmentIdMustBeUnique(shipmentId, bookerParty,true);

        Assert.assertNotNull(errors);
        Assert.assertEquals(errors.size(), 0);
    }


    @Test
    public void shipmentIdMustBeUnique_neg() {

        String bookerId = TestSupport.genRandomString("BOOKER_");
        String shipmentId = TestSupport.genRandomString("SHIPMENT_ID_");
        Party bookerParty = TransactionParty.builder().partyINTTRACompanyId(bookerId).build();

        Booking booking = Mockito.mock(Booking.class);
        Mockito.when(booking.getBookerId()).thenReturn(bookerId);
        Mockito.when(booking.getShipmentId()).thenReturn(shipmentId);
        Mockito.when(booking.calcState()).thenReturn(BookingState.CONFIRM);

        BookingLocator bookingLocator = Mockito.mock(BookingLocator.class);
        Mockito.when(
                        bookingLocator.findByBookerIdAndShipmentId(
                                Mockito.eq(bookerId), Mockito.eq(shipmentId)))
                .thenReturn(Collections.singletonList(booking));

        BookingReinstatementValidations validations = new BookingReinstatementValidations(bookingLocator);


        List<ValidationError> errors = validations.shipmentIdMustBeUnique(shipmentId, bookerParty,false);

        Assert.assertNotNull(errors);
        Assert.assertEquals(errors.size(), 1);
        Assert.assertEquals(errors.get(0).getCode(), BookingReinstatementValidations.ERROR_221104);
    }

    @Test
    public void shipmentIdMustBeUnique_pos() {

        String bookerId = TestSupport.genRandomString("BOOKER_");
        String shipmentId = TestSupport.genRandomString("SHIPMENT_ID_");
        Party bookerParty = TransactionParty.builder().partyINTTRACompanyId(bookerId).build();

        BookingLocator bookingLocator = Mockito.mock(BookingLocator.class);
        Mockito.when(
                        bookingLocator.findByBookerIdAndShipmentId(
                                Mockito.eq(bookerId), Mockito.eq(shipmentId)))
                .thenReturn(Collections.emptyList());

        BookingReinstatementValidations validations = new BookingReinstatementValidations(bookingLocator);


        List<ValidationError> errors = validations.shipmentIdMustBeUnique(shipmentId, bookerParty,false);

        Assert.assertNotNull(errors);
        Assert.assertEquals(errors.size(), 0);
    }

}

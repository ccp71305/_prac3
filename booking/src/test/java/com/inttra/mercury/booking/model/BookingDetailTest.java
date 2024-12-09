package com.inttra.mercury.booking.model;

import com.inttra.mercury.booking.TestSupport;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.Date;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;


public class BookingDetailTest {

    @Test
    public void bookingDetailConstructorTest() {
        String inttraReferenceNumber = TestSupport.genRandomString("IRNumber");
        Contract payload = Mockito.spy(BookingRequestContract.class);
        BookingDetail bookingDetail = new BookingDetail(TestSupport.genRandomString("BOOKING_ID"), inttraReferenceNumber, payload, new Date());

        assertNotNull(bookingDetail);
        assertNotNull(bookingDetail.getSequenceNumber());

        String sequenceNumber = bookingDetail.getSequenceNumber();
        String[] splitArr = sequenceNumber.split("_");

        assertNotNull(splitArr);
        assertEquals(4, splitArr.length);
        assertEquals(inttraReferenceNumber, splitArr[3]);
    }

}

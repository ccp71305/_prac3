package com.inttra.mercury.booking.model;

import com.inttra.mercury.booking.TestSupport;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Date;

import static org.junit.Assert.*;

public class BookingDetailTest {

    @Test
    public void bookingDetailConstructorTest() {
        String inttraReferenceNumber = TestSupport.genRandomString("IRNumber_");
        Contract payload = Mockito.spy(BookingRequestContract.class);
        BookingDetail bookingDetail = new BookingDetail(TestSupport.genRandomString("BOOKING_ID"), inttraReferenceNumber, payload, new Date());

        assertNotNull(bookingDetail);
        assertNotNull(bookingDetail.getSequenceNumber());

        String sequenceNumber = bookingDetail.getSequenceNumber();
        String[] splitArr = sequenceNumber.split("\\|");

        assertNotNull(splitArr);
        assertEquals(2, splitArr.length);
        assertEquals(inttraReferenceNumber, splitArr[1]);
    }

}

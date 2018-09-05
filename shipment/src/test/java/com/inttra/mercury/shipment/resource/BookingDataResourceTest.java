package com.inttra.mercury.shipment.resource;

import com.inttra.mercury.shipment.rto.Booking;
import com.inttra.mercury.shipment.service.BookingDataService;
import static com.inttra.mercury.shipment.source.DataSourceType.INTTRA;
import java.util.List;
import javax.ws.rs.core.Response;
import jersey.repackaged.com.google.common.collect.Lists;
import junit.framework.Assert;
import mockit.MockUp;
import mockit.Mocked;
import mockit.integration.junit4.JMockit;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * Test class for the BookingDataResource class
 *
 */
@RunWith(JMockit.class)
public class BookingDataResourceTest {

    public BookingDataResourceTest() {
    }

    /**
     * Test of getBookingData method, of class BookingDataResource.
     */
    @Test
    public void testGetBookingData(@Mocked BookingDataService bookingDataService) {
        System.out.println("getBookingData");
        BookingDataResource instance = new BookingDataResource(bookingDataService);

        new MockUp<BookingDataService>() {
            List<Booking> searchBookingData(String billOfLadingNumber, String scac, String source) {
                return Lists.newArrayList(new Booking());
            }
        };

        String billOfLadingNumber = "1234abcd";
        String scac = "sudu";
        String source = INTTRA.getType();

        Response result = instance.getBookingData(billOfLadingNumber, scac, source);
        Assert.assertTrue(result.getStatus() == 200);
    }

}

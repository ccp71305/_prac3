package com.inttra.mercury.shipment.resource;

import com.google.common.collect.Lists;
import com.inttra.mercury.shipment.rto.Booking;
import com.inttra.mercury.shipment.source.DataSourceType;
import static com.inttra.mercury.shipment.source.DataSourceType.INTTRA;
import javax.ws.rs.core.Response;
import junit.framework.Assert;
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
    public void testGetBookingData() {
        System.out.println("getBookingData");
        BookingDataResource instance = new BookingDataResource();
        String billOfLadingNumber = "1234abcd";
        String scac = "sudu";
        DataSourceType source = INTTRA;
        Response result = instance.getBookingData(billOfLadingNumber, scac, source);
        Assert.assertEquals(Lists.newArrayList(new Booking()).toString(), result.getEntity().toString());
    }

}

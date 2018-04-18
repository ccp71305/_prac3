package com.inttra.mercury.shipment.resource;

import com.inttra.mercury.shipment.rto.Booking;
import com.inttra.mercury.shipment.service.BookingDataService;
import com.inttra.mercury.shipment.service.ShipmentDataService;
import static com.inttra.mercury.shipment.source.DataSourceType.INTTRA;
import java.util.List;
import javax.ws.rs.core.Response;
import junit.framework.Assert;
import mockit.MockUp;
import mockit.Mocked;
import mockit.integration.junit4.JMockit;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * Test class for the ShipmentResource test class
 *
 */
@RunWith(JMockit.class)
public class ShipmentResourceTest {

    public ShipmentResourceTest() {
    }

    /**
     * Test of getShipments method, of class ShipmentResource.
     */
    @Test
    public void testGetShipments(@Mocked ShipmentDataService shipmentDataService) {
        System.out.println("testGetShipments");
        ShipmentResource instance = new ShipmentResource(shipmentDataService);

        new MockUp<BookingDataService>() {
            List<Booking> searchBookingData(String billOfLadingNumber, String scac, String source) {
                return jersey.repackaged.com.google.common.collect.Lists.newArrayList(new Booking());
            }
        };

        String billOfLadingNumber = "1234abcd";
        String scac = "sudu";
        String source = INTTRA.getType();

        Response result = instance.getShipment(billOfLadingNumber, scac, source);
        Assert.assertTrue(result.getStatus() == 200);
    }

}

package com.inttra.mercury.shipment.resource;

import com.google.common.collect.Lists;
import com.inttra.mercury.shipment.rto.Booking;
import com.inttra.mercury.shipment.rto.Shipment;
import com.inttra.mercury.shipment.rto.Si;
import com.inttra.mercury.shipment.source.DataSourceType;
import static com.inttra.mercury.shipment.source.DataSourceType.INTTRA;
import javax.ws.rs.core.Response;
import junit.framework.Assert;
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
    public void testGetShipments() {
        System.out.println("testGetShipments");
        ShipmentResource instance = new ShipmentResource();
        String billOfLadingNumber = "1234abcd";
        String scac = "sudu";
        DataSourceType source = INTTRA;
        Response result = instance.getShipments(billOfLadingNumber, scac, source);
        Shipment shipment = new Shipment();
        shipment.setBooking(new Booking());
        shipment.setSi(new Si());
        Assert.assertEquals(Lists.newArrayList(shipment).toString(), result.getEntity().toString());
    }

}

package com.inttra.mercury.shipment.resource;

import com.inttra.mercury.shipment.rto.Si;
import com.inttra.mercury.shipment.source.DataSourceType;
import static com.inttra.mercury.shipment.source.DataSourceType.INTTRA;
import javax.ws.rs.core.Response;
import junit.framework.Assert;
import mockit.integration.junit4.JMockit;
import org.assertj.core.util.Lists;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * Test class for the ShippingInstructionResource class
 *
 */
@RunWith(JMockit.class)
public class ShippingInstructionResourceTest {

    public ShippingInstructionResourceTest() {
    }

    /**
     * Test of getShippingInstructionData method, of class ShippingInstructionResource.
     */
    @Test
    public void testGetShippingInstructionData() {
        System.out.println("getShippingInstructionData");
        String billOfLadingNumber = "abcd1234";
        String scac = "sudu";
        DataSourceType source = INTTRA;
        ShippingInstructionResource instance = new ShippingInstructionResource();
        Response result = instance.getShippingInstructionData(billOfLadingNumber, scac, source);
        Assert.assertEquals(Lists.newArrayList(new Si()).toString(), result.getEntity().toString());
    }

}

package com.inttra.mercury.shipment.resource;

import com.inttra.mercury.shipment.rto.Si;
import com.inttra.mercury.shipment.service.SiDataService;
import static com.inttra.mercury.shipment.source.DataSourceType.INTTRA;
import java.util.List;
import javax.ws.rs.core.Response;
import junit.framework.Assert;
import mockit.MockUp;
import mockit.Mocked;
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
     *
     * @param siDataService mock object
     */
    @Test
    public void testGetShippingInstructionData(@Mocked SiDataService siDataService) {
        System.out.println("getShippingInstructionData");
        ShippingInstructionResource instance = new ShippingInstructionResource(siDataService);

        new MockUp<SiDataService>() {
            List<Si> searchSiData(String billOfLadingNumber, String scac, String source) {
                return Lists.newArrayList(new Si());
            }
        };

        String billOfLadingNumber = "1234abcd";
        String scac = "sudu";
        String source = INTTRA.getType();

        Response result = instance.getShippingInstructionData(billOfLadingNumber, scac, source);
        Assert.assertTrue(result.getStatus() == 200);
    }

}

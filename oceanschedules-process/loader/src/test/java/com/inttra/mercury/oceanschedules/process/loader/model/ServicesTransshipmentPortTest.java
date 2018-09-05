package com.inttra.mercury.oceanschedules.process.loader.model;

import com.inttra.mercury.oceanschedules.process.loader.ModelHelper;
import mockit.integration.junit4.JMockit;
import static org.junit.Assert.assertEquals;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(JMockit.class)
public class ServicesTransshipmentPortTest {

    ServicesTransshipmentPort servicesTransshipmentPort;
    private String carrierId = "carrierId";
    private String leg1ServiceName = "leg1ServiceName";
    private String transshipmentPortUncode = "transshipmentPortUncode";
    private String leg2ServiceName = "leg2ServiceName";

    @Before
    public void setUp() throws Exception {
        servicesTransshipmentPort = ModelHelper.createServicesTransshipmentPort(carrierId, leg1ServiceName, leg2ServiceName, transshipmentPortUncode);
    }

    @Test
    public void getCarrierId() {
        assertEquals(carrierId, servicesTransshipmentPort.getCarrierId());
    }

    @Test
    public void getLeg1ServiceName() {
        assertEquals(leg1ServiceName, servicesTransshipmentPort.getLeg1ServiceName());
    }

    @Test
    public void getTransshipmentPortUncode() {
        assertEquals(transshipmentPortUncode, servicesTransshipmentPort.getTransshipmentPortUncode());
    }

    @Test
    public void getLeg2ServiceName() {
        assertEquals(leg2ServiceName, servicesTransshipmentPort.getLeg2ServiceName());
    }

    @Test
    public void setCarrierId() {
        String expectedValue = "A";
        servicesTransshipmentPort.setCarrierId(expectedValue);
        assertEquals(expectedValue, servicesTransshipmentPort.getCarrierId());
    }

    @Test
    public void setLeg1ServiceName() {
        String expectedValue = "A";
        servicesTransshipmentPort.setLeg1ServiceName(expectedValue);
        assertEquals(expectedValue, servicesTransshipmentPort.getLeg1ServiceName());
    }

    @Test
    public void setTransshipmentPortUncode() {
        String expectedValue = "A";
        servicesTransshipmentPort.setTransshipmentPortUncode(expectedValue);
        assertEquals(expectedValue, servicesTransshipmentPort.getTransshipmentPortUncode());
    }

    @Test
    public void setLeg2ServiceName() {
        String expectedValue = "A";
        servicesTransshipmentPort.setLeg2ServiceName(expectedValue);
        assertEquals(expectedValue, servicesTransshipmentPort.getLeg2ServiceName());
    }

    /**
     * Test new instance with all inputs
     */
    @Test
    public void newInstanceWithAllInputs() {
        ServicesTransshipmentPort servicesTransshipmentPort = new ServicesTransshipmentPort(
                carrierId,
                leg1ServiceName,
                transshipmentPortUncode,
                leg2ServiceName
        );
        assertEquals(transshipmentPortUncode, servicesTransshipmentPort.getTransshipmentPortUncode());
    }

}

package com.inttra.mercury.shipment.exception;

import com.inttra.mercury.shipment.exception.ShipmentRequestException.SHIPMENT_REQ_EX;
import java.util.UUID;
import junit.framework.Assert;
import mockit.integration.junit4.JMockit;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 *
 *
 */
@RunWith(JMockit.class)
public class ShipmentRequestExceptionTest {

    public ShipmentRequestExceptionTest() {
    }

    /*
     * test ShipmentRequestException enum only constructor method of class ShipmentRequestException
     * null enum
     */
    @Test
    public void testShipmentRequestExceptionEnumOnlyNull() {
        System.out.println("testShipmentRequestExceptionEnumOnlyNull");
        ShipmentRequestException mercuryOSRequestException = new ShipmentRequestException(null);
        Assert.assertEquals("Exception errorCode matches ", SHIPMENT_REQ_EX.GENERIC_INVALID_REQUEST.getErrorCode(), mercuryOSRequestException.getErrorCode());
    }

    /*
     * test ShipmentRequestException enum only constructor method of class ShipmentRequestException
     * interruptionId not provided
     */
    @Test
    public void testShipmentRequestExceptionInterruptionIdNotProvided() {
        System.out.println("testShipmentRequestExceptionInterruptionIdNotProvided");
        ShipmentRequestException mercuryOSRequestException = new ShipmentRequestException(SHIPMENT_REQ_EX.GENERIC_INVALID_REQUEST);
        Assert.assertNotNull("Exception interruptionId is not null ", mercuryOSRequestException.getInterruptionId());
    }

    /*
     * test ShipmentRequestException enum only constructor method of class ShipmentRequestException
     * verify errorCode
     */
    @Test
    public void testShipmentRequestExceptionEnumOnlyErrorCode() {
        System.out.println("testShipmentRequestExceptionEnumOnlyErrorCode");
        ShipmentRequestException mercuryOSRequestException = new ShipmentRequestException(SHIPMENT_REQ_EX.GENERIC_INVALID_REQUEST);
        Assert.assertEquals("Exception errorCode matches ", SHIPMENT_REQ_EX.GENERIC_INVALID_REQUEST.getErrorCode(), mercuryOSRequestException.getErrorCode());
    }

    /*
     * test ShipmentRequestException enum only constructor method of class ShipmentRequestException
     * verify errorMessage
     */
    @Test
    public void testShipmentRequestExceptionEnumOnlyErrorMessage() {
        System.out.println("testShipmentRequestExceptionEnumOnlyErrorMessage");
        ShipmentRequestException mercuryOSRequestException = new ShipmentRequestException(SHIPMENT_REQ_EX.GENERIC_INVALID_REQUEST);
        Assert.assertEquals("Exception errorMessage matches ", SHIPMENT_REQ_EX.GENERIC_INVALID_REQUEST.getErrorMessage(), mercuryOSRequestException.
                getErrorMessage());
    }

    /*
     * test ShipmentRequestException enum only constructor method of class ShipmentRequestException
     * interruptionId null
     */
    @Test
    public void testShipmentRequestExceptionInterruptionIdNull() {
        System.out.println("testShipmentRequestExceptionInterruptionIdNull");
        ShipmentRequestException mercuryOSRequestException = new ShipmentRequestException(null, SHIPMENT_REQ_EX.GENERIC_INVALID_REQUEST);
        Assert.assertNotNull("Exception interruptionId is not null ", mercuryOSRequestException.getInterruptionId());
    }

    /*
     * test ShipmentRequestException interruptionId plus enum constructor method of class ShipmentRequestException
     * valid uuid
     */
    @Test
    public void testShipmentRequestExceptionUuid() {
        System.out.println("testShipmentRequestExceptionUuid");
        UUID uuid = UUID.randomUUID();
        ShipmentRequestException mercuryOSRequestException = new ShipmentRequestException(uuid, SHIPMENT_REQ_EX.GENERIC_INVALID_REQUEST);
        Assert.assertEquals("Exception uuid matches ", uuid, mercuryOSRequestException.getInterruptionId());
    }

    /*
     * test ShipmentRequestException interruptionId plus enum constructor method of class ShipmentRequestException
     * valid errorCode
     */
    @Test
    public void testShipmentRequestExceptionErrorCode() {
        System.out.println("testShipmentRequestExceptionErrorCode");
        ShipmentRequestException mercuryOSRequestException = new ShipmentRequestException(UUID.randomUUID(), SHIPMENT_REQ_EX.GENERIC_INVALID_REQUEST);
        Assert.assertEquals("Exception errorCode matches ", SHIPMENT_REQ_EX.GENERIC_INVALID_REQUEST.getErrorCode(), mercuryOSRequestException.getErrorCode());
    }

    /*
     * test ShipmentRequestException interruptionId plus enum constructor method of class ShipmentRequestException
     * valid errorMessage
     */
    @Test
    public void testShipmentRequestExceptionErrorMessage() {
        System.out.println("testShipmentRequestExceptionErrorMessage");
        ShipmentRequestException mercuryOSRequestException = new ShipmentRequestException(UUID.randomUUID(), SHIPMENT_REQ_EX.GENERIC_INVALID_REQUEST);
        Assert.assertEquals("Exception errorMessage matches ", SHIPMENT_REQ_EX.GENERIC_INVALID_REQUEST.getErrorMessage(), mercuryOSRequestException.
                getErrorMessage());
    }
}

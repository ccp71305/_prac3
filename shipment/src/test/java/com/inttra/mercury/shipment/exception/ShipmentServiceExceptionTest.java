package com.inttra.mercury.shipment.exception;

import com.inttra.mercury.shipment.exception.ShipmentServiceException.SHIPMENT_SVC_EX;
import java.util.UUID;
import junit.framework.Assert;
import mockit.integration.junit4.JMockit;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * Test class for ShipmentServiceException
 *
 */
@RunWith(JMockit.class)
public class ShipmentServiceExceptionTest {

    public ShipmentServiceExceptionTest() {
    }

    /*
     * test ShipmentServiceException enum only constructor method of class ShipmentServiceException
     * null enum
     */
    @Test
    public void testShipmentServiceExceptionEnumOnlyNull() {
        System.out.println("testShipmentServiceExceptionEnumOnlyNull");
        ShipmentServiceException mercuryOSServiceException = new ShipmentServiceException(null);
        Assert.assertEquals("Exception errorCode matches ", SHIPMENT_SVC_EX.GENERIC_SERVICE_EXCEPTION.getErrorCode(), mercuryOSServiceException.getErrorCode());
    }

    /*
     * test ShipmentServiceException enum only constructor method of class ShipmentServiceException
     * interruptionId not provided
     */
    @Test
    public void testShipmentServiceExceptionEnumOnlyInterruptionIdNotProvided() {
        System.out.println("testShipmentServiceExceptionEnumOnlyInterruptionIdNotProvided");
        ShipmentServiceException mercuryOSServiceException = new ShipmentServiceException(SHIPMENT_SVC_EX.GENERIC_SERVICE_EXCEPTION);
        Assert.assertNotNull("Exception interruptionId is not null ", mercuryOSServiceException.getInterruptionId());
    }

    /*
     * test ShipmentServiceException enum only constructor method of class ShipmentServiceException
     * verify errorCode
     */
    @Test
    public void testShipmentServiceExceptionEnumOnlyErrorCode() {
        System.out.println("testShipmentServiceExceptionEnumOnlyErrorCode");
        ShipmentServiceException mercuryOSServiceException = new ShipmentServiceException(SHIPMENT_SVC_EX.GENERIC_SERVICE_EXCEPTION);
        Assert.assertEquals("Exception errorCode matches ", SHIPMENT_SVC_EX.GENERIC_SERVICE_EXCEPTION.getErrorCode(), mercuryOSServiceException.getErrorCode());
    }

    /*
     * test ShipmentServiceException enum only constructor method of class ShipmentServiceException
     * verify errorMessage
     */
    @Test
    public void testShipmentServiceExceptionEnumOnlyErrorMessage() {
        System.out.println("testShipmentServiceExceptionEnumOnlyErrorMessage");
        ShipmentServiceException mercuryOSServiceException = new ShipmentServiceException(SHIPMENT_SVC_EX.GENERIC_SERVICE_EXCEPTION);
        Assert.assertEquals("Exception errorMessage matches ", SHIPMENT_SVC_EX.GENERIC_SERVICE_EXCEPTION.getErrorMessage(), mercuryOSServiceException.
                getErrorMessage());
    }

    /*
     * test ShipmentServiceException interruptionId plus enum constructor method of class ShipmentServiceException
     * interruptionId null
     */
    @Test
    public void testShipmentServiceExceptionInterruptionIdNull() {
        System.out.println("testShipmentServiceExceptionInterruptionIdNull");
        ShipmentServiceException mercuryOSServiceException = new ShipmentServiceException(null, SHIPMENT_SVC_EX.GENERIC_SERVICE_EXCEPTION);
        Assert.assertNotNull("Exception interruptionId is not null ", mercuryOSServiceException.getInterruptionId());
    }

    /*
     * test ShipmentServiceException interruptionId plus enum constructor method of class ShipmentServiceException
     * valid uuid
     */
    @Test
    public void testShipmentServiceExceptionUuid() {
        System.out.println("testShipmentServiceExceptionErrorCode");
        UUID uuid = UUID.randomUUID();
        ShipmentServiceException mercuryOSServiceException = new ShipmentServiceException(uuid, SHIPMENT_SVC_EX.GENERIC_SERVICE_EXCEPTION);
        Assert.assertEquals("Exception uuid matches ", uuid, mercuryOSServiceException.getInterruptionId());
    }

    /*
     * test ShipmentServiceException interruptionId plus enum constructor method of class ShipmentServiceException
     * valid errorCode
     */
    @Test
    public void testShipmentServiceExceptionErrorCode() {
        System.out.println("testShipmentServiceExceptionErrorCode");
        ShipmentServiceException mercuryOSServiceException = new ShipmentServiceException(UUID.randomUUID(), SHIPMENT_SVC_EX.GENERIC_SERVICE_EXCEPTION);
        Assert.assertEquals("Exception errorCode matches ", SHIPMENT_SVC_EX.GENERIC_SERVICE_EXCEPTION.getErrorCode(), mercuryOSServiceException.getErrorCode());
    }

    /*
     * test ShipmentServiceException interruptionId plus enum constructor method of class ShipmentServiceException
     * valid errorMessage
     */
    @Test
    public void testShipmentServiceExceptionErrorMessage() {
        System.out.println("testShipmentServiceExceptionErrorMessage");
        ShipmentServiceException mercuryOSServiceException = new ShipmentServiceException(UUID.randomUUID(), SHIPMENT_SVC_EX.GENERIC_SERVICE_EXCEPTION);
        Assert.assertEquals("Exception errorMessage matches ", SHIPMENT_SVC_EX.GENERIC_SERVICE_EXCEPTION.getErrorMessage(), mercuryOSServiceException.
                getErrorMessage());
    }
}

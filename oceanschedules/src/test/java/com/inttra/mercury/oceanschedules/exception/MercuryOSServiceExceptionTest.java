package com.inttra.mercury.oceanschedules.exception;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.util.UUID;

/**
 * Test class for MercuryOSServiceException
 * 
 */
public class MercuryOSServiceExceptionTest {

    public MercuryOSServiceExceptionTest() {
    }

    /*
    * test MercuryOSServiceException enum only constructor method of class MercuryOSServiceException
    * null enum
     */
    @Test
    public void testMercuryOSServiceExceptionEnumOnlyNull() {
        System.out.println("testMercuryOSServiceExceptionEnumOnlyNull");
        MercuryOSServiceException mercuryOSServiceException = new MercuryOSServiceException(null);
        assertEquals(MercuryOSServiceException.MER_OSSVC_EX.GENERIC_SERVICE_EXCEPTION.getErrorCode(), mercuryOSServiceException.getErrorCode(), "Exception errorCode matches ");
    }
    
    /*
    * test MercuryOSServiceException enum only constructor method of class MercuryOSServiceException
    * interruptionId not provided
     */
    @Test
    public void testMercuryOSServiceExceptionEnumOnlyInterruptionIdNotProvided() {
        System.out.println("testMercuryOSServiceExceptionEnumOnlyInterruptionIdNotProvided");
        MercuryOSServiceException mercuryOSServiceException = new MercuryOSServiceException(MercuryOSServiceException.MER_OSSVC_EX.RESOURCE_CREATE_EXCEPTION);
        assertNotNull(mercuryOSServiceException.getInterruptionId(), "Exception interruptionId is not null ");
    }

    /*
    * test MercuryOSServiceException enum only constructor method of class MercuryOSServiceException
    * verify errorCode
     */
    @Test
    public void testMercuryOSServiceExceptionEnumOnlyErrorCode() {
        System.out.println("testMercuryOSServiceExceptionEnumOnlyErrorCode");
        MercuryOSServiceException mercuryOSServiceException = new MercuryOSServiceException(MercuryOSServiceException.MER_OSSVC_EX.RESOURCE_FETCH_EXCEPTION);
        assertEquals(MercuryOSServiceException.MER_OSSVC_EX.RESOURCE_FETCH_EXCEPTION.getErrorCode(), mercuryOSServiceException.getErrorCode(), "Exception errorCode matches ");
    }

    /*
    * test MercuryOSServiceException enum only constructor method of class MercuryOSServiceException
    * verify errorMessage
     */
    @Test
    public void testMercuryOSServiceExceptionEnumOnlyErrorMessage() {
        System.out.println("testMercuryOSServiceExceptionEnumOnlyErrorMessage");
        MercuryOSServiceException mercuryOSServiceException = new MercuryOSServiceException(MercuryOSServiceException.MER_OSSVC_EX.RESOURCE_FETCH_EXCEPTION);
        assertEquals(MercuryOSServiceException.MER_OSSVC_EX.RESOURCE_FETCH_EXCEPTION.getErrorMessage(), mercuryOSServiceException.getErrorMessage(), "Exception errorMessage matches ");
    }

    /*
    * test MercuryOSServiceException interruptionId plus enum constructor method of class MercuryOSServiceException
    * interruptionId null
     */
    @Test
    public void testMercuryOSServiceExceptionInterruptionIdNull() {
        System.out.println("testMercuryOSServiceExceptionInterruptionIdNull");
        MercuryOSServiceException mercuryOSServiceException = new MercuryOSServiceException(null, MercuryOSServiceException.MER_OSSVC_EX.RESOURCE_CREATE_EXCEPTION);
        assertNotNull(mercuryOSServiceException.getInterruptionId(), "Exception interruptionId is not null ");
    }

    /*
    * test MercuryOSServiceException interruptionId plus enum constructor method of class MercuryOSServiceException
    * valid uuid
     */
    @Test
    public void testMercuryOSServiceExceptionUuid() {
        System.out.println("testMercuryOSServiceExceptionErrorCode");
        UUID uuid = UUID.randomUUID();
        MercuryOSServiceException mercuryOSServiceException = new MercuryOSServiceException(uuid, MercuryOSServiceException.MER_OSSVC_EX.RESOURCE_FETCH_EXCEPTION);
        assertEquals(uuid, mercuryOSServiceException.getInterruptionId(), "Exception uuid matches ");
    }

    /*
    * test MercuryOSServiceException interruptionId plus enum constructor method of class MercuryOSServiceException
    * valid errorCode
     */
    @Test
    public void testMercuryOSServiceExceptionErrorCode() {
        System.out.println("testMercuryOSServiceExceptionErrorCode");
        MercuryOSServiceException mercuryOSServiceException = new MercuryOSServiceException(UUID.randomUUID(), MercuryOSServiceException.MER_OSSVC_EX.RESOURCE_FETCH_EXCEPTION);
        assertEquals(MercuryOSServiceException.MER_OSSVC_EX.RESOURCE_FETCH_EXCEPTION.getErrorCode(), mercuryOSServiceException.getErrorCode(), "Exception errorCode matches ");
    }

    /*
    * test MercuryOSServiceException interruptionId plus enum constructor method of class MercuryOSServiceException
    * valid errorMessage
     */
    @Test
    public void testMercuryOSServiceExceptionErrorMessage() {
        System.out.println("testMercuryOSServiceExceptionErrorMessage");
        MercuryOSServiceException mercuryOSServiceException = new MercuryOSServiceException(UUID.randomUUID(), MercuryOSServiceException.MER_OSSVC_EX.RESOURCE_FETCH_EXCEPTION);
        assertEquals(MercuryOSServiceException.MER_OSSVC_EX.RESOURCE_FETCH_EXCEPTION.getErrorMessage(), mercuryOSServiceException.getErrorMessage(), "Exception errorMessage matches ");
    }
}

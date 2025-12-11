package com.inttra.mercury.oceanschedules.exception;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.util.UUID;

/**
 *
 * @author rmr001
 */
public class MercuryOSRequestExceptionTest {
    
    public MercuryOSRequestExceptionTest() {
    }
    
    /*
    * test MercuryOSRequestException enum only constructor method of class MercuryOSRequestException
    * null enum
     */
    @Test
    public void testMercuryOSRequestExceptionEnumOnlyNull() {
        System.out.println("testMercuryOSRequestExceptionEnumOnlyNull");
        MercuryOSRequestException mercuryOSRequestException = new MercuryOSRequestException(null);
        assertEquals(MercuryOSRequestException.MER_OSREQ_EX.GENERIC_BAD_REQUEST.getErrorCode(), mercuryOSRequestException.getErrorCode(), "Exception errorCode matches ");
    }

    /*
    * test MercuryOSRequestException enum only constructor method of class MercuryOSRequestException
    * interruptionId not provided
     */
    @Test
    public void testMercuryOSRequestExceptionInterruptionIdNotProvided() {
        System.out.println("testMercuryOSRequestExceptionInterruptionIdNotProvided");
        MercuryOSRequestException mercuryOSRequestException = new MercuryOSRequestException(MercuryOSRequestException.MER_OSREQ_EX.INVALID_REQUEST_PAYLOAD);
        assertNotNull(mercuryOSRequestException.getInterruptionId(), "Exception interruptionId is not null ");
    }
    
    /*
    * test MercuryOSRequestException enum only constructor method of class MercuryOSRequestException
    * verify errorCode
     */
    @Test
    public void testMercuryOSRequestExceptionEnumOnlyErrorCode() {
        System.out.println("testMercuryOSRequestExceptionEnumOnlyErrorCode");
        MercuryOSRequestException mercuryOSRequestException = new MercuryOSRequestException(MercuryOSRequestException.MER_OSREQ_EX.INVALID_REQUEST_PAYLOAD);
        assertEquals(MercuryOSRequestException.MER_OSREQ_EX.INVALID_REQUEST_PAYLOAD.getErrorCode(), mercuryOSRequestException.getErrorCode(), "Exception errorCode matches ");
    }
    
    /*
    * test MercuryOSRequestException enum only constructor method of class MercuryOSRequestException
    * verify errorMessage
     */
    @Test
    public void testMercuryOSRequestExceptionEnumOnlyErrorMessage() {
        System.out.println("testMercuryOSRequestExceptionEnumOnlyErrorMessage");
        MercuryOSRequestException mercuryOSRequestException = new MercuryOSRequestException(MercuryOSRequestException.MER_OSREQ_EX.INVALID_REQUEST_PAYLOAD);
        assertEquals(MercuryOSRequestException.MER_OSREQ_EX.INVALID_REQUEST_PAYLOAD.getErrorMessage(), mercuryOSRequestException.getErrorMessage(), "Exception errorMessage matches ");
    }

    /*
    * test MercuryOSRequestException enum only constructor method of class MercuryOSRequestException
    * interruptionId null
     */
    @Test
    public void testMercuryOSRequestExceptionInterruptionIdNull() {
        System.out.println("testMercuryOSRequestExceptionInterruptionIdNull");
        MercuryOSRequestException mercuryOSRequestException = new MercuryOSRequestException(null, MercuryOSRequestException.MER_OSREQ_EX.INVALID_REQUEST_PAYLOAD);
        assertNotNull(mercuryOSRequestException.getInterruptionId(), "Exception interruptionId is not null ");
    }
    
    /*
    * test MercuryOSRequestException interruptionId plus enum constructor method of class MercuryOSRequestException
    * valid uuid
     */
    @Test
    public void testMercuryOSRequestExceptionUuid() {
        System.out.println("testMercuryOSRequestExceptionUuid");
        UUID uuid = UUID.randomUUID();
        MercuryOSRequestException mercuryOSRequestException = new MercuryOSRequestException(uuid, MercuryOSRequestException.MER_OSREQ_EX.INVALID_REQUEST_PAYLOAD);
        assertEquals(uuid, mercuryOSRequestException.getInterruptionId(), "Exception uuid matches ");
    }

    /*
    * test MercuryOSRequestException interruptionId plus enum constructor method of class MercuryOSRequestException
    * valid errorCode
     */
    @Test
    public void testMercuryOSRequestExceptionErrorCode() {
        System.out.println("testMercuryOSRequestExceptionErrorCode");
        MercuryOSRequestException mercuryOSRequestException = new MercuryOSRequestException(UUID.randomUUID(), MercuryOSRequestException.MER_OSREQ_EX.INVALID_REQUEST_PAYLOAD);
        assertEquals(MercuryOSRequestException.MER_OSREQ_EX.INVALID_REQUEST_PAYLOAD.getErrorCode(), mercuryOSRequestException.getErrorCode(), "Exception errorCode matches ");
    }

    /*
    * test MercuryOSRequestException interruptionId plus enum constructor method of class MercuryOSRequestException
    * valid errorMessage
     */
    @Test
    public void testMercuryOSRequestExceptionErrorMessage() {
        System.out.println("testMercuryOSRequestExceptionErrorMessage");
        MercuryOSRequestException mercuryOSRequestException = new MercuryOSRequestException(UUID.randomUUID(), MercuryOSRequestException.MER_OSREQ_EX.INVALID_REQUEST_PAYLOAD);
        assertEquals(MercuryOSRequestException.MER_OSREQ_EX.INVALID_REQUEST_PAYLOAD.getErrorMessage(), mercuryOSRequestException.getErrorMessage(), "Exception errorMessage matches ");
    }
}

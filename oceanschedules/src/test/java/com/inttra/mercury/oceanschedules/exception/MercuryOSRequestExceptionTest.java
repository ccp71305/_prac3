/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.inttra.mercury.oceanschedules.exception;

import java.util.UUID;
import junit.framework.Assert;
import org.junit.After;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;

/**
 *
 * @author rmr001
 */
public class MercuryOSRequestExceptionTest {
    
    public MercuryOSRequestExceptionTest() {
    }
    
    @BeforeClass
    public static void setUpClass() {
    }
    
    @AfterClass
    public static void tearDownClass() {
    }
    
    @Before
    public void setUp() {
    }
    
    @After
    public void tearDown() {
    }

    /*
    * test MercuryOSRequestException enum only constructor method of class MercuryOSRequestException
    * null enum
     */
    @Test
    public void testMercuryOSRequestExceptionEnumOnlyNull() {
        System.out.println("testMercuryOSRequestExceptionEnumOnlyNull");
        MercuryOSRequestException mercuryOSRequestException = new MercuryOSRequestException(null);
        Assert.assertEquals("Exception errorCode matches ", MercuryOSRequestException.MER_OSREQ_EX.GENERIC_BAD_REQUEST.getErrorCode(), mercuryOSRequestException.getErrorCode());
    }

    /*
    * test MercuryOSRequestException enum only constructor method of class MercuryOSRequestException
    * interruptionId not provided
     */
    @Test
    public void testMercuryOSRequestExceptionInterruptionIdNotProvided() {
        System.out.println("testMercuryOSRequestExceptionInterruptionIdNotProvided");
        MercuryOSRequestException mercuryOSRequestException = new MercuryOSRequestException(MercuryOSRequestException.MER_OSREQ_EX.INVALID_REQUEST_PAYLOAD);
        Assert.assertNotNull("Exception interruptionId is not null ", mercuryOSRequestException.getInterruptionId());
    }
    
    /*
    * test MercuryOSRequestException enum only constructor method of class MercuryOSRequestException
    * verify errorCode
     */
    @Test
    public void testMercuryOSRequestExceptionEnumOnlyErrorCode() {
        System.out.println("testMercuryOSRequestExceptionEnumOnlyErrorCode");
        MercuryOSRequestException mercuryOSRequestException = new MercuryOSRequestException(MercuryOSRequestException.MER_OSREQ_EX.INVALID_REQUEST_PAYLOAD);
        Assert.assertEquals("Exception errorCode matches ", MercuryOSRequestException.MER_OSREQ_EX.INVALID_REQUEST_PAYLOAD.getErrorCode(), mercuryOSRequestException.getErrorCode());
    }
    
    /*
    * test MercuryOSRequestException enum only constructor method of class MercuryOSRequestException
    * verify errorMessage
     */
    @Test
    public void testMercuryOSRequestExceptionEnumOnlyErrorMessage() {
        System.out.println("testMercuryOSRequestExceptionEnumOnlyErrorMessage");
        MercuryOSRequestException mercuryOSRequestException = new MercuryOSRequestException(MercuryOSRequestException.MER_OSREQ_EX.INVALID_REQUEST_PAYLOAD);
        Assert.assertEquals("Exception errorMessage matches ", MercuryOSRequestException.MER_OSREQ_EX.INVALID_REQUEST_PAYLOAD.getErrorMessage(), mercuryOSRequestException.getErrorMessage());
    }

    /*
    * test MercuryOSRequestException enum only constructor method of class MercuryOSRequestException
    * interruptionId null
     */
    @Test
    public void testMercuryOSRequestExceptionInterruptionIdNull() {
        System.out.println("testMercuryOSRequestExceptionInterruptionIdNull");
        MercuryOSRequestException mercuryOSRequestException = new MercuryOSRequestException(null, MercuryOSRequestException.MER_OSREQ_EX.INVALID_REQUEST_PAYLOAD);
        Assert.assertNotNull("Exception interruptionId is not null ", mercuryOSRequestException.getInterruptionId());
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
        Assert.assertEquals("Exception uuid matches ", uuid, mercuryOSRequestException.getInterruptionId());
    }

    /*
    * test MercuryOSRequestException interruptionId plus enum constructor method of class MercuryOSRequestException
    * valid errorCode
     */
    @Test
    public void testMercuryOSRequestExceptionErrorCode() {
        System.out.println("testMercuryOSRequestExceptionErrorCode");
        MercuryOSRequestException mercuryOSRequestException = new MercuryOSRequestException(UUID.randomUUID(), MercuryOSRequestException.MER_OSREQ_EX.INVALID_REQUEST_PAYLOAD);
        Assert.assertEquals("Exception errorCode matches ", MercuryOSRequestException.MER_OSREQ_EX.INVALID_REQUEST_PAYLOAD.getErrorCode(), mercuryOSRequestException.getErrorCode());
    }

    /*
    * test MercuryOSRequestException interruptionId plus enum constructor method of class MercuryOSRequestException
    * valid errorMessage
     */
    @Test
    public void testMercuryOSRequestExceptionErrorMessage() {
        System.out.println("testMercuryOSRequestExceptionErrorMessage");
        MercuryOSRequestException mercuryOSRequestException = new MercuryOSRequestException(UUID.randomUUID(), MercuryOSRequestException.MER_OSREQ_EX.INVALID_REQUEST_PAYLOAD);
        Assert.assertEquals("Exception errorMessage matches ", MercuryOSRequestException.MER_OSREQ_EX.INVALID_REQUEST_PAYLOAD.getErrorMessage(), mercuryOSRequestException.getErrorMessage());
    }
}

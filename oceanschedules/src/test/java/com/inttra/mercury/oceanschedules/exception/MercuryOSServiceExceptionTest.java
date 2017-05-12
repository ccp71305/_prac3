/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.inttra.mercury.oceanschedules.exception;

import java.util.UUID;
import junit.framework.Assert;
import mockit.integration.junit4.JMockit;
import org.junit.After;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 *
 * @author rmr001
 */
@RunWith(JMockit.class)
public class MercuryOSServiceExceptionTest {

    public MercuryOSServiceExceptionTest() {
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
    * test MercuryOSServiceException enum only constructor method of class MercuryOSServiceException
    * null enum
     */
    @Test
    public void testMercuryOSServiceExceptionEnumOnlyNull() {
        System.out.println("testMercuryOSServiceExceptionEnumOnlyNull");
        MercuryOSServiceException mercuryOSServiceException = new MercuryOSServiceException(null);
        Assert.assertEquals("Exception errorCode matches ", MercuryOSServiceException.MER_OSSVC_EX.GENERIC_SERVICE_EXCEPTION.getErrorCode(), mercuryOSServiceException.getErrorCode());
    }
    
    /*
    * test MercuryOSServiceException enum only constructor method of class MercuryOSServiceException
    * interruptionId not provided
     */
    @Test
    public void testMercuryOSServiceExceptionEnumOnlyInterruptionIdNotProvided() {
        System.out.println("testMercuryOSServiceExceptionEnumOnlyInterruptionIdNotProvided");
        MercuryOSServiceException mercuryOSServiceException = new MercuryOSServiceException(MercuryOSServiceException.MER_OSSVC_EX.RESOURCE_CREATE_EXCEPTION);
        Assert.assertNotNull("Exception interruptionId is not null ", mercuryOSServiceException.getInterruptionId());
    }

    /*
    * test MercuryOSServiceException enum only constructor method of class MercuryOSServiceException
    * verify errorCode
     */
    @Test
    public void testMercuryOSServiceExceptionEnumOnlyErrorCode() {
        System.out.println("testMercuryOSServiceExceptionEnumOnlyErrorCode");
        MercuryOSServiceException mercuryOSServiceException = new MercuryOSServiceException(MercuryOSServiceException.MER_OSSVC_EX.RESOURCE_FETCH_EXCEPTION);
        Assert.assertEquals("Exception errorCode matches ", MercuryOSServiceException.MER_OSSVC_EX.RESOURCE_FETCH_EXCEPTION.getErrorCode(), mercuryOSServiceException.getErrorCode());
    }

    /*
    * test MercuryOSServiceException enum only constructor method of class MercuryOSServiceException
    * verify errorMessage
     */
    @Test
    public void testMercuryOSServiceExceptionEnumOnlyErrorMessage() {
        System.out.println("testMercuryOSServiceExceptionEnumOnlyErrorMessage");
        MercuryOSServiceException mercuryOSServiceException = new MercuryOSServiceException(MercuryOSServiceException.MER_OSSVC_EX.RESOURCE_FETCH_EXCEPTION);
        Assert.assertEquals("Exception errorMessage matches ", MercuryOSServiceException.MER_OSSVC_EX.RESOURCE_FETCH_EXCEPTION.getErrorMessage(), mercuryOSServiceException.getErrorMessage());
    }

    /*
    * test MercuryOSServiceException interruptionId plus enum constructor method of class MercuryOSServiceException
    * interruptionId null
     */
    @Test
    public void testMercuryOSServiceExceptionInterruptionIdNull() {
        System.out.println("testMercuryOSServiceExceptionInterruptionIdNull");
        MercuryOSServiceException mercuryOSServiceException = new MercuryOSServiceException(null, MercuryOSServiceException.MER_OSSVC_EX.RESOURCE_CREATE_EXCEPTION);
        Assert.assertNotNull("Exception interruptionId is not null ", mercuryOSServiceException.getInterruptionId());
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
        Assert.assertEquals("Exception uuid matches ", uuid, mercuryOSServiceException.getInterruptionId());
    }

    /*
    * test MercuryOSServiceException interruptionId plus enum constructor method of class MercuryOSServiceException
    * valid errorCode
     */
    @Test
    public void testMercuryOSServiceExceptionErrorCode() {
        System.out.println("testMercuryOSServiceExceptionErrorCode");
        MercuryOSServiceException mercuryOSServiceException = new MercuryOSServiceException(UUID.randomUUID(), MercuryOSServiceException.MER_OSSVC_EX.RESOURCE_FETCH_EXCEPTION);
        Assert.assertEquals("Exception errorCode matches ", MercuryOSServiceException.MER_OSSVC_EX.RESOURCE_FETCH_EXCEPTION.getErrorCode(), mercuryOSServiceException.getErrorCode());
    }

    /*
    * test MercuryOSServiceException interruptionId plus enum constructor method of class MercuryOSServiceException
    * valid errorMessage
     */
    @Test
    public void testMercuryOSServiceExceptionErrorMessage() {
        System.out.println("testMercuryOSServiceExceptionErrorMessage");
        MercuryOSServiceException mercuryOSServiceException = new MercuryOSServiceException(UUID.randomUUID(), MercuryOSServiceException.MER_OSSVC_EX.RESOURCE_FETCH_EXCEPTION);
        Assert.assertEquals("Exception errorMessage matches ", MercuryOSServiceException.MER_OSSVC_EX.RESOURCE_FETCH_EXCEPTION.getErrorMessage(), mercuryOSServiceException.getErrorMessage());
    }
}

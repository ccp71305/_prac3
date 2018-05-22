package com.inttra.mercury.oceanschedules.process.common.eventhandler.exception;

import com.amazonaws.services.sqs.model.Message;
import junit.framework.Assert;
import org.junit.After;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;

/**
 *
 *
 */
public class ExceptionEventTest {

    public ExceptionEventTest() {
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

    /**
     * Test of getMessage method, of class ExceptionEvent.
     */
    @Test
    public void testGetMessage() {
        System.out.println("getMessage");
        ExceptionEvent instance = new ExceptionEvent(null, null);
        Message result = instance.getMessage();
        Assert.assertEquals(null, result);
    }

    /**
     * Test of setMessage method, of class ExceptionEvent.
     */
    @Test
    public void testSetMessage() {
        System.out.println("setMessage");
        ExceptionEvent instance = new ExceptionEvent(null, null);
        Message message = new Message();
        instance.setMessage(message);
        Assert.assertEquals(message, instance.getMessage());
    }

    /**
     * Test of getExceptionMessage method, of class ExceptionEvent.
     */
    @Test
    public void testGetExceptionMessage() {
        System.out.println("getExceptionMessage");
        ExceptionEvent instance = new ExceptionEvent(null, null);
        String result = instance.getExceptionMessage();
        Assert.assertEquals(null, result);
    }

    /**
     * Test of setExceptionMessage method, of class ExceptionEvent.
     */
    @Test
    public void testSetExceptionMessage() {
        System.out.println("setExceptionMessage");
        ExceptionEvent instance = new ExceptionEvent(null, null);
        String exceptionMessage = "some message";
        instance.setExceptionMessage(exceptionMessage);
        Assert.assertEquals(exceptionMessage, instance.getExceptionMessage());
    }

}

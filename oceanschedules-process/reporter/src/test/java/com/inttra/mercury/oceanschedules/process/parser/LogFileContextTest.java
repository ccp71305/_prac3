package com.inttra.mercury.oceanschedules.process.parser;

import java.time.LocalDateTime;
import junit.framework.Assert;
import mockit.integration.junit4.JMockit;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 *
 *
 */
@RunWith(JMockit.class)
public class LogFileContextTest {

    public LogFileContextTest() {
    }

    /**
     * Test of getScac method, of class LogFileContext.
     */
    @Test
    public void testGetScac() {
        System.out.println("testGetScac");
        LogFileContext instance = new LogFileContext();
        Assert.assertEquals(null, instance.getScac());
    }

    /**
     * Test of setScac method, of class LogFileContext.
     */
    @Test
    public void testSetScac() {
        System.out.println("testSetScac");
        LogFileContext instance = new LogFileContext();
        instance.setScac("scac");
        Assert.assertEquals("scac", instance.getScac());
    }

    /**
     * Test of getInterchangeControlReferenceNumber method, of class LogFileContext.
     */
    @Test
    public void testGetInterchangeControlReferenceNumber() {
        System.out.println("testGetInterchangeControlReferenceNumber");
        LogFileContext instance = new LogFileContext();
        Assert.assertEquals(null, instance.getInterchangeControlReferenceNumber());
    }

    /**
     * Test of setInterchangeControlReferenceNumber method, of class LogFileContext.
     */
    @Test
    public void testSetInterchangeControlReferenceNumber() {
        System.out.println("testSetInterchangeControlReferenceNumber");
        LogFileContext instance = new LogFileContext();
        instance.setInterchangeControlReferenceNumber("interchange");
        Assert.assertEquals("interchange", instance.getInterchangeControlReferenceNumber());
    }

    /**
     * Test of getConveyanceReferenceNumber method, of class LogFileContext.
     */
    @Test
    public void testGetConveyanceReferenceNumber() {
        System.out.println("testGetConveyanceReferenceNumber");
        LogFileContext instance = new LogFileContext();
        Assert.assertEquals(null, instance.getConveyanceReferenceNumber());
    }

    /**
     * Test of setConveyanceReferenceNumber method, of class LogFileContext.
     */
    @Test
    public void testSetConveyanceReferenceNumber() {
        System.out.println("testSetConveyanceReferenceNumber");
        LogFileContext instance = new LogFileContext();
        instance.setScac("scac");
        Assert.assertEquals("scac", instance.getScac());
    }

    /**
     * Test of getEdiId method, of class LogFileContext.
     */
    @Test
    public void testGetEdiId() {
        System.out.println("testGetEdiId");
        LogFileContext instance = new LogFileContext();
        Assert.assertEquals(null, instance.getEdiId());
    }

    /**
     * Test of setEdiId method, of class LogFileContext.
     */
    @Test
    public void testSetEdiId() {
        System.out.println("testSetEdiId");
    }

    /**
     * Test of getProcessedDate method, of class LogFileContext.
     */
    @Test
    public void testGetProcessedDate() {
        System.out.println("testGetProcessedDate");
        LogFileContext instance = new LogFileContext();
        Assert.assertEquals(LocalDateTime.now().getDayOfYear(), instance.getProcessedDate().getDayOfYear());
    }

    /**
     * Test of setProcessedDate method, of class LogFileContext.
     */
    @Test
    public void testSetProcessedDate() {
        System.out.println("testSetProcessedDate");
        LocalDateTime processedDate = null;
        LogFileContext instance = new LogFileContext();
        instance.setProcessedDate(processedDate);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getEdiDate method, of class LogFileContext.
     */
    @Test
    public void testGetEdiDate() {
        System.out.println("testGetEdiDate");
        LogFileContext instance = new LogFileContext();
        Assert.assertEquals(LocalDateTime.now().getDayOfYear(), instance.getEdiDate().getDayOfYear());
    }

    /**
     * Test of setEdiDate method, of class LogFileContext.
     */
    @Test
    public void testSetEdiDate() {
        System.out.println("testSetEdiDate");
        LocalDateTime ediDate = null;
        LogFileContext instance = new LogFileContext();
        instance.setEdiDate(ediDate);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getWorkflowId method, of class LogFileContext.
     */
    @Test
    public void testGetWorkflowId() {
        System.out.println("testGetWorkflowId");
        LogFileContext instance = new LogFileContext();
        Assert.assertEquals(null, instance.getWorkflowId());
    }

    /**
     * Test of setWorkflowId method, of class LogFileContext.
     */
    @Test
    public void testSetWorkflowId() {
        System.out.println("testSetWorkflowId");
        String workflowId = "";
        LogFileContext instance = new LogFileContext();
        instance.setWorkflowId(workflowId);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }
}

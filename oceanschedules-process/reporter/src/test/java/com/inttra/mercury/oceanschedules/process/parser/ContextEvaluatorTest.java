package com.inttra.mercury.oceanschedules.process.parser;

import junit.framework.Assert;
import mockit.integration.junit4.JMockit;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 *
 *
 */
@RunWith(JMockit.class)
public class ContextEvaluatorTest {

    /**
     * Test of checkAndSetContextParameters method, of class ContextEvaluator.
     * null scac
     */
    @Test
    public void testCheckAndSetContextParametersNullScac() {
        System.out.println("testCheckAndSetContextParametersNullScac");
        LogFileContext logFileContext = new LogFileContext();
        String logLine = null;
        ContextEvaluator contextEvaluator = new ContextEvaluator();
        contextEvaluator.checkAndSetContextParameters(logLine, logFileContext);
        Assert.assertEquals(null, logFileContext.getScac());
    }

    /**
     * Test of checkAndSetContextParameters method, of class ContextEvaluator.
     * null ediId
     */
    @Test
    public void testCheckAndSetContextParametersNullEdiId() {
        System.out.println("testCheckAndSetContextParametersNullEdiId");
        LogFileContext logFileContext = new LogFileContext();
        String logLine = null;
        ContextEvaluator contextEvaluator = new ContextEvaluator();
        contextEvaluator.checkAndSetContextParameters(logLine, logFileContext);
        Assert.assertEquals(null, logFileContext.getEdiId());
    }

    /**
     * Test of checkAndSetContextParameters method, of class ContextEvaluator.
     * null interchangeReferenceNumber
     */
    @Test
    public void testCheckAndSetContextParametersNullInterchangeReferenceNumber() {
        System.out.println("testCheckAndSetContextParametersNullInterchangeReferenceNumber");
        LogFileContext logFileContext = new LogFileContext();
        String logLine = null;
        ContextEvaluator contextEvaluator = new ContextEvaluator();
        contextEvaluator.checkAndSetContextParameters(logLine, logFileContext);
        Assert.assertEquals(null, logFileContext.getInterchangeControlReferenceNumber());
    }

    /**
     * Test of checkAndSetContextParameters method, of class ContextEvaluator.
     * null workflowId
     */
    @Test
    public void testCheckAndSetContextParametersNullWorkflowId() {
        System.out.println("testCheckAndSetContextParametersNullWorkflowId");
        LogFileContext logFileContext = new LogFileContext();
        String logLine = null;
        ContextEvaluator contextEvaluator = new ContextEvaluator();
        contextEvaluator.checkAndSetContextParameters(logLine, logFileContext);
        Assert.assertEquals(null, logFileContext.getWorkflowId());
    }

    /**
     * Test of checkAndSetContextParameters method, of class ContextEvaluator.
     * valid scac
     */
    @Test
    public void testCheckAndSetContextParametersValidScac() {
        System.out.println("testCheckAndSetContextParametersValidScac");
        LogFileContext logFileContext = new LogFileContext();
        String logLine = "\"scac\":\"sudu\"";
        ContextEvaluator contextEvaluator = new ContextEvaluator();
        contextEvaluator.checkAndSetContextParameters(logLine, logFileContext);
        Assert.assertEquals("sudu", logFileContext.getScac());
    }

    /**
     * Test of checkAndSetContextParameters method, of class ContextEvaluator.
     * valid ediId
     */
    @Test
    public void testCheckAndSetContextParametersValidEdiId() {
        System.out.println("testCheckAndSetContextParametersValidEdiId");
        LogFileContext logFileContext = new LogFileContext();
        String logLine = "\"ediId\":\"CA2000\"";
        ContextEvaluator contextEvaluator = new ContextEvaluator();
        contextEvaluator.checkAndSetContextParameters(logLine, logFileContext);
        Assert.assertEquals("CA2000", logFileContext.getEdiId());
    }

    /**
     * Test of checkAndSetContextParameters method, of class ContextEvaluator.
     * valid interchangeReferenceNumber
     */
    @Test
    public void testCheckAndSetContextParametersValidInterchangeReferenceNumber() {
        System.out.println("testCheckAndSetContextParametersValidInterchangeReferenceNumber");
        LogFileContext logFileContext = new LogFileContext();
        String logLine = "\"interchangeControlReferenceNumber\":\"968070159\"";
        ContextEvaluator contextEvaluator = new ContextEvaluator();
        contextEvaluator.checkAndSetContextParameters(logLine, logFileContext);
        Assert.assertEquals("968070159", logFileContext.getInterchangeControlReferenceNumber());
    }

    /**
     * Test of checkAndSetContextParameters method, of class ContextEvaluator.
     * valid workflowId
     */
    @Test
    public void testCheckAndSetContextParametersValidWorkflowId() {
        System.out.println("testCheckAndSetContextParametersValidWorkflowId");
        LogFileContext logFileContext = new LogFileContext();
        String logLine = "\"workflowId\":\"39008c58-8a3a-403b-a197-5b6951686029\"";
        ContextEvaluator contextEvaluator = new ContextEvaluator();
        contextEvaluator.checkAndSetContextParameters(logLine, logFileContext);
        Assert.assertEquals("39008c58-8a3a-403b-a197-5b6951686029", logFileContext.getWorkflowId());
    }

    /**
     * Test of checkAndSetLineContext method, of class ContextEvaluator.
     * null line scac not set
     */
    @Test
    public void testCheckAndSetLineContextNullLineScacNotSet() {
        System.out.println("testCheckAndSetLineContextNullLineScacNotSet");
        LogFileContext logFileContext = new LogFileContext();
        String logLine = null;
        ContextEvaluator contextEvaluator = new ContextEvaluator();
        contextEvaluator.checkAndSetLineContext(logLine, logFileContext);
        Assert.assertEquals(null, logFileContext.getScac());
    }

    /**
     * Test of checkAndSetLineContext method, of class ContextEvaluator.
     * null line conveyance not set
     */
    @Test
    public void testCheckAndSetLineContextNullLineConveyanceNotSet() {
        System.out.println("testCheckAndSetLineContextNullLine");
        LogFileContext logFileContext = new LogFileContext();
        String logLine = null;
        ContextEvaluator contextEvaluator = new ContextEvaluator();
        contextEvaluator.checkAndSetLineContext(logLine, logFileContext);
        Assert.assertEquals(null, logFileContext.getConveyanceReferenceNumber());
    }

    /**
     * Test of checkAndSetLineContext method, of class ContextEvaluator.
     * scac_crn pattern matched, crn extracted
     */
    @Test
    public void testCheckAndSetLineContextCrnExtracted() {
        System.out.println("testCheckAndSetLineContextCrnExtracted");
        LogFileContext logFileContext = new LogFileContext();
        String logLine = "text text text scac_crn";
        ContextEvaluator contextEvaluator = new ContextEvaluator();
        contextEvaluator.checkAndSetLineContext(logLine, logFileContext);
        Assert.assertEquals("crn", logFileContext.getConveyanceReferenceNumber());
    }

    /**
     * Test of checkAndSetLineContext method, of class ContextEvaluator.
     * scac_crn pattern matched, scac extracted
     */
    @Test
    public void testCheckAndSetLineContextScacExtracted() {
        System.out.println("testCheckAndSetLineContextScacExtracted");
        LogFileContext logFileContext = new LogFileContext();
        String logLine = "text text text scac_crn";
        ContextEvaluator contextEvaluator = new ContextEvaluator();
        contextEvaluator.checkAndSetLineContext(logLine, logFileContext);
        Assert.assertEquals("scac", logFileContext.getScac());
    }
}

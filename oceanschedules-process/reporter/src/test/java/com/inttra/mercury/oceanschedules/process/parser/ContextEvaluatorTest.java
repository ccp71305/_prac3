package com.inttra.mercury.oceanschedules.process.parser;

import junit.framework.Assert;
import mockit.integration.junit4.JMockit;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 *
 *
 */
@RunWith(JMockit.class)
public class ContextEvaluatorTest {

    private static ContextEvaluator contextEvaluator;

    @Before
    public void setup() {
        contextEvaluator = new ContextEvaluator();
    }

    /**
     * Test of checkAndSetContextParameters method, of class ContextEvaluator.
     * null scac
     */
    @Test
    public void testCheckAndSetContextParametersNullScac() {
        System.out.println("testCheckAndSetContextParametersNullScac");
        LogFileContext logFileContext = new LogFileContext();
        String logLine = null;
        contextEvaluator.checkAndSetContextParameters(logLine, logFileContext);
        Assert.assertEquals(null, logFileContext.getScac());
    }

}

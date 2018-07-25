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
public class ReportLineTest {

    public ReportLineTest() {
    }

    /**
     * Test of toString method, of class ReportLine.
     */
    @Test
    public void testToString() {
        System.out.println("testToString");
        ReportLine instance = new ReportLine(null, null, null, null, null, null, null, null, null, null);
        Assert.assertEquals("null,null,null,null,null,null,null,null,null,null", instance.toString());
    }

}

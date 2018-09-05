package com.inttra.mercury.oceanschedules.process.outbound;

import mockit.Expectations;
import mockit.integration.junit4.JMockit;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * Test class for the OceanSchedulesOutboundProcessorApplication class
 *
 */
@RunWith(JMockit.class)
public class OceanSchedulesOutboundProcessorApplicationTest {

    public OceanSchedulesOutboundProcessorApplicationTest() {
    }

    /**
     * Test of OceanSchedulesOutboundProcessorApplication, of class OceanSchedulesOutboundProcessorApplication
     *
     */
    @Test
    public void testOceanSchedulesOutboundProcessorApplicationTest() {
        System.out.println("testOceanSchedulesOutboundProcessorApplicationTest");
        new Expectations() {
            {
                new OceanSchedulesOutboundProcessorApplication();
                times = 1;
            }
        };
        new OceanSchedulesOutboundProcessorApplication();
    }
}

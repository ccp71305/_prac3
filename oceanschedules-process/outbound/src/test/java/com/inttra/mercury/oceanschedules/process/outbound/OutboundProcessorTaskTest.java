package com.inttra.mercury.oceanschedules.process.outbound;

import java.util.ArrayList;
import mockit.integration.junit4.JMockit;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 *
 *
 */
@RunWith(JMockit.class)
public class OutboundProcessorTaskTest {

    public OutboundProcessorTaskTest() {
    }

    /**
     * Test of process method, of class OutboundProcessorTask.
     * null list
     */
    @Test(expected = NullPointerException.class)
    public void testProcessNullList() {
        System.out.println("testProcessNullMessageList");
        OutboundProcessorTask scheduleProcesorTask = new OutboundProcessorTask(null, null, null);
        scheduleProcesorTask.process(null);
    }

    /**
     * Test of process method, of class OutboundProcessorTask.
     * empty list
     */
    @Test
    public void testProcessEmptyList() {
        System.out.println("testProcessEmptyList");
        OutboundProcessorTask scheduleProcesorTask = new OutboundProcessorTask(null, null, null);
        scheduleProcesorTask.process(new ArrayList<>());
    }
}
